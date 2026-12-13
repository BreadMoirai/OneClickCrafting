// Version variants of one class: `Foo.java` is the live variant and its siblings `Foo.java.v20_1`,
// `Foo.java.v21_9`, ... are the variants for other versions. Every variant says which Minecraft version it
// starts applying at with a `@since <version>` tag in its class javadoc, and the sibling's extension is that
// version spelled as a tag (1.21.9 -> v21_9, 26.4 -> v26_4). The variant with the greatest @since not above
// the target version is the live one. Only the live file ends in .java, so javac and the IDE see one class,
// declared in the directory that matches its package.
//
// selectVariants(root, mc, prune) renames files under root so the live variant is the one for `mc`; prune
// also deletes the other variants (used on generated trees). variantProblems(root, mc, known) lists what
// differs from that layout without changing anything.
val variantName = Regex("""^(.+\.java)(?:\.(v\d+(?:_\d+)+))?$""")
val sinceTag = Regex("""@since\s+(\d+(?:\.\d+)+)""")

fun versionParts(version: String): List<Int> = version.split('.').map { it.toInt() }

fun compareVersions(a: String, b: String): Int {
    val left = versionParts(a)
    val right = versionParts(b)
    for (i in 0 until maxOf(left.size, right.size)) {
        val c = left.getOrElse(i) { 0 }.compareTo(right.getOrElse(i) { 0 })
        if (c != 0) return c
    }
    return 0
}

fun tagFor(since: String) = "v" + since.removePrefix("1.").replace('.', '_')

fun sinceOf(file: File): String = sinceTag.find(file.readText())?.groupValues?.get(1)
    ?: throw GradleException("$file is a version variant but has no '@since <version>' in its class javadoc")

// Every Foo.java that has at least one Foo.java.vN_M sibling, with all files of that group (live one first if present).
fun variantGroups(root: File): List<Pair<File, List<File>>> {
    if (!root.isDirectory) return emptyList()
    val groups = linkedMapOf<File, MutableList<File>>()
    root.walkTopDown().filter { it.isFile }.forEach { file ->
        val match = variantName.matchEntire(file.name) ?: return@forEach
        groups.getOrPut(File(file.parentFile, match.groupValues[1])) { mutableListOf() }.add(file)
    }
    return groups.filterValues { files -> files.any { variantName.matchEntire(it.name)!!.groupValues[2].isNotEmpty() } }
        .map { (live, files) -> live to files.sortedBy { if (it == live) 0 else 1 } }
}

fun winnerOf(files: List<File>, mc: String): File? =
    files.filter { compareVersions(sinceOf(it), mc) <= 0 }.maxWithOrNull { a, b -> compareVersions(sinceOf(a), sinceOf(b)) }

fun rename(from: File, to: File) = check(from.renameTo(to)) { "Could not rename $from to $to" }

extra["selectVariants"] = fun(root: File, mc: String, prune: Boolean) {
    for ((live, files) in variantGroups(root)) {
        val bySince = files.groupBy { sinceOf(it) }
        val kept = bySince.map { (since, same) ->
            val first = same.first()
            same.drop(1).forEach { duplicate ->
                if (duplicate.readText() != first.readText()) throw GradleException("$first and $duplicate are both @since $since but differ")
                duplicate.delete() // a stale copy left by an interrupted rename
            }
            first
        }
        val winner = winnerOf(kept, mc)
        if (live.exists() && live != winner) rename(live, File(live.parentFile, "${live.name}.${tagFor(sinceOf(live))}"))
        if (winner != null && winner != live) rename(winner, live)
        if (prune) live.parentFile.listFiles()!!.filter { it != live && variantName.matchEntire(it.name)?.groupValues?.get(1) == live.name }.forEach { it.delete() }
    }
}

extra["variantProblems"] = fun(root: File, mc: String, known: Set<String>): List<String> {
    val problems = mutableListOf<String>()
    for ((live, files) in variantGroups(root)) {
        val winner = winnerOf(files, mc)
        for (file in files) {
            val since = sinceOf(file)
            if (since !in known) problems += "$file: @since $since is not one of the project's Minecraft versions"
            val tag = variantName.matchEntire(file.name)!!.groupValues[2]
            if (file != live && tag != tagFor(since)) problems += "$file: extension should be .${tagFor(since)} for @since $since"
        }
        when {
            winner == null && live.exists() -> problems += "$live is live but no variant applies to $mc"
            winner != null && winner != live -> problems += "${winner.name} should be the live variant for $mc, found ${if (live.exists()) "${live.name} (@since ${sinceOf(live)})" else "no live file"} instead"
        }
    }
    return problems
}

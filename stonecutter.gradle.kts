plugins {
    id("dev.kikugie.stonecutter")
    id("net.fabricmc.fabric-loom") version "1.19-SNAPSHOT" apply false
    id("net.fabricmc.fabric-loom-remap") version "1.19-SNAPSHOT" apply false
}

stonecutter active "26.4"

// Transforms JDK 22+ unnamed variables (_) in the shared src/ when switching versions.
// Forward (toUnnamed=false): replaces standalone _ with unused1, unused2, ... (per file)
// Reverse (toUnnamed=true):  replaces unusedN back to _
fun transformUnnamedVars(toUnnamed: Boolean) {
    // Version variants (Foo.java.v21_9) hold JDK 22+ code too, and one of them becomes live on the next switch.
    val javaSource = Regex(""".+\.java(\.v\d+(_\d+)+)?""")
    val unnamedPattern = Regex("""\b_\b""")
    val renamedPattern = Regex("""\bunused\d+\b""")
    listOf("src/main/java", "src/test/java").forEach { srcPath ->
        val dir = rootProject.file(srcPath)
        if (!dir.exists()) return@forEach
        dir.walkTopDown().filter { it.isFile && javaSource.matches(it.name) }.forEach { file ->
            val original = file.readText()
            val transformed = if (toUnnamed) {
                renamedPattern.replace(original, "_")
            } else {
                var counter = 0
                unnamedPattern.replace(original) { "unused${++counter}" }
            }
            if (transformed != original) file.writeText(transformed)
        }
    }
}

tasks.register("transformUnnamedVars") {
    group = "stonecutter"
    description = "Replaces standalone _ with unused1, unused2, ... for older Java versions"
    notCompatibleWithConfigurationCache("transforms source files in place")
    doLast { transformUnnamedVars(toUnnamed = false) }
}

tasks.register("restoreUnnamedVars") {
    group = "stonecutter"
    description = "Restores unusedN identifiers back to JDK 22+ unnamed variable (_)"
    notCompatibleWithConfigurationCache("transforms source files in place")
    doLast { transformUnnamedVars(toUnnamed = true) }
}

afterEvaluate {
    tasks.findByName("stonecutterSwitchTo1.20.1")?.finalizedBy("transformUnnamedVars")
    tasks.findByName("stonecutterSwitchTo1.21.1")?.finalizedBy("transformUnnamedVars")
    tasks.findByName("stonecutterSwitchTo1.21.2")?.finalizedBy("transformUnnamedVars")
    tasks.findByName("stonecutterSwitchTo1.21.3")?.finalizedBy("transformUnnamedVars")
    tasks.findByName("stonecutterSwitchTo1.21.4")?.finalizedBy("transformUnnamedVars")
    tasks.findByName("stonecutterSwitchTo1.21.5")?.finalizedBy("transformUnnamedVars")
    tasks.findByName("stonecutterSwitchTo1.21.6")?.finalizedBy("transformUnnamedVars")
    tasks.findByName("stonecutterSwitchTo1.21.7")?.finalizedBy("transformUnnamedVars")
    tasks.findByName("stonecutterSwitchTo1.21.8")?.finalizedBy("transformUnnamedVars")
    tasks.findByName("stonecutterSwitchTo1.21.9")?.finalizedBy("transformUnnamedVars")
    tasks.findByName("stonecutterSwitchTo1.21.10")?.finalizedBy("transformUnnamedVars")
    tasks.findByName("stonecutterSwitchTo1.21.11")?.finalizedBy("transformUnnamedVars")
    tasks.findByName("stonecutterSwitchTo26.1")?.finalizedBy("restoreUnnamedVars")
    tasks.findByName("stonecutterSwitchTo26.2")?.finalizedBy("restoreUnnamedVars")
    tasks.findByName("stonecutterSwitchTo26.3")?.finalizedBy("restoreUnnamedVars")
    tasks.findByName("stonecutterSwitchTo26.4")?.finalizedBy("restoreUnnamedVars")
}

apply(from = "stonecutter-variants.gradle.kts")
@Suppress("UNCHECKED_CAST")
val selectVariants = extra["selectVariants"] as (File, String, Boolean) -> Unit
@Suppress("UNCHECKED_CAST")
val variantProblems = extra["variantProblems"] as (File, String, Set<String>) -> List<String>
val variantVersions = stonecutter.versions.map { it.version }
val variantSourceDirs = listOf("src/main/java", "src/test/java")

// Switching versions renames the variant files so the live one is the version's. The Stonecutter processing
// itself only rewrites contents, which is why the renames are a separate step after it.
for (version in variantVersions) {
    tasks.register("selectVariants$version") {
        group = "stonecutter"
        description = "Makes the $version variant of every version-variant class the live .java file"
        notCompatibleWithConfigurationCache("renames source files in place")
        // Declared so Gradle snapshots src/ again after the renames; without it a daemon keeps the old names
        // and the next stonecutterPrepare skips the renamed files.
        outputs.dirs(variantSourceDirs)
        outputs.upToDateWhen { false }
        doLast { variantSourceDirs.forEach { selectVariants(rootProject.file(it), version, false) } }
    }
}
tasks.named("transformUnnamedVars") { mustRunAfter(variantVersions.map { "selectVariants$it" }) }
tasks.named("restoreUnnamedVars") { mustRunAfter(variantVersions.map { "selectVariants$it" }) }
afterEvaluate {
    for (version in variantVersions) tasks.findByName("stonecutterSwitchTo$version")?.finalizedBy("selectVariants$version")
}

// Run before committing: src/ must hold the stored (vcs) version's variants.
tasks.register("verifyVariants") {
    group = "stonecutter"
    description = "Fails if the live version variants in src/ are not the vcs version's"
    notCompatibleWithConfigurationCache("reads source files")
    doLast {
        val vcs = Regex("""vcsVersion\s*=\s*"([^"]+)"""").find(rootProject.file("settings.gradle.kts").readText())!!.groupValues[1]
        val problems = variantSourceDirs.flatMap { variantProblems(rootProject.file(it), vcs, variantVersions.toSet()) }
        if (problems.isNotEmpty()) throw GradleException("Version variants are not in the layout for $vcs (run `Reset active project`):\n" + problems.joinToString("\n") { "  $it" })
    }
}

// Let Stonecutter treat `Foo.java.v21_9` like a .java file, so swaps and conditions also apply to disabled variants.
stonecutter handlers {
    inherit("java", *variantVersions.map { "v" + it.removePrefix("1.").replace('.', '_') }.toTypedArray())
}

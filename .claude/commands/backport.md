Add support for Minecraft version $ARGUMENTS to this Stonecutter mod project. Follow these steps in order.

This project uses **version variants**, not conditions or swaps: where a call differs between versions it sits in a small adapter class whose variants are sibling files (`Foo.java`, `Foo.java.v21_9`, ...), each declaring `@since <first version>` (and `@until` when a class stops existing) in its class javadoc. See `stonecutter-variants.gradle.kts` and the `minecraft` skill's `references/stonecutter.md`. There is no `stonecutter-swaps.gradle.kts`; never add `//?` conditions or swaps to shared code.


## Step 0 — Pre-flight: Look up dependency versions

Before touching any files, look up the correct library versions for the new MC version:

```bash
# Fabric loader version
curl -s "https://meta.fabricmc.net/v2/versions/loader/$ARGUMENTS" | python3 -c "import json,sys; data=json.load(sys.stdin); print(data[0]['loader']['version'])"

# Fabric API version (pick the latest matching the game version)
curl -s "https://api.modrinth.com/v2/project/fabric-api/version?game_versions=%5B%22$ARGUMENTS%22%5D&loaders=%5B%22fabric%22%5D" | python3 -c "import json,sys; data=json.load(sys.stdin); print(data[0]['version_number'])"

# YACL version
curl -s "https://api.modrinth.com/v2/project/yacl/version?game_versions=%5B%22$ARGUMENTS%22%5D&loaders=%5B%22fabric%22%5D" | python3 -c "import json,sys; data=json.load(sys.stdin); [print(v['version_number']) for v in data[:3]]"

# ModMenu version
curl -s "https://api.modrinth.com/v2/project/modmenu/version?game_versions=%5B%22$ARGUMENTS%22%5D&loaders=%5B%22fabric%22%5D" | python3 -c "import json,sys; data=json.load(sys.stdin); [print(v['version_number']) for v in data[:3]]"
```

## Step 1 — Register the new version

Read `settings.gradle.kts`. Add the new version to the `stonecutter { create(rootProject) { ... } }` block using `versions("$ARGUMENTS")`. Place it alongside the existing `versions(...)` calls in a logical order (newest first or grouped by build script). Do not change `vcsVersion`.

## Step 2 — Create the version's gradle.properties

Create `versions/$ARGUMENTS/gradle.properties` with:
```properties
# Fabric Properties
minecraft_version=$ARGUMENTS
minecraft_version_range=>=$ARGUMENTS <{NEXT_VERSION}
loader_version={LOADER_VERSION}

# Dependencies
fabric_version={FABRIC_API_VERSION}
yacl_version={YACL_VERSION}
modmenu_version={MODMENU_VERSION}
```

Copy the format from an existing version (e.g. `versions/1.21.10/gradle.properties`).

## Step 3 — Create version-specific resource files

The new version needs resource directories for both main and test sources. Copy from the closest existing version:

```bash
# Main resources (accesswidener + mixins.json)
mkdir -p versions/$ARGUMENTS/src/main/resources
cp versions/{CLOSEST_VERSION}/src/main/resources/oneclickcrafting.accesswidener versions/$ARGUMENTS/src/main/resources/
cp versions/{CLOSEST_VERSION}/src/main/resources/one-click-crafting.mixins.json versions/$ARGUMENTS/src/main/resources/

# Test resources (test accesswidener + test mixins.json)
mkdir -p versions/$ARGUMENTS/src/test/resources
cp versions/{CLOSEST_VERSION}/src/test/resources/oneclickcraftingtestmod.accesswidener versions/$ARGUMENTS/src/test/resources/
cp versions/{CLOSEST_VERSION}/src/test/resources/oneclickcraftingtestmod.mixins.json versions/$ARGUMENTS/src/test/resources/
```

## Step 4 — Register transformUnnamedVars for the new version

Read `stonecutter.gradle.kts` and add the new version to the `afterEvaluate` block:

```kotlin
afterEvaluate {
    tasks.findByName("stonecutterSwitchTo$ARGUMENTS")?.finalizedBy("transformUnnamedVars")
    // ... existing entries ...
}
```

The `transformUnnamedVars` task replaces `_` (JDK 22 unnamed vars) with `unusedN` for MC versions that don't support JDK 22 features. Use `restoreUnnamedVars` only for the `26.1` version.

## Step 5 — Set active project to the new version

Run the Gradle task to switch the active Stonecutter version:
```
./gradlew "Set active project to $ARGUMENTS"
```

If you get an I/O error, first run `./gradlew --stop` then retry.

## Step 6 — Widen the variants that already cover the nearest version

For each group, the variant with the greatest `@since` not above $ARGUMENTS is the live one. Find variants that start at the nearest existing version:

```bash
grep -rln "@since <NEAREST>" src/
```

If a group already works on $ARGUMENTS unchanged, lower that variant's `@since` to $ARGUMENTS and rename its extension to the matching tag (`.v21_6`). If $ARGUMENTS needs different code, add an earlier variant in Step 8.

**Do NOT extend test code below 1.21.4** (the client gametest API does not exist earlier; test srcDirs are cleared in `build.gradle.kts` via `hasClientGameTestApi`).

Resync after changes: `./gradlew "Set active project to $ARGUMENTS"`.

## Step 7 — Attempt a build

```
./gradlew :$ARGUMENTS:compileJava
```

For versions >= 1.21.4 that have the client gametest API, also run:
```
./gradlew :$ARGUMENTS:compileTestJava
```

For versions < 1.21.4, `compileTestJava` will show `NO-SOURCE` — this is correct and expected, skip it.

Collect all compiler errors. Do not fix anything yet — read and understand all errors first.

## Step 8 — Fix errors iteratively

Prefer the lightest tool, in this order:

1. **Plain shared code** when a replacement API exists on every supported version.
2. **A new variant of an existing adapter** (`Foo.java.v<tag>` with `@since $ARGUMENTS`, or lower an existing `@since`).
3. **A new adapter** extracted from the differing call in shared code (static helper, constant holder, or interface/impl), with a variant per side of the boundary. The adapter takes and returns stable types and converts inside (see `ContainerClicks`, `ItemNames`, `KeyTypes`, `VisibleRecipes`).
4. **A larger interface/impl or abstract class** only when behaviour differs.

A variant is plain source written in its own era's spelling (class names, imports, methods) with the unversioned package that matches its directory. The live variant for the stored layout is `Foo.java`; others are `Foo.java.v<tag>` where `<tag>` is the `@since` (`1.21.9` → `v21_9`, 1.x drops `1.`). Neighbouring identical variants are one file with the earlier `@since`.

### Mixins

Every mixin with version-specific signatures or behaviour is a variant group in the single `mixin` package (`src/main/java/.../mixin/Foo.java` + `Foo.java.v<tag>`), test mixins in `testmod/mixin`. A mixin that stops existing gets `@until <version>` on its newest variant; one introduced later is a single file with `@since`.

Register each mixin by simple name in `versions/*/src/main/resources/one-click-crafting.mixins.json` (and `versions/*/src/test/resources/oneclickcraftingtestmod.mixins.json` for versions >= 1.21.4) of the versions where it exists. **Entries must be alphabetically sorted.** A wrong entry fails at game launch, so run the game tests after touching mixins.

### Accessor abstraction

Accessor interfaces that differ across versions are variants of one accessor class, used only inside an adapter/impl. Expose a version-agnostic method; tests never use the accessor directly.

## Step 9 — Resync and rebuild after each fix

After each category of fixes, resync stonecutter then rebuild:
```
./gradlew "Set active project to $ARGUMENTS"
./gradlew :$ARGUMENTS:compileJava
```

For versions >= 1.21.4 also verify test compile:
```
./gradlew :$ARGUMENTS:compileTestJava
```

Repeat until compile succeeds. Note: `./gradlew :$ARGUMENTS:build` will FAIL because game tests use `runTestClient` not JUnit — this is expected and pre-existing across all versions.

**Gradle timeout guidance:** resync and compile tasks each take 1–2 minutes. Use 120000ms timeouts (2 minutes) for these commands. Use `GRADLE_USER_HOME=/tmp/gradle-home --no-daemon --project-cache-dir /tmp/gradle-proj-cache` flags if WSL2 I/O errors occur.

## Step 10 — Verify existing versions still compile

Before running tests, confirm you haven't broken any other version:
```bash
./gradlew compileJava
```

This is sufficient — `compileTestJava` for versions < 1.21.4 is `NO-SOURCE` (harmless), and each version's generated tree holds that version's live variants. Also run `./gradlew verifyVariants` after `Reset active project`.

## Step 10.5 — Realign variants to their new lower bound

1. Lower the `@since` of any widened variant and rename its extension to match (`Foo.java.v21_7` → `Foo.java.v21_6`); only the javadoc changes if it is the live file.
2. Merge identical neighbouring variants into one file with the earlier `@since`.
3. Fix `@until` where a boundary moved.
4. Update `versions/*/src/main/resources/one-click-crafting.mixins.json` (and the test mixins json for >= 1.21.4) so each lists exactly the mixins live in that version.
5. `./gradlew "Reset active project"`, `./gradlew verifyVariants`, then compile all versions.

Test variants never start below 1.21.4.

## Step 11 — Run tests

### Check for client gametest API availability

The test infrastructure depends on `net.fabricmc.fabric.api.client.gametest.v1` from `fabric-client-gametest-api-v1`. This module was **added in Fabric API 0.119.x (MC 1.21.4)** and does **not** exist in earlier Fabric API versions (e.g. 0.114.1+1.21.3).

Note: the older `fabric-gametest-api-v1` (server-side game tests) goes back to MC 1.17 and is present in all versions — but that is a different module from the client gametest API used here.

To check whether the new version's Fabric API includes the client gametest module:
```bash
curl -s "https://maven.fabricmc.net/net/fabricmc/fabric-api/fabric-api/{FABRIC_VERSION}/fabric-api-{FABRIC_VERSION}.pom" | grep "client.*gametest\|gametest.*client"
```

**If the module is absent**, clear the test sourceSets for that version in `build.gradle.kts` so `compileTestJava` passes trivially:

```kotlin
val hasClientGameTestApi = property("minecraft_version").toString() >= "1.21.4"

sourceSets {
    named("test") {
        if (!hasClientGameTestApi) {
            java.setSrcDirs(emptyList<File>())
            resources.setSrcDirs(emptyList<File>())
        } else {
            compileClasspath += sourceSets.main.get().compileClasspath + sourceSets.test.get().compileClasspath
            runtimeClasspath += sourceSets.main.get().runtimeClasspath + sourceSets.test.get().runtimeClasspath
        }
    }
}
```

Update the lower-bound version string as needed. Skip the rest of Step 11 for versions without the client gametest API.

Once the build succeeds, run the test client **for the new version**:
```
./gradlew "Set active project to $ARGUMENTS"
./gradlew :$ARGUMENTS:runTestClient
```

Look for `BUILD SUCCESSFUL` at the end. If tests fail, read the log file for the specific assertion failure — **do not grep the Gradle output**:
```bash
grep -E "(ERROR|AssertionError|Expected)" versions/$ARGUMENTS/run/logs/latest.log
```
Then fix and re-run.

### Test timing for versions below 1.21.8

In MC versions before 1.21.8, `tryPlaceRecipe` may send more intermediate `ClientboundContainerSetSlotPacket` updates for the result slot before the final output stabilises, making each repeat craft cycle slower. This manifests as `RepeatLastTests` failures of the form:

```
AssertionError: Expected inventory {minecraft:oak_planks=256} but found {minecraft:oak_log=41, minecraft:oak_planks=92}
```

**Verify the root cause first** — check the log for the "output mismatch" pattern between crafts:
```bash
grep "output mismatch\|output matched\|Operation created" versions/$ARGUMENTS/run/logs/latest.log | head -30
```
If you see 4–5 consecutive "output mismatch (got=air)" lines before each "output matched", the server is sending extra intermediate updates and the fix below applies. If you see 0–1 mismatch lines per craft, the issue is something else.

**Fix**: put the wait behind a tiny test adapter with a variant per boundary (a constant such as `REPEAT_TICKS`: 200 with `@since 1.21.4`, 65 with `@since 1.21.8`) and use it around the `holdRepeatKey` blocks in `RepeatLastTests`. For the no-shift variants, multiply the existing wait by ~3:

```java
input.holdRepeatKey();
wait(Waits.REPEAT_TICKS);
input.releaseRepeatKey();
```

The shift-hold variant (`repeatLastStacksFullInventory`) runs faster because the server bulk-processes with shift, so it needs a smaller multiplier — bump `wait(24)` to approximately `wait(35)` rather than 3×.

After adjusting, resync and re-run the tests to confirm.

## Step 12 — Add publish step to modrinth.yml

Add a new publish step to `.github/workflows/modrinth.yml` for the new version, placed in ascending version order before the next higher version's publish step. Copy the structure of the adjacent step, substituting the new version. Use `java: 21` for versions up to 1.21.x and `java: 25` for MC 26.1.

```yaml
      - name: Publish $ARGUMENTS
        uses: BreadMoirai/mc-publish@master
        with:
          modrinth-token: ${{ secrets.M_TOKEN }}
          files: build/libs/${{ env.MOD_VERSION }}/one-click-crafting-${{ env.MOD_VERSION }}+$ARGUMENTS*.jar
          name: "${{ env.MOD_VERSION }}+$ARGUMENTS"
          version: "${{ env.MOD_VERSION }}+$ARGUMENTS"
          version-type: release
          loaders: fabric
          game-versions: "$ARGUMENTS"
          java: 21
          dependencies: |
            fabric-api
            modmenu
            yacl
```

## Step 13 — Report

Summarize what changed:
- Dependency versions used (Fabric loader, Fabric API, YACL, ModMenu)
- Which variants were added, lowered or merged, and which adapter classes were extracted
- Which mixins were added or removed for the new version
- Test results for the new version
- Note any pre-existing test failures in other versions that are unrelated to the backport

#!/usr/bin/env bash
set -euo pipefail
case "${1:-}" in
  enderio|oritech) kind="$1";;
  *) echo "Choose enderio or oritech"; exit 1;;
esac
fixture=AddonRecipeSmoke
candidate="$(realpath build/libs/lightestlamp-6.1.1.jar)"
harness="$(mktemp -d)"
cp settings.gradle "$harness/settings.gradle"
cat >"$harness/build.gradle" <<'GRADLE'
plugins {
    id 'java-library'
    id 'net.neoforged.moddev' version '2.0.151'
}
java.toolchain.languageVersion = JavaLanguageVersion.of(25)
dependencies {
    compileOnly fileTree('run/mods') { include '*.jar' }
}
neoForge {
    version = '26.1.2.130'
    runs {
        server {
            type = 'server'
            programArgument '--nogui'
            systemProperty 'fixture.addon', providers.gradleProperty('fixtureAddon').get()
        }
    }
    mods {
        lightestlamp_smoke { sourceSet sourceSets.main }
    }
}
GRADLE
mkdir -p "$harness/src/main/java/dev/prefex/lightestlamp/gametest" "$harness/src/main/resources/META-INF" "$harness/run/mods" optional-smoke-evidence
cp "scripts/fixtures/$fixture.java" "$harness/src/main/java/dev/prefex/lightestlamp/gametest/"
cp "$candidate" "$harness/run/mods/lightestlamp.jar"
sha256sum "$candidate" | tee optional-smoke-evidence/candidate.sha256
cat >"$harness/src/main/resources/META-INF/neoforge.mods.toml" <<'TOML'
modLoader="javafml"
loaderVersion="[4,)"
license="MIT"
[[mods]]
modId="lightestlamp_smoke"
version="1.0"
displayName="Lightest Lamps optional integration CI fixture"
[[dependencies.lightestlamp_smoke]]
modId="lightestlamp"
type="required"
versionRange="[6,)"
ordering="AFTER"
side="BOTH"
TOML
if [[ "$kind" == enderio ]]; then
    curl -fsSL --retry 3 'https://cdn.modrinth.com/data/49ZofO4f/versions/PobkdAts/enderio-9.0.8-alpha.jar' -o "$harness/run/mods/enderio.jar"
    echo "2f9138d234ceb7bc534e72ba4113d0ac70d6f5fae45b98e97475bd054ac550d043c17569bb905af27360690c08521a0d09f826eac65cf2dfadf596e47483d662  $harness/run/mods/enderio.jar" | sha512sum -c
else
    curl -fsSL --retry 3 'https://cdn.modrinth.com/data/4sYI62kA/versions/ZJ7bP5Jm/oritech-2.0.0-exp17.jar' -o "$harness/run/mods/oritech.jar"
    echo "593b40af806e46c83bf43e4fa0dff75720d7afc66cea49bd2e6e86d0d37dbd1efb93969f923562022ee1c8dfe7117dfeecc8e7394be42b9f167b1246f0de248a  $harness/run/mods/oritech.jar" | sha512sum -c
    curl -fsSL --retry 3 'https://cdn.modrinth.com/data/8BmcQJ2H/versions/1MNDO4Vd/geckolib-neoforge-26.1.2-5.5.3.jar' -o "$harness/run/mods/geckolib.jar"
    echo "461ee6e3d04ec3f8e9f7262a31f5996cc73593a7250f2fd1bede09d498275a80acbf15ed1377229fde6539279c7d31403eab3bc4549d7e432eab7ae49fe26dc7  $harness/run/mods/geckolib.jar" | sha512sum -c
fi
printf 'eula=true\n' >"$harness/run/eula.txt"
printf '%s\n' 'level-type=minecraft:flat' 'generate-structures=false' 'online-mode=true' 'server-ip=127.0.0.1' 'server-port=25575' 'view-distance=3' 'simulation-distance=3' >"$harness/run/server.properties"
timeout 450 bash ./gradlew --no-daemon -p "$harness" -PfixtureAddon="$kind" runServer |& tee optional-smoke-evidence/server.log
grep -F "ADDON_RECIPE_COMPLETE: $kind recipes=2" optional-smoke-evidence/server.log

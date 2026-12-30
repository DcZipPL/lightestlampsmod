#!/usr/bin/env bash
set -euo pipefail
fixture=MekanismSmoke
candidate="$(realpath build/libs/lightestlamp-6.2.0-dev.jar)"
harness="$(mktemp -d)"
cp settings.gradle "$harness/settings.gradle"
cat >"$harness/build.gradle" <<'GRADLE'
plugins {
    id 'java-library'
    id 'net.neoforged.moddev' version '2.0.152'
}
java.toolchain.languageVersion = JavaLanguageVersion.of(25)
dependencies {
    compileOnly fileTree('run/mods') { include '*.jar' }
}
neoForge {
    version = '26.3.0.119'
    runs {
        server {
            type = 'server'
            programArgument '--nogui'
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
curl -fsSL --retry 3 --max-time 120 'https://cursemaven.com/curse/maven/mekanism-26-2-fork-1811674/9675094/mekanism-26-2-fork-1811674-9675094.jar' -o "$harness/run/mods/mekanism.jar"
echo "bcbfeeb7766dfde7e146d3e9f1fe11a60bbb4092c579ad395a39b7bfc5fc3ad2  $harness/run/mods/mekanism.jar" | sha256sum -c
printf 'eula=true\n' >"$harness/run/eula.txt"
printf '%s\n' 'level-type=minecraft:flat' 'generate-structures=false' 'online-mode=true' 'server-ip=127.0.0.1' 'server-port=25575' 'view-distance=3' 'simulation-distance=3' >"$harness/run/server.properties"
timeout 450 bash ./gradlew --no-daemon -p "$harness" runServer |& tee optional-smoke-evidence/server.log
grep -F 'OPTIONAL_MEKANISM_RESULT: fourItems=true twoSlurries=true completeRecipes=15 outputs=true' optional-smoke-evidence/server.log

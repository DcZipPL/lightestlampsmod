#!/usr/bin/env bash
set -euo pipefail
candidate="$(realpath "${LIGHTEST_TEST_JAR:-build/libs/lightestlamp-6.2.1.jar}")"
harness="$(mktemp -d)"
cp settings.gradle "$harness/settings.gradle"
cat >"$harness/build.gradle" <<'GRADLE'
plugins {
    id 'java-library'
    id 'net.neoforged.moddev' version '2.0.152'
}
java.toolchain.languageVersion = JavaLanguageVersion.of(25)
dependencies {
    compileOnly files('run/mods/lightestlamp.jar')
}
neoForge {
    version = System.getenv('LIGHTEST_TEST_NEOFORGE') ?: '26.3.0.120'
    runs {
        server {
            type = 'server'
            programArgument '--nogui'
            systemProperty 'fixture.reopen', providers.gradleProperty('fixtureReopen').orElse('false').get()
        }
    }
    mods {
        lightestlamp_smoke { sourceSet sourceSets.main }
    }
}
GRADLE
java_dir="$harness/src/main/java/dev/prefex/lightestlamp/gametest"
meta_dir="$harness/src/main/resources/META-INF"
mkdir -p "$java_dir" "$meta_dir" "$harness/run/mods" port-smoke-evidence
cp scripts/fixtures/PortSmoke.java "$java_dir/"
cp "$candidate" "$harness/run/mods/lightestlamp.jar"
if [[ -n "${SCALABLELUX_JAR:-}" ]]; then
    cp "$(realpath "$SCALABLELUX_JAR")" "$harness/run/mods/scalablelux.jar"
fi
sha256sum "$candidate" | tee port-smoke-evidence/candidate.sha256
cat >"$meta_dir/neoforge.mods.toml" <<'TOML'
modLoader="javafml"
loaderVersion="[4,)"
license="MIT"
[[mods]]
modId="lightestlamp_smoke"
version="1.0"
displayName="Lightest Lamps 26.3 CI fixture"
[[dependencies.lightestlamp_smoke]]
modId="lightestlamp"
type="required"
versionRange="[6,)"
ordering="AFTER"
side="BOTH"
TOML
printf 'eula=true\n' >"$harness/run/eula.txt"
printf '%s\n' 'level-type=minecraft:flat' 'generate-structures=false' 'online-mode=true' 'server-ip=127.0.0.1' 'server-port=25575' 'view-distance=3' 'simulation-distance=3' >"$harness/run/server.properties"
timeout 360 bash ./gradlew --no-daemon -p "$harness" runServer |& tee port-smoke-evidence/initial.log
grep -F 'PORT_SMOKE_ITEM_ROLLBACK: progress=' port-smoke-evidence/initial.log
grep -F 'PORT_SMOKE_ITEM_TRANSFER: committed=true rollback=true ticks=40' port-smoke-evidence/initial.log
grep -F 'PORT_SMOKE_LIGHT: ordinaryDark=true luminantBright=true emptyAdjacentLit=true' port-smoke-evidence/initial.log
grep -F 'PORT_SMOKE_RESULT: reopen=false removed=true unrelatedLamp=true power=true' port-smoke-evidence/initial.log
timeout 360 bash ./gradlew --no-daemon -p "$harness" -PfixtureReopen=true runServer |& tee port-smoke-evidence/reopen.log
grep -F 'PORT_SMOKE_RESULT: reopen=true removed=true unrelatedLamp=true power=true' port-smoke-evidence/reopen.log

#!/usr/bin/env bash
set -euo pipefail
stage="${1:?seed or upgrade}"
root="${RUNNER_TEMP:?}/lightestlamp-world-upgrade"
evidence="$PWD/world-upgrade-evidence"
mkdir -p "$evidence"
case "$stage" in
  seed) java_version=25; nf=26.1.2.130; mdg=2.0.151 ;;
  upgrade) java_version=25; nf=26.3.0.119; mdg=2.0.152 ;;
  *) exit 2 ;;
esac
harness="$root/$stage"
java_dir="$harness/src/main/java/dev/prefex/lightestlamp/gametest"
meta_dir="$harness/src/main/resources/META-INF"
mkdir -p "$java_dir" "$meta_dir" "$harness/run/mods"
cp scripts/fixtures/WorldUpgrade.java "$java_dir/"
cp settings.gradle "$harness/settings.gradle"
cat >"$harness/build.gradle" <<GRADLE
plugins {
    id 'java-library'
    id 'net.neoforged.moddev' version '$mdg'
}
java.toolchain.languageVersion = JavaLanguageVersion.of($java_version)
dependencies { compileOnly files('run/mods/lightestlamp.jar') }
neoForge {
    version = '$nf'
    runs {
        server {
            type = 'server'
            programArgument '--nogui'
            systemProperty 'fixture.stage', providers.gradleProperty('fixtureStage').get()
        }
    }
    mods { lightestlamp_smoke { sourceSet sourceSets.main } }
}
GRADLE
cat >"$meta_dir/neoforge.mods.toml" <<'TOML'
modLoader="javafml"
loaderVersion="[4,)"
license="MIT"
[[mods]]
modId="lightestlamp_smoke"
version="1.0"
displayName="Lightest Lamps world migration fixture"
[[dependencies.lightestlamp_smoke]]
modId="lightestlamp"
type="required"
versionRange="[6,)"
ordering="AFTER"
side="BOTH"
TOML
printf 'eula=true\n' >"$harness/run/eula.txt"
printf '%s\n' 'level-type=minecraft:flat' 'generate-structures=false' 'online-mode=true' 'server-ip=127.0.0.1' 'server-port=25575' 'view-distance=3' 'simulation-distance=3' >"$harness/run/server.properties"
run_fixture() {
  local mode="$1"
  timeout 480 bash ./gradlew --no-daemon -p "$harness" -PfixtureStage="$mode" runServer |& tee "$evidence/$mode.log"
}
if [ "$stage" = seed ]; then
  curl -fsSL --retry 2 'https://github.com/DcZipPL/lightestlampsmod/releases/download/v6.1.0/lightestlamp-6.1.0.jar' -o "$harness/run/mods/lightestlamp.jar"
  echo "cb396fcfe60333422a3bfac2e37d316fbfdc004c0bc296930d71e3f3d19cd5d2  $harness/run/mods/lightestlamp.jar" | sha256sum -c
  mkdir -p "$harness/run/world/serverconfig"
  cat > "$harness/run/world/serverconfig/lightestlamp-server.toml" <<'CONFIG'
[resources]
glowstone_multiplier = 4
[tweaks]
energy_mode = "both"
[lighting]
max_traversed_positions_per_tick = 8192
max_source_updates_per_tick = 256
topology_debounce_ticks = 7
CONFIG
  run_fixture seed
  grep -F 'WORLD_MIGRATION_CONFIG: stage=seed traversal=8192 mutation=256 debounce=7' "$evidence/seed.log"
  grep -F 'WORLD_MIGRATION_READY: stage=seed dry=true wet=true retained=true nether=true power=true' "$evidence/seed.log"
  find "$harness/run/world" -name 'light_sources.dat' -type f | tee "$evidence/seed-files.txt"
  test "$(wc -l < "$evidence/seed-files.txt")" -ge 2
  test -s "$harness/run/world/serverconfig/lightestlamp-server.toml"
  find "$harness/run/world" -name '*lightestlamp*' -type f | tee "$evidence/legacy-files.txt"
else
  cp -a "$root/seed/run/world" "$harness/run/world"
  cp build/libs/lightestlamp-6.2.0-dev.jar "$harness/run/mods/lightestlamp.jar"
  sha256sum "$harness/run/mods/lightestlamp.jar" | tee "$evidence/candidate.sha256"
  run_fixture upgrade
  grep -F 'WORLD_MIGRATION_READY: stage=upgrade dry=true wet=true retained=true nether=true power=true' "$evidence/upgrade.log"
  grep -F 'WORLD_MIGRATION_DONE: stage=upgrade dry=true wet=true retained=true nether=true power=true' "$evidence/upgrade.log"
  grep -F 'WORLD_MIGRATION_CONFIG: stage=upgrade traversal=8192 mutation=256 debounce=7' "$evidence/upgrade.log"
  python3 - "$harness/run/world" <<'PYCONFIG'
import sys, pathlib, tomllib
world=pathlib.Path(sys.argv[1])
old=tomllib.loads((world/"serverconfig/lightestlamp-server.toml").read_text())
new=tomllib.loads((world/"syncedconfig/lightestlamp-server.toml").read_text())
assert old==new
PYCONFIG
  find "$harness/run/world" -name 'light_sources.dat' -type f | tee "$evidence/new-files.txt"
  test "$(wc -l < "$evidence/new-files.txt")" -ge 2
  run_fixture restart
  grep -F 'WORLD_MIGRATION_DONE: stage=restart dry=true wet=true retained=true nether=true power=true' "$evidence/restart.log"
  grep -F 'WORLD_MIGRATION_CONFIG: stage=restart traversal=8192 mutation=256 debounce=7' "$evidence/restart.log"
  python3 - "$harness/run/world" <<'PYCONFIG'
import sys, pathlib, tomllib
world=pathlib.Path(sys.argv[1])
old=tomllib.loads((world/"serverconfig/lightestlamp-server.toml").read_text())
new=tomllib.loads((world/"syncedconfig/lightestlamp-server.toml").read_text())
assert old==new
PYCONFIG
  # Migration restart evidence remains observable even if processing parity fails.
  for mode in seed upgrade; do
    grep -F 'CENTRIFUGE_TIMING:' "$evidence/$mode.log" | tee "$evidence/$mode-timing.txt"
    grep -F 'CENTRIFUGE_ACTIVE_CYCLE: uninterrupted=true' "$evidence/$mode.log"
  done
  for mode in seed upgrade; do
    grep -o 'CENTRIFUGE_PARITY: active_ticks=[0-9]* energy=[0-9]* fuel=[0-9]* damage=[0-9]*' "$evidence/$mode.log" | sort -u > "$evidence/$mode-centrifuge.txt"
    test -s "$evidence/$mode-centrifuge.txt"
  done
  diff -u "$evidence/seed-centrifuge.txt" "$evidence/upgrade-centrifuge.txt"
fi

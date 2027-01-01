#!/usr/bin/env bash
set -euo pipefail
case "${1:-}" in
  mekanism) fixture=MekanismSmoke;;
  kubejs) echo "No compatible 26.2 KubeJS runtime is verified"; exit 1;;
  *) echo "Choose mekanism or kubejs"; exit 1;;
esac
kind="$1"
candidate="$(realpath build/libs/lightestlamp-6.3.0.jar)"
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
    version = '26.2.0.95'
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
if [[ "$kind" == mekanism ]]; then
    curl -fsSL --retry 3 --max-time 120 'https://cursemaven.com/curse/maven/mekanism-26-2-fork-1811674/9720109/mekanism-26-2-fork-1811674-9720109.jar' -o "$harness/run/mods/mekanism.jar"
    echo "debc1a2ec9d3e94f2d357b490529d73cedd35d07d9fae610335c0158c799395c  $harness/run/mods/mekanism.jar" | sha256sum -c
else
    curl -fsSL --retry 3 'https://cdn.modrinth.com/data/umyGl7zF/versions/ti729rEI/kubejs-neoforge-26.1.2-8.0.9.jar' -o "$harness/run/mods/kubejs.jar"
    curl -fsSL --retry 3 'https://cdn.modrinth.com/data/sk9knFPE/versions/SqkDvOLG/rhino-2101.2.8-build.91.jar' -o "$harness/run/mods/rhino.jar"
    curl -fsSL --retry 3 'https://cdn.modrinth.com/data/iHLDc0eo/versions/DKhR2dA5/better-advanced-tooltips-2601.1.0-build.11.jar' -o "$harness/run/mods/better-advanced-tooltips.jar"
    echo "0a8c750108bfc677cc28d81747468ffbc442e5ca9becb84ef459b0dc0880746f2a1af50835488a579324954cc55707137637c9f67f073a1350e7dc1657464ca5  $harness/run/mods/kubejs.jar" | sha512sum -c
    echo "e3d92f663bc07872a83b0a6474b30a75230e9f92a2844fd98da1842ec9a79712bcb7d8e76574cc11ae3aeceb47f2933c60ddd6cf41f3ad7027bd573623730945  $harness/run/mods/rhino.jar" | sha512sum -c
    echo "db68c54a275f9218b0fcc611c581306dfe1b0eed379fc9db3d787b85225d072939ad28ff9853f822a669a71c0d9c4c6d89c561047d5b49ba2cc42fe25700c251  $harness/run/mods/better-advanced-tooltips.jar" | sha512sum -c
    mkdir -p "$harness/run/kubejs/server_scripts"
    cat > "$harness/run/kubejs/server_scripts/lightest-fixture.js" <<'JS'
ServerEvents.recipes(event => {
    event.recipes.lightestlamp.glowstone_centrifuge('lightestlamp:basic_filter', 'minecraft:glowstone_dust')
        .first('3x minecraft:diamond')
        .id('lightestlamp:fixture/kubejs_schema')
})
JS
fi
printf 'eula=true\n' >"$harness/run/eula.txt"
printf '%s\n' 'level-type=minecraft:flat' 'generate-structures=false' 'online-mode=true' 'server-ip=127.0.0.1' 'server-port=25575' 'view-distance=3' 'simulation-distance=3' >"$harness/run/server.properties"
timeout 450 bash ./gradlew --no-daemon -p "$harness" runServer |& tee optional-smoke-evidence/server.log
if [[ "$kind" == mekanism ]]; then
    grep -F 'OPTIONAL_MEKANISM_RESULT: fourItems=true twoSlurries=true completeRecipes=15 outputs=true' optional-smoke-evidence/server.log
else
    grep -F 'OPTIONAL_KUBEJS_RESULT: schema=true inputs=true diamondCount=3 emptyOptionalOutputs=true' optional-smoke-evidence/server.log
fi

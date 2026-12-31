# Minecraft 26.3 port — release candidate

Baseline: released Lightest Lamps 6.1.0, commit 7a3bed99dbc7a44eb3c4787abe7e772f069396c2.
Target: Minecraft 26.3, stable NeoForge 26.3.0.119 development target, proposed minimum 26.3.0.102, Java 25; official ModDevGradle MDK 2.0.152 / Gradle 9.2.1 wrapper. Version 6.2.1 candidate; publish only after final exact-JAR checks.

Why 26.3: stable loader and actual 26.3 NeoForge pack files (for example ChillCraft 13.1.2.14, CurseForge client file 10089287 and server 10089328 pin stable NeoForge 26.3.0.102). This is separate from ATM11's 26.1.2 target. The 1.21 branch remains unchanged; 26.1.2 independently received the 6.1.1 recipe fix.

- Start with JEI 31.24.0.132 (Modrinth Hod891eG, release). Retain optional integrations and original registration/recipe IDs. The preceding 26.1.2 KubeJS API fixture remains compile-only, not a runtime dependency or proof of compatibility. Mekanism 26.3 makes chemicals datapack registry entries: preserve both slurry IDs and all 15 recipes without a compile-time Mekanism dependency. Test against the community Horizon fork 10.8.0.1 (CurseForge 9675094), not an official release. A 26.3 KubeJS port is in upstream review; no official published 26.3 KubeJS/Mekanism build verified. Investigate compatible optional binaries separately. The Ender IO/Oritech 6.1.1 recipe-schema corrections are carried forward, but their 26.3 runtime integrations are not verified; no compatible published 26.3 binary was found.
- The core workflow now builds and tests the packaged JAR, standalone server restart and an actual 6.1.0 save upgrade, including migration of the old per-world config. The development JAR also passed graphical JEI bookmark import/restart, isolated ScalableLux and community Mekanism tests, and dedicated JEI recipe sync/reload/reconnect. Dedicated visual testing revealed a real SDL click-number regression, now corrected using InputConstants.MOUSE_BUTTON_LEFT. All gates must pass on the final candidate.
- Final release gates: packaged dedicated server + restart, lighting occlusion/empty sections/cleanup/water/shared ownership, 6.1.0 world migration (back up before upgrading), exact centrifuge cycle and power/transaction rollback, graphical JEI and dedicated reload/reconnect, isolated optional integrations as available. Check ScalableLux 0.3.0-alpha.0.17+26.3 separately.
- Do not publish a dev build, omit features merely to compile, install earlier-version dependency binaries on the 26.3 runtime, or use CF/Modrinth publishing workflow.

References:
- https://github.com/NeoForgeMDKs/MDK-26.3-ModDevGradle
- https://docs.neoforged.net/primer/docs/26.2/
- https://docs.neoforged.net/primer/docs/26.3/
- https://www.curseforge.com/minecraft/modpacks/chillcraft-cc1/files/10036781

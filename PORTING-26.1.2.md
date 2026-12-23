# Minecraft 26.1.2 migration (work in progress)

Base: released Lightest Lamps 6.0.4, commit c0bbb847e35e268f9ed21ca9de1f4e706fd179b2.

This is a development branch, not a compatible release. The initial compilation targets Java 25 and NeoForge 26.1.2.130, matching stable ATM11 1.0.0 (CurseForge file 10472650). Build configuration follows the official 26.1.2 ModDevGradle MDK. No 1.21.1 changes or publishing tasks are included.

- JEI 29.54.0.123 is available for this target and was pinned by ATM11 0.17.0-beta; the exact 1.0.0 manifest is still to be verified. KubeJS 26.1.2-8.0.9 is also available, but not installed in the base ATM11 profile (0.17.0-beta, which uses KubeGroovy). Both integrations remain in source.
- There is no official Mekanism 26.1.2 binary. Unofficial Version Locked 2.11 (CurseForge 9267959, mod ID mekanism, declared version 10.8.0) is currently a compile-only API fixture; it is not bundled or loaded by default. Its JAR SHA-256 is 1cbde100532e555679509177992c77802379f74c5a8d97975c7b0212985835c0. Runtime compatibility with that port or official Mekanism must be verified separately. Preserve the Lanthanum integration; do not silently remove it.
- Gates: clean Java compile and test, client/server data generation, correct item models and recipe formats, dedicated standalone startup, ordinary/Luminant and underwater lamp regression including empty chunks and restart, centrifuge energy/capability and config, optional integrations, graphical JEI and world migration. No release before validation.

References: https://github.com/NeoForgeMDKs/MDK-26.1.2-ModDevGradle and https://docs.neoforged.net/primer/docs/26.1/ .

Additional gates: preserve 19,200 FE capacity, 164/286 FE insertion and 164 FE extraction, transaction rollback (including filter progress), nonzero saved Power, and OperatingMode/LiquidMode fallback. After standalone lamp checks, repeat wall/empty-chunk/removal and save/restart tests with only ScalableLux 0.3.0-alpha.0.18 (BMC6 v12, Modrinth XaTCC66i) added. This is a recommended isolated lighting-engine fixture, not a confirmed incompatibility.

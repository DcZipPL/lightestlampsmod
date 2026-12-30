# Minecraft 26.1.2 migration — 6.1.x

Base: released Lightest Lamps 6.0.4, commit c0bbb847e35e268f9ed21ca9de1f4e706fd179b2.
Target: Minecraft 26.1.2, NeoForge 26.1.2.130 or newer compatible patch, Java 25. This targets the loader used by ATM11 1.0.0, not certification of the complete pack. The existing 1.21 branch remains for Minecraft 1.21.1.

## Port and validation

- Updated registries, data generation, item models, lighting callbacks, save data, recipe serialization, energy and item transaction APIs for 26.1.2. Preserved recipe identifiers and the original Luminant overlay texture.
- Development build checks passed for actual standalone server startup, wall and empty-section lighting, lamp removal, water restoration and restart; saved 6.0.4 worlds migrated from 1.21.1 including Overworld and Nether light ownership, retained lamps, energy and operating mode. Back up worlds before upgrading Minecraft.
- Centrifuge comparison with released 6.0.4: uninterrupted 40 active ticks, identical fuel/filter/output and energy consumption in overclock. Retained capacity 19,200 FE, normal/overclock insertion 164/286 FE, extraction 164 FE, and transactional rollback of items and active progress.
- JEI 29.54.0.123 with MezzConfig 0.7.1: actual graphical rendering of Luminant and centrifuge recipes; dedicated-client recipe reload and reconnect tested. JEI changed its own bookmark data format from v2 to v3; existing recipe IDs are preserved, but old bookmark files do not automatically migrate. Recreate bookmarks if needed. The test only converted two generated Lightest Lamps fixture entries.
- Optional isolated KubeJS 26.1.2-8.0.9: actual custom recipe registration. Still no official Mekanism 26.1.2 binary verified; the community Version Locked 2.11 (CurseForge 9267959, mod ID mekanism, version 10.8.0) is compile-only and not bundled. Its isolated runtime registered four intermediates, two slurries and all 15 matching complete recipes. This is not a full machine-chain or official Mekanism compatibility test.
- ScalableLux 0.3.0-alpha.0.18 (Modrinth XaTCC66i) passed an isolated server lighting and cleaning fixture in the development build, not a full modpack test.

The final versioned candidate must repeat these checks before any release, with matching JAR SHA-256 across the independently built test jobs. No automated publishing to CurseForge or Modrinth.

References: https://github.com/NeoForgeMDKs/MDK-26.1.2-ModDevGradle and https://docs.neoforged.net/primer/docs/26.1/ .

6.1.1 corrects the optional Ender IO 9.0.8-alpha and Oritech 2.0.0-exp17 recipe codecs discovered in the real ATM11 1.0.0 server bundle. Preserve existing recipe IDs, input tags, time/energy and output counts.

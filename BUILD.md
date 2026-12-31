# Mushroom Salad's Dragon Eggs: Fabric 1.21.1 port

This independent backport targets Minecraft Java **1.21.1**, Java **21**, Fabric Loader **0.16.14** (verified) and Fabric API **0.116.19+1.21.1** (verified). It does not change or replace the 26.3 release.

## Save compatibility — important

Minecraft 1.21.1 predates the 26.x ITEM_MODEL component architecture. The five colored variants use independent registered item IDs (`salad_eggs:amethyst_egg`, `salad_eggs:pearl_egg`, `salad_eggs:crimson_egg`, `salad_eggs:golden_egg`, `salad_eggs:netherite_egg`). The black egg remains `minecraft:dragon_egg`, carrying a `minecraft:custom_data` marker only for a generated trophy. 26.x uses vanilla Dragon Egg items with custom model components for all variants. **No cross-version save or inventory migration is implemented or tested.** Do not downgrade a 26.x world or remove the mod from a world containing placed trophies. Use a fresh test world; back up important saves before installing or updating. Future cross-version migrations require a separate explicitly tested data-fix plan and user approval.

The loot odds and generation behavior are preserved, as are the five variant advancements and hidden challenge. Minecraft 1.21.1 lacks the later blue and brown chicken eggs; its hidden challenge has **9** criteria: six dragon egg variants, regular chicken egg, turtle egg, and sniffer egg. A regular vanilla dragon egg also satisfies the black criterion. Pearl retained its original animated texture.

## Build on a normal development computer

Use JDK 21 and Gradle 8.10.2, with the official Mojang/Fabric repositories configured in `settings.gradle` and `build.gradle`. Run `gradle build` and use the remapped (not `-dev`) artifact in `build/libs`. Loom 1.8.13 and official Mojang mappings are pinned. The project uses direct Mixin annotation remapping rather than a refmap (legacy Mixin AP disabled).

## Verified build path in constrained environment

Loom's platform initialization probed Unix domain sockets and failed because the cloud execution environment disallows them; no policy or sandbox was changed. This candidate was instead compiled on verified OpenJDK 21.0.2 against the exact Mojang 1.21.1 server JAR remapped with TinyRemapper 0.10.4 and mapping-io 0.6.1. The official Minecraft version manifest, server/client JARs and official mappings were verified against Mojang SHA1; bundled libraries were checked against Mojang's embedded SHA256 list. The official Fabric intermediary 1.21.1 v2 archive, Loader 0.16.14 and API 0.116.19+1.21.1 were checked against official upstream hashes. `MappingPrep.java`, `MergeMappings.java`, and `RemapMod.java` are included as helper source for that workflow. The generated mapping files, game JARs, Gradle distribution/caches, dependencies, JDK and probe build output are **not** distributed. `RemapMod.java` invokes TinyRemapper's `MixinExtension` for both hard and soft annotation references. Its source expects the local dependency layout used in the verification workspace and is an optional independent build helper, not the normal Gradle entry point.

Keep the supplied `LICENSE` and `NOTICE` intact.

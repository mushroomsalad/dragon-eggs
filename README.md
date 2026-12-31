# Mushroom Salad's Dragon Eggs - Forge 1.20.1

Minecraft 1.20.1, Forge 47.4.22, Java 17. Separate beta.4 port; do not install with another loader build. Six collectible dragon egg variants, generation lore, rematch rewards and advancements. First legitimate kill gives black Generation #1. Subsequent odds: Black 50%, Amethyst 25%, Pearl 12.5%, Ruby 6.25%, Golden 4%, Netherite 2.25%.

Single-player gameplay inspection passed Dec 31, 2026, including natural first dragon kill and Netherite Generation #2, the nine-egg advancement and falling trophy retrieval. Tested alongside Jade, Embeddium and Waxed Eggs. Multiplayer remains unverified. Use a backup and do not downgrade an existing newer Minecraft world.

Beta.4 fixes the FallingEggMixin injection count on Forge 47.4.22. Java 17 source matches the tested binary; only the NOTICE wording differed in the distribution JAR. The ForgeGradle scaffold is provided; direct javac/SRG/Mixin remapping was used for the actual binary because Forge Maven was inaccessible at build time. See manual-build.sh for the reproducible alternative, requiring separately obtained official game artifacts and tools. No Minecraft game binaries included.

MIT code license; see NOTICE for artwork and third-party references.

# Verification and gameplay review — Fabric 1.21.1

## Confirmed automatically against exact game version

- Private server-loader launch with Java21, Fabric Loader 0.16.14 and API 0.116.19+1.21.1 reached normal EULA gate. No EULA was accepted, no world was generated, no server was joined.
- Separate private probe (not in the candidate JAR) verified six block registrations, five native colored items, black vanilla item marker and unaffected unmarked vanilla item, and block-to-item identity for each colored variant.
- Exhaustive selection test of integers 0–399: 200 black,100 amethyst,50 pearl,25 ruby,16 gold,9 netherite.
- All six generated stacks NBT round-tripped with correct shade and generation #123; all six block-entity records also survived a save/load round trip preserving generation data. Netherite alone is fire resistant.
- All six advancement files parsed with the actual 1.21.1 game's `Advancement.CODEC` and built-in registries. Five rare criteria have correct single-item IDs; hidden challenge has nine criteria and hidden flag. Its vanilla dragon egg advancement parent exists in the 1.21.1 server archive.
- All four mixin target classes explicitly loaded without initialization/transform errors: dragon fight, mining, falling entity and item placement. Bytecode inspection confirmed first-kill vanilla placement, gateway call, mining hook target, and all three falling-drop calls.
- Each resource/model/texture reference resolved against actual verified 1.21.1 client assets, without copying Minecraft assets into the candidate. The five native item models inherit their corresponding block models, and black inherits actual vanilla item/block models. Ruby 16×16 and Pearl 16×48 custom textures preserved; Pearl 36 ticks/frame, 0→1→0→2 interpolation metadata unchanged.

## Single-player gameplay review

Tested Dec 30, 2026 in a fresh, disposable 1.21.1 Fabric instance/world with Loader 0.16.14, Fabric API 0.116.19+1.21.1, Java21, and this candidate only. Do not use the 26.x or MoldCraft save.

1. First legitimate dragon kill gives exactly one black egg with Generation #1, classic punch teleport, and appropriate vanilla fountain placement. Respawn and kill again; generation values increment and rematches place one trophy, not a duplicated vanilla reward. Leave previous eggs on the fountain to verify subsequent rewards do not overwrite them.
2. Test the five variants' item, placed block, and advancement icons, visual polish, Pearl animation, sounds and break/drop behavior. Native item IDs are shown below. Eggs intentionally omit a custom creative tab for parity with 26.x; obtain via End fight or commands.
3. Break, place, pick up, and drop each onto a torch from above. Verify generation lore survives falling, blocked landings and save/reload. Break adjacent/support blocks and ensure neither duplicate nor lost item. Black teleport should preserve lore and gravity. Test ordinary vanilla dragon egg unaffected.
4. Ruby lights the player on fire when mining/standing; gold glows; Netherite dropped item survives lava. Other variants are inert. Verify effect stops refreshing when mining/standing stops.
5. Test all advancement unlocks and nine-egg hidden challenge. For survival testing include exactly six dragon trophies and three obtainable vanilla non-dragon eggs: chicken, turtle, sniffer.
6. If single-player works, test a matched client/server pair separately. No server-only compatibility claim or cross-version conversion.

Quick variant commands (generation lore on these command-created examples is fake for testing):
```
/give @s minecraft:dragon_egg[minecraft:custom_data={salad_eggs_black:1b},minecraft:lore=['{"text":"Dragon generation #1"}']]
/give @s salad_eggs:amethyst_egg[minecraft:lore=['{"text":"Dragon generation #2"}']]
/give @s salad_eggs:pearl_egg[minecraft:lore=['{"text":"Dragon generation #3"}']]
/give @s salad_eggs:crimson_egg[minecraft:lore=['{"text":"Dragon generation #4"}']]
/give @s salad_eggs:golden_egg[minecraft:lore=['{"text":"Dragon generation #5"}']]
/give @s salad_eggs:netherite_egg[minecraft:lore=['{"text":"Dragon generation #6"}']]
```

Native item IDs differ from 26.x; no cross-version save migration was implemented or tested. Single-player playtest passed December 30, 2026; multiplayer remains unverified.

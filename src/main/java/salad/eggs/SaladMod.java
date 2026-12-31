package salad.eggs;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.registries.DeferredRegister;

@Mod(SaladMod.MOD_ID)
public final class SaladMod {
    public static final String MOD_ID = "salad_eggs";
    private static final DeferredRegister<Block> BLOCKS = DeferredRegister.create(Registries.BLOCK, MOD_ID);
    private static final DeferredRegister<Item> ITEMS = DeferredRegister.create(Registries.ITEM, MOD_ID);
    private static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES =
        DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, MOD_ID);
    public SaladMod(IEventBus modBus) {
        for (var shade : Eggs.Shade.values()) {
            String name = shade.key().substring(shade.key().indexOf(':') + 1) + "_egg";
            var registered = BLOCKS.register(name, () -> {
                var block = Trophy.createBlock(shade);
                Trophy.blocks.put(shade, block);
                return block;
            });
            if (shade != Eggs.Shade.BLACK) {
                ITEMS.register(name, () -> {
                    var item = Trophy.createItem(registered.get());
                    Trophy.items.put(shade, item);
                    return item;
                });
            }
        }
        BLOCK_ENTITIES.register("egg_record", () -> {
            Trophy.type = BlockEntityType.Builder.of(Trophy.Storage::new, Trophy.blocks.values().toArray(Block[]::new)).build(null);
            return Trophy.type;
        });
        BLOCKS.register(modBus);
        ITEMS.register(modBus);
        BLOCK_ENTITIES.register(modBus);
    }
}

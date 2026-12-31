package salad.eggs;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.event.BuildCreativeModeTabContentsEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import salad.eggs.EggOdds.Shade;

@Mod(EggRegistry.ID)
public final class SaladEggsForge {
    private static final DeferredRegister<Block> BLOCKS = DeferredRegister.create(ForgeRegistries.BLOCKS,EggRegistry.ID);
    private static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS,EggRegistry.ID);
    private static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES = DeferredRegister.create(ForgeRegistries.BLOCK_ENTITY_TYPES,EggRegistry.ID);
    static {
        for(Shade shade:Shade.values()) {
            var block=BLOCKS.register(shade.path(),()->new Trophy(BlockBehaviour.Properties.of()
                .sound(Blocks.SNIFFER_EGG.defaultBlockState().getSoundType()).strength(.7f,1200f).noOcclusion()
                .noLootTable().pushReaction(PushReaction.BLOCK),shade));
            EggRegistry.BLOCKS.put(shade,block);
            EggRegistry.ITEMS.put(shade,ITEMS.register(shade.path(),()->{
                Item.Properties props=new Item.Properties().rarity(Rarity.EPIC);
                if(shade==Shade.NETHERITE) props.fireResistant();
                return new TrophyItem(block.get(),props);
            }));
        }
        EggRegistry.STORAGE=BLOCK_ENTITIES.register("egg_record",()->BlockEntityType.Builder.of(TrophyStorage::new,
            EggRegistry.BLOCKS.values().stream().map(java.util.function.Supplier::get).toArray(Block[]::new)).build(null));
    }
    public SaladEggsForge() {
        var bus=FMLJavaModLoadingContext.get().getModEventBus();
        BLOCKS.register(bus); ITEMS.register(bus); BLOCK_ENTITIES.register(bus); bus.addListener(SaladEggsForge::addCreativeEntries);
    }
    private static void addCreativeEntries(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey().equals(ResourceKey.create(Registries.CREATIVE_MODE_TAB,new ResourceLocation("minecraft","ingredients")))) {
            for (Shade shade:Shade.values()) event.accept(() -> EggRegistry.item(shade));
        }
    }
}

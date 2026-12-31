package salad.eggs;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.fabricmc.fabric.api.object.builder.v1.block.entity.FabricBlockEntityTypeBuilder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.PushReaction;
import salad.eggs.EggOdds.Shade;

/** Fabric registration adapter for the exact 1.20.1 core from our Forge port. */
public final class SaladMod implements ModInitializer {
    @Override public void onInitialize() {
        for(Shade shade:Shade.values()) {
            var id=new ResourceLocation(EggRegistry.ID,shade.path());
            var block=Registry.register(BuiltInRegistries.BLOCK,id,new Trophy(BlockBehaviour.Properties.of()
                .sound(Blocks.SNIFFER_EGG.defaultBlockState().getSoundType()).strength(.7f,1200f).noOcclusion()
                .noLootTable().pushReaction(PushReaction.BLOCK),shade));
            EggRegistry.BLOCKS.put(shade,()->block);
            Item.Properties props=new Item.Properties().rarity(Rarity.EPIC);
            if(shade==Shade.NETHERITE)props.fireResistant();
            var item=Registry.register(BuiltInRegistries.ITEM,id,new TrophyItem((Trophy)block,props));
            EggRegistry.ITEMS.put(shade,()->item);
        }
        var storage=FabricBlockEntityTypeBuilder.create(TrophyStorage::new,
            EggRegistry.BLOCKS.values().stream().map(java.util.function.Supplier::get).toArray(Block[]::new)).build();
        var registered=Registry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE,new ResourceLocation(EggRegistry.ID,"egg_record"),storage);
        EggRegistry.STORAGE=()->storage;
        var ingredients=ResourceKey.create(Registries.CREATIVE_MODE_TAB,new ResourceLocation("minecraft","ingredients"));
        ItemGroupEvents.modifyEntriesEvent(ingredients).register(event->{
            for(int i=Shade.values().length-1;i>=0;i--)event.prepend(EggRegistry.item(Shade.values()[i]));
        });
    }
}

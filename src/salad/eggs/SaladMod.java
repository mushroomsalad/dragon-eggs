package salad.eggs;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.object.builder.v1.block.entity.FabricBlockEntityTypeBuilder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Block;
/** Fabric-only registry adapter. Egg mechanics live in Eggs and Trophy. */
public final class SaladMod implements ModInitializer {
 @Override public void onInitialize(){
  for(var shade:Eggs.Shade.values()){
   var id=ResourceLocation.parse(shade.key()+"_egg");var block=Trophy.createBlock(shade);
   Registry.register(BuiltInRegistries.BLOCK,id,block);Trophy.blocks.put(shade,block);
   if(shade!=Eggs.Shade.BLACK){var item=Trophy.createItem(block);Registry.register(BuiltInRegistries.ITEM,id,item);Trophy.items.put(shade,item);}
  }
  Trophy.type=FabricBlockEntityTypeBuilder.create(Trophy.Storage::new,Trophy.blocks.values().toArray(Block[]::new)).build();
  Registry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE,ResourceLocation.parse("salad_eggs:egg_record"),Trophy.type);
 }
}

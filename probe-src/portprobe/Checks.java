package portprobe;
import java.util.*;
import net.fabricmc.api.ModInitializer;
import salad.eggs.*;
import net.minecraft.core.*;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.*;
import net.minecraft.world.entity.item.FallingBlockEntity;
import net.minecraft.world.level.dimension.end.EndDragonFight;
import net.minecraft.server.level.ServerPlayerGameMode;
public class Checks implements ModInitializer {
 private void check(boolean t,String s){if(!t)throw new IllegalStateException("PORT PROBE FAILED: "+s);}
 public void onInitialize(){
  check(Trophy.blocks.size()==6&&Trophy.items.size()==5&&Trophy.type!=null,"registry initialization");
  int[] expected={200,100,50,25,16,9};int[] actual=new int[6];for(int i=0;i<400;i++)actual[Eggs.pick(i).ordinal()]++;
  check(Arrays.equals(expected,actual),"pick odds");
  var registries=RegistryAccess.fromRegistryOfRegistries(BuiltInRegistries.REGISTRY);
  for(var shade:Eggs.Shade.values()){
   ItemStack stack=Eggs.create(shade,"123");
   check(Eggs.shade(stack)==shade,"identity "+shade); check(stack.get(DataComponents.LORE).lines().getFirst().getString().endsWith("#123"),"lore "+shade);
   check(stack.has(DataComponents.FIRE_RESISTANT)==(shade==Eggs.Shade.NETHERITE),"fire resistance "+shade);
   check(shade!=Eggs.Shade.BLACK||stack.is(Items.DRAGON_EGG),"black vanilla item");
   check(Eggs.shade(ItemStack.parse(registries,stack.save(registries)).orElseThrow())==shade,"item NBT "+shade);
   var state=Trophy.blocks.get(shade).defaultBlockState();var record=new Trophy.Storage(BlockPos.ZERO,state);var data=new CompoundTag();data.put("Trophy",stack.save(registries));record.loadCustomOnly(data,registries);
   check(record.item().get(DataComponents.LORE).lines().getFirst().getString().endsWith("#123"),"block record "+shade);
   var next=new Trophy.Storage(BlockPos.ZERO,state);next.loadCustomOnly(record.saveWithoutMetadata(registries),registries);check(Eggs.shade(next.item())==shade&&next.item().get(DataComponents.LORE).lines().getFirst().getString().endsWith("#123"),"block NBT roundtrip "+shade);
   if(shade!=Eggs.Shade.BLACK)check(Trophy.blocks.get(shade).asItem()==Trophy.items.get(shade),"asItem mapping "+shade);
  }
  check(Eggs.shade(new ItemStack(Items.DRAGON_EGG))==null,"vanilla untampered");
  var ops=registries.createSerializationContext(com.mojang.serialization.JsonOps.INSTANCE);
  for(String path:new String[]{"amethyst_egg","pearl_egg","crimson_egg","golden_egg","netherite_egg","all_eggs"}){
   try(var stream=Checks.class.getClassLoader().getResourceAsStream("data/salad_eggs/advancement/"+path+".json")){
    check(stream!=null,"advancement resource "+path);
    var json=com.google.gson.JsonParser.parseReader(new java.io.InputStreamReader(stream,java.nio.charset.StandardCharsets.UTF_8));
    var advancement=net.minecraft.advancements.Advancement.CODEC.parse(ops,json).getOrThrow();
    check(advancement.parent().orElseThrow().toString().equals("minecraft:end/dragon_egg"),"advancement parent "+path);
    check(advancement.criteria().size()==(path.equals("all_eggs")?9:1),"criterion count "+path);
    check(advancement.display().orElseThrow().isHidden()==path.equals("all_eggs"),"advancement hidden "+path);
    System.out.println("PORT PROBE ADVANCEMENT PARSED "+path);
   }catch(java.io.IOException exception){throw new RuntimeException(exception);}
  }

  for(Class<?> c:new Class<?>[]{EndDragonFight.class,ServerPlayerGameMode.class,BlockItem.class,FallingBlockEntity.class}){c.getDeclaredMethods();System.out.println("PORT PROBE MIXIN LOADED "+c.getName());}
  System.out.println("PORT PROBE PASS: registry/variant odds, all item and block NBT roundtrips, fire resistance, original vanilla black identity, linked mixin targets");
 }
}

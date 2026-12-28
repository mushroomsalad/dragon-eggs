package test;
import salad.eggs.*;
import java.util.*;
import java.util.zip.*;
import java.io.*;
import net.minecraft.client.resources.model.cuboid.CuboidModel;
import net.minecraft.client.resources.model.sprite.TextureSlots;
import net.minecraft.client.renderer.block.dispatch.BlockStateModelDispatcher;
import net.minecraft.resources.Identifier;
import com.google.gson.JsonParser;
import com.mojang.serialization.JsonOps;
public class ClientChecks {
 public static void check()throws Exception{
  net.minecraft.client.renderer.item.ItemModels.bootstrap();
  net.minecraft.client.renderer.item.properties.select.SelectItemModelProperties.bootstrap();
  try(var z=new ZipFile("../salad-dragon-eggs-1.0.0-beta.1+26.3.jar");var game=new ZipFile("../client.jar")){
   for(var shade:Eggs.Shade.values()){
    var block=Trophy.blocks.get(shade);
    var path=shade.key().split(":")[1];
    var def=JsonParser.parseReader(new InputStreamReader(z.getInputStream(z.getEntry("assets/salad_eggs/items/"+path+".json"))));net.minecraft.client.renderer.item.ClientItem.CODEC.parse(JsonOps.INSTANCE,def).getOrThrow();
    String file="assets/salad_eggs/blockstates/"+path+"_egg.json";
    var json=JsonParser.parseReader(new InputStreamReader(z.getInputStream(z.getEntry(file))));
    var dispatcher=BlockStateModelDispatcher.CODEC.parse(JsonOps.INSTANCE,json).getOrThrow();
    var root=dispatcher.instantiate(block.getStateDefinition(),()->file).get(block.defaultBlockState());
    Set<Identifier> models=new HashSet<>();root.resolveDependencies(models::add);
    if(models.size()!=1)throw new AssertionError(models);
    var id=models.iterator().next();
    var slots=new TextureSlots.Resolver();
    for(var node=id;node!=null;){
     String model="assets/"+node.getNamespace()+"/models/"+node.getPath()+".json";
     ZipFile lib=node.getNamespace().equals("minecraft")?game:z;
     var loaded=CuboidModel.fromStream(new InputStreamReader(lib.getInputStream(lib.getEntry(model))));
     slots.addLast(loaded.textureSlots());node=loaded.parent();
    }
    var sprite=slots.resolve(()->file).getMaterial("all").sprite();
    String expected=switch(shade){case BLACK->"minecraft:block/dragon_egg";case AMETHYST->"minecraft:block/amethyst_block";case GOLDEN->"minecraft:block/gold_block";case NETHERITE->"minecraft:block/netherite_block";default->"salad_eggs:block/"+path;};
    if(!expected.equals(sprite.toString()))throw new AssertionError(expected+" expected but got "+sprite);
    var asset=sprite.getNamespace().equals("minecraft")?game:z;
    var image=javax.imageio.ImageIO.read(asset.getInputStream(asset.getEntry("assets/"+sprite.getNamespace()+"/textures/"+sprite.getPath()+".png")));
    System.out.println("MODEL "+block+" -> "+id+" -> "+sprite+" "+image.getWidth()+"x"+image.getHeight());
   }
  }
 }
}

package salad.eggs;
import java.util.*;
import net.minecraft.core.*;
import net.minecraft.core.registries.*;
import net.minecraft.resources.*;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.level.*;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.entity.*;
import net.minecraft.world.level.block.state.*;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.level.storage.*;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.*;
import net.minecraft.world.phys.shapes.*;
import net.minecraft.network.chat.Component;
import net.minecraft.core.component.DataComponents;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.nbt.CompoundTag;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

public final class Trophy extends BaseEntityBlock {
 public static final Map<Eggs.Shade,Trophy> blocks=new EnumMap<>(Eggs.Shade.class);
 public static BlockEntityType<Storage> type;
 public static final Map<Eggs.Shade,Item> items=new EnumMap<>(Eggs.Shade.class);
 private static final MapCodec<Trophy> CODEC=RecordCodecBuilder.mapCodec(instance -> instance.group(
  propertiesCodec(), Codec.STRING.xmap(Eggs.Shade::valueOf, Eggs.Shade::name).fieldOf("shade").forGetter(egg->egg.shade)
 ).apply(instance,Trophy::new));
 @Override protected MapCodec<? extends BaseEntityBlock> codec(){return CODEC;}
 private static final VoxelShape SHAPE=Block.box(1,0,1,15,16,15);
 public final Eggs.Shade shade;
 @Override public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level,BlockState state,BlockEntityType<T> kind){
  if(!(level instanceof ServerLevel)||kind!=type)return null;
  return (world,pos,current,be)->{
   if(be instanceof Storage record && !record.checkedSupport){
    record.checkedSupport=true;
    if(FallingBlock.isFree(world.getBlockState(pos.below())))world.scheduleTick(pos,this,5);
   }
  };
 }
 @Override protected void onPlace(BlockState state,Level l,BlockPos p,BlockState old,boolean moving){
  l.scheduleTick(p,this,5);
 }
 @Override protected BlockState updateShape(BlockState state,Direction dir,BlockState neighbor,LevelAccessor l,BlockPos p,BlockPos other){
  if(dir==Direction.DOWN)l.scheduleTick(p,this,5);
  return super.updateShape(state,dir,neighbor,l,p,other);
 }
 @Override protected void tick(BlockState state,ServerLevel l,BlockPos p,net.minecraft.util.RandomSource random){
  if(!FallingBlock.isFree(l.getBlockState(p.below()))||!(l.getBlockEntity(p) instanceof Storage record))return;
  var data=record.saveWithoutMetadata(l.registryAccess());
  var entity=net.minecraft.world.entity.item.FallingBlockEntity.fall(l,p,state);
  entity.blockData=data;
  if(l.getEntity(entity.getUUID())!=entity && l.isEmptyBlock(p)){
   l.setBlockAndUpdate(p,state);setPlacedBy(l,p,state,null,record.item());
  }
 }
 public static void standing(net.minecraft.server.level.ServerPlayer p){
  if(!p.onGround()||!p.isAlive()||p.isSpectator()||p.isPassenger())return;
  var at=p.mainSupportingBlockPos.orElse(null);
  if(at==null||Math.abs(p.getY()-at.getY()-1)>.0001)return;
  if(p.level().getBlockState(at).getBlock() instanceof Trophy t &&
     p.getBoundingBox().intersects(new AABB(at).deflate(.0625,0,.0625).expandTowards(0,.001,0))) t.refresh(p);
 }
 public void refresh(Player p){
  switch(shade){
   case CRIMSON -> p.igniteForSeconds(2f);
   case GOLDEN -> p.addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.GLOWING,100));
   default -> {}
  }
 }
 // Vanilla random offsets. Check the eventual landing before starting the fall. The entity
 // owns the record in transit. Reject unloaded columns, void and unsafe landings.
 public void move(ServerLevel l,BlockPos from){
  if(!(l.getBlockEntity(from) instanceof Storage old)||Eggs.shade(old.original)!=shade)return;
  var r=l.getRandom();
  for(int i=0;i<1000;i++){
   var to=from.offset(r.nextInt(16)-r.nextInt(16),r.nextInt(8)-r.nextInt(8),r.nextInt(16)-r.nextInt(16));
   if(!l.isInWorldBounds(to)||!l.getWorldBorder().isWithinBounds(to)||!l.hasChunkAt(to)||!l.isEmptyBlock(to))continue;
   var landing=to;while(landing.getY()>l.getMinBuildHeight()&&l.isEmptyBlock(landing.below()))landing=landing.below();
   if(landing.below().equals(from)||!l.getBlockState(landing.below()).isFaceSturdy(l,landing.below(),Direction.UP)
     ||!l.isUnobstructed(defaultBlockState(),to,CollisionContext.empty()))continue;
   int flags=Block.UPDATE_CLIENTS|Block.UPDATE_SUPPRESS_DROPS;
   if(!l.setBlock(to,defaultBlockState(),flags))continue;
   if(!(l.getBlockEntity(to) instanceof Storage next)){l.removeBlock(to,false);return;}
   next.original=old.original.copyWithCount(1);next.setChanged();
   if(!l.removeBlock(from,false)){l.removeBlock(to,false);return;}
   l.updateNeighborsAt(to,this);
   for(int j=0;j<=24;j++){
    var v=Vec3.atCenterOf(from).lerp(Vec3.atCenterOf(to),j/24.0);
    l.sendParticles(net.minecraft.core.particles.ParticleTypes.PORTAL,v.x,v.y,v.z,4,.22,.25,.22,.1);
   }
   return;
  }
 }
 private Trophy(BlockBehaviour.Properties settings,Eggs.Shade shade){super(settings);this.shade=shade;}
 // Loader-independent factories; the NeoForge entrypoint owns registry registration.
 public static Trophy createBlock(Eggs.Shade shade){
  return new Trophy(BlockBehaviour.Properties.of().sound(Blocks.SNIFFER_EGG.defaultBlockState().getSoundType()).strength(.7f,1200f).noOcclusion()
    .noLootTable().pushReaction(PushReaction.BLOCK),shade);
 }
 public static BlockItem createItem(Trophy block){
  var props=new Item.Properties().rarity(Rarity.EPIC);
  if(block.shade==Eggs.Shade.NETHERITE)props.fireResistant();
  return new BlockItem(block,props);
 }
 public static final class Storage extends BlockEntity {
  private boolean checkedSupport;
  private ItemStack original=ItemStack.EMPTY;
  public Storage(BlockPos pos,BlockState state){super(Trophy.type,pos,state);}
  public ItemStack item(){
   var s=((Trophy)getBlockState().getBlock()).shade;
   return Eggs.shade(original)==s?original.copyWithCount(1):Eggs.recovery(s);
  }
  @Override protected void saveAdditional(CompoundTag out,HolderLookup.Provider registries){
   super.saveAdditional(out,registries);out.put("Trophy",item().save(registries));
  }
  @Override protected void loadAdditional(CompoundTag in,HolderLookup.Provider registries){
   super.loadAdditional(in,registries);original=ItemStack.parseOptional(registries,in.getCompound("Trophy"));
  }
 }
 @Override public BlockEntity newBlockEntity(BlockPos p,BlockState state){return new Storage(p,state);}
 @Override protected RenderShape getRenderShape(BlockState state){return RenderShape.MODEL;}
 @Override protected VoxelShape getShape(BlockState state,BlockGetter level,BlockPos p,CollisionContext c){return SHAPE;}
 @Override public void setPlacedBy(Level l,BlockPos p,BlockState state,LivingEntity who,ItemStack stack){
  if(l.getBlockEntity(p) instanceof Storage s){
   s.original=stack.copyWithCount(1);
   s.setChanged();
  }
 }
 @Override public ItemStack getCloneItemStack(LevelReader l,BlockPos p,BlockState state){
  return l.getBlockEntity(p) instanceof Storage s?s.item():Eggs.recovery(shade);
 }
 @Override protected List<ItemStack> getDrops(BlockState state,LootParams.Builder loot){
  return List.of(loot.getOptionalParameter(LootContextParams.BLOCK_ENTITY) instanceof Storage s?s.item():Eggs.recovery(shade));
 }
 @Override protected InteractionResult useWithoutItem(BlockState state,Level l,BlockPos p,Player player,BlockHitResult hit){
  if(l instanceof ServerLevel server && l.getBlockEntity(p) instanceof Storage s){
   var stack=s.item();
   if(!player.isShiftKeyDown()){
    var msg=stack.getHoverName().copy();
    var lore=stack.get(DataComponents.LORE);
    if(lore!=null)for(var line:lore.lines())msg.append("\n").append(line);
    player.sendSystemMessage(msg);
   }else return InteractionResult.PASS;
  }
  return player.isShiftKeyDown()?InteractionResult.PASS:InteractionResult.SUCCESS;
 }
}

package salad.eggs.mixin;
import net.minecraft.server.level.*;
import net.minecraft.network.protocol.game.ServerboundPlayerActionPacket.Action;
import net.minecraft.core.Direction;
import salad.eggs.Eggs;
import salad.eggs.Trophy;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntityTypes;

import net.minecraft.world.item.ItemStack;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.*;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.entity.Interaction;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.boss.enderdragon.*;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.dimension.end.EnderDragonFight;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.*;
@Mixin(EnderDragon.class)
abstract class Attacker {
 @Redirect(method="checkWalls",at=@At(value="INVOKE",target="Lnet/minecraft/world/level/block/state/BlockState;is(Lnet/minecraft/tags/TagKey;)Z"))
 private boolean saladProtect(BlockState state,net.minecraft.tags.TagKey<net.minecraft.world.level.block.Block> tag){
  return state.is(tag)||(tag==net.minecraft.tags.BlockTags.DRAGON_IMMUNE && state.getBlock() instanceof Trophy);
 }
}
@Mixin(EnderDragonFight.class)
abstract class Fight {
 @Shadow private ServerLevel level;
 @Shadow private BlockPos exitPortalLocation;
 @Redirect(method="setDragonKilled",at=@At(value="INVOKE",target="Lnet/minecraft/server/level/ServerLevel;setBlockAndUpdate(Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;)Z"))
 private boolean saladVanilla(ServerLevel l,BlockPos p,BlockState state){
  return state.is(Blocks.DRAGON_EGG)||l.setBlockAndUpdate(p,state);
 }
 @Shadow private boolean dragonKilled;
 @Shadow private boolean hasPreviouslyKilledDragon;
 @Inject(method="setDragonKilled",at=@At(value="INVOKE",target="Lnet/minecraft/world/level/dimension/end/EnderDragonFight;spawnNewGateway()V",shift=At.Shift.AFTER))
 private void saladAward(EnderDragon dragon,CallbackInfo ci){
  if(!dragonKilled) Eggs.award(level,exitPortalLocation,hasPreviouslyKilledDragon);
 }
}
@Mixin(Blocks.class)
abstract class AddBlocks {
 @Inject(method="<clinit>",at=@At(value="INVOKE",target="Lnet/minecraft/world/level/block/state/SolidDebugger;runAndDump(Ljava/lang/Runnable;)V"))
 private static void saladBlocks(CallbackInfo ci){Trophy.registerAll();}
}
@Mixin(BlockEntityTypes.class)
abstract class AddTypes {
 @Inject(method="<clinit>",at=@At("TAIL"))
 private static void saladTypes(CallbackInfo ci){Trophy.registerStorage();}
}
@Mixin(BlockItem.class)
abstract class Place {
 @Inject(method="getPlacementState",at=@At("RETURN"),cancellable=true)
 private void saladState(BlockPlaceContext c,CallbackInfoReturnable<BlockState> ci){
  if(ci.getReturnValue()==null)return;
  var shade=Eggs.shade(c.getItemInHand());
  if(shade!=null)ci.setReturnValue(Trophy.blocks.get(shade).defaultBlockState());
 }
}
@Mixin(ItemStack.class)
abstract class LegacyName {
 @Inject(method="getHoverName",at=@At("HEAD"),cancellable=true)
 private void saladName(CallbackInfoReturnable<Component> ci){
  ItemStack st=(ItemStack)(Object)this;
  if(!st.has(DataComponents.CUSTOM_MODEL_DATA)||st.has(DataComponents.CUSTOM_NAME))return;
  var shade=Eggs.shade(st);
  if(shade!=null)ci.setReturnValue(Component.literal(Eggs.label(shade)).withColor(shade.rgb));
 }
}
@Mixin(ServerPlayerGameMode.class)
abstract class Mining {
 @Shadow protected ServerLevel level;
 @Shadow @Final protected ServerPlayer player;
 @Shadow private boolean isDestroyingBlock;
 @Shadow private BlockPos destroyPos;
 @Unique private Trophy.Storage saladTarget;

 @Inject(method="handleBlockBreakAction",at=@At("HEAD"))
 private void saladReset(BlockPos pos,Action action,Direction face,int height,int seq,CallbackInfo ci){
  if(action!=Action.CHANGE_DESTROY_DIRECTION)saladTarget=null;
 }
 // After server reach, protection and border checks, before creative instant breaking.
 @Inject(method="handleBlockBreakAction",at=@At(value="INVOKE",target="Lnet/minecraft/server/level/ServerPlayer;getAbilities()Lnet/minecraft/world/entity/player/Abilities;"),cancellable=true)
 private void saladStart(BlockPos pos,Action action,Direction face,int height,int seq,CallbackInfo ci){
  if(action!=Action.START_DESTROY_BLOCK || !(level.getBlockState(pos).getBlock() instanceof Trophy egg)
    ||player.blockActionRestricted(level,pos,player.gameMode()))return;
  if(egg.shade==Eggs.Shade.BLACK){
   egg.move(level,pos);
   player.connection.send(new net.minecraft.network.protocol.game.ClientboundBlockUpdatePacket(pos,level.getBlockState(pos)));
   ci.cancel();return;
  }
  egg.refresh(player);
  if(!player.getAbilities().instabuild && level.getBlockEntity(pos) instanceof Trophy.Storage record)saladTarget=record;
 }
 @Inject(method="tick",at=@At("TAIL"))
 private void saladContinue(CallbackInfo ci){
  Trophy.standing(player);
  if(saladTarget==null)return;
  if(!isDestroyingBlock || saladTarget.isRemoved() || !destroyPos.equals(saladTarget.getBlockPos())
    ||player.level()!=level || !player.isAlive() || !player.isWithinBlockInteractionRange(destroyPos,1)
    || level.getBlockEntity(destroyPos)!=saladTarget || player.blockActionRestricted(level,destroyPos,player.gameMode())){
   saladTarget=null;return;
  }
  ((Trophy)saladTarget.getBlockState().getBlock()).refresh(player);
 }
}
@Mixin(net.minecraft.world.entity.item.FallingBlockEntity.class)
abstract class FallDrop {
 @Redirect(method="tick",at=@At(value="INVOKE",target="Lnet/minecraft/world/entity/item/FallingBlockEntity;spawnAtLocation(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/world/level/ItemLike;)Lnet/minecraft/world/entity/item/ItemEntity;"),require=3)
 private net.minecraft.world.entity.item.ItemEntity saladDrop(net.minecraft.world.entity.item.FallingBlockEntity falling,ServerLevel l,net.minecraft.world.level.ItemLike item){
  if(!(falling.getBlockState().getBlock() instanceof Trophy t))return falling.spawnAtLocation(l,item);
  if(falling.blockData==null)return falling.spawnAtLocation(l,Eggs.recovery(t.shade));
  var ops=l.registryAccess().createSerializationContext(net.minecraft.nbt.NbtOps.INSTANCE);
  var stack=ItemStack.CODEC.parse(ops,falling.blockData.get("Trophy")).getOrThrow();
  return falling.spawnAtLocation(l,stack.copyWithCount(1));
 }
}

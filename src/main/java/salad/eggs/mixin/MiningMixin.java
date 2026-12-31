package salad.eggs.mixin;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.protocol.game.ClientboundBlockUpdatePacket;
import net.minecraft.network.protocol.game.ServerboundPlayerActionPacket.Action;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.ServerPlayerGameMode;
import net.minecraft.world.level.GameType;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import salad.eggs.EggOdds.Shade;
import salad.eggs.Eggs;
import salad.eggs.Trophy;

@Mixin(ServerPlayerGameMode.class)
public abstract class MiningMixin {
    @Shadow protected ServerLevel level;
    @Shadow @Final protected ServerPlayer player;
    @Shadow private boolean isDestroyingBlock;
    @Shadow private BlockPos destroyPos;
    @Shadow public abstract GameType getGameModeForPlayer();
    @Inject(method="handleBlockBreakAction",at=@At(value="INVOKE",target="Lnet/minecraft/server/level/ServerPlayerGameMode;isCreative()Z",ordinal=0),cancellable=true)
    private void saladStart(BlockPos pos,Action action,Direction face,int height,int seq,CallbackInfo callback) {
        if(action!=Action.START_DESTROY_BLOCK || !(level.getBlockState(pos).getBlock() instanceof Trophy egg)
            || !level.mayInteract(player,pos) || player.blockActionRestricted(level,pos,getGameModeForPlayer())
            || !level.getWorldBorder().isWithinBounds(pos) || player.getEyePosition().distanceToSqr(Vec3.atCenterOf(pos))>64) return;
        if(egg.shade==Shade.BLACK) {
            egg.move(level,pos); player.connection.send(new ClientboundBlockUpdatePacket(pos,level.getBlockState(pos)));
            callback.cancel(); return;
        }
        egg.refresh(player);
    }
    @Inject(method="tick",at=@At("TAIL"))
    private void saladTick(CallbackInfo callback) {
        Trophy.standing(player);
        if(player.tickCount%10==0) Eggs.vanillaAdvancement(player);
        if(isDestroyingBlock && player.isAlive() && player.level()==level &&
            player.getEyePosition().distanceToSqr(Vec3.atCenterOf(destroyPos))<=64 &&
            !player.blockActionRestricted(level,destroyPos,getGameModeForPlayer()) &&
            level.getBlockState(destroyPos).getBlock() instanceof Trophy egg) egg.refresh(player);
    }
}

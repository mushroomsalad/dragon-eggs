package salad.eggs.mixin;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.boss.enderdragon.EnderDragon;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.dimension.end.EndDragonFight;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import salad.eggs.Eggs;

@Mixin(EndDragonFight.class)
public abstract class EndFightMixin {
    @Shadow private ServerLevel level;
    @Shadow private BlockPos portalLocation;
    @Shadow private boolean dragonKilled;
    @Shadow private boolean previouslyKilled;
    @Redirect(method="setDragonKilled",at=@At(value="INVOKE",target="Lnet/minecraft/server/level/ServerLevel;setBlockAndUpdate(Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;)Z"))
    private boolean saladVanilla(ServerLevel world,BlockPos pos,BlockState state) { return state.is(Blocks.DRAGON_EGG)||world.setBlockAndUpdate(pos,state); }
    @Inject(method="setDragonKilled",at=@At(value="INVOKE",target="Lnet/minecraft/world/level/dimension/end/EndDragonFight;spawnNewGateway()V",shift=At.Shift.AFTER))
    private void saladAward(EnderDragon dragon,CallbackInfo callback) { if(!dragonKilled) Eggs.award(level,portalLocation,previouslyKilled); }
}

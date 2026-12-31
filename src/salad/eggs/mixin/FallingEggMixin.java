package salad.eggs.mixin;

import net.minecraft.world.entity.item.FallingBlockEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.level.ItemLike;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;
import salad.eggs.Trophy;
import salad.eggs.TrophyStorage;
import salad.eggs.Eggs;

@Mixin(FallingBlockEntity.class)
public abstract class FallingEggMixin {
    @Redirect(method="tick",at=@At(value="INVOKE",target="Lnet/minecraft/world/entity/item/FallingBlockEntity;spawnAtLocation(Lnet/minecraft/world/level/ItemLike;)Lnet/minecraft/world/entity/item/ItemEntity;"),require=3, expect=3)
    private ItemEntity saladDrop(FallingBlockEntity falling,ItemLike item) {
        if(!(falling.getBlockState().getBlock() instanceof Trophy trophy)) return falling.spawnAtLocation(item);
        String generation=falling.blockData==null?"?":falling.blockData.getString(TrophyStorage.KEY);
        return falling.spawnAtLocation(Eggs.create(trophy.shade,generation));
    }
}

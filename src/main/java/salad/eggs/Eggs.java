package salad.eggs;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.saveddata.SavedData;
import org.slf4j.LoggerFactory;
import salad.eggs.EggOdds.Shade;

public final class Eggs {
    private Eggs() {}
    public static ItemStack create(Shade shade, String generation) {
        ItemStack stack = new ItemStack(EggRegistry.item(shade));
        stack.getOrCreateTag().putString(TrophyStorage.KEY, EggOdds.validGeneration(generation));
        return stack;
    }
    public static final class Counter extends SavedData {
        private long last = 1;
        public static Counter load(CompoundTag tag) { Counter n = new Counter(); n.last = Math.max(1, tag.getLong("LastGeneration")); return n; }
        public String allocate() { last = EggOdds.nextGeneration(last); setDirty(); return Long.toString(last); }
        @Override public CompoundTag save(CompoundTag tag) { tag.putLong("LastGeneration", last); return tag; }
    }
    static String serial(ServerLevel level) {
        return level.getServer().overworld().getDataStorage().computeIfAbsent(Counter::load, Counter::new, "salad_eggs_counter").allocate();
    }
    /** Respect existing trophies on the fountain instead of overwriting them. */
    public static void award(ServerLevel level, BlockPos base, boolean repeat) {
        Shade shade = repeat ? EggOdds.pick(level.getRandom().nextInt(400)) : Shade.BLACK;
        String generation = repeat ? serial(level) : "1";
        Trophy egg = EggRegistry.block(shade);
        if (base == null) base = level.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING, BlockPos.ZERO).below(4);
        for (int radius=0; radius<=8; radius++) {
            for (int dx=-radius; dx<=radius; dx++) for(int dz=-radius; dz<=radius; dz++) {
                if (Math.max(Math.abs(dx), Math.abs(dz))!=radius) continue;
                BlockPos column = base.offset(dx,0,dz);
                for(int dy=radius==0?4:1; dy<=(radius==0?level.getMaxBuildHeight()-base.getY()-1:16); dy++) {
                    BlockPos pos = column.above(dy);
                    if (!level.isInWorldBounds(pos) || !level.getWorldBorder().isWithinBounds(pos) || !level.isEmptyBlock(pos)) continue;
                    var floor = level.getBlockState(pos.below());
                    if (!(floor.getBlock() instanceof Trophy) && !floor.is(Blocks.DRAGON_EGG) && !floor.isFaceSturdy(level,pos.below(),Direction.UP)) continue;
                    if (!level.setBlockAndUpdate(pos,egg.defaultBlockState())) continue;
                    if (level.getBlockEntity(pos) instanceof TrophyStorage stored) {
                        stored.setGeneration(generation);
                        LoggerFactory.getLogger("SaladEggs").info("Generation #{} {} at {}",generation,shade,pos);
                        return;
                    }
                    level.removeBlock(pos,false);
                }
            }
        }
        // Unusual completely blocked fountain: keep one recoverable item without replacing terrain.
        BlockPos safe = level.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING,base.offset(10,0,0));
        ItemEntity fallback = new ItemEntity(level,safe.getX()+.5,safe.getY()+.25,safe.getZ()+.5,create(shade,generation),0,0,0);
        fallback.setUnlimitedLifetime(); fallback.setDefaultPickUpDelay(); level.addFreshEntity(fallback);
    }
    /** A registered black trophy counts toward the vanilla advancement it replaces. */
    public static void vanillaAdvancement(ServerPlayer player) {
        var adv = player.getServer().getAdvancements().getAdvancement(new ResourceLocation("minecraft","end/dragon_egg"));
        if (adv == null || player.getAdvancements().getOrStartProgress(adv).isDone()) return;
        for (int i=0; i<player.getInventory().getContainerSize(); i++) {
            if (player.getInventory().getItem(i).is(EggRegistry.item(Shade.BLACK))) {
                player.getAdvancements().award(adv,"dragon_egg"); return;
            }
        }
    }
}

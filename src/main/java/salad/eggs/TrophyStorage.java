package salad.eggs;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/** The one authoritative generation record while an egg is a placed block. */
public final class TrophyStorage extends BlockEntity {
    public static final String KEY = "SaladEggGeneration";
    private String generation = "?";
    public TrophyStorage(BlockPos pos, BlockState state) { super(EggRegistry.storage(), pos, state); }
    public String generation() { return generation; }
    public void setGeneration(String value) { generation = EggOdds.validGeneration(value); setChanged(); }
    public ItemStack item() { return Eggs.create(((Trophy)getBlockState().getBlock()).shade, generation); }
    @Override protected void saveAdditional(CompoundTag tag) { super.saveAdditional(tag); tag.putString(KEY, generation); }
    @Override public void load(CompoundTag tag) { super.load(tag); generation = EggOdds.validGeneration(tag.getString(KEY)); }
}

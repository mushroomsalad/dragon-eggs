package salad.eggs;

import java.util.EnumMap;
import java.util.Map;
import java.util.function.Supplier;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.entity.BlockEntityType;
import salad.eggs.EggOdds.Shade;

/** Loader-neutral handles; Forge binds them using DeferredRegister. */
public final class EggRegistry {
    public static final String ID = "salad_eggs";
    public static final Map<Shade, Supplier<Trophy>> BLOCKS = new EnumMap<>(Shade.class);
    public static final Map<Shade, Supplier<Item>> ITEMS = new EnumMap<>(Shade.class);
    public static Supplier<BlockEntityType<TrophyStorage>> STORAGE;
    private EggRegistry() {}
    public static Trophy block(Shade s) { return BLOCKS.get(s).get(); }
    public static Item item(Shade s) { return ITEMS.get(s).get(); }
    public static BlockEntityType<TrophyStorage> storage() { return STORAGE.get(); }
}

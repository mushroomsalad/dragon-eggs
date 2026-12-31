package salad.eggs;

import java.util.List;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

/** Registered items avoid trying to emulate post-1.20.5 item components using CMD. */
public final class TrophyItem extends BlockItem {
    public TrophyItem(Trophy block, Properties props) { super(block, props); }
    public static String generation(ItemStack stack) {
        return stack.hasTag() ? EggOdds.validGeneration(stack.getTag().getString(TrophyStorage.KEY)) : "?";
    }
    public static Component lore(String generation) {
        return Component.literal("Dragon generation  ").withStyle(s -> s.withColor(0xaaa4c0))
            .append(Component.literal("#" + generation).withStyle(s -> s.withColor(0xffdb8c)));
    }
    @Override public void appendHoverText(ItemStack stack, Level level, List<Component> tooltip, TooltipFlag flag) {
        super.appendHoverText(stack, level, tooltip, flag);
        tooltip.add(lore(generation(stack)));
    }
}

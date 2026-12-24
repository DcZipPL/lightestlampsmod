package dev.prefex.lightestlamp.items;

import dev.prefex.lightestlamp.blocks.AlchemicalLampBlock;
import dev.prefex.lightestlamp.blocks.JungleLanternBlock;
import dev.prefex.lightestlamp.blocks.LightestLampBlock;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.level.block.Block;
import java.util.function.Consumer;

/** Block tooltips moved onto the item in modern Minecraft. */
public class LampBlockItem extends BlockItem {
    public LampBlockItem(Block block, Properties properties) {
        super(block, properties);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display,
                                Consumer<Component> tooltip, TooltipFlag flag) {
        super.appendHoverText(stack, context, display, tooltip, flag);
        if (getBlock() instanceof LightestLampBlock lamp) lamp.appendLampTooltip(tooltip);
        else if (getBlock() instanceof AlchemicalLampBlock lamp) lamp.appendLampTooltip(tooltip);
        else if (getBlock() instanceof JungleLanternBlock lamp) lamp.appendLampTooltip(tooltip);
    }
}

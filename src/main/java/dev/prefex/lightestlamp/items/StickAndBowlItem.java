package dev.prefex.lightestlamp.items;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

public class StickAndBowlItem extends Item
{
    public StickAndBowlItem(Properties properties)
    {
        super(properties.durability(10));
    }

    @Override
    public boolean isDamageable(ItemStack stack) {
        return true;
    }

    @Override
    public net.minecraft.world.item.ItemStackTemplate getCraftingRemainder(net.minecraft.world.item.ItemInstance instance) {
        ItemStack stack;
        if (instance instanceof ItemStack itemStack) {
            stack = itemStack.copy();
        } else if (instance instanceof net.minecraft.world.item.ItemStackTemplate template) {
            stack = template.create();
        } else {
            stack = new ItemStack(instance.typeHolder(), instance.count());
            stack.setDamageValue(instance.getOrDefault(net.minecraft.core.component.DataComponents.DAMAGE, 0));
        }
        if (stack.getDamageValue() != stack.getMaxDamage()) {
            stack.setDamageValue(stack.getDamageValue() + 1);
        } else {
            stack = new ItemStack(Items.BOWL);
        }
        return net.minecraft.world.item.ItemStackTemplate.fromNonEmptyStack(stack);
    }
}

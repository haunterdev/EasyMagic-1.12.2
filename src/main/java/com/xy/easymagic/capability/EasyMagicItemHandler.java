package com.xy.easymagic.capability;

import com.xy.easymagic.LapisUtil;
import com.xy.easymagic.compat.EnchantTableCompat;

import net.minecraft.item.ItemStack;
import net.minecraftforge.items.ItemHandlerHelper;
import net.minecraftforge.items.ItemStackHandler;

public class EasyMagicItemHandler extends ItemStackHandler {

    public EasyMagicItemHandler() {
        super(2);
    }

    @Override
    public int getSlotLimit(int slot) {
        return slot == 0 ? 1 : 64;
    }

    @Override
    public boolean isItemValid(int slot, ItemStack stack) {
        if (slot == 1) {
            // The last check covers catalysts other mods allow in the table's lapis slot: once one is stored,
            // more of the same stacks onto it.
            return LapisUtil.isLapis(stack)
                || EnchantTableCompat.isUpgradeToken(stack)
                || ItemHandlerHelper.canItemStacksStack(this.getStackInSlot(1), stack);
        }
        return true;
    }
}

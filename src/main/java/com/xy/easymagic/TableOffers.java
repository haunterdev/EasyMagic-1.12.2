package com.xy.easymagic;

import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.item.ItemStack;

/** What the enchanting table can still do with the item in it. */
public final class TableOffers {

    private TableOffers() {
    }

    /**
     * Reads both enchantment tags. {@link ItemStack#isItemEnchanted()} only checks "ench", which misses
     * enchanted books: those keep theirs under "StoredEnchantments".
     */
    public static boolean isEnchanted(ItemStack stack) {
        return !stack.isEmpty()
            && (stack.isItemEnchanted() || !EnchantmentHelper.getEnchantments(stack).isEmpty());
    }

    /**
     * A reroll needs offers it can change. Vanilla never offers anything for an enchanted item, so for one
     * of those the table must be showing offers from a mod that upgrades enchantments (So Many Enchantments).
     */
    public static boolean canReroll(ItemStack stack, int[] offerLevels) {
        if (stack.isEmpty()) return false;
        if (!isEnchanted(stack)) return true;
        for (int level : offerLevels) {
            if (level > 0) return true;
        }
        return false;
    }
}

package com.xy.easymagic.compat;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

import net.minecraft.entity.ai.attributes.IAttribute;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;

/**
 * Soft-dependency bridge to the mods that change what an enchanting table may
 * roll: Enchantment Control ({@code enchantmentcontrol}) and So Many
 * Enchantments ({@code com.shultrea.rin}). Both mark a table roll with a
 * thread-local that the next {@code EnchantmentHelper#buildEnchantmentList}
 * call reads and clears, so every roll EasyMagic makes for hints has to set the
 * same marks as the vanilla container does. Without them So Many Enchantments
 * filters by its random-loot blacklist and ignores the player's Enchanting
 * Focus. When a mod is absent, its part of this class is a no-op.
 *
 * <p>Why this lives in a plain class instead of a mixin {@code static {}} block:
 * Mixin merges a mixin's static initializer into the <em>target</em> class's
 * {@code <clinit>}, and the try/catch exception-handler range does not survive
 * that merge reliably. A probe's {@code ClassNotFoundException} then escapes
 * the (source-level) catch and surfaces as {@code ExceptionInInitializerError}
 * from the merged {@code <clinit>}, permanently bricking the target, e.g.
 * {@code GuiEnchantment} can never initialize, so opening an enchanting table
 * crashes the game. A normal class is compiled by javac with a correct
 * exception table, so the probes fail safely here.
 *
 * <p>The lookups use {@code Class.forName(name, false, loader)} so a probe
 * never <em>initializes</em> the foreign class; it is only initialized later if
 * the mod is actually present and one of the methods here uses it.
 */
public final class EnchantTableCompat {

    private static final Method CONTROL_FROM_TABLE_SET =
            findMethod("enchantmentcontrol.util.FromEnchTableThreadLocal", "set", boolean.class);

    private static final Method SME_FROM_TABLE_SET =
            findMethod("com.shultrea.rin.util.FromEnchTableThreadLocal", "set", boolean.class);

    private static final Field SME_FOCUS_ATTRIBUTE =
            findField("com.shultrea.rin.attributes.EnchantAttribute", "ENCHANTFOCUS");

    private static final Field SME_FOCUS_THREAD_LOCAL =
            findField("com.shultrea.rin.attributes.EnchantAttribute", "attributeThreadLocal");

    private static final Method SME_IS_UPGRADE_TOKEN =
            findMethod("com.shultrea.rin.util.UpgradeRecipe", "stackIsValidUpgradeToken", ItemStack.class);

    private EnchantTableCompat() {
    }

    private static Method findMethod(String className, String name, Class<?>... parameters) {
        try {
            return Class.forName(className, false, EnchantTableCompat.class.getClassLoader())
                    .getMethod(name, parameters);
        } catch (Throwable ignored) {
            // Mod absent (or its class failed to load/transform). Treat as not present.
            return null;
        }
    }

    private static Field findField(String className, String name) {
        try {
            return Class.forName(className, false, EnchantTableCompat.class.getClassLoader())
                    .getField(name);
        } catch (Throwable ignored) {
            return null;
        }
    }

    /**
     * Flags the next enchantment roll on this thread as an enchanting table
     * roll by {@code player}. Call it right before each roll: the mods clear
     * the marks when they read them.
     */
    public static void markEnchTableContext(EntityPlayer player) {
        setFlag(CONTROL_FROM_TABLE_SET);
        setFlag(SME_FROM_TABLE_SET);
        if (SME_FOCUS_ATTRIBUTE == null || SME_FOCUS_THREAD_LOCAL == null || player == null) {
            return;
        }
        try {
            @SuppressWarnings("unchecked")
            ThreadLocal<Object> focus = (ThreadLocal<Object>) SME_FOCUS_THREAD_LOCAL.get(null);
            focus.set(player.getEntityAttribute((IAttribute) SME_FOCUS_ATTRIBUTE.get(null)));
        } catch (Throwable ignored) {
        }
    }

    /**
     * Whether So Many Enchantments takes this item in the lapis slot as payment
     * for an upgrade. False when the mod is absent.
     */
    public static boolean isUpgradeToken(ItemStack stack) {
        if (SME_IS_UPGRADE_TOKEN == null || stack.isEmpty()) {
            return false;
        }
        try {
            return Boolean.TRUE.equals(SME_IS_UPGRADE_TOKEN.invoke(null, stack));
        } catch (Throwable ignored) {
            return false;
        }
    }

    private static void setFlag(Method setter) {
        if (setter == null) {
            return;
        }
        try {
            setter.invoke(null, true);
        } catch (Throwable ignored) {
        }
    }
}

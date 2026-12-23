package com.xy.easymagic.mixin;

import com.xy.easymagic.config.EasyMagicConfig;

import net.minecraft.enchantment.EnchantmentHelper;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(EnchantmentHelper.class)
public abstract class MixinEnchantmentHelper {

    // Vanilla reaches its highest levels at a power of 15 and ignores anything above. Scaling the power
    // that comes in (the second int argument) makes maxBookshelfCount shelves the ones that reach 15.
    @ModifyVariable(method = "calcItemStackEnchantability", at = @At("HEAD"), argsOnly = true, ordinal = 1)
    private static int easymagic$scaleBookshelfPower(int power) {
        int required = EasyMagicConfig.maxBookshelfCount;
        return required <= 0 ? 15 : power * 15 / required;
    }
}

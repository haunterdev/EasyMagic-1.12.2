package com.xy.easymagic.mixin;

import com.google.common.collect.Lists;
import com.xy.easymagic.LapisUtil;
import com.xy.easymagic.TableOffers;
import com.xy.easymagic.XpUtil;
import com.xy.easymagic.client.GuiButtonReroll;
import com.xy.easymagic.client.IRerollScreen;
import com.xy.easymagic.config.EasyMagicConfig;
import com.xy.easymagic.network.MessageReroll;
import com.xy.easymagic.network.PacketHandler;
import net.minecraft.client.gui.GuiEnchantment;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.client.resources.I18n;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.ContainerEnchantment;
import net.minecraft.item.ItemStack;
import net.minecraft.util.text.TextFormatting;

import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.List;

@Mixin(GuiEnchantment.class)
public abstract class MixinGuiEnchantment extends GuiContainer implements IRerollScreen {

    @Shadow
    @Final
    private ContainerEnchantment container;

    @Unique
    private GuiButtonReroll easymagic$rerollButton;

    protected MixinGuiEnchantment(Container inventorySlotsIn) {
        super(inventorySlotsIn);
    }

    // A resize, or coming back from JEI's recipes, runs initGui again, which empties the button list.
    @Unique
    private void easymagic$ensureButtonInit() {
        if (this.easymagic$rerollButton != null && this.buttonList.contains(this.easymagic$rerollButton)) return;
        if (!EasyMagicConfig.rerollEnabled) return;
        this.easymagic$rerollButton = new GuiButtonReroll(100,
            this.guiLeft + EasyMagicConfig.rerollButtonOffsetX,
            this.guiTop + EasyMagicConfig.rerollButtonOffsetY);
        this.buttonList.add(this.easymagic$rerollButton);
    }

    @Inject(method = "drawGuiContainerBackgroundLayer", at = @At("RETURN"))
    private void easymagic$updateRerollButton(float partialTicks, int mouseX, int mouseY, CallbackInfo ci) {
        easymagic$ensureButtonInit();
        if (this.easymagic$rerollButton == null) return;
        this.easymagic$rerollButton.x = this.guiLeft + EasyMagicConfig.rerollButtonOffsetX;
        this.easymagic$rerollButton.y = this.guiTop + EasyMagicConfig.rerollButtonOffsetY;
        this.easymagic$rerollButton.setLapisAvailable(
            LapisUtil.getLapisCount(this.container.tableInventory.getStackInSlot(1)));
        this.easymagic$rerollButton.setXpAvailable(XpUtil.currentPoints(this.mc.player));
        this.easymagic$rerollButton.setItemRerollable(TableOffers.canReroll(
            this.container.tableInventory.getStackInSlot(0), this.container.enchantLevels));
        this.easymagic$rerollButton.updateEnabledState(this.mc.player.capabilities.isCreativeMode);
    }

    @Inject(method = "mouseClicked", at = @At("HEAD"), cancellable = true)
    private void easymagic$handleRerollClick(int mouseX, int mouseY, int mouseButton, CallbackInfo ci) {
        if (this.easymagic$rerollButton == null) return;
        if (mouseButton != 0) return;
        if (this.easymagic$rerollButton.mousePressed(this.mc, mouseX, mouseY)) {
            this.easymagic$pressReroll();
            ci.cancel();
        }
    }

    @Override
    public void easymagic$pressReroll() {
        if (this.easymagic$rerollButton == null || !this.easymagic$rerollButton.enabled) return;
        this.easymagic$rerollButton.playPressSound(this.mc.getSoundHandler());
        PacketHandler.INSTANCE.sendToServer(new MessageReroll());
    }

    @Inject(method = "drawScreen", at = @At("RETURN"))
    private void easymagic$drawRerollTooltip(int mouseX, int mouseY, float partialTicks, CallbackInfo ci) {
        if (!EasyMagicConfig.rerollEnabled) return;
        if (this.easymagic$rerollButton == null || !this.easymagic$rerollButton.isMouseOver()) return;

        List<String> tooltip = Lists.newArrayList();
        tooltip.add(TextFormatting.GRAY + I18n.format("easymagic.reroll.tooltip"));

        if (!this.mc.player.capabilities.isCreativeMode) {
            List<String> costLines = Lists.newArrayList();

            int lapisCost = EasyMagicConfig.rerollLapisCost;
            if (lapisCost >= 1) {
                int lapisAvail = LapisUtil.getLapisCount(this.container.tableInventory.getStackInSlot(1));
                TextFormatting color = lapisAvail >= lapisCost ? TextFormatting.GRAY : TextFormatting.RED;
                String text = lapisCost == 1
                        ? I18n.format("easymagic.reroll.lapis.one")
                        : I18n.format("easymagic.reroll.lapis.many", lapisCost);
                costLines.add(color + text);
            }

            int xpCost = EasyMagicConfig.rerollXpCost;
            if (xpCost >= 1) {
                int xpAvail = XpUtil.currentPoints(this.mc.player);
                TextFormatting color = xpAvail >= xpCost ? TextFormatting.GRAY : TextFormatting.RED;
                String text = xpCost == 1
                        ? I18n.format("easymagic.reroll.xp.one")
                        : I18n.format("easymagic.reroll.xp.many", xpCost);
                costLines.add(color + text);
            }

            if (!costLines.isEmpty()) {
                tooltip.add("");
                tooltip.addAll(costLines);
            }
        }

        this.drawHoveringText(tooltip, mouseX, mouseY);
    }
}

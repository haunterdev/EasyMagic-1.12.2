package com.xy.easymagic.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.settings.KeyBinding;
import net.minecraftforge.client.event.GuiScreenEvent;
import net.minecraftforge.client.settings.IKeyConflictContext;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.client.registry.ClientRegistry;
import net.minecraftforge.fml.common.eventhandler.EventPriority;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import org.lwjgl.input.Keyboard;
import org.lwjgl.input.Mouse;

/**
 * The key that presses the reroll button, R unless the player picks another in Controls.
 *
 * JEI opens recipes with R as well. It cancels the input event when the pointer is on an item or its search box is
 * being typed in, and this listener runs after it, so the key only rerolls when JEI had no use for it.
 */
public final class RerollKey {

    /** Active in an enchanting screen only, so Controls does not mark the key as clashing with JEI's. */
    private static final IKeyConflictContext ENCHANTING_SCREEN = new IKeyConflictContext() {
        @Override
        public boolean isActive() {
            return Minecraft.getMinecraft().currentScreen instanceof IRerollScreen;
        }

        @Override
        public boolean conflicts(IKeyConflictContext other) {
            return other == this;
        }
    };

    private static final KeyBinding KEY =
        new KeyBinding("key.easymagic.reroll", ENCHANTING_SCREEN, Keyboard.KEY_R, "key.categories.easymagic");

    private RerollKey() {
    }

    public static void register() {
        ClientRegistry.registerKeyBinding(KEY);
        MinecraftForge.EVENT_BUS.register(new RerollKey());
    }

    @SubscribeEvent(priority = EventPriority.LOW)
    public void onKeyboardInput(GuiScreenEvent.KeyboardInputEvent.Post event) {
        // Holding the key down rerolls once.
        if (Keyboard.getEventKeyState() && !Keyboard.isRepeatEvent()) {
            press(event.getGui(), Keyboard.getEventKey());
        }
    }

    @SubscribeEvent(priority = EventPriority.LOW)
    public void onMouseInput(GuiScreenEvent.MouseInputEvent.Post event) {
        if (Mouse.getEventButtonState()) {
            // Key bindings number the mouse buttons from -100.
            press(event.getGui(), Mouse.getEventButton() - 100);
        }
    }

    private static void press(GuiScreen screen, int keyCode) {
        if (screen instanceof IRerollScreen && KEY.isActiveAndMatches(keyCode)) {
            ((IRerollScreen) screen).easymagic$pressReroll();
        }
    }
}

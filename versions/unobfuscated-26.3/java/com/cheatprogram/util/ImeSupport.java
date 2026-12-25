package com.cheatprogram.util;

import com.cheatprogram.gui.GuiBase;
import com.cheatprogram.gui.ProxyTextScreen;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.events.ContainerEventHandler;
import net.minecraft.client.gui.components.events.GuiEventListener;
import org.lwjgl.sdl.SDLKeyboard;

/** Repair a lost SDL text session without clearing live composition or changing the OS layout. */
public final class ImeSupport {
    private static long retryAfter;
    private ImeSupport() { }
    public static void custom(Object screen) { } // GuiBase reports native focus directly.

    private static GuiEventListener editor(GuiEventListener widget, int depth) {
        if (widget == null || depth > 8) return null;
        if (widget instanceof GuiBase page) return page.isTyping() ? page : null;
        if (widget instanceof ProxyTextScreen proxy) return proxy.editingText() ? proxy : null;
        if (widget instanceof EditBox edit) return edit.isVisible() && edit.canConsumeInput() ? edit : null;
        if (widget instanceof ContainerEventHandler container) {
            var focused = container.getFocused();
            var owner = editor(focused, depth + 1);
            if (owner != null) return owner;
            // The creative inventory can focus its search box outside the normal focus path.
            for (var child : container.children()) {
                if (child != focused && child instanceof EditBox edit && edit.isVisible() && edit.canConsumeInput()) return edit;
            }
        }
        return null;
    }

    public static void tick() {
        Minecraft mc = Minecraft.getInstance();
        var screen = mc.gui.screen();
        if (screen == null || mc.gui.overlay() != null || !mc.isWindowActive()) return;
        long window = mc.getWindow().handle();
        if (window == 0 || SDLKeyboard.SDL_GetKeyboardFocus() != window || SDLKeyboard.SDL_TextInputActive(window)) return;
        long now = System.nanoTime();
        if (retryAfter != 0 && now - retryAfter < 0) return;
        var owner = editor(screen, 0);
        if (owner == null) return;
        mc.textInputManager().startTextInput(owner);
        // The manager caches an enabled flag independently of the SDL window.
        if (!SDLKeyboard.SDL_TextInputActive(window) && !SDLKeyboard.SDL_StartTextInput(window))
            retryAfter = now + 500_000_000L;
        else retryAfter = 0;
    }
}

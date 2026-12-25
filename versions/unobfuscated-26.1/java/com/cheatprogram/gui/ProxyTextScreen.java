package com.cheatprogram.gui;

import com.cheatprogram.compat.CompatScreen;
import com.cheatprogram.parkour.ParkourClient;
import com.cheatprogram.util.ImeSupport;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.IMEPreeditOverlay;
import net.minecraft.client.input.PreeditEvent;
import net.minecraft.network.chat.Component;

/** The on-screen input proxy owns native composition, even when its page is drawn off-screen. */
public abstract class ProxyTextScreen extends CompatScreen {
    private boolean editing;
    private IMEPreeditOverlay preedit;

    protected ProxyTextScreen(Component title) { super(title); }
    protected abstract boolean wantsTextInput();
    public final boolean editingText() { return editing; }

    @Override protected final void inputStateChanged() {
        setEditing(ParkourClient.screen() == this && wantsTextInput());
    }

    private void setEditing(boolean next) {
        if (next == editing) return;
        editing = next;
        preedit = null;
        minecraft.onTextInputFocusChange(this, next);
    }

    @Override public boolean preeditUpdated(PreeditEvent event) {
        preedit = editing && event != null ? new IMEPreeditOverlay(event, minecraft.font, 10) : null;
        return editing;
    }

    @Override protected void extractTextInput(GuiGraphicsExtractor graphics) {
        if (!editing) return;
        ImeSupport.custom(this);
        int x = width / 2, y = Math.max(0, height - 34);
        minecraft.textInputManager().setTextInputArea(x, y, x + 1, y + 10);
        if (preedit != null) {
            preedit.updateInputPosition(x, y);
            graphics.setPreeditOverlay(preedit);
        }
    }

    @Override public void removed() {
        setEditing(false);
        super.removed();
    }
}

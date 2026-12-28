package com.pokato.whatchanged.client26;

import com.pokato.whatchanged.client.AbstractWhatChangedScreen;
import com.pokato.whatchanged.client.Painter;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import com.pokato.whatchanged.client.Icons;
import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;
import java.util.List;

public final class WhatChangedScreen26 extends AbstractWhatChangedScreen {
    public WhatChangedScreen26(Screen parent) {
        super(parent);
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor g, int mouseX, int mouseY, float delta) {
        super.extractRenderState(g, mouseX, mouseY, delta);
        paint(new ExtractorPainter(g, this.font), mouseX, mouseY);
    }

    /**
     * 26.4+: screens get only the graphics, the mouse position and partial ticks come from it. Before 26.4 this
     * overrides nothing and is never called; compiled against 26.1, so the 26.4-only calls go through method handles.
     */
    public void extractRenderState(GuiGraphicsExtractor g) {
        try {
            Handles264.SUPER_EXTRACT.invoke(this, g);
            paint(new ExtractorPainter(g, this.font), (int) Handles264.MOUSE_X.invoke(g), (int) Handles264.MOUSE_Y.invoke(g));
        } catch (RuntimeException | Error e) {
            throw e;
        } catch (Throwable t) {
            throw new IllegalStateException(t);
        }
    }

    /** Looked up on first use only (the methods exist from 26.4 on). */
    private static final class Handles264 {
        static final MethodHandle SUPER_EXTRACT, MOUSE_X, MOUSE_Y;
        static {
            try {
                MethodHandles.Lookup l = MethodHandles.privateLookupIn(WhatChangedScreen26.class, MethodHandles.lookup());
                SUPER_EXTRACT = l.findSpecial(Screen.class, "extractRenderState",
                        MethodType.methodType(void.class, GuiGraphicsExtractor.class), WhatChangedScreen26.class);
                MOUSE_X = l.findVirtual(GuiGraphicsExtractor.class, "mouseX", MethodType.methodType(int.class));
                MOUSE_Y = l.findVirtual(GuiGraphicsExtractor.class, "mouseY", MethodType.methodType(int.class));
            } catch (ReflectiveOperationException e) {
                throw new ExceptionInInitializerError(e);
            }
        }
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double horizontalAmount, double verticalAmount) {
        return scrollList(verticalAmount);
    }

    private record ExtractorPainter(GuiGraphicsExtractor g, Font font) implements Painter {
        @Override
        public void text(String text, int x, int y, int argb) {
            g.text(font, text, x, y, argb);
        }

        @Override
        public void centered(Component text, int centerX, int y, int argb) {
            g.centeredText(font, text, centerX, y, argb);
        }

        @Override
        public void fill(int x1, int y1, int x2, int y2, int argb) {
            g.fill(x1, y1, x2, y2, argb);
        }

        @Override
        public void scissor(int x1, int y1, int x2, int y2) {
            g.enableScissor(x1, y1, x2, y2);
        }

        @Override
        public void endScissor() {
            g.disableScissor();
        }

        // [recovered 1.3.0: decompiled from the release jar, original comments lost]
        @Override
        public boolean drawsItemsLater() {
            return true;
        }

        // [recovered 1.3.0: decompiled from the release jar, original comments lost]
        @Override
        public boolean item(ItemStack stack, int x, int y) {
            try {
                this.g.item(stack, x, y);
                return true;
            } catch (Throwable error) {
                Icons.failed(stack.getItem(), error);
                return false;
            }
        }

        @Override
        public void tooltip(java.util.List<Component> lines, int mouseX, int mouseY) {
            g.setComponentTooltipForNextFrame(font, lines, mouseX, mouseY);
        }
    }
}

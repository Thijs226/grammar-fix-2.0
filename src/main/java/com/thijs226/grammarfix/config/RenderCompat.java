package com.thijs226.grammarfix.config;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.text.Text;

import java.lang.reflect.Method;

final class RenderCompat {
    private static final Method DRAW_TEXT_WITH_SHADOW_METHOD;
    private static final Method DRAW_TEXT_METHOD;

    static {
        DRAW_TEXT_WITH_SHADOW_METHOD = findDrawTextWithShadow();
        DRAW_TEXT_METHOD = findDrawText();
    }

    private RenderCompat() {
    }

    private static Method findDrawTextWithShadow() {
        try {
            Method m = DrawContext.class.getMethod("drawText", TextRenderer.class, Text.class, int.class, int.class, int.class, boolean.class);
            m.setAccessible(true);
            return m;
        } catch (ReflectiveOperationException ignored) {
            return null;
        }
    }

    private static Method findDrawText() {
        try {
            Method m = DrawContext.class.getMethod("drawText", TextRenderer.class, Text.class, int.class, int.class, int.class);
            m.setAccessible(true);
            return m;
        } catch (ReflectiveOperationException ignored) {
            return null;
        }
    }

    static void drawText(DrawContext context, TextRenderer renderer, Text text, int x, int y, int color, boolean shadow) {
        if (renderWithShadow(context, renderer, text, x, y, color, shadow)) {
            return;
        }

        if (shadow) {
            renderWithoutShadow(context, renderer, text, x + 1, y, 0x000000);
            renderWithoutShadow(context, renderer, text, x, y + 1, 0x000000);
        }
        renderWithoutShadow(context, renderer, text, x, y, color);
    }

    private static boolean renderWithShadow(DrawContext context, TextRenderer renderer, Text text, int x, int y, int color, boolean shadow) {
        if (!shadow || DRAW_TEXT_WITH_SHADOW_METHOD == null) {
            return false;
        }
        try {
            DRAW_TEXT_WITH_SHADOW_METHOD.invoke(context, renderer, text, x, y, color, Boolean.TRUE);
            return true;
        } catch (ReflectiveOperationException ignored) {
            return false;
        }
    }

    private static void renderWithoutShadow(DrawContext context, TextRenderer renderer, Text text, int x, int y, int color) {
        if (DRAW_TEXT_METHOD != null) {
            try {
                DRAW_TEXT_METHOD.invoke(context, renderer, text, x, y, color);
            } catch (ReflectiveOperationException ignored) {
                // ignored
            }
        }
    }
}

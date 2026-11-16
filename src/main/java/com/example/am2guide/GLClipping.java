package com.example.am2guide;

import org.lwjgl.opengl.GL11;

/** Ограничение рисования областью (scissor), чтобы текст не вылезал за рамку страницы. */
public final class GLClipping {

    private GLClipping() {}

    public static void push(int x1, int y1, int x2, int y2) {
        GL11.glPushAttrib(GL11.GL_SCISSOR_BIT);
        GL11.glEnable(GL11.GL_SCISSOR_TEST);
        GL11.glScissor(
            x1 * scaleFactor(),
            heightPx() - y2 * scaleFactor(),
            (x2 - x1) * scaleFactor(),
            (y2 - y1) * scaleFactor());
    }

    public static void pop() {
        GL11.glDisable(GL11.GL_SCISSOR_TEST);
        GL11.glPopAttrib();
    }

    private static int scaleFactor() {
        net.minecraft.client.Minecraft mc = net.minecraft.client.Minecraft.getMinecraft();
        net.minecraft.client.gui.ScaledResolution sr = new net.minecraft.client.gui.ScaledResolution(
            mc,
            mc.displayWidth,
            mc.displayHeight);
        return sr.getScaleFactor();
    }

    private static int heightPx() {
        net.minecraft.client.Minecraft mc = net.minecraft.client.Minecraft.getMinecraft();
        return mc.displayHeight;
    }
}

package com.example.am2guide;

import net.minecraft.client.renderer.Tessellator;

import org.lwjgl.opengl.GL11;

/** Хелперы рисования. */
public final class GuiHelper {

    private GuiHelper() {}

    public static void drawRect(int x1, int y1, int x2, int y2, int color) {
        int a = (color >> 24) & 0xFF;
        if (a == 0) a = 0xFF;
        int r = (color >> 16) & 0xFF;
        int g = (color >> 8) & 0xFF;
        int b = color & 0xFF;
        Tessellator t = Tessellator.instance;
        GL11.glEnable(GL11.GL_BLEND);
        GL11.glDisable(GL11.GL_TEXTURE_2D);
        GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
        t.startDrawingQuads();
        t.setColorRGBA(r, g, b, a);
        t.addVertex(x1, y1, 0);
        t.addVertex(x1, y2, 0);
        t.addVertex(x2, y2, 0);
        t.addVertex(x2, y1, 0);
        t.draw();
        GL11.glEnable(GL11.GL_TEXTURE_2D);
        GL11.glDisable(GL11.GL_BLEND);
    }
}

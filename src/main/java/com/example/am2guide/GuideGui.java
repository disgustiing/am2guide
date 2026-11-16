package com.example.am2guide;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.List;

import net.minecraft.client.gui.GuiScreen;

import org.apache.logging.log4j.LogManager;
import org.lwjgl.input.Mouse;

/**
 * Внутриигровая книга-гайд: тёмный фон, заголовки, прокрутка колесиком и ползунком.
 * Текст грузится из /assets/am2guide/guide.txt (UTF-8).
 * Формат строк:
 * "# Заголовок" — крупный заголовок (жёлтый),
 * "## Раздел" — заголовок раздела (голубой),
 * "- текст" — пункт списка (с отступом),
 * остальные строки — обычный текст.
 */
public class GuideGui extends GuiScreen {

    private static final int STYLE_BODY = 0;
    private static final int STYLE_H1 = 1;
    private static final int STYLE_H2 = 2;
    private static final int STYLE_BULLET = 3;

    private static class Line {

        String text;
        int style;
    }

    /** Исходные строки гайда (читаются из jar один раз). */
    private static List<String> sourceLines;
    /** Развёрнутые под текущую ширину строки. */
    private final List<Line> lines = new ArrayList<Line>();
    private int lineHeight = 10;
    private int scrollY;
    private int contentHeight;
    private boolean draggingScrollbar;
    private int scrollAreaX;
    private int scrollAreaY;
    private int scrollAreaW;
    private int scrollAreaH;

    @Override
    public void initGui() {
        if (sourceLines == null) {
            sourceLines = loadSource();
        }
        layout();
        rebuild();
    }

    @Override
    public void drawScreen(int mouseX, int mouseY, float partialTicks) {
        drawDefaultBackground();
        // фон страницы
        int margin = 6;
        GuiHelper.drawRect(
            this.scrollAreaX - margin,
            this.scrollAreaY - margin,
            this.scrollAreaX + this.scrollAreaW + margin,
            this.scrollAreaY + this.scrollAreaH + margin,
            0xD8101010);
        drawRect(
            this.scrollAreaX - margin,
            this.scrollAreaY - margin,
            this.scrollAreaX + this.scrollAreaW + margin,
            this.scrollAreaY + this.scrollAreaH + margin,
            0xFFFFFFFF);
        drawRect(
            this.scrollAreaX - margin + 1,
            this.scrollAreaY - margin + 1,
            this.scrollAreaX + this.scrollAreaW + margin - 1,
            this.scrollAreaY + this.scrollAreaH + margin - 1,
            0xF0101010);

        int maxScroll = Math.max(0, this.contentHeight - this.scrollAreaH);
        if (this.scrollY > maxScroll) this.scrollY = maxScroll;
        if (this.scrollY < 0) this.scrollY = 0;

        GLClipping.push(
            this.scrollAreaX,
            this.scrollAreaY,
            this.scrollAreaX + this.scrollAreaW,
            this.scrollAreaY + this.scrollAreaH);
        int y = this.scrollAreaY - this.scrollY;
        for (Line line : this.lines) {
            if (y > this.scrollAreaY - 20 && y < this.scrollAreaY + this.scrollAreaH + 10) {
                int color = line.style == STYLE_H1 ? 0xFFFFD966 : line.style == STYLE_H2 ? 0xFF7FD3F7 : 0xFFE8E8E8;
                if (line.style == STYLE_H2) y += 4;
                if (line.style == STYLE_H1) y += 6;
                this.fontRendererObj.drawStringWithShadow(line.text, this.scrollAreaX, y, color);
            }
            y += line.style == STYLE_H1 || line.style == STYLE_H2 ? this.lineHeight + 4 : this.lineHeight;
        }
        GLClipping.pop();

        // ползунок
        if (maxScroll > 0) {
            int trackX = this.scrollAreaX + this.scrollAreaW - 4;
            int thumbH = Math.max(20, this.scrollAreaH * this.scrollAreaH / (this.contentHeight));
            float ratio = (float) this.scrollY / maxScroll;
            int thumbY = this.scrollAreaY + (int) ((this.scrollAreaH - thumbH) * ratio);
            GuiHelper.drawRect(trackX, this.scrollAreaY, trackX + 3, this.scrollAreaY + this.scrollAreaH, 0x80202020);
            GuiHelper.drawRect(trackX, thumbY, trackX + 3, thumbY + thumbH, 0xFF606060);
        }

        super.drawScreen(mouseX, mouseY, partialTicks);
    }

    @Override
    public void handleMouseInput() {
        super.handleMouseInput();
        int wheel = Mouse.getEventDWheel();
        if (wheel != 0) {
            scrollBy(wheel > 0 ? -28 : 28);
        }
    }

    @Override
    protected void mouseClickMove(int mouseX, int mouseY, int button, long time) {
        if (this.draggingScrollbar) {
            int maxScroll = Math.max(1, this.contentHeight - this.scrollAreaH);
            int thumbH = Math.max(20, this.scrollAreaH * this.scrollAreaH / this.contentHeight);
            int trackTop = this.scrollAreaY;
            int trackH = this.scrollAreaH - thumbH;
            if (trackH <= 0) return;
            float ratio = (mouseY - trackTop - thumbH / 2f) / trackH;
            this.scrollY = Math.round(ratio * maxScroll);
            clampScroll();
        }
        super.mouseClickMove(mouseX, mouseY, button, time);
    }

    @Override
    protected void mouseClicked(int mouseX, int mouseY, int button) {
        int maxScroll = Math.max(0, this.contentHeight - this.scrollAreaH);
        if (maxScroll > 0) {
            int trackX = this.scrollAreaX + this.scrollAreaW - 8;
            if (mouseX >= trackX && mouseX <= trackX + 8) {
                this.draggingScrollbar = true;
            }
        }
        super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    protected void mouseMovedOrUp(int mouseX, int mouseY, int button) {
        this.draggingScrollbar = false;
        super.mouseMovedOrUp(mouseX, mouseY, button);
    }

    private void scrollBy(int delta) {
        this.scrollY += delta;
        clampScroll();
    }

    private void clampScroll() {
        int maxScroll = Math.max(0, this.contentHeight - this.scrollAreaH);
        this.scrollY = Math.max(0, Math.min(this.scrollY, maxScroll));
    }

    @Override
    public void updateScreen() {
        int oldW = this.scrollAreaW;
        int oldH = this.scrollAreaH;
        layout();
        if (oldW != this.scrollAreaW) rebuild();
        if (oldH != this.scrollAreaH) clampScroll();
    }

    private void layout() {
        this.scrollAreaX = 25;
        this.scrollAreaY = 20;
        this.scrollAreaW = this.width - 25 - 45;
        this.scrollAreaH = this.height - 40;
    }

    /** Пересобирает развёрнутые строки под текущую ширину области. */
    private void rebuild() {
        this.lines.clear();
        int wrapWidth = Math.max(40, this.scrollAreaW - 4);
        for (String raw : sourceLines) {
            if (raw.trim()
                .isEmpty()) {
                Line l = new Line();
                l.text = "";
                l.style = STYLE_BODY;
                this.lines.add(l);
                continue;
            }
            int style = STYLE_BODY;
            String text = raw;
            if (raw.startsWith("# ")) {
                style = STYLE_H1;
                text = raw.substring(2);
            } else if (raw.startsWith("## ")) {
                style = STYLE_H2;
                text = raw.substring(3);
            } else if (raw.startsWith("- ")) {
                style = STYLE_BULLET;
                text = "  • " + raw.substring(2);
            }
            List wrapped = this.fontRendererObj.listFormattedStringToWidth(text, wrapWidth);
            for (Object o : wrapped) {
                Line l = new Line();
                l.text = (String) o;
                l.style = style;
                this.lines.add(l);
            }
        }
        int oldMax = Math.max(0, this.contentHeight - this.scrollAreaH);
        int h = 0;
        for (Line line : this.lines) {
            h += line.style == STYLE_H1 || line.style == STYLE_H2 ? this.lineHeight + 4 : this.lineHeight;
        }
        this.contentHeight = h;
        if (oldMax > 0) {
            this.scrollY = this.scrollY * Math.max(1, this.contentHeight - this.scrollAreaH) / oldMax;
        }
        clampScroll();
    }

    private static List<String> loadSource() {
        List<String> out = new ArrayList<String>();
        try (BufferedReader r = new BufferedReader(
            new InputStreamReader(GuideGui.class.getResourceAsStream("/assets/am2guide/guide.txt"), "UTF-8"))) {
            String line;
            while ((line = r.readLine()) != null) {
                out.add(line);
            }
        } catch (Exception e) {
            LogManager.getLogger("AM2Guide")
                .error("Не удалось прочитать guide.txt", e);
            out.add("# Гайд не найден");
            out.add("Файл guide.txt не найден внутри jar.");
        }
        return out;
    }
}

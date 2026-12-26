package dev.guardians.modelmend.core;

import java.util.Locale;

/**
 * Shared client settings screen with toggles, tuning sliders, and a live zoomed-in
 * pixel seam preview. Zero Minecraft dependencies so it works identically on 1.12.2-26.4.1.
 */
public final class Menu {
    public interface Host {
        void close();

        void reloadAndClose();

        void clickSound();
    }

    private static final int BG = 0xD8120B1F;
    private static final int PANEL = 0xEE1D1430;
    private static final int BORDER = 0xFF4B3675;
    private static final int ACCENT = 0xFFFFAE42;
    private static final int TEXT = 0xFFF7F2FF;
    private static final int MUTED = 0xFFB5A7CE;
    private static final int BTN = 0xFF2B1F45;
    private static final int BTN_HOVER = 0xFF3C2B61;
    private static final int ON_COL = 0xFF4CD97B;
    private static final int OFF_COL = 0xFFE05A6D;

    private final Config cfg;
    private final Host host;
    private int dragging = -1;
    private int lastW, lastH;

    public Menu(Config cfg, Host host) {
        this.cfg = cfg;
        this.host = host;
    }

    public void render(Canvas c, int w, int h, int mx, int my) {
        lastW = w;
        lastH = h;
        c.fill(0, 0, w, h, BG);

        int pw = Math.min(460, w - 24);
        int ph = Math.min(260, h - 24);
        int px = (w - pw) / 2;
        int py = (h - ph) / 2;

        // Main card
        c.fill(px - 1, py - 1, px + pw + 1, py + ph + 1, BORDER);
        c.fill(px, py, px + pw, py + ph, PANEL);

        // Header
        c.text("Model Mend", px + 14, py + 12, ACCENT, true);
        c.text("Seal pixel seams on 2D items and blocks", px + 14, py + 24, MUTED, false);

        int colW = (pw - 36) / 2;
        int lx = px + 14;
        int rx = px + 22 + colW;
        int y = py + 44;

        // Left column: toggles + sliders
        drawToggle(c, lx, y, colW, 20, "Model Mend", cfg.enabled, mx, my);
        drawToggle(c, lx, y + 25, colW, 20, "Fix 2D Item Gaps", cfg.fixItems, mx, my);
        drawToggle(c, lx, y + 50, colW, 20, "Fix Block Gaps", cfg.fixBlocks, mx, my);

        drawSlider(c, lx, y + 80, colW, 22, "Item Expansion", cfg.itemExpansion, 0.0f, 0.05f, mx, my);
        drawSlider(c, lx, y + 108, colW, 22, "Item Recess", cfg.itemRecess, 0.0f, 0.05f, mx, my);
        drawSlider(c, lx, y + 136, colW, 22, "Block Expansion", cfg.blockExpansion, 0.0f, 0.02f, mx, my);
        drawSlider(c, lx, y + 164, colW, 22, "UV Shrink Scale", cfg.uvShrinkScale, 0.0f, 1.0f, mx, my);

        // Right column: live zoomed-in pixel seam preview
        drawPreview(c, rx, y, colW, 186);

        // Bottom action bar
        int by = py + ph - 30;
        int bw = (pw - 40) / 3;
        drawButton(c, px + 14, by, bw, 20, "Reset Defaults", false, mx, my);
        drawButton(c, px + 20 + bw, by, bw, 20, "Apply & Reload", true, mx, my);
        drawButton(c, px + 26 + bw * 2, by, bw, 20, "Done", false, mx, my);
    }

    private void drawToggle(Canvas c, int x, int y, int w, int h, String label, boolean on, int mx, int my) {
        boolean hover = hit(mx, my, x, y, w, h);
        c.fill(x, y, x + w, y + h, hover ? BTN_HOVER : BTN);
        c.text(label, x + 8, y + 6, TEXT, false);
        String val = on ? "ON" : "OFF";
        int vw = c.textWidth(val);
        c.text(val, x + w - vw - 8, y + 6, on ? ON_COL : OFF_COL, true);
    }

    private void drawSlider(Canvas c, int x, int y, int w, int h, String label, float val, float min, float max, int mx, int my) {
        boolean hover = hit(mx, my, x, y, w, h);
        c.fill(x, y, x + w, y + h, hover ? BTN_HOVER : BTN);
        float t = max > min ? Config.clamp((val - min) / (max - min), 0.0f, 1.0f) : 0.0f;
        int fillW = (int) (w * t);
        c.fill(x, y + h - 3, x + fillW, y + h, ACCENT);
        c.text(label, x + 6, y + 5, TEXT, false);
        String txt = String.format(Locale.ROOT, "%.3f", val);
        c.text(txt, x + w - c.textWidth(txt) - 6, y + 5, MUTED, false);
    }

    private void drawButton(Canvas c, int x, int y, int w, int h, String label, boolean primary, int mx, int my) {
        boolean hover = hit(mx, my, x, y, w, h);
        int bg = primary ? (hover ? 0xFFE69528 : 0xFFC97B18) : (hover ? BTN_HOVER : BTN);
        c.fill(x, y, x + w, y + h, bg);
        int tw = c.textWidth(label);
        c.text(label, x + (w - tw) / 2, y + 6, primary ? 0xFF140D20 : TEXT, !primary);
    }

    private void drawPreview(Canvas c, int x, int y, int w, int h) {
        c.fill(x, y, x + w, y + h, 0xFF140D24);
        c.text("Live Seam Preview", x + 8, y + 8, MUTED, false);

        // Zoomed 5x5 diagonal blade pixel grid showing hairline gap when unfixed vs sealed
        int cell = Math.max(14, Math.min(24, (w - 36) / 6));
        int gridW = cell * 5;
        int gx = x + (w - gridW) / 2;
        int gy = y + 32;

        // Gap width shrinks to 0 as itemExpansion increases
        boolean sealed = cfg.activeForItems() && cfg.itemExpansion >= 0.004f;
        int gap = cfg.activeForItems() ? Math.max(0, 2 - (int) (cfg.itemExpansion * 400.0f)) : 2;

        // Sky backdrop behind item so gaps clearly show through
        c.fill(gx - 6, gy - 6, gx + gridW + 6, gy + gridW + 6, 0xFF2D4B7A);

        int[] palette = {0xFF56E2D8, 0xFF34B8B0, 0xFF208688};
        for (int i = 0; i < 5; i++) {
            int px = gx + i * cell;
            int py = gy + (4 - i) * cell;
            // Main blade pixel
            c.fill(px + gap, py + gap, px + cell, py + cell, palette[i % 2]);
            // Edge pixel
            if (i < 4) {
                c.fill(px + cell + gap, py + gap, px + cell * 2, py + cell, palette[2]);
            }
        }

        String status = sealed ? "Seams Sealed" : (cfg.activeForItems() ? "Partial Seal" : "Vanilla Gaps");
        int sc = sealed ? ON_COL : OFF_COL;
        c.text(status, x + (w - c.textWidth(status)) / 2, gy + gridW + 14, sc, true);
        String hint = "Reload applies to loaded models";
        c.text(hint, x + (w - c.textWidth(hint)) / 2, y + h - 16, MUTED, false);
    }

    public boolean mouseDown(double mx, double my, int button) {
        if (button != 0) return false;
        int pw = Math.min(460, lastW - 24);
        int ph = Math.min(260, lastH - 24);
        int px = (lastW - pw) / 2;
        int py = (lastH - ph) / 2;
        int colW = (pw - 36) / 2;
        int lx = px + 14;
        int y = py + 44;

        if (hit(mx, my, lx, y, colW, 20)) {
            cfg.enabled = !cfg.enabled;
            cfg.save();
            host.clickSound();
            return true;
        }
        if (hit(mx, my, lx, y + 25, colW, 20)) {
            cfg.fixItems = !cfg.fixItems;
            cfg.save();
            host.clickSound();
            return true;
        }
        if (hit(mx, my, lx, y + 50, colW, 20)) {
            cfg.fixBlocks = !cfg.fixBlocks;
            cfg.save();
            host.clickSound();
            return true;
        }
        for (int i = 0; i < 4; i++) {
            int sy = y + 80 + i * 28;
            if (hit(mx, my, lx, sy, colW, 22)) {
                dragging = i;
                updateSlider(i, mx, lx, colW);
                host.clickSound();
                return true;
            }
        }
        int by = py + ph - 30;
        int bw = (pw - 40) / 3;
        if (hit(mx, my, px + 14, by, bw, 20)) {
            cfg.reset();
            cfg.save();
            host.clickSound();
            return true;
        }
        if (hit(mx, my, px + 20 + bw, by, bw, 20)) {
            cfg.save();
            host.clickSound();
            host.reloadAndClose();
            return true;
        }
        if (hit(mx, my, px + 26 + bw * 2, by, bw, 20)) {
            cfg.save();
            host.clickSound();
            host.close();
            return true;
        }
        return false;
    }

    public boolean mouseDrag(double mx) {
        if (dragging < 0) return false;
        int pw = Math.min(460, lastW - 24);
        int px = (lastW - pw) / 2;
        int colW = (pw - 36) / 2;
        updateSlider(dragging, mx, px + 14, colW);
        return true;
    }

    public void mouseUp() {
        if (dragging >= 0) {
            dragging = -1;
            cfg.save();
        }
    }

    private void updateSlider(int idx, double mx, int x, int w) {
        float t = Config.clamp((float) ((mx - x) / w), 0.0f, 1.0f);
        switch (idx) {
            case 0:
                cfg.itemExpansion = Math.round(t * 50.0f) / 1000.0f;
                break;
            case 1:
                cfg.itemRecess = Math.round(t * 50.0f) / 1000.0f;
                break;
            case 2:
                cfg.blockExpansion = Math.round(t * 20.0f) / 1000.0f;
                break;
            case 3:
                cfg.uvShrinkScale = Math.round(t * 100.0f) / 100.0f;
                break;
            default:
                break;
        }
    }

    private static boolean hit(double mx, double my, int x, int y, int w, int h) {
        return mx >= x && mx < x + w && my >= y && my < y + h;
    }
}

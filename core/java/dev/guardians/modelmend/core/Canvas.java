package dev.guardians.modelmend.core;

/** Minimal 2D GUI drawing surface for the shared settings menu. */
public interface Canvas {
    void fill(int x1, int y1, int x2, int y2, int argb);

    void text(String text, int x, int y, int argb, boolean shadow);

    int textWidth(String text);
}

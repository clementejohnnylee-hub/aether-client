package aether.core;

/**
 * Where a HUD element sits, stored as a fraction of the free space, so a layout made on one
 * screen stays on-screen and keeps its corner on any other size or GUI scale.
 */
public final class HudBox {
    public static final double MIN_SCALE = 0.5, MAX_SCALE = 3.0;
    private final double defX, defY;
    public double fx, fy, scale = 1.0;

    public HudBox(double defX, double defY) {
        this.defX = defX; this.defY = defY; this.fx = defX; this.fy = defY;
    }

    public int x(int screenW, int width) { return (int) Math.round(fx * Math.max(0, screenW - width * scale)); }
    public int y(int screenH, int height) { return (int) Math.round(fy * Math.max(0, screenH - height * scale)); }

    public boolean contains(double px, double py, int screenW, int screenH, int width, int height, int touchSlop) {
        int x = x(screenW, width), y = y(screenH, height);
        return px >= x - touchSlop && px <= x + width * scale + touchSlop
            && py >= y - touchSlop && py <= y + height * scale + touchSlop;
    }

    /** Move so the top-left corner is at (px, py), snapping to edges and centre. */
    public void dragTo(double px, double py, int screenW, int screenH, int width, int height, int snap) {
        fx = axis(px, screenW - width * scale, snap);
        fy = axis(py, screenH - height * scale, snap);
    }

    private static double axis(double pos, double free, int snap) {
        if (free <= 0) return 0;
        if (Math.abs(pos) <= snap) pos = 0;
        else if (Math.abs(pos - free) <= snap) pos = free;
        else if (Math.abs(pos - free / 2) <= snap) pos = free / 2;
        return Math.clamp(pos / free, 0.0, 1.0);
    }

    public void resize(double newScale) {
        if (Double.isFinite(newScale)) scale = Math.clamp(newScale, MIN_SCALE, MAX_SCALE);
    }

    public void reset() { fx = defX; fy = defY; scale = 1.0; }
}

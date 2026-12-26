package dev.guardians.modelmend.core;

/**
 * Pure geometry and UV math for sealing transparent pixel seams in generated 2D item
 * models and baked block quads. Kept free of Minecraft types so it can be unit-tested.
 */
public final class GapMath {
    public static final int DIR_DOWN = 0;
    public static final int DIR_UP = 1;
    public static final int DIR_NORTH = 2;
    public static final int DIR_SOUTH = 3;
    public static final int DIR_WEST = 4;
    public static final int DIR_EAST = 5;

    private static final float MIN_EXTENT = -16.0f;
    private static final float MAX_EXTENT = 32.0f;

    private GapMath() {
    }

    /**
     * Adjusts a generated item side quad's {fromX, fromY, fromZ, toX, toY, toZ} bounds
     * by expanding its two tangent axes and nudging its normal axis slightly inward.
     */
    public static void expandSideElement(float[] bounds, int dir, float expand, float recess) {
        if (bounds == null || bounds.length < 6) return;
        switch (dir) {
            case DIR_UP:
                bounds[0] -= expand;
                bounds[3] += expand;
                bounds[2] -= expand;
                bounds[5] += expand;
                bounds[1] -= recess;
                bounds[4] -= recess;
                break;
            case DIR_DOWN:
                bounds[0] -= expand;
                bounds[3] += expand;
                bounds[2] -= expand;
                bounds[5] += expand;
                bounds[1] += recess;
                bounds[4] += recess;
                break;
            case DIR_WEST:
                bounds[1] -= expand;
                bounds[4] += expand;
                bounds[2] -= expand;
                bounds[5] += expand;
                bounds[0] += recess;
                bounds[3] += recess;
                break;
            case DIR_EAST:
                bounds[1] -= expand;
                bounds[4] += expand;
                bounds[2] -= expand;
                bounds[5] += expand;
                bounds[0] -= recess;
                bounds[3] -= recess;
                break;
            case DIR_NORTH:
                bounds[0] -= expand;
                bounds[3] += expand;
                bounds[1] -= expand;
                bounds[4] += expand;
                bounds[2] += recess;
                bounds[5] += recess;
                break;
            case DIR_SOUTH:
                bounds[0] -= expand;
                bounds[3] += expand;
                bounds[1] -= expand;
                bounds[4] += expand;
                bounds[2] -= recess;
                bounds[5] -= recess;
                break;
            default:
                break;
        }
        clampBounds(bounds);
    }

    /** Subtle outward expansion for block model quads when UV shrink removal is unavailable. */
    public static void expandBlockBounds(float[] bounds, float expand) {
        if (bounds == null || bounds.length < 6 || expand <= 0.0f) return;
        bounds[0] -= expand;
        bounds[1] -= expand;
        bounds[2] -= expand;
        bounds[3] += expand;
        bounds[4] += expand;
        bounds[5] += expand;
        clampBounds(bounds);
    }

    /** Scales vanilla TextureAtlasSprite.uvShrinkRatio() according to config. */
    public static float scaleUvShrink(float vanillaRatio, Config cfg) {
        if (cfg == null || !cfg.activeForBlocks()) return vanillaRatio;
        return vanillaRatio * cfg.uvShrinkScale;
    }

    private static void clampBounds(float[] b) {
        for (int i = 0; i < 6; i++) {
            if (b[i] < MIN_EXTENT) b[i] = MIN_EXTENT;
            else if (b[i] > MAX_EXTENT) b[i] = MAX_EXTENT;
        }
    }
}

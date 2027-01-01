package dev.guardians.modelmend.core;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.nio.charset.StandardCharsets;
import java.util.Properties;

/** Client configuration saved in config/model_mend.properties. */
public final class Config {
    public static final float DEFAULT_ITEM_EXPANSION = 0.008f;
    public static final float DEFAULT_ITEM_RECESS = 0.007f;
    public static final float DEFAULT_BLOCK_EXPANSION = 0.002f;
    public static final float DEFAULT_UV_SHRINK_SCALE = 0.0f;

    public boolean enabled = true;
    public boolean fixItems = true;
    public boolean fixBlocks = true;
    public float itemExpansion = DEFAULT_ITEM_EXPANSION;
    public float itemRecess = DEFAULT_ITEM_RECESS;
    public float blockExpansion = DEFAULT_BLOCK_EXPANSION;
    public float uvShrinkScale = DEFAULT_UV_SHRINK_SCALE;

    private final File file;

    public Config(File file) {
        this.file = file;
    }

    public static Config load(File file) {
        Config cfg = new Config(file);
        if (file == null || !file.isFile()) return cfg;
        Properties p = new Properties();
        try (InputStreamReader r = new InputStreamReader(new FileInputStream(file), StandardCharsets.UTF_8)) {
            p.load(r);
            cfg.enabled = bool(p, "enabled", true);
            cfg.fixItems = bool(p, "fixItems", true);
            cfg.fixBlocks = bool(p, "fixBlocks", true);
            cfg.itemExpansion = clamp(flt(p, "itemExpansion", DEFAULT_ITEM_EXPANSION), 0.0f, 0.05f);
            cfg.itemRecess = clamp(flt(p, "itemRecess", DEFAULT_ITEM_RECESS), 0.0f, 0.05f);
            cfg.blockExpansion = clamp(flt(p, "blockExpansion", DEFAULT_BLOCK_EXPANSION), 0.0f, 0.02f);
            cfg.uvShrinkScale = clamp(flt(p, "uvShrinkScale", DEFAULT_UV_SHRINK_SCALE), 0.0f, 1.0f);
        } catch (IOException | IllegalArgumentException ignored) {
            // Properties.load also rejects malformed Unicode escapes.
        }
        return cfg;
    }

    public void save() {
        if (file == null) return;
        File parent = file.getParentFile();
        if (parent != null && !parent.exists()) parent.mkdirs();
        Properties p = new Properties();
        p.setProperty("enabled", Boolean.toString(enabled));
        p.setProperty("fixItems", Boolean.toString(fixItems));
        p.setProperty("fixBlocks", Boolean.toString(fixBlocks));
        p.setProperty("itemExpansion", fmt(itemExpansion));
        p.setProperty("itemRecess", fmt(itemRecess));
        p.setProperty("blockExpansion", fmt(blockExpansion));
        p.setProperty("uvShrinkScale", fmt(uvShrinkScale));
        try (OutputStreamWriter w = new OutputStreamWriter(new FileOutputStream(file), StandardCharsets.UTF_8)) {
            p.store(w, "Model Mend configuration");
        } catch (IOException ignored) {
            // Non-fatal in read-only test dirs.
        }
    }

    public void reset() {
        enabled = true;
        fixItems = true;
        fixBlocks = true;
        itemExpansion = DEFAULT_ITEM_EXPANSION;
        itemRecess = DEFAULT_ITEM_RECESS;
        blockExpansion = DEFAULT_BLOCK_EXPANSION;
        uvShrinkScale = DEFAULT_UV_SHRINK_SCALE;
    }

    public boolean activeForItems() {
        return enabled && fixItems;
    }

    public boolean activeForBlocks() {
        return enabled && fixBlocks;
    }

    public static float clamp(float v, float min, float max) {
        if (Float.isNaN(v)) return min;
        return v < min ? min : (v > max ? max : v);
    }

    private static boolean bool(Properties p, String k, boolean def) {
        String s = p.getProperty(k);
        return s == null ? def : Boolean.parseBoolean(s.trim());
    }

    private static float flt(Properties p, String k, float def) {
        String s = p.getProperty(k);
        if (s == null) return def;
        try {
            return Float.parseFloat(s.trim());
        } catch (NumberFormatException e) {
            return def;
        }
    }

    private static String fmt(float v) {
        return String.format(java.util.Locale.ROOT, "%.4f", v);
    }
}

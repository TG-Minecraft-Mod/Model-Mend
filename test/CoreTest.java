import dev.guardians.modelmend.core.Config;
import dev.guardians.modelmend.core.GapMath;
import java.io.File;
import java.nio.file.Files;

/** Unit tests for Model Mend core math and config persistence. */
public final class CoreTest {
    public static void main(String[] args) throws Exception {
        testExpandSideUp();
        testExpandSideEast();
        testExpandBlockClamping();
        testUvShrinkScaling();
        testConfigRoundTrip();
        System.out.println("CoreTest PASSED");
    }

    private static void testExpandSideUp() {
        float[] b = {2.0f, 10.0f, 7.5f, 6.0f, 10.0f, 8.5f};
        GapMath.expandSideElement(b, GapMath.DIR_UP, 0.008f, 0.007f);
        near(b[0], 1.992f, "up fromX");
        near(b[3], 6.008f, "up toX");
        near(b[2], 7.492f, "up fromZ");
        near(b[5], 8.508f, "up toZ");
        near(b[1], 9.993f, "up fromY recess");
        near(b[4], 9.993f, "up toY recess");
    }

    private static void testExpandSideEast() {
        float[] b = {12.0f, 4.0f, 7.5f, 12.0f, 8.0f, 8.5f};
        GapMath.expandSideElement(b, GapMath.DIR_EAST, 0.01f, 0.005f);
        near(b[0], 11.995f, "east fromX recess");
        near(b[3], 11.995f, "east toX recess");
        near(b[1], 3.99f, "east fromY");
        near(b[4], 8.01f, "east toY");
    }

    private static void testExpandBlockClamping() {
        float[] b = {-16.0f, 0.0f, 0.0f, 32.0f, 16.0f, 16.0f};
        GapMath.expandBlockBounds(b, 0.005f);
        near(b[0], -16.0f, "clamp min");
        near(b[3], 32.0f, "clamp max");
        near(b[1], -0.005f, "expand min");
        near(b[4], 16.005f, "expand max");
    }

    private static void testUvShrinkScaling() {
        Config cfg = new Config(null);
        near(GapMath.scaleUvShrink(0.015f, cfg), 0.0f, "default zero shrink");
        cfg.uvShrinkScale = 0.5f;
        near(GapMath.scaleUvShrink(0.02f, cfg), 0.01f, "half shrink");
        cfg.fixBlocks = false;
        near(GapMath.scaleUvShrink(0.02f, cfg), 0.02f, "disabled block fix");
    }

    private static void testConfigRoundTrip() throws Exception {
        File tmp = Files.createTempFile("model_mend_test", ".properties").toFile();
        tmp.deleteOnExit();
        Config a = new Config(tmp);
        a.enabled = true;
        a.fixItems = false;
        a.itemExpansion = 0.012f;
        a.uvShrinkScale = 0.25f;
        a.save();

        Config b = Config.load(tmp);
        if (!b.enabled || b.fixItems) throw new AssertionError("bool mismatch");
        near(b.itemExpansion, 0.012f, "itemExpansion");
        near(b.uvShrinkScale, 0.25f, "uvShrinkScale");

        Files.write(tmp.toPath(), "enabled=false\nitemExpansion=\\uZZZZ\n".getBytes("UTF-8"));
        Config fallback = Config.load(tmp);
        if (!fallback.enabled) throw new AssertionError("partial invalid config applied");
        near(fallback.itemExpansion, Config.DEFAULT_ITEM_EXPANSION, "malformed escape");
    }

    private static void near(float actual, float expected, String label) {
        if (Math.abs(actual - expected) > 1e-5f) {
            throw new AssertionError(label + ": expected " + expected + ", got " + actual);
        }
    }
}

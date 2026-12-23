package ykkxz.antiitemframe.core;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class CoreTest {
    @TempDir Path dir;

    @Test void bezPlikuWkladanieJestWylaczone() {
        assertFalse(Settings.load(dir.resolve("brak.properties")).inserting);
    }

    @Test void zapisIOdczyt() throws Exception {
        Path file = dir.resolve("config/mod.properties");
        Settings s = new Settings();
        s.inserting = true;
        s.save(file);
        assertTrue(Settings.load(file).inserting);
        s.inserting = false;
        s.save(file);
        assertFalse(Settings.load(file).inserting);
    }

    @Test void uszkodzonyPlik() throws Exception {
        Path file = dir.resolve("zly.properties");
        Files.writeString(file, "inserting=\\u00zz");
        assertFalse(Settings.load(file).inserting);
        Files.writeString(file, "inserting=moze");
        assertFalse(Settings.load(file).inserting);
    }

    @Test void wyborKoduDlaWersjiGry() {
        String[] expected = {"mc1_21_1", "mc1_21_1", "mc1_21_3", "mc1_21_3", "mc1_21_4", "mc1_21_5",
            "mc1_21_8", "mc1_21_8", "mc1_21_8", "mc1_21_10", "mc1_21_10", "mc1_21_11"};
        for (int patch = 0; patch < expected.length; patch++) assertEquals(expected[patch], GameVersion.module(patch), "1.21." + patch);
        assertTrue(GameVersion.mixins(8).contains("mc1_21_8.KeyMappingAccessor"));
        assertFalse(GameVersion.mixins(9).contains("mc1_21_10.KeyMappingAccessor"));
    }
}

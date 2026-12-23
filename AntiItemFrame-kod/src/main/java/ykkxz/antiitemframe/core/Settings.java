package ykkxz.antiitemframe.core;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

public final class Settings {
    /** Czy przedmioty mozna wkladac do ramek. */
    public boolean inserting = false;

    public static Settings load(Path file) {
        Settings s = new Settings();
        if (!Files.isRegularFile(file)) return s;
        Properties p = new Properties();
        try (Reader in = Files.newBufferedReader(file)) {
            p.load(in);
        } catch (IOException | IllegalArgumentException e) {
            return s;
        }
        s.inserting = "true".equals(p.getProperty("inserting"));
        return s;
    }

    public void save(Path file) throws IOException {
        Properties p = new Properties();
        p.setProperty("inserting", Boolean.toString(inserting));
        Files.createDirectories(file.getParent());
        try (Writer out = Files.newBufferedWriter(file)) {
            p.store(out, "AntiItemFrame");
        }
    }
}

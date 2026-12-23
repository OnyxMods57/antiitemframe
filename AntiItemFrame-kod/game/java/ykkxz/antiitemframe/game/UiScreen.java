package ykkxz.antiitemframe.game;

import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.platform.Window;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import ykkxz.antiitemframe.core.Backdrop;

/**
 * Okno rysowane we wlasnych jednostkach i skalowane o calkowita liczbe pikseli,
 * wiec wyglada tak samo przy kazdym ustawieniu GUI Scale.
 */
abstract class UiScreen extends InputScreen {
    static final int LABEL = 0xFFFFFFFF, SECOND = 0xFFA6A9B2;
    static final int GREEN = 0xFF30D158, RED = 0xFFFF453A;

    record Hit(String key, float x, float y, float w, float h, Runnable action) {
        boolean contains(double px, double py) {
            return px >= x && px < x + w && py >= y && py < y + h;
        }
    }

    private static final ResourceLocation STONE = ResourceLocation.fromNamespaceAndPath("antiitemframe", "tlo");
    private static Object painted;

    private final Screen parent;
    private final Backdrop.Shape shape;
    private final Map<String, Float> motion = new HashMap<>();
    private final long openedAt = System.currentTimeMillis();
    private long lastFrame = openedAt;
    private float frameSeconds;
    final List<Hit> hits = new ArrayList<>();
    final int w, h;
    int scale = 1, originX, originY;
    double mx, my;
    Ui ui;

    UiScreen(String name, Backdrop.Shape shape, Screen parent) {
        super(Component.literal(name));
        this.shape = shape;
        this.w = (int) shape.w();
        this.h = (int) shape.h();
        this.parent = parent;
    }

    abstract void content(GuiGraphics g);

    abstract void save();

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    @Override
    public void onClose() {
        minecraft.setScreen(parent);
    }

    @Override
    public void removed() {
        save();
    }

    @Override
    public void renderBackground(GuiGraphics g, int mouseX, int mouseY, float delta) {
        // W grze bez rozmycia, w menu zwykle tlo.
        if (minecraft.level == null) super.renderBackground(g, mouseX, mouseY, delta);
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float delta) {
        Gfx.background(this, g, mouseX, mouseY, delta);
        Window window = minecraft.getWindow();
        int sw = window.getWidth(), sh = window.getHeight();
        layout(sw, sh);
        double gui = window.getGuiScale();
        mx = (mouseX * gui - originX) / scale;
        my = (mouseY * gui - originY) / scale;
        hits.clear();
        long now = System.currentTimeMillis();
        frameSeconds = Math.clamp((now - lastFrame) / 1000f, 0f, 0.1f);
        lastFrame = now;

        // Okno lekko rosnie i nabiera krycia.
        float open = ease((now - openedAt) / 190f), size = 0.96f + 0.04f * open;
        ui = new Ui(g, scale);
        ui.alpha = open;
        float left = originX + w * scale * (1 - size) / 2, top = originY + h * scale * (1 - size) / 2;
        Gfx.push(g, (float) (left / gui), (float) (top / gui), (float) (size / gui));
        Gfx.above(g, 10);
        ui.shadow(w, h, 8, 0xA0000000);
        stone(g, open);
        content(g);
        Gfx.pop(g);
    }

    private void layout(int sw, int sh) {
        scale = Math.clamp((int) Math.min(sw * 0.67 / 420, sh * 0.72 / 240), 1, Atlas.MAX_SCALE);
        // Na malym ekranie skala 1 bylaby nieczytelna.
        if (scale == 1 && w * 2 <= sw && h * 2 <= sh) scale = 2;
        originX = (sw - w * scale) / 2;
        originY = (sh - h * scale) / 2;
    }

    private void stone(GuiGraphics g, float open) {
        int width = w * scale, height = h * scale;
        Object wanted = List.of(shape, scale);
        if (!wanted.equals(painted)) {
            int[] pixels = Backdrop.paint(shape, scale);
            NativeImage image = new NativeImage(width, height, false);
            for (int i = 0; i < pixels.length; i++) Gfx.pixel(image, i % width, i / width, pixels[i]);
            minecraft.getTextureManager().register(STONE, Textures.create("tlo", image));
            painted = wanted;
        }
        Gfx.image(g, STONE, 0, 0, width, height, 0, 0, width, height, width, height, Math.round(open * 255) << 24 | 0xFFFFFF);
    }

    final void lights() {
        boolean over = hit("zamknij", 5, 4, 38, 14, this::onClose);
        ui.round(8, 8, 7, 7, 3.5f, 0xFFFF5F57);
        ui.round(19, 8, 7, 7, 3.5f, 0xFFFEBC2E);
        ui.round(30, 8, 7, 7, 3.5f, 0xFF28C840);
        if (over) ui.icon("close", 11.5f, 11.5f, 0xB0000000);
    }

    /** Dodaje klikalne pole i mowi, czy kursor jest nad nim. */
    final boolean hit(String key, float x, float y, float w, float h, Runnable action) {
        Hit hit = new Hit(key, x, y, w, h, action);
        hits.add(hit);
        return hit.contains(mx, my);
    }

    /** Jak hit, ale zwraca plynne podswietlenie 0..1. */
    final float glow(String key, float x, float y, float w, float h, Runnable action) {
        return move("nad " + key, hit(key, x, y, w, h, action) ? 1 : 0);
    }

    /** Sam wyglad przelacznika, at to polozenie galki 0..1. */
    final void toggle(float x, float y, float at) {
        ui.round(x, y, 22, 13, 6.5f, mix(0xFF45474E, GREEN, at));
        ui.icon("knob11", x + 6.5f + at * 9, y + 6.5f, LABEL);
    }

    /** Plynne dojscie do celu. Pierwsze wywolanie ustawia wartosc od razu. */
    final float move(String key, float target) {
        float value = motion.getOrDefault(key, target);
        value += (target - value) * (1 - (float) Math.exp(-frameSeconds * 18));
        if (Math.abs(target - value) < 0.005f) value = target;
        motion.put(key, value);
        return value;
    }

    /** Szybki start i miekkie zatrzymanie. */
    static float ease(float t) {
        t = 1 - Math.clamp(t, 0f, 1f);
        return 1 - t * t * t;
    }

    static int mix(int from, int to, float t) {
        int color = 0;
        for (int shift = 0; shift < 32; shift += 8) {
            int a = from >>> shift & 255, b = to >>> shift & 255;
            color |= Math.round(a + (b - a) * Math.clamp(t, 0f, 1f)) << shift;
        }
        return color;
    }

    @Override
    boolean click(double x, double y, int button) {
        if (button != 0) return false;
        double gui = minecraft.getWindow().getGuiScale();
        mx = (x * gui - originX) / scale;
        my = (y * gui - originY) / scale;
        for (Hit hit : hits) {
            if (!hit.contains(mx, my)) continue;
            minecraft.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, 1f));
            hit.action().run();
            // Kolejny klik dopiero po narysowaniu nowej klatki.
            hits.clear();
            return true;
        }
        return false;
    }
}

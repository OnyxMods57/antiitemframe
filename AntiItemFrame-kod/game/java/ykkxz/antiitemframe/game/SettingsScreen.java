package ykkxz.antiitemframe.game;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import ykkxz.antiitemframe.core.Backdrop;
import ykkxz.antiitemframe.core.Settings;
import ykkxz.antiitemframe.game.Atlas.Type;

final class SettingsScreen extends UiScreen {
    private static final int WIDTH = 300, HEIGHT = 162, STAGE = 104, X = 12, W = WIDTH - 24, CARD = 44;
    private static final float CENTER = WIDTH / 2f, MIDDLE = 52;
    private static final ItemStack SWORD = new ItemStack(Items.DIAMOND_SWORD);
    private static final ResourceLocation WOOD = ResourceLocation.withDefaultNamespace("textures/block/birch_planks.png"),
        LEATHER = ResourceLocation.withDefaultNamespace("textures/block/item_frame.png");

    private final Settings s = AntiItemFrame.SETTINGS;

    SettingsScreen(Screen parent) {
        super("AntiItemFrame", new Backdrop.Shape(WIDTH, HEIGHT, 0, STAGE), parent);
    }

    @Override
    void save() {
        AntiItemFrame.saveSettings();
    }

    @Override
    void content(GuiGraphics g) {
        lights();
        ui.icon("logo", 23, 37, LABEL);
        ui.text(Type.STRONG, "AntiItemFrame", 41, 37, LABEL);

        // Miecz wchodzi do ramki albo stoi obok niej.
        float on = move("wkladanie", s.inserting ? 1 : 0);
        ui.rect(CENTER - 35, MIDDLE - 34, 70, 71, 0x50000000);
        part(g, WOOD, 12);
        part(g, LEATHER, 10);
        ui.rect(CENTER - 28, MIDDLE - 28, 56, 1.5f, 0x40000000);
        ui.over(() -> ui.item(SWORD, CENTER - 20 + (1 - on) * 72, MIDDLE - 20, 2.5f));
        Gfx.push(g, 0, 0, 1);
        Gfx.above(g, 800);
        ui.round(CENTER + 25, MIDDLE + 25, 16, 16, 8, mix(RED, GREEN, on));
        ui.outline(CENTER + 25, MIDDLE + 25, 16, 16, 8, Ui.white(0.35f));
        ui.icon(on < 0.5f ? "cross" : "check", CENTER + 33, MIDDLE + 33, LABEL);
        Gfx.pop(g);

        float y = HEIGHT - 12 - CARD;
        float lit = glow("Wkładanie do ramek", X, y, W, CARD, () -> {
            s.inserting = !s.inserting;
            save();
        });
        ui.card(X, y, W, CARD, lit + on * 0.6f);
        ui.text(Type.TEXT, "Wkładanie do ramek", X + 12, y + 15, LABEL);
        ui.text(Type.SMALL, s.inserting ? "Włączone. Przedmioty wchodzą do ramki jak zwykle." : "Wyłączone. Do ramki nie da się nic włożyć.", X + 12, y + 29, SECOND);
        toggle(X + W - 34, y + CARD / 2f - 6.5f, on);
    }

    /** Srodek tekstury bloku, tak jak w ramce wiszacej na scianie. Size to liczba pikseli tekstury. */
    private void part(GuiGraphics g, ResourceLocation texture, int size) {
        int side = Math.round(size * 5.6f * scale), x = Math.round(CENTER * scale) - side / 2, y = Math.round(MIDDLE * scale) - side / 2, from = (16 - size) / 2;
        Gfx.image(g, texture, x, y, side, side, from, from, size, size, 16, 16, Math.round(ui.alpha * 255) << 24 | 0xFFFFFF);
    }
}

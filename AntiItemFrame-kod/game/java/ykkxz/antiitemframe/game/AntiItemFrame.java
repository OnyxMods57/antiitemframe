package ykkxz.antiitemframe.game;

import java.io.IOException;
import java.nio.file.Path;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.Minecraft;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.decoration.ItemFrame;
import net.minecraft.world.entity.player.Player;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import ykkxz.antiitemframe.core.Settings;

public final class AntiItemFrame {
    private static final Logger LOG = LoggerFactory.getLogger("AntiItemFrame");
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("antiitemframe.properties");

    static final Settings SETTINGS = Settings.load(FILE);

    private AntiItemFrame() {}

    public static void tick(Minecraft mc) {
        while (Keys.OPEN.consumeClick()) {
            if (mc.screen == null) mc.setScreen(new SettingsScreen(null));
        }
    }

    /** Pusta ramka i cos w rece: klikniecie wlozyloby przedmiot. Obracanie w pelnej ramce zostaje. */
    public static boolean blocks(Player player, Entity entity, InteractionHand hand) {
        return !SETTINGS.inserting && entity instanceof ItemFrame frame && frame.getItem().isEmpty() && !player.getItemInHand(hand).isEmpty();
    }

    static void saveSettings() {
        try {
            SETTINGS.save(FILE);
        } catch (IOException e) {
            LOG.warn("Nie udalo sie zapisac ustawien", e);
        }
    }
}

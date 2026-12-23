package ykkxz.antiitemframe.game;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraft.resources.ResourceLocation;

public final class Keys {
    public static final KeyMapping OPEN = new KeyMapping(Names.KEY, InputConstants.UNKNOWN.getValue(),
        KeyMapping.Category.register(ResourceLocation.fromNamespaceAndPath("antiitemframe", "main")));

    private Keys() {}
}

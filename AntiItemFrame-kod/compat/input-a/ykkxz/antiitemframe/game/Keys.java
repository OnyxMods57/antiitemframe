package ykkxz.antiitemframe.game;

import com.mojang.blaze3d.platform.InputConstants;
import java.util.Collections;
import java.util.Map;
import net.minecraft.client.KeyMapping;
import ykkxz.antiitemframe.game.mixin.KeyMappingAccessor;

public final class Keys {
    public static final KeyMapping OPEN = create();

    private Keys() {}

    private static KeyMapping create() {
        Map<String, Integer> order = KeyMappingAccessor.antiitemframe$categories();
        order.putIfAbsent(Names.CATEGORY, Collections.max(order.values()) + 1);
        return new KeyMapping(Names.KEY, InputConstants.UNKNOWN.getValue(), Names.CATEGORY);
    }
}

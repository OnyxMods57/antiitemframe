package ykkxz.antiitemframe.game.mixin;

import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ykkxz.antiitemframe.game.AntiItemFrame;

@Mixin(Minecraft.class)
abstract class MinecraftMixin {
    @Inject(method = "tick", at = @At("TAIL"))
    private void antiitemframe$tick(CallbackInfo ci) {
        AntiItemFrame.tick((Minecraft) (Object) this);
    }
}

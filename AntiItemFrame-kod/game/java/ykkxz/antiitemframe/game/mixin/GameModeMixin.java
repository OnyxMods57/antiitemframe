package ykkxz.antiitemframe.game.mixin;

import net.minecraft.client.multiplayer.MultiPlayerGameMode;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.EntityHitResult;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import ykkxz.antiitemframe.game.AntiItemFrame;

/** Klikniecie w ramke nie wychodzi do serwera. PASS, zeby jedzenie i inne przedmioty dzialaly dalej. */
@Mixin(MultiPlayerGameMode.class)
abstract class GameModeMixin {
    @Inject(method = "interact", at = @At("HEAD"), cancellable = true)
    private void antiitemframe$interact(Player player, Entity entity, InteractionHand hand, CallbackInfoReturnable<InteractionResult> cir) {
        if (AntiItemFrame.blocks(player, entity, hand)) cir.setReturnValue(InteractionResult.PASS);
    }

    @Inject(method = "interactAt", at = @At("HEAD"), cancellable = true)
    private void antiitemframe$interactAt(Player player, Entity entity, EntityHitResult hit, InteractionHand hand, CallbackInfoReturnable<InteractionResult> cir) {
        if (AntiItemFrame.blocks(player, entity, hand)) cir.setReturnValue(InteractionResult.PASS);
    }
}

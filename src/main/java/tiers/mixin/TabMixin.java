package tiers.mixin;

import net.minecraft.client.gui.components.PlayerTabOverlay;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import tiers.TierData;

@Mixin(PlayerTabOverlay.class)
public class TabMixin {
    @Inject(method = "getNameForDisplay", at = @At("RETURN"), cancellable = true)
    private void tiers$name(PlayerInfo info, CallbackInfoReturnable<Component> cir) {
        cir.setReturnValue(TierData.decorate(info.getProfile().name(), cir.getReturnValue()));
    }
}

package tiers.mixin;

import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import tiers.TierData;

@Mixin(Player.class)
public class PlayerMixin {
    @Inject(method = "getDisplayName", at = @At("RETURN"), cancellable = true)
    private void tiers$name(CallbackInfoReturnable<Component> cir) {
        Player player = (Player) (Object) this;
        cir.setReturnValue(TierData.decorate(player.getGameProfile().name(), cir.getReturnValue()));
    }
}

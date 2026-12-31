package com.notunanancyowen.exotic.mixin;

import com.notunanancyowen.exotic.ExoticDrops;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Player.class)
public class PlayerMixin {
    @Inject(method = "resetAttackStrengthTicker", at = @At("HEAD"), cancellable = true, require = 0)
    private void temporarilyRemoveAttackCooldown(CallbackInfo ci) {
        Player player = Player.class.cast(this);
        if(player.getMainHandItem().is(ExoticDrops.BLACK_CLEAVER)) player.getCooldowns().addCooldown(ExoticDrops.BLACK_CLEAVER, (int)player.getCurrentItemAttackStrengthDelay() * 2);
        if(player.getMainHandItem().is(ExoticDrops.BLAZE_BOW) && (player.getUseItem().isEmpty() ? player.getCooldowns().isOnCooldown(ExoticDrops.BLAZE_BOW) : player.getUseItem().is(ExoticDrops.BLAZE_BOW))) ci.cancel();
    }
}

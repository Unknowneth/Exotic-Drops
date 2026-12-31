package com.notunanancyowen.exotic.mixin;

import com.notunanancyowen.exotic.ExoticDrops;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(PlayerRenderer.class)
public abstract class PlayerRendererMixin {
    @Inject(method = "getArmPose", at = @At("TAIL"), cancellable = true)
    private static void fixAnimationsForCertainExotics(AbstractClientPlayer abstractClientPlayer, InteractionHand interactionHand, CallbackInfoReturnable<HumanoidModel.ArmPose> cir) {
        if(!abstractClientPlayer.swinging && abstractClientPlayer.isHolding(ExoticDrops.REDSTONE_AUTO_CROSSBOW) && ProjectileUtil.getWeaponHoldingHand(abstractClientPlayer, ExoticDrops.REDSTONE_AUTO_CROSSBOW) == interactionHand) cir.setReturnValue(HumanoidModel.ArmPose.CROSSBOW_HOLD);
        if(abstractClientPlayer.isHolding(ExoticDrops.BLAZE_BOW) && abstractClientPlayer.getCooldowns().isOnCooldown(ExoticDrops.BLAZE_BOW) && ProjectileUtil.getWeaponHoldingHand(abstractClientPlayer, ExoticDrops.BLAZE_BOW) == interactionHand) cir.setReturnValue(HumanoidModel.ArmPose.BOW_AND_ARROW);
    }
}

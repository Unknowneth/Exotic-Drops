package com.notunanancyowen.exotic.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.notunanancyowen.exotic.ExoticDrops;
import com.notunanancyowen.exotic.items.BlazeBowItem;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.ItemInHandRenderer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(ItemInHandRenderer.class)
public class ItemInHandRendererMixin {
    @WrapOperation(method = "renderArmWithItem", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/player/AbstractClientPlayer;isUsingItem()Z", ordinal = 1))
    private boolean fakeUsingItem(AbstractClientPlayer instance, Operation<Boolean> original) {
        return original.call(instance) || (instance.isHolding(ExoticDrops.BLAZE_BOW) && instance.getCooldowns().isOnCooldown(ExoticDrops.BLAZE_BOW));
    }
    @WrapOperation(method = "renderArmWithItem", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/player/AbstractClientPlayer;getUseItemRemainingTicks()I", ordinal = 1))
    private int fakeUseTime1(AbstractClientPlayer instance, Operation<Integer> original) {
        if(instance.isHolding(ExoticDrops.BLAZE_BOW) && instance.getCooldowns().isOnCooldown(ExoticDrops.BLAZE_BOW)) return 71980 - (int)(instance.getCooldowns().getCooldownPercent(ExoticDrops.BLAZE_BOW, 0F) * BlazeBowItem.getCooldown());
        return original.call(instance);
    }
    @WrapOperation(method = "renderArmWithItem", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/player/AbstractClientPlayer;getUseItemRemainingTicks()I", ordinal = 2))
    private int fakeUseTime2(AbstractClientPlayer instance, Operation<Integer> original) {
        return fakeUseTime1(instance, original);
    }
    @WrapOperation(method = "renderArmWithItem", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/player/AbstractClientPlayer;getUsedItemHand()Lnet/minecraft/world/InteractionHand;", ordinal = 1))
    private InteractionHand fakeUseHand(AbstractClientPlayer instance, Operation<InteractionHand> original) {
        if(instance.isHolding(ExoticDrops.BLAZE_BOW) && instance.getCooldowns().isOnCooldown(ExoticDrops.BLAZE_BOW)) return ProjectileUtil.getWeaponHoldingHand(instance, ExoticDrops.BLAZE_BOW);
        return original.call(instance);
    }
}

package com.notunanancyowen.exotic.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mojang.blaze3d.systems.RenderSystem;
import com.notunanancyowen.exotic.ExoticDrops;
import com.notunanancyowen.exotic.items.RocketBootsItem;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Gui.class)
public class GuiMixin {
    @Shadow @Final private Minecraft minecraft;
    @Inject(method = "renderExperienceBar", at = @At("HEAD"), require = 0, cancellable = true)
    private void renderRocketBootsBar(GuiGraphics guiGraphics, int i, CallbackInfo ci) {
        if(this.minecraft.player == null) return;
        ItemStack boots = this.minecraft.player.getItemBySlot(EquipmentSlot.FEET);
        if(boots.getItem() instanceof RocketBootsItem b && (b.getHeat(this.minecraft.player) > 0 || this.minecraft.player.getCooldowns().isOnCooldown(b))) {
            this.minecraft.getProfiler().push("rocketBootsBar");
            float f = this.minecraft.player.getCooldowns().isOnCooldown(b) ? this.minecraft.player.getCooldowns().getCooldownPercent(b, 0F) : b.getClientHeat(this.minecraft.player, Minecraft.getInstance().getTimer().getGameTimeDeltaPartialTick(!Minecraft.getInstance().isPaused())) * 0.01F;
            int k = (int)(f * 183.0F);
            int l = guiGraphics.guiHeight() - 32 + 3;
            RenderSystem.enableBlend();
            guiGraphics.blitSprite(b.guiBackgroundSprite(), i, l, 182, 5);
            if(k > 0) guiGraphics.blitSprite(this.minecraft.player.getCooldowns().isOnCooldown(b) ? b.guiCooldownSprite() : b.guiProgressSprite(), 182, 5, 0, 0, i, l, k, 5);
            RenderSystem.disableBlend();
            this.minecraft.getProfiler().pop();
            ci.cancel();
        }
    }
    @WrapOperation(method = "renderCrosshair", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/player/LocalPlayer;getAttackStrengthScale(F)F"), require = 0)
    private float doubledAttackCooldown(LocalPlayer instance, float v, Operation<Float> original) {
        float result = original.call(instance, v);
        if(instance.getMainHandItem().is(ExoticDrops.BLACK_CLEAVER) && instance.getCooldowns().isOnCooldown(ExoticDrops.BLACK_CLEAVER)) result /= 2F;
        return result;
    }
    @ModifyExpressionValue(method = "renderCrosshair", at = @At(value = "CONSTANT", args = "floatValue=17F"), require = 0)
    private float temporarilyChangeCooldownMeterProgress(float constant) {
        if(this.minecraft.player != null && this.minecraft.player.getMainHandItem().is(ExoticDrops.BLACK_CLEAVER) && this.minecraft.player.getCooldowns().isOnCooldown(ExoticDrops.BLACK_CLEAVER)) constant *= 2F;
        return constant;
    }
    @Inject(method = "renderCrosshair", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/GuiGraphics;blitSprite(Lnet/minecraft/resources/ResourceLocation;IIIIIIII)V", shift = At.Shift.AFTER), require = 0)
    private void secondAttackCooldown(GuiGraphics guiGraphics, DeltaTracker deltaTracker, CallbackInfo ci) {
        if(this.minecraft.player != null && this.minecraft.player.getMainHandItem().is(ExoticDrops.BLACK_CLEAVER) && this.minecraft.player.getCooldowns().isOnCooldown(ExoticDrops.BLACK_CLEAVER)) guiGraphics.blitSprite(ExoticDrops.SECOND_ATTACK_COOLDOWN_PROGRESS_ID, 16, 4, 0, 0, guiGraphics.guiWidth() / 2 - 8, guiGraphics.guiHeight() / 2 - 7 + 16, (int)((1F - this.minecraft.player.getCooldowns().getCooldownPercent(ExoticDrops.BLACK_CLEAVER, deltaTracker.getGameTimeDeltaPartialTick(!this.minecraft.isPaused())) * 2F) * 17F), 4);
    }
}

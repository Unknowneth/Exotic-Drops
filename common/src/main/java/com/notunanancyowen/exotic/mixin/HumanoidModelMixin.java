package com.notunanancyowen.exotic.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Share;
import com.llamalad7.mixinextras.sugar.ref.LocalFloatRef;
import com.notunanancyowen.exotic.items.RocketBootsItem;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(HumanoidModel.class)
public class HumanoidModelMixin {
    @Inject(method = "setupAnim(Lnet/minecraft/world/entity/LivingEntity;FFFFF)V", at = @At("HEAD"), require = 0)
    private void suppressLegsOnRocketBoots(LivingEntity livingEntity, float f, float g, float h, float i, float j, CallbackInfo ci, @Share("limbSwing") LocalFloatRef limbSwing) {
        if(livingEntity.getItemBySlot(EquipmentSlot.FEET).getItem() instanceof RocketBootsItem b) {
            int flyTime = b.getFlyTime(livingEntity);
            float flightTime = 1F - flyTime * 0.25F;
            if(flightTime < 0F) flightTime = 0F;
            limbSwing.set(flyTime == 0 ? 1F : flightTime);
        }
        else limbSwing.set(1F);
    }
    @WrapOperation(method = "setupAnim(Lnet/minecraft/world/entity/LivingEntity;FFFFF)V", at = @At(value = "INVOKE", target = "Lnet/minecraft/util/Mth;cos(F)F"), require = 0)
    private float suppressLegAnimations(float f, Operation<Float> original, @Share("limbSwing") LocalFloatRef limbSwing) {
        float result = original.call(f);
        result *= limbSwing.get();
        return result;
    }
}

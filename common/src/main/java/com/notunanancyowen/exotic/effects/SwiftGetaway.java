package com.notunanancyowen.exotic.effects;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.LivingEntity;

public class SwiftGetaway extends MobEffect {
    public SwiftGetaway(MobEffectCategory mobEffectCategory, int i) {
        super(mobEffectCategory, i, ParticleTypes.SMALL_GUST);
    }
    @Override public boolean applyEffectTick(LivingEntity livingEntity, int i) {
        if(!livingEntity.onGround() && !livingEntity.isInLiquid()) livingEntity.setDeltaMovement(livingEntity.getDeltaMovement().multiply(1.0 / 0.91, 1.0, 1.0 / 0.91));
        boolean isNotFalling = livingEntity.fallDistance <= (i + 1) * 3F;
        if(!isNotFalling) livingEntity.fallDistance = 0F;
        return isNotFalling;
    }
    @Override public boolean shouldApplyEffectTickThisTick(int i, int j) {
        return true;
    }
}

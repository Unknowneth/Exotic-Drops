package com.notunanancyowen.exotic.effects;

import com.notunanancyowen.exotic.ExoticDrops;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.LivingEntity;

public class PhantomSpearBuff extends MobEffect {
    public PhantomSpearBuff(MobEffectCategory mobEffectCategory, int i) {
        super(mobEffectCategory, i, ParticleTypes.MYCELIUM);
    }
    @Override public boolean applyEffectTick(LivingEntity livingEntity, int i) {
        return ExoticDrops.PHANTOM_SPEAR != null && livingEntity.isHolding(ExoticDrops.PHANTOM_SPEAR);
    }
    @Override public boolean shouldApplyEffectTickThisTick(int i, int j) {
        return true;
    }
}

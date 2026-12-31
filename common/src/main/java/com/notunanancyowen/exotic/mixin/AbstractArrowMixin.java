package com.notunanancyowen.exotic.mixin;

import com.llamalad7.mixinextras.sugar.Share;
import com.llamalad7.mixinextras.sugar.ref.LocalBooleanRef;
import com.notunanancyowen.exotic.ExoticDrops;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.SimpleExplosionDamageCalculator;
import net.minecraft.world.phys.EntityHitResult;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Optional;
import java.util.function.Function;

@Mixin(AbstractArrow.class)
public abstract class AbstractArrowMixin {
    @Inject(method = "onHitEntity", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/projectile/AbstractArrow;getWeaponItem()Lnet/minecraft/world/item/ItemStack;", shift = At.Shift.AFTER))
    private void removeIFrames(EntityHitResult entityHitResult, CallbackInfo ci, @Share("wasActuallyPreviouslyHit") LocalBooleanRef bl) {
        var weapon = AbstractArrow.class.cast(this).getWeaponItem();
        if(weapon != null && entityHitResult.getEntity() instanceof LivingEntity l && l.getLastDamageSource() != null && l.getLastDamageSource().getDirectEntity() instanceof AbstractArrow a && a.getWeaponItem() != null) {
            if(weapon.is(ExoticDrops.BLAZE_BOW) && a.getWeaponItem().is(ExoticDrops.BLAZE_BOW)) l.invulnerableTime -= 10;
            if(ExoticDrops.WIND_SONG != null && weapon.is(ExoticDrops.WIND_SONG) && a.getWeaponItem().is(ExoticDrops.WIND_SONG)) bl.set(true);
        }
    }
    @Inject(method = "onHitEntity", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/Entity;hurt(Lnet/minecraft/world/damagesource/DamageSource;F)Z", shift = At.Shift.AFTER))
    private void explode(EntityHitResult entityHitResult, CallbackInfo ci, @Share("wasActuallyPreviouslyHit") LocalBooleanRef bl) {
        if(ExoticDrops.WIND_SONG == null || !bl.get()) return;
        AbstractArrow me = AbstractArrow.class.cast(this);
        if(entityHitResult.getEntity() instanceof LivingEntity l) {
            l.invulnerableTime -= 10;
            me.level().explode(me, me.damageSources().windCharge(me.getOwner(), me.getOwner() instanceof LivingEntity o ? o : null), new SimpleExplosionDamageCalculator(true, true, Optional.empty(), BuiltInRegistries.BLOCK.getTag(BlockTags.BLOCKS_WIND_CHARGE_EXPLOSIONS).map(Function.identity())), l.getX(), me.getY(), l.getZ(), 1.2F, false, Level.ExplosionInteraction.TRIGGER, ParticleTypes.GUST_EMITTER_SMALL, ParticleTypes.GUST_EMITTER_LARGE, SoundEvents.WIND_CHARGE_BURST);
        }
    }
}

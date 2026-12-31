package com.notunanancyowen.exotic.mixin;

import com.notunanancyowen.exotic.ExoticDrops;
import com.notunanancyowen.exotic.items.BlazeBowItem;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.goal.RangedBowAttackGoal;
import net.minecraft.world.entity.monster.RangedAttackMob;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.item.BowItem;
import net.minecraft.world.item.component.CustomData;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(RangedBowAttackGoal.class)
public class RangedBowAttackGoalMixin {
    @Shadow private int attackTime;
    @Unique private int exotic_drops$blazeBowTimer;
    @Inject(method = "tick", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/monster/RangedAttackMob;performRangedAttack(Lnet/minecraft/world/entity/LivingEntity;F)V"))
    private void repeatRangedAttack(CallbackInfo ci) {
        try {
            var m = RangedBowAttackGoal.class.getDeclaredFields()[0];
            m.setAccessible(true);
            if(m.get(RangedBowAttackGoal.class.cast(this)) instanceof Mob mob) {
                if(mob.isHolding(ExoticDrops.BLAZE_BOW)) exotic_drops$blazeBowTimer = BlazeBowItem.getCooldown() + 1;
            }
        }
        catch (Throwable ignore) {
        }
    }
    @Inject(method = "tick", at = @At("TAIL"))
    private void handleBlazeBow(CallbackInfo ci) {
        if(exotic_drops$blazeBowTimer > 0) {
            attackTime++;
            exotic_drops$blazeBowTimer--;
            try {
                var m = RangedBowAttackGoal.class.getDeclaredFields()[0];
                m.setAccessible(true);
                if(m.get(RangedBowAttackGoal.class.cast(this)) instanceof Mob mob) {
                    if(exotic_drops$blazeBowTimer == BlazeBowItem.getCooldown() / 2 + 1 || exotic_drops$blazeBowTimer == 0) if(mob.isHolding(ExoticDrops.BLAZE_BOW) && mob.getTarget() instanceof LivingEntity target && mob instanceof RangedAttackMob r) r.performRangedAttack(target, BowItem.getPowerForTime(20));
                    else exotic_drops$blazeBowTimer = 0;
                    var item = mob.getItemInHand(ProjectileUtil.getWeaponHoldingHand(mob, ExoticDrops.BLAZE_BOW));
                    CompoundTag compoundTag = item.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag();
                    if(exotic_drops$blazeBowTimer > 0) compoundTag.putInt("cooldown", exotic_drops$blazeBowTimer);
                    else compoundTag.remove("cooldown");
                    item.set(DataComponents.CUSTOM_DATA, CustomData.of(compoundTag));
                }
            }
            catch (Throwable ignore) {
            }
        }
    }
    @Inject(method = "stop", at = @At("TAIL"))
    private void resetBlazeBowOnStop(CallbackInfo ci) {
        if(exotic_drops$blazeBowTimer > 0) {
            exotic_drops$blazeBowTimer = 1;
            handleBlazeBow(ci);
            attackTime--;
        }
    }
    @Inject(method = "start", at = @At("TAIL"))
    private void resetBlazeBowOnStart(CallbackInfo ci) {
        resetBlazeBowOnStop(ci);
    }
}

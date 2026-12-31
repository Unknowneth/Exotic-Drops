package com.notunanancyowen.exotic.entities;


import com.notunanancyowen.exotic.ExoticDrops;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.entity.projectile.ThrowableItemProjectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;
import org.apache.commons.lang3.mutable.MutableFloat;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class WitheringEdgeEntity extends ThrowableItemProjectile {
    public WitheringEdgeEntity(EntityType<? extends ThrowableItemProjectile> entityType, Level level) {
        super(ExoticDrops.WITHERING_EDGE, level);
        setNoGravity(true);
    }
    public WitheringEdgeEntity(double d, double e, double f, Vec3 vec3, Level level, @Nullable LivingEntity owner, @Nullable ItemStack stack) {
        super(ExoticDrops.WITHERING_EDGE, d, e, f, level);
        setNoGravity(true);
        setDeltaMovement(vec3);
        if(stack != null) {
            ItemStack weapon = stack.copy();
            CompoundTag compoundTag = weapon.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag();
            compoundTag.putBoolean("projectile", true);
            weapon.set(DataComponents.CUSTOM_DATA, CustomData.of(compoundTag));
            setItem(weapon);
        }
        if(owner != null) setOwner(owner);
    }
    @Override public void tick() {
        super.tick();
        if(level() instanceof ServerLevel serverLevel && tickCount < 12) for(int i = 0; i < (tickCount < 5 ? 3 : 2); i++){
            double size = getRandom().nextDouble() * 2 - 1;
            size *= Math.min(2F, tickCount / 3F);
            if(tickCount > 10) size *= 1F - (tickCount - 10) * 0.2F;
            serverLevel.sendParticles(ParticleTypes.SMOKE, getX() + Math.cos(getYRot() * Math.PI / 180d) * size, getY(), getZ() + Math.sin(getYRot() * Math.PI / 180d) * size, 1, 0, 0, 0, 0);
        }
        if(tickCount > 10) setDeltaMovement(getDeltaMovement().scale(0.9));
        if(tickCount > 15) discard();
    }
    @Override protected void onHitEntity(EntityHitResult entityHitResult) {
        if(entityHitResult.getEntity() instanceof Entity victim && getOwner() instanceof LivingEntity livingEntity && level() instanceof ServerLevel serverLevel) {
            var damageSource = getOwner() instanceof Player player ? damageSources().playerAttack(player) : damageSources().mobAttack(livingEntity);
            MutableFloat damage = new MutableFloat(livingEntity.getAttributeValue(Attributes.ATTACK_DAMAGE));
            MutableFloat knockback = new MutableFloat(livingEntity.getAttributeValue(Attributes.ATTACK_KNOCKBACK));
            getItem().getOrDefault(DataComponents.ATTRIBUTE_MODIFIERS, ItemAttributeModifiers.EMPTY).modifiers().forEach(e -> {
                if(e.attribute().is(Attributes.ATTACK_DAMAGE)) damage.add(e.modifier().amount());
                if(e.attribute().is(Attributes.ATTACK_KNOCKBACK)) knockback.add(e.modifier().amount());
            });
            damage.setValue(EnchantmentHelper.modifyDamage(serverLevel, getItem(), victim, damageSource, damage.getValue() * 2F));
            knockback.setValue(EnchantmentHelper.modifyKnockback(serverLevel, getItem(), victim, damageSource, knockback.getValue()));
            if(victim.hurt(damageSource, damage.getValue())) {
                EnchantmentHelper.doPostAttackEffects(serverLevel, victim, damageSource);
                if(victim instanceof LivingEntity target) {
                    target.addEffect(new MobEffectInstance(MobEffects.WITHER, 100));
                    target.knockback(knockback.getValue(), getDeltaMovement().x(), getDeltaMovement().z());
                }
            }
        }
    }
    @Override public void updateRotation() {
        //built in rotation fix, solely so particles spawn correctly
        if(!level().isClientSide() || tickCount < 2) {
            setDeltaMovement(getDeltaMovement().multiply(-1, 1, -1));
            ProjectileUtil.rotateTowardsMovement(this, tickCount < 2 ? 1.0F : 0.7F);
            setDeltaMovement(getDeltaMovement().multiply(-1, 1, -1));
        }
    }
    @Override @NotNull protected Item getDefaultItem() {
        return ExoticDrops.BLACK_CLEAVER;
    }
}

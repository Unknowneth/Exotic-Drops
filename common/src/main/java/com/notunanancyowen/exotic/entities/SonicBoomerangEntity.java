package com.notunanancyowen.exotic.entities;

import com.notunanancyowen.exotic.ExoticDrops;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundTakeItemEntityPacket;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.entity.projectile.ThrowableItemProjectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;
import org.apache.commons.lang3.mutable.MutableBoolean;
import org.apache.commons.lang3.mutable.MutableDouble;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.joml.Quaternionf;
import org.joml.Vector3f;

import java.util.Optional;
import java.util.UUID;

public class SonicBoomerangEntity extends ThrowableItemProjectile {
    private final static EntityDataAccessor<Boolean> HAND = SynchedEntityData.defineId(SonicBoomerangEntity.class, EntityDataSerializers.BOOLEAN);
    private final static EntityDataAccessor<Boolean> RETURNING = SynchedEntityData.defineId(SonicBoomerangEntity.class, EntityDataSerializers.BOOLEAN);
    private final static EntityDataAccessor<Optional<UUID>> TARGET = SynchedEntityData.defineId(SonicBoomerangEntity.class, EntityDataSerializers.OPTIONAL_UUID);
    public SonicBoomerangEntity(EntityType<? extends SonicBoomerangEntity> entityType, Level level) {
        super(entityType, level);
    }
    public SonicBoomerangEntity(Level level, LivingEntity livingEntity) {
        super(ExoticDrops.SONIC_BOOMERANG_ENTITY, livingEntity, level);
        setNoGravity(true);
    }
    public SonicBoomerangEntity(Level level, double d, double e, double f) {
        super(ExoticDrops.SONIC_BOOMERANG_ENTITY, d, e, f, level);
        setNoGravity(true);
    }
    @Override protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(HAND, false);
        builder.define(RETURNING, false);
        builder.define(TARGET, Optional.empty());
    }
    public void saveHandSlot(InteractionHand hand) {
        getEntityData().set(HAND, hand == InteractionHand.OFF_HAND);
    }
    public int getSpinDirection() {
        int result = getEntityData().get(HAND) ? 1 : -1;
        if(getOwner() != null && getOwner() instanceof LivingEntity owner && owner.getMainArm() == HumanoidArm.LEFT) return -result;
        return result;
    }
    @Override public void readAdditionalSaveData(CompoundTag compoundTag) {
        super.readAdditionalSaveData(compoundTag);
        getEntityData().set(RETURNING, compoundTag.contains("returning") && compoundTag.getBoolean("returning"));
        getEntityData().set(HAND, compoundTag.contains("thrownFromOffhand") && compoundTag.getBoolean("thrownFromOffhand"));
        getEntityData().set(TARGET, compoundTag.contains("ricochetTarget") ? Optional.of(compoundTag.getUUID("ricochetTarget")) : Optional.empty());
    }
    @Override public void addAdditionalSaveData(CompoundTag compoundTag) {
        super.addAdditionalSaveData(compoundTag);
        compoundTag.putBoolean("returning", getEntityData().get(RETURNING));
        compoundTag.putBoolean("thrownFromOffhand", getEntityData().get(HAND));
        getEntityData().get(TARGET).ifPresent(uuid -> compoundTag.putUUID("ricochetTarget", uuid));
    }
    @Override public void tick() {
        super.tick();
        if(level() instanceof ServerLevel server) {
            boolean returning = getEntityData().get(RETURNING);
            double speed = getDeltaMovement().length();
            if(getOwner() instanceof Player player && (!player.getCooldowns().isOnCooldown(getItem().getItem()) || returning)) {
                setDeltaMovement(player.getEyePosition().subtract(0, 0.2, 0).subtract(position()).normalize().scale(speed));
                getEntityData().set(RETURNING, returning = true);
                hasImpulse = true;
            }
            if(!returning) getEntityData().get(TARGET).ifPresent(uuid -> {
                double maxDist = 32d;
                var targets = server.getEntities(this, getBoundingBox().inflate(maxDist), e -> e.getUUID().compareTo(uuid) == 0 && distanceToSqr(e) < maxDist * maxDist);
                if(!targets.isEmpty()) {
                    var target = targets.getFirst();
                    setDeltaMovement(target.position().add(0, Math.clamp(getY(), target.getY(), target.getY(1)) - target.getY(), 0).subtract(position()).normalize().scale(speed));
                    hasImpulse = true;
                }
            });
            else if(getOwner() instanceof Player player) server.getEntities(EntityType.EXPERIENCE_ORB, getBoundingBox().inflate(0.5, 0.7, 0.5), e -> e.getBoundingBox().intersects(getBoundingBox().inflate(0.5, 0.7, 0.5))).forEach(e -> {
                server.getChunkSource().broadcast(e, new ClientboundTakeItemEntityPacket(e.getId(), player.getId(), 1));
                if(ExoticDrops.getCatalystProgress(getItem()) >= 0) ExoticDrops.progressCatalyst(getItem(), e.getValue());
                e.playerTouch(player);
            });
            long roundedSpeed = Math.round(speed) - 1;
            for(int i = 0; i < roundedSpeed; i++) {
                float lerpAmount = i / (float)roundedSpeed;
                Vec3 vec3 = getUpVector(1.0F);
                Quaternionf quaternionf = (new Quaternionf()).setAngleAxis(Math.PI / (returning ? -2 : 2) + getRotationAmount(lerpAmount) * getSpinDirection() / 180F * Math.PI, vec3.x(), vec3.y(), vec3.z());
                Vec3 vec32 = getViewVector(1.0F);
                Vector3f vector3f = vec32.toVector3f().rotate(quaternionf).mul(0.5F * -getSpinDirection());
                Vec3 vec33 = getPosition(lerpAmount);
                server.sendParticles(ParticleTypes.SCULK_CHARGE_POP, vec33.x() + vector3f.x(), vec33.y() + vector3f.y(), vec33.z() + vector3f.z(), 1, 0, 0, 0, 0);
            }
            if((!returning && tickCount < 3) || tickCount % 2 == 0) server.playSound(null, blockPosition(), ExoticDrops.SONIC_BOOMERANG_THROW, getOwner() == null ? getSoundSource() : getOwner().getSoundSource());
        }
    }
    public float getRotationAmount(float tickDelta) {
        return (tickCount % 6F + tickDelta) * 60F;
    }
    @Override public void updateRotation() {
        //built in rotation fix, solely so particles spawn correctly
        if(!level().isClientSide() || tickCount < 2) if(getEntityData().get(RETURNING)) {
            setDeltaMovement(getDeltaMovement().multiply(1, -1, 1));
            ProjectileUtil.rotateTowardsMovement(this, tickCount < 2 ? 1.0F : 0.7F);
            setDeltaMovement(getDeltaMovement().multiply(1, -1, 1));
        }
        else {
            setDeltaMovement(getDeltaMovement().multiply(-1, 1, -1));
            ProjectileUtil.rotateTowardsMovement(this, tickCount < 2 ? 1.0F : 0.7F);
            setDeltaMovement(getDeltaMovement().multiply(-1, 1, -1));
        }
    }
    @Override protected void onHitBlock(BlockHitResult blockHitResult) {
        super.onHitBlock(blockHitResult);
        getEntityData().set(RETURNING, true);
        if(getOwner() instanceof Player player) setDeltaMovement(player.getEyePosition().subtract(0, 0.2, 0).subtract(position()).normalize().scale(getDeltaMovement().length()));
    }
    @SuppressWarnings("unchecked")
    @Override protected void onHitEntity(EntityHitResult entityHitResult) {
        float damageDealt = 7F;
        var damageSource = damageSources().mobProjectile(this, getOwner() instanceof LivingEntity l ? l : null);
        if(ExoticDrops.ExtraBowsMod && BuiltInRegistries.DATA_COMPONENT_TYPE.containsKey(ResourceLocation.fromNamespaceAndPath("bows", "ranged_damage"))) damageDealt = getItem().getOrDefault((DataComponentType<Float>)(BuiltInRegistries.DATA_COMPONENT_TYPE.get(ResourceLocation.fromNamespaceAndPath("bows", "ranged_damage"))), damageDealt);
        if(entityHitResult != null) {
            var hitEntity = entityHitResult.getEntity();
            if(getOwner() != null && hitEntity.getId() == getOwner().getId()) return;
            if(level() instanceof ServerLevel server) {
                damageDealt = EnchantmentHelper.modifyDamage(server, getItem(), hitEntity, damageSource, damageDealt);
                if(hitEntity.hurt(damageSource, damageDealt)) {
                    server.sendParticles(ParticleTypes.SONIC_BOOM, hitEntity.getX(), Math.clamp(getY(), hitEntity.getY(), hitEntity.getY(1d)), hitEntity.getZ(), 1, 0d, 0d, 0d, 0d);
                    server.playSound(null, blockPosition(), ExoticDrops.SONIC_BOOMERANG_HIT, getOwner() == null ? getSoundSource() : getOwner().getSoundSource());
                    double maxDist = 8d * getDeltaMovement().length();
                    MutableDouble md = new MutableDouble(maxDist * (getOwner() instanceof Player player ? player.getCooldowns().getCooldownPercent(getItem().getItem(), 0F) : 1F));
                    MutableDouble nd = new MutableDouble(maxDist);
                    MutableDouble mx = new MutableDouble(getOwner() != null ? getOwner().getX() : hitEntity.getX());
                    MutableDouble my = new MutableDouble(getOwner() != null ? getOwner().getEyeY() - 0.2 : hitEntity.getY());
                    MutableDouble mz = new MutableDouble(getOwner() != null ? getOwner().getZ() : hitEntity.getZ());
                    MutableBoolean returning = new MutableBoolean(true);
                    server.getEntities(hitEntity, getBoundingBox().inflate(md.doubleValue()), e -> validTarget(e) && distanceToSqr(this) < md.doubleValue() * md.doubleValue()).forEach(e -> {
                        double dist = distanceToSqr(e);
                        if(dist < nd.doubleValue() * nd.doubleValue()) {
                            nd.setValue(dist);
                            mx.setValue(e.getX());
                            my.setValue(Math.clamp(getY(), e.getY(), e.getY(1d)));
                            mz.setValue(e.getZ());
                            returning.setFalse();
                            getEntityData().set(TARGET, Optional.of(e.getUUID()));
                        }
                    });
                    getEntityData().set(RETURNING, returning.booleanValue());
                    setDeltaMovement(position().subtract(mx.doubleValue(), my.doubleValue(), mz.doubleValue()).normalize().reverse().scale(getDeltaMovement().length()));
                    hasImpulse = true;
                    EnchantmentHelper.doPostAttackEffectsWithItemSource(server, hitEntity, damageSource, getItem());
                }
            }
        }
    }
    public boolean validTarget(Entity entity) {
        return entity instanceof LivingEntity l && l.invulnerableTime <= 10 && (getOwner() == null || getOwner().getId() != entity.getId()) && (getOwner() == null || (!(entity instanceof OwnableEntity o) || o.getOwner() == null || o.getOwner().getId() != getOwner().getId())) && (getOwner() == null || (getOwner() instanceof Player player && player.isCreative()) || (l instanceof Mob m && m.getTarget() instanceof LivingEntity t && (t.getId() == getOwner().getId() || (t instanceof OwnableEntity o && o.getOwner() != null && getOwner().getId() == t.getId()) || (t.getTeam() != null && t.getTeam().isAlliedTo(getOwner().getTeam())))));
    }
    @Override protected double getDefaultGravity() {
        return 0F;
    }
    @Override public void playerTouch(Player player) {
        if(getEntityData().get(RETURNING) && level() instanceof ServerLevel server) {
            boolean fromOffhand = getEntityData().get(HAND);
            if(fromOffhand && player.getOffhandItem().isEmpty()) player.setItemSlot(EquipmentSlot.OFFHAND, getItem());
            else if(!fromOffhand && player.getMainHandItem().isEmpty()) player.setItemSlot(EquipmentSlot.MAINHAND, getItem());
            else if(!player.addItem(getItem()) && player.drop(getItem(), true) instanceof ItemEntity i) level().addFreshEntity(i);
            server.getChunkSource().broadcast(this, new ClientboundTakeItemEntityPacket(getId(), player.getId(), 1));
            if(player.isHolding(getItem().getItem())) player.swing(fromOffhand ? InteractionHand.OFF_HAND : InteractionHand.MAIN_HAND, true);
            discard();
        }
    }
    @Override @Nullable public ItemStack getWeaponItem() {
        return getItem();
    }
    @Override @NotNull protected Item getDefaultItem() {
        return ExoticDrops.SONIC_BOOMERANG_ITEM;
    }
}

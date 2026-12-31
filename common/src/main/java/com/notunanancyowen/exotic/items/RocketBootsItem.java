package com.notunanancyowen.exotic.items;

import com.notunanancyowen.exotic.ExoticDrops;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.DispenserBlock;
import net.minecraft.world.phys.Vec3;

import java.util.HashMap;
import java.util.List;

public class RocketBootsItem extends ArmorItem {
    protected static final ResourceLocation ROCKET_BOOTS_BAR_BACKGROUND_SPRITE = ResourceLocation.fromNamespaceAndPath(ExoticDrops.MOD_ID, "hud/rocket_boots_bar_background");
    protected static final ResourceLocation ROCKET_BOOTS_BAR_COOLDOWN_SPRITE = ResourceLocation.fromNamespaceAndPath(ExoticDrops.MOD_ID, "hud/rocket_boots_bar_cooldown");
    protected static final ResourceLocation ROCKET_BOOTS_PROGRESS_SPRITE = ResourceLocation.fromNamespaceAndPath(ExoticDrops.MOD_ID, "hud/rocket_boots_bar_progress");
    private int oldHeat;
    public RocketBootsItem(Properties properties) {
        super(Holder.direct(new ArmorMaterial(HashMap.newHashMap(4), 0, SoundEvents.ARMOR_EQUIP_GENERIC, () -> Ingredient.of(Items.COPPER_INGOT), List.of(new ArmorMaterial.Layer(ResourceLocation.fromNamespaceAndPath(ExoticDrops.MOD_ID, "rocket_boots"), "", false)), 0F, 0F)), Type.BOOTS, properties);
        DispenserBlock.registerBehavior(this, ArmorItem.DISPENSE_ITEM_BEHAVIOR);
    }
    public ResourceLocation guiBackgroundSprite() {
        return ROCKET_BOOTS_BAR_BACKGROUND_SPRITE;
    }
    public ResourceLocation guiCooldownSprite() {
        return ROCKET_BOOTS_BAR_COOLDOWN_SPRITE;
    }
    public ResourceLocation guiProgressSprite() {
        return ROCKET_BOOTS_PROGRESS_SPRITE;
    }
    public int getFlyTime(LivingEntity livingEntity) {
        return livingEntity.getItemBySlot(EquipmentSlot.FEET).getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag().getInt("flyTime");
    }
    public int getHeat(LivingEntity livingEntity) {
        return livingEntity.getItemBySlot(EquipmentSlot.FEET).getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag().getInt("heat");
    }
    public float getClientHeat(Player player, float f) {
        return Mth.lerp(f, oldHeat, getHeat(player));
    }
    public void fly(LivingEntity livingEntity, double bodyRot) {
        if(livingEntity.level() instanceof ServerLevel serverLevel) serverLevel.playSound(null, livingEntity.blockPosition(), ExoticDrops.ROCKET_BOOTS_FLY, livingEntity.getSoundSource());
        ItemStack itemStack = livingEntity.getItemBySlot(EquipmentSlot.FEET);
        if(itemStack.getDamageValue() >= itemStack.getMaxDamage() - 1) return;
        CompoundTag compoundTag = itemStack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag();
        int heat = compoundTag.getInt("heat");
        oldHeat = heat;
        compoundTag.putDouble("bodyYaw", bodyRot);
        if(!(livingEntity instanceof Player player) || !player.isCreative()) compoundTag.putInt("heat", heat = heat + 1 + (int)Math.abs(livingEntity.getDeltaMovement().y() * 5));
        if(heat >= 100) {
            itemStack.hurtAndBreak(1, livingEntity, EquipmentSlot.FEET);
            if(livingEntity instanceof Player player) player.getCooldowns().addCooldown(this, 100);
            compoundTag.putInt("heat", 100);
            livingEntity.hurt(livingEntity.damageSources().onFire(), 2F);
            if(livingEntity.level() instanceof ServerLevel serverLevel) serverLevel.sendParticles(ParticleTypes.LARGE_SMOKE, livingEntity.getX(), livingEntity.getY(), livingEntity.getZ(), 16, 0.1, 0.1, 0.1, 0.1);
        }
        itemStack.set(DataComponents.CUSTOM_DATA, CustomData.of(compoundTag));
    }
    @Override public void inventoryTick(ItemStack itemStack, Level level, Entity entity, int i, boolean bl) {
        CompoundTag compoundTag = itemStack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag();
        int heat = compoundTag.getInt("heat");
        boolean canCoolDown = false;
        if(compoundTag.contains("bodyYaw")) {
            boolean fallFlying = false;
            double f = 1.0;
            if(entity instanceof LivingEntity livingEntity) {
                f *= livingEntity.getScale();
                fallFlying = livingEntity.isFallFlying();
                livingEntity.fallDistance = 0F;
            }
            if(fallFlying) entity.addDeltaMovement(entity.getLookAngle().scale(0.03));
            else entity.addDeltaMovement(new Vec3(0, Math.max(0.1, -entity.getDeltaMovement().y() * 0.5), 0));
            double bodyRot = compoundTag.getDouble("bodyYaw");
            double d = Math.cos(bodyRot);
            double e = Math.sin(bodyRot);
            for(int j = -1; j <= 1; j += 2) {
                Vec3 pos = entity.position().add(d * f * 0.15 * j, 0d, e * f * 0.15 * j);
                level.addParticle(ExoticDrops.ROCKET_BOOTS_THRUST, pos.x(), pos.y(), pos.z(), 0.0, fallFlying ? 0.0 : -0.4 + entity.getDeltaMovement().y() * 0.2, 0.0);
            }
            compoundTag.remove("bodyYaw");
            compoundTag.putInt("flyTime", compoundTag.getInt("flyTime") + 1);
        }
        else {
            canCoolDown = true;
            if(entity instanceof Player player && player.getItemBySlot(EquipmentSlot.FEET) == itemStack) oldHeat = heat;
            int flyTime = compoundTag.getInt("flyTime");
            compoundTag.putInt("flyTime", Math.clamp(flyTime - 1, 0, 4));
            if(flyTime > 0) entity.fallDistance = 0F;
        }
        int cool = 1;
        if(entity.isOnFire()) cool--;
        else if((entity.mainSupportingBlockPos.isPresent() && (level.getBlockState(entity.mainSupportingBlockPos.get()).is(BlockTags.ICE) || level.getBlockState(entity.mainSupportingBlockPos.get()).is(BlockTags.SNOW))) || entity.isInPowderSnow || entity.wasInPowderSnow) cool++;
        if(((entity.onGround() || (canCoolDown && entity.tickCount % 5 == 0)) || (entity instanceof Player player && (player.getCooldowns().isOnCooldown(this) || player.isCreative()))) && heat > 0) compoundTag.putInt("heat", heat - cool);
        itemStack.set(DataComponents.CUSTOM_DATA, CustomData.of(compoundTag));
    }
}

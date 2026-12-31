package com.notunanancyowen.exotic.items;

import com.google.common.collect.Lists;
import com.notunanancyowen.exotic.ExoticDrops;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Unit;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.item.BowItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ChargedProjectiles;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

public class BlazeBowItem extends BowItem {
    public BlazeBowItem(Item.Properties properties) {
        super(properties);
    }
    public static int getCooldown() {
        return 9;
    }
    @Override public void releaseUsing(ItemStack itemStack, Level level, LivingEntity livingEntity, int i) {
        if(livingEntity instanceof Player player) {
            float shootPower = getPowerForTime(getUseDuration(itemStack, livingEntity) - i);
            if(shootPower <= 0.1F) return;
            ItemStack ammo = player.getProjectile(itemStack).copy();
            if(!ammo.isEmpty()) {
                ammo.set(DataComponents.INTANGIBLE_PROJECTILE, Unit.INSTANCE);
                var list = Lists.newArrayList(ammo.copy());
                if(level instanceof ServerLevel serverLevel) for(int j = 1; j < EnchantmentHelper.processProjectileCount(serverLevel, itemStack, player, 1); j++) list.add(ammo.copy());
                itemStack.set(DataComponents.CHARGED_PROJECTILES, ChargedProjectiles.of(list));
            }
            super.releaseUsing(itemStack, level, livingEntity, i);
            player.getCooldowns().addCooldown(this, getCooldown());
            CompoundTag compoundTag = itemStack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag();
            compoundTag.putFloat("shootPower", shootPower);
            itemStack.set(DataComponents.CUSTOM_DATA, CustomData.of(compoundTag));
            player.swinging = false;
            player.swingTime = 0;
            player.attackAnim = 0F;
        }
    }
    @Override protected void shootProjectile(LivingEntity livingEntity, Projectile projectile, int i, float f, float g, float h, @Nullable LivingEntity livingEntity2) {
        super.shootProjectile(livingEntity, projectile, i, f, g, h, livingEntity2);
        projectile.addDeltaMovement(livingEntity.getKnownMovement().multiply(-1, livingEntity.onGround() ? 0 : -1, -1));
    }
    @Override public void onUseTick(Level level, LivingEntity livingEntity, ItemStack itemStack, int i) {
        if(i == getUseDuration(itemStack, livingEntity)) livingEntity.playSound(ExoticDrops.BLAZE_BOW_USE);
        else if(i == getUseDuration(itemStack, livingEntity) - 20) livingEntity.playSound(ExoticDrops.BLAZE_BOW_READY);
        CompoundTag compoundTag = itemStack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag();
        compoundTag.remove("shootPower");
        itemStack.set(DataComponents.CUSTOM_DATA, CustomData.of(compoundTag));
        super.onUseTick(level, livingEntity, itemStack, i);
    }
    @Override public void inventoryTick(ItemStack itemStack, Level level, Entity entity, int i, boolean bl) {
        super.inventoryTick(itemStack, level, entity, i, bl);
        if(entity instanceof Player player) if(player.getCooldowns().isOnCooldown(this)) {
            var projectiles = itemStack.getOrDefault(DataComponents.CHARGED_PROJECTILES, ChargedProjectiles.EMPTY);
            int cooldownLeft = (int)(player.getCooldowns().getCooldownPercent(this, 0F) * getCooldown());
            if((cooldownLeft == getCooldown() / 2 + 1 || cooldownLeft == 1) && player.level() instanceof ServerLevel serverLevel) {
                float shootPower = itemStack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag().getFloat("shootPower");
                serverLevel.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.ARROW_SHOOT, player.getSoundSource(), 1.0F, 1.0F / (level.getRandom().nextFloat() * 0.4F + 1.2F) + shootPower * 0.5F);
                if(cooldownLeft == 1) serverLevel.playSound(null, player.blockPosition(), ExoticDrops.BLAZE_BOW_READY, player.getSoundSource());
                shoot(serverLevel, player, ProjectileUtil.getWeaponHoldingHand(player, this), itemStack, projectiles.getItems(), shootPower * 3.0F, ((1F - (float)cooldownLeft / (float)getCooldown()) * 2.0F + 1.0F) * 2.0F, shootPower >= 1F,null);
            }
            if(bl) {
                player.swinging = false;
                player.swingTime = 0;
                player.attackAnim = 0F;
            }
        }
        else {
            if(player.getOffhandItem() != itemStack && !bl) {
                CompoundTag compoundTag = itemStack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag();
                compoundTag.remove("shootPower");
                itemStack.set(DataComponents.CUSTOM_DATA, CustomData.of(compoundTag));
            }
            itemStack.remove(DataComponents.CHARGED_PROJECTILES);
        }
    }
}

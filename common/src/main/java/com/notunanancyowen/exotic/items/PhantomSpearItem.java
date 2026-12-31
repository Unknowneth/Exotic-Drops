package com.notunanancyowen.exotic.items;

import com.notunanancyowen.exotic.ExoticDrops;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.NotNull;

public class PhantomSpearItem extends Item {
    public PhantomSpearItem(Properties properties) {
        super(properties);
    }
    @Override public void inventoryTick(ItemStack itemStack, Level level, Entity entity, int i, boolean bl) {
        itemStack.setEntityRepresentation(bl ? entity : null);
        super.inventoryTick(itemStack, level, entity, i, bl);
    }
    @Override @NotNull public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand interactionHand) {
        player.startUsingItem(interactionHand);
        return InteractionResultHolder.consume(player.getItemInHand(interactionHand));
    }
    @Override public void onUseTick(Level level, LivingEntity livingEntity, ItemStack itemStack, int i) {
        int j = getUseDuration(itemStack, livingEntity) - 8;
        if(livingEntity.isFallFlying()) if(i == j) livingEntity.setDeltaMovement(livingEntity.getLookAngle().scale(2.0));
        else if(i > j) livingEntity.setDeltaMovement(livingEntity.getDeltaMovement().scale(0.5));
        super.onUseTick(level, livingEntity, itemStack, i);
    }
    @Override public void releaseUsing(ItemStack itemStack, Level level, LivingEntity livingEntity, int i) {
        int j = getUseDuration(itemStack, livingEntity);
        if(livingEntity.isFallFlying() && livingEntity instanceof Player player && i < j - 8) player.getCooldowns().addCooldown(this, Math.clamp(200 - (j - i), 0, 200));
        super.releaseUsing(itemStack, level, livingEntity, i);
    }
    @Override public boolean canAttackBlock(BlockState blockState, Level level, BlockPos blockPos, Player player) {
        return false;
    }
    @Override public boolean hurtEnemy(ItemStack itemStack, LivingEntity livingEntity, LivingEntity livingEntity2) {
        return true;
    }
    @Override public void postHurtEnemy(ItemStack itemStack, LivingEntity livingEntity, LivingEntity livingEntity2) {
        super.postHurtEnemy(itemStack, livingEntity, livingEntity2);
        var effect = BuiltInRegistries.MOB_EFFECT.getHolder(livingEntity2.isUsingItem() ? ExoticDrops.FIGHT_RESPONSE_ID : ExoticDrops.FLIGHT_RESPONSE_ID).orElseThrow();
        var effect2 = BuiltInRegistries.MOB_EFFECT.getHolder(!livingEntity2.isUsingItem() ? ExoticDrops.FIGHT_RESPONSE_ID : ExoticDrops.FLIGHT_RESPONSE_ID).orElseThrow();
        if(!livingEntity2.hasEffect(effect) && livingEntity2.addEffect(new MobEffectInstance(effect, 60, 0, true, true)) && livingEntity.level() instanceof ServerLevel server) for(int i = 0; i < 10; i++) server.sendParticles(ParticleTypes.MYCELIUM, livingEntity.getRandomX(0.5), livingEntity.getRandomY(), livingEntity.getRandomZ(0.5), 1, 0d, 0d, 0d, 0d);
        if(livingEntity2.hasEffect(effect2) && livingEntity2.removeEffect(effect2)) livingEntity2.heal(1F);
    }
    @Override public int getUseDuration(ItemStack stack, LivingEntity user) {
        return 72000;
    }
}

package com.notunanancyowen.exotic.items;

import net.minecraft.core.component.DataComponents;

import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.Tiers;

public class BlackCleaverItem extends SwordItem {
    public BlackCleaverItem(Properties properties) {
        super(Tiers.NETHERITE, properties.component(DataComponents.ATTRIBUTE_MODIFIERS, SwordItem.createAttributes(Tiers.NETHERITE, 1, -2.4F)).component(DataComponents.MAX_DAMAGE, null).component(DataComponents.DAMAGE, null));
    }
    @Override public void postHurtEnemy(ItemStack itemStack, LivingEntity livingEntity, LivingEntity livingEntity2) {
        livingEntity.addEffect(new MobEffectInstance(MobEffects.WITHER, 100, 0));
    }
}

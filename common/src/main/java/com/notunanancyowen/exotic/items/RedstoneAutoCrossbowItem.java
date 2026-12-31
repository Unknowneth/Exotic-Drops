package com.notunanancyowen.exotic.items;

import com.notunanancyowen.exotic.ExoticDrops;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.CrossbowItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ChargedProjectiles;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class RedstoneAutoCrossbowItem extends CrossbowItem {
    public RedstoneAutoCrossbowItem(Properties properties) {
        super(properties);
    }
    @Override @NotNull public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand interactionHand) {
        ItemStack itemStack = player.getItemInHand(interactionHand);
        if(!itemStack.getOrDefault(DataComponents.CHARGED_PROJECTILES, ChargedProjectiles.EMPTY).isEmpty()) {
            InteractionResultHolder<ItemStack> result = super.use(level, player, interactionHand);
            if(result.getResult() != InteractionResult.FAIL) player.getCooldowns().addCooldown(this, (int)Math.floor(EnchantmentHelper.modifyCrossbowChargingTime(itemStack, player, 1F) * 20.0));
            return result;
        }
        return InteractionResultHolder.fail(itemStack);
    }
    @Override protected void shootProjectile(LivingEntity livingEntity, Projectile projectile, int i, float f, float g, float h, @Nullable LivingEntity livingEntity2) {
        super.shootProjectile(livingEntity, projectile, i, f, 0F, h, livingEntity2);
        projectile.setPosRaw(projectile.getX(), projectile.getY() - 0.25, projectile.getZ());
    }
    @Override public void inventoryTick(ItemStack itemStack, Level level, Entity entity, int i, boolean bl) {
        if(entity instanceof Player player && !player.getCooldowns().isOnCooldown(this) && (player.getOffhandItem() == itemStack || bl) && itemStack.getOrDefault(DataComponents.CHARGED_PROJECTILES, ChargedProjectiles.EMPTY).isEmpty() && !player.getProjectile(itemStack).isEmpty()) {
            itemStack.set(DataComponents.CHARGED_PROJECTILES, ChargedProjectiles.of(draw(itemStack, player.getProjectile(itemStack), player)));
            level.playSound(null, player.getX(), player.getY(), player.getZ(), ExoticDrops.REDSTONE_AUTO_CROSSBOW_READY, player.getSoundSource(), 1.0F, 1.0F);
        }
    }
    @Override public void onUseTick(Level level, LivingEntity livingEntity, ItemStack itemStack, int i) {
    }
    @Override public void releaseUsing(ItemStack itemStack, Level level, LivingEntity livingEntity, int i) {
    }
}

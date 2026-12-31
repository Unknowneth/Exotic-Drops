package com.notunanancyowen.exotic.items;

import com.notunanancyowen.exotic.ExoticDrops;
import com.notunanancyowen.exotic.entities.SonicBoomerangEntity;
import net.minecraft.core.Direction;
import net.minecraft.core.Position;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ProjectileItem;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.NotNull;

public class SonicBoomerangItem extends Item implements ProjectileItem {
    public SonicBoomerangItem(Properties properties) {
        super(properties);
    }
    @Override @NotNull public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand interactionHand) {
        ItemStack itemStack = player.getItemInHand(interactionHand);
        if(level instanceof ServerLevel server) {
            server.playSound(null, player.blockPosition(), ExoticDrops.SONIC_BOOMERANG_THROW, player.getSoundSource());
            SonicBoomerangEntity sonicBoomerang = new SonicBoomerangEntity(level, player);
            sonicBoomerang.setItem(itemStack);
            sonicBoomerang.moveTo(player.getX(), player.getEyeY() - 0.2, player.getZ(), player.getXRot(), player.getYHeadRot());
            sonicBoomerang.setDeltaMovement(player.getLookAngle().scale(2.0 + EnchantmentHelper.getTridentReturnToOwnerAcceleration(server, itemStack, sonicBoomerang)));
            sonicBoomerang.saveHandSlot(interactionHand);
            sonicBoomerang.updateRotation();
            server.addFreshEntity(sonicBoomerang);
        }
        player.awardStat(Stats.ITEM_USED.get(this));
        player.getCooldowns().addCooldown(this, 10);
        itemStack.shrink(1);
        return InteractionResultHolder.sidedSuccess(itemStack, level.isClientSide());
    }
    @Override @NotNull public Projectile asProjectile(Level level, Position position, ItemStack itemStack, Direction direction) {
        SonicBoomerangEntity sonicBoomerang = new SonicBoomerangEntity(level, position.x(), position.y(), position.z());
        sonicBoomerang.setItem(itemStack);
        return sonicBoomerang;
    }
}

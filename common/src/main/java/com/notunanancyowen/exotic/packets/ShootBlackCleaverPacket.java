package com.notunanancyowen.exotic.packets;

import com.notunanancyowen.exotic.ExoticDrops;
import com.notunanancyowen.exotic.entities.WitheringEdgeEntity;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.NotNull;

public record ShootBlackCleaverPacket(int entityId) implements CustomPacketPayload {
    public static final StreamCodec<FriendlyByteBuf, ShootBlackCleaverPacket> PACKET_CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_INT,
            ShootBlackCleaverPacket::entityId,
            ShootBlackCleaverPacket::new
    );
    public void trigger(Level level) {
        if(level.getEntity(entityId) instanceof Player player && !player.getCooldowns().isOnCooldown(ExoticDrops.BLACK_CLEAVER) && player.level().addFreshEntity(new WitheringEdgeEntity(player.getX(), player.getEyeY() - 0.2, player.getZ(), player.getLookAngle().scale(2d), player.level(), player, player.getItemInHand(ProjectileUtil.getWeaponHoldingHand(player, ExoticDrops.BLACK_CLEAVER))))) player.level().playSound(null, player.blockPosition(), ExoticDrops.BLACK_SPINDLE_SHOOT, player.getSoundSource(), 1F, 1F);
    }
    @Override @NotNull public Type<? extends CustomPacketPayload> type() {
        return ID;
    }
    public static final Type<ShootBlackCleaverPacket> ID = new Type<>(ResourceLocation.fromNamespaceAndPath(ExoticDrops.MOD_ID, "send_shoot_black_cleaver_to_server"));
}

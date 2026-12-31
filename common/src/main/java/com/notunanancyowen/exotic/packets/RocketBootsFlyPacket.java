package com.notunanancyowen.exotic.packets;



import com.notunanancyowen.exotic.ExoticDrops;
import com.notunanancyowen.exotic.items.RocketBootsItem;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.NotNull;

public record RocketBootsFlyPacket(int entityId, float bodyRot) implements CustomPacketPayload {
    public static final StreamCodec<FriendlyByteBuf, RocketBootsFlyPacket> PACKET_CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_INT,
            RocketBootsFlyPacket::entityId,
            ByteBufCodecs.FLOAT,
            RocketBootsFlyPacket::bodyRot,
            RocketBootsFlyPacket::new
    );
    public void trigger(Level level) {
        Entity entity = level.getEntity(entityId);
        if(entity instanceof LivingEntity livingEntity && livingEntity.getItemBySlot(EquipmentSlot.FEET).getItem() instanceof RocketBootsItem b) b.fly(livingEntity, bodyRot / 180d * Math.PI);
    }
    @Override @NotNull public Type<? extends CustomPacketPayload> type() {
        return ID;
    }
    public static final Type<RocketBootsFlyPacket> ID = new Type<>(ResourceLocation.fromNamespaceAndPath(ExoticDrops.MOD_ID, "send_rocket_boots_flight_to_server"));
}

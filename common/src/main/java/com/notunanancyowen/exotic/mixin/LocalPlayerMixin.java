package com.notunanancyowen.exotic.mixin;


import com.notunanancyowen.exotic.ExoticDrops;
import com.notunanancyowen.exotic.items.RocketBootsItem;
import com.notunanancyowen.exotic.packets.RocketBootsFlyPacket;
import com.notunanancyowen.exotic.packets.ShootBlackCleaverPacket;
import net.minecraft.client.player.Input;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.protocol.common.ServerboundCustomPayloadPacket;
import net.minecraft.network.protocol.game.ServerboundMovePlayerPacket;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LocalPlayer.class)
public class LocalPlayerMixin {
    @Shadow public Input input;
    @Inject(method = "aiStep", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/player/LocalPlayer;isUsingItem()Z"))
    private void slowMyselfDown(CallbackInfo ci) {
        LocalPlayer me = LocalPlayer.class.cast(this);
        if(!me.isPassenger()) if(ExoticDrops.ExtraBowsMod) {
            ResourceLocation strafeSpeedID = ResourceLocation.fromNamespaceAndPath("bows", "strafe_speed");
            if(!me.isUsingItem() && me.isHolding(ExoticDrops.BLAZE_BOW) && me.getCooldowns().isOnCooldown(ExoticDrops.BLAZE_BOW) && BuiltInRegistries.DATA_COMPONENT_TYPE.containsKey(strafeSpeedID) && me.getItemInHand(ProjectileUtil.getWeaponHoldingHand(me, ExoticDrops.BLAZE_BOW)).get(BuiltInRegistries.DATA_COMPONENT_TYPE.get(strafeSpeedID)) instanceof Float f) {
                Vec3 normalization = new Vec3(input.forwardImpulse, 0d, input.leftImpulse).normalize().scale(f);
                input.forwardImpulse = (float)normalization.x();
                input.leftImpulse = (float)normalization.z();
            }
        }
        else if(me.isHolding(ExoticDrops.BLAZE_BOW) && me.getCooldowns().isOnCooldown(ExoticDrops.BLAZE_BOW)) {
            input.forwardImpulse *= 0.6F;
            input.leftImpulse *= 0.6F;
        }
        else if(me.getUseItem().is(ExoticDrops.BLAZE_BOW)) {
            input.forwardImpulse *= 3F;
            input.leftImpulse *= 3F;
        }
    }
    @Inject(method = "aiStep", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/player/LocalPlayer;isFallFlying()Z"))
    private void allowRocketBootsFlight(CallbackInfo ci) {
        LocalPlayer me = LocalPlayer.class.cast(this);
        if(input.jumping && !me.getAbilities().flying && !me.isPassenger() && !me.onClimbable() && !me.isInLiquid() && me.getItemBySlot(EquipmentSlot.FEET).getItem() instanceof RocketBootsItem b && !me.getCooldowns().isOnCooldown(b)) {
            me.connection.send(new ServerboundCustomPayloadPacket(new RocketBootsFlyPacket(me.getId(), me.yBodyRot)));
            me.connection.send(new ServerboundMovePlayerPacket.Pos(me.getX(), me.getY(), me.getZ(), me.onGround()));
        }
    }
    @Inject(method = "swing", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/multiplayer/ClientPacketListener;send(Lnet/minecraft/network/protocol/Packet;)V"))
    private void shootBlackCleaver(InteractionHand interactionHand, CallbackInfo ci) {
        LocalPlayer me = LocalPlayer.class.cast(this);
        if(me.getItemInHand(interactionHand).is(ExoticDrops.BLACK_CLEAVER)) me.connection.send(new ServerboundCustomPayloadPacket(new ShootBlackCleaverPacket(me.getId())));
    }
}

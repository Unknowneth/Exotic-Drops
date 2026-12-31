package com.notunanancyowen.exotic.fabric.mixin;

import com.notunanancyowen.exotic.ExoticDrops;
import com.notunanancyowen.exotic.packets.ShootBlackCleaverPacket;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.protocol.common.ServerboundCustomPayloadPacket;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Environment(EnvType.CLIENT)
@Pseudo
@Mixin(targets = "net.bettercombat.fabric.PlatformClientImpl")
public class BetterCombatMixin {
    @Inject(method = "onEmptyLeftClick", at = @At("TAIL"))
    private static void triggerBlackCleaverOnEmptyLeftClick(Player player, CallbackInfo callbackInfo) {
        if(player.getItemInHand(player.swingingArm == null ? InteractionHand.MAIN_HAND : player.swingingArm).is(ExoticDrops.BLACK_CLEAVER) && !player.getCooldowns().isOnCooldown(ExoticDrops.BLACK_CLEAVER) && player instanceof LocalPlayer localPlayer) localPlayer.connection.send(new ServerboundCustomPayloadPacket(new ShootBlackCleaverPacket(player.getId())));
    }
}

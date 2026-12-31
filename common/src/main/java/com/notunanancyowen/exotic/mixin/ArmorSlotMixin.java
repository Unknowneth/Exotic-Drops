package com.notunanancyowen.exotic.mixin;

import com.notunanancyowen.exotic.ExoticDrops;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.apache.commons.lang3.mutable.MutableBoolean;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(targets = "net.minecraft.world.inventory.ArmorSlot")
public class ArmorSlotMixin {
    @Shadow @Final private LivingEntity owner;
    @Shadow @Final private EquipmentSlot slot;
    @Inject(method = "mayPlace", at = @At("HEAD"), cancellable = true)
    private void preventMultipleExoticArmor(ItemStack itemStack, CallbackInfoReturnable<Boolean> cir) {
        MutableBoolean shouldFail = new MutableBoolean(false);
        if(owner.canUseSlot(slot) && itemStack.is(ExoticDrops.EXOTIC_ITEM) && (!(owner instanceof Player player) || !player.isCreative())) owner.getArmorSlots().forEach(slotStack -> {
            if(slotStack.is(ExoticDrops.EXOTIC_ITEM) && slot.getIndex() != owner.getEquipmentSlotForItem(slotStack).getIndex()) shouldFail.setTrue();
        });
        if(shouldFail.isTrue()) {
            if(owner instanceof Player player) player.displayClientMessage(Component.translatable("item.exotic_drops.exotic_armor_conflict").withStyle(ChatFormatting.RED), true);
            cir.setReturnValue(false);
        }
    }
}

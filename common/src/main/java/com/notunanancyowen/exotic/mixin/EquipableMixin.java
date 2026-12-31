package com.notunanancyowen.exotic.mixin;

import com.notunanancyowen.exotic.ExoticDrops;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Equipable;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.apache.commons.lang3.mutable.MutableBoolean;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Equipable.class)
public interface EquipableMixin {
    @Inject(method = "swapWithEquipmentSlot", at = @At("HEAD"), cancellable = true)
    private void preventExoticSwap(Item item, Level level, Player player, InteractionHand interactionHand, CallbackInfoReturnable<InteractionResultHolder<ItemStack>> cir) {
        ItemStack itemStack = player.getItemInHand(interactionHand);
        EquipmentSlot equipmentSlot = player.getEquipmentSlotForItem(itemStack);
        MutableBoolean shouldFail = new MutableBoolean(false);
        if(player.canUseSlot(equipmentSlot) && itemStack.is(ExoticDrops.EXOTIC_ITEM) && !player.isCreative()) player.getArmorSlots().forEach(slot -> {
            if(slot.is(ExoticDrops.EXOTIC_ITEM) && player.getEquipmentSlotForItem(slot).getIndex() != equipmentSlot.getIndex()) shouldFail.setTrue();
        });
        if(shouldFail.isTrue()) {
            player.displayClientMessage(Component.translatable("item.exotic_drops.exotic_armor_conflict").withStyle(ChatFormatting.RED), true);
            cir.setReturnValue(InteractionResultHolder.fail(itemStack));
        }
    }
}

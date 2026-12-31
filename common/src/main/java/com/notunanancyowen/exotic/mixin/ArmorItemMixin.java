package com.notunanancyowen.exotic.mixin;

import com.llamalad7.mixinextras.sugar.Local;
import com.notunanancyowen.exotic.ExoticDrops;
import net.minecraft.core.dispenser.BlockSource;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ItemStack;
import org.apache.commons.lang3.mutable.MutableBoolean;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ArmorItem.class)
public class ArmorItemMixin {
    @Inject(method = "dispenseArmor", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/LivingEntity;setItemSlot(Lnet/minecraft/world/entity/EquipmentSlot;Lnet/minecraft/world/item/ItemStack;)V"), cancellable = true)
    private static void suppressArmorSwap(BlockSource blockSource, ItemStack itemStack, CallbackInfoReturnable<Boolean> cir, @Local LivingEntity livingEntity, @Local EquipmentSlot equipmentSlot) {
        MutableBoolean shouldFail = new MutableBoolean(false);
        if(livingEntity.canUseSlot(equipmentSlot) && itemStack.is(ExoticDrops.EXOTIC_ITEM)) livingEntity.getArmorSlots().forEach(slot -> {
            if(slot.is(ExoticDrops.EXOTIC_ITEM) && livingEntity.getEquipmentSlotForItem(slot).getIndex() != equipmentSlot.getIndex()) shouldFail.setTrue();
        });
        if(shouldFail.isTrue()) cir.setReturnValue(false);
    }
}

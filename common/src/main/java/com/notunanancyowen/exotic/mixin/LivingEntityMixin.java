package com.notunanancyowen.exotic.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.notunanancyowen.exotic.ExoticDrops;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;

import java.util.Arrays;
import java.util.ArrayList;

@Mixin(LivingEntity.class)
public class LivingEntityMixin {
    @WrapMethod(method = "doHurtEquipment")
    private void doNotBreakExoticArmor(DamageSource damageSource, float f, EquipmentSlot[] equipmentSlots, Operation<Void> original) {
        ArrayList<EquipmentSlot> slots = new ArrayList<>(Arrays.stream(equipmentSlots).toList());
        boolean modified = false;
        for(EquipmentSlot slot : equipmentSlots) {
            var stack = LivingEntity.class.cast(this).getItemBySlot(slot);
            if(stack.is(ExoticDrops.EXOTIC_ITEM) && stack.getDamageValue() >= stack.getMaxDamage() - 1) modified |= slots.remove(slot);
        }
        if(modified) equipmentSlots = slots.toArray(EquipmentSlot[]::new);
        original.call(damageSource, f, equipmentSlots);
    }
}

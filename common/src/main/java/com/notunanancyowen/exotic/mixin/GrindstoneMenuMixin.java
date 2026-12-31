package com.notunanancyowen.exotic.mixin;

import com.notunanancyowen.exotic.ExoticDrops;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.inventory.GrindstoneMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(GrindstoneMenu.class)
public class GrindstoneMenuMixin {
    @Inject(method = "removeNonCursesFrom", at = @At("TAIL"))
    private void resetCatalystProgress(ItemStack itemStack, CallbackInfoReturnable<ItemStack> cir) {
        if(itemStack.is(ExoticDrops.EXOTIC_WEAPON)) {
            itemStack.set(DataComponents.REPAIR_COST, 0);
            CompoundTag compoundTag = itemStack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag();
            compoundTag.remove(ExoticDrops.CATALYST_PROGRESS);
            itemStack.set(DataComponents.CUSTOM_DATA, CustomData.of(compoundTag));
            itemStack.remove(DataComponents.ENCHANTMENT_GLINT_OVERRIDE);
        }
    }
}

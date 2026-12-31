package com.notunanancyowen.exotic.mixin;

import com.notunanancyowen.exotic.ExoticDrops;
import net.minecraft.world.item.CrossbowItem;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(CrossbowItem.class)
public class CrossbowItemMixin {
    @Inject(method = "isCharged", at = @At("HEAD"), cancellable = true)
    private static void alwaysCharged(ItemStack itemStack, CallbackInfoReturnable<Boolean> cir) {
        if(itemStack.is(ExoticDrops.REDSTONE_AUTO_CROSSBOW)) cir.setReturnValue(true);
    }
}


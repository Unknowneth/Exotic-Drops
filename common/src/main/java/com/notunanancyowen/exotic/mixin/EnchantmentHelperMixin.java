package com.notunanancyowen.exotic.mixin;

import com.notunanancyowen.exotic.ExoticDrops;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.function.Consumer;

@Mixin(EnchantmentHelper.class)
public class EnchantmentHelperMixin {
    @Inject(method = "setEnchantments", at = @At("TAIL"))
    private static void onCatalystApplied(ItemStack itemStack, ItemEnchantments itemEnchantments, CallbackInfo ci) {
        if(itemStack.is(ExoticDrops.EXOTIC_WEAPON) && itemStack.isEnchanted() && itemEnchantments.entrySet().stream().anyMatch(e -> e.getKey().is(ExoticDrops.EXOTIC_CATALYST_ID))) itemStack.set(DataComponents.ENCHANTMENT_GLINT_OVERRIDE, Boolean.FALSE);
    }
    @Inject(method = "updateEnchantments", at = @At("TAIL"))
    private static void onCatalystApplied(ItemStack itemStack, Consumer<ItemEnchantments.Mutable> consumer, CallbackInfoReturnable<ItemEnchantments> cir) {
        if(itemStack.is(ExoticDrops.EXOTIC_WEAPON) && cir.getReturnValue() != null && cir.getReturnValue().entrySet().stream().anyMatch(e -> e.getKey().is(ExoticDrops.EXOTIC_CATALYST_ID))) itemStack.set(DataComponents.ENCHANTMENT_GLINT_OVERRIDE, Boolean.FALSE);
    }
}


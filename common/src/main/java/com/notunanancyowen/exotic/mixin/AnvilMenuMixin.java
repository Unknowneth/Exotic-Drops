package com.notunanancyowen.exotic.mixin;

import com.notunanancyowen.exotic.ExoticDrops;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.*;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(AnvilMenu.class)
public abstract class AnvilMenuMixin extends ItemCombinerMenu {
    @Shadow @Final private DataSlot cost;
    AnvilMenuMixin(@Nullable MenuType<?> menuType, int i, Inventory inventory, ContainerLevelAccess containerLevelAccess) {
        super(menuType, i, inventory, containerLevelAccess);
    }
    @Inject(method = "createResult", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/inventory/AnvilMenu;broadcastChanges()V"), cancellable = true)
    private void removeResult(CallbackInfo ci) {
        if(inputSlots.getItem(0).is(ExoticDrops.EXOTIC_WEAPON) && inputSlots.getItem(1).is(Items.ENCHANTED_BOOK)) if(inputSlots.getItem(1).getOrDefault(DataComponents.STORED_ENCHANTMENTS, ItemEnchantments.EMPTY).entrySet().stream().noneMatch(p -> p.getKey().is(ExoticDrops.EXOTIC_CATALYST_ID)) || ExoticDrops.getCatalystProgress(inputSlots.getItem(0)) >= 0) {
            resultSlots.setItem(0, ItemStack.EMPTY);
            cost.set(0);
            ci.cancel();
        }
        else resultSlots.getItem(0).set(DataComponents.ENCHANTMENT_GLINT_OVERRIDE, Boolean.FALSE);
    }
}

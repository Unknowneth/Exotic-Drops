package com.notunanancyowen.exotic.mixin;

import com.notunanancyowen.exotic.ExoticDrops;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AnvilScreen;
import net.minecraft.client.gui.screens.inventory.ItemCombinerScreen;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AnvilMenu;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(AnvilScreen.class)
public abstract class AnvilScreenMixin extends ItemCombinerScreen<AnvilMenu> {
    AnvilScreenMixin(AnvilMenu itemCombinerMenu, Inventory inventory, Component component, ResourceLocation resourceLocation) {
        super(itemCombinerMenu, inventory, component, resourceLocation);
    }
    @Inject(method = "renderLabels", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/inventory/AnvilMenu;getCost()I"), cancellable = true)
    private void dontAllowExoticsToBeEnchantedNormally(GuiGraphics guiGraphics, int i, int j, CallbackInfo ci) {
        if(menu instanceof AnvilMenu a && a.getSlot(0).hasItem() && a.getSlot(0).getItem().is(ExoticDrops.EXOTIC_WEAPON) && a.getSlot(1).hasItem() && a.getSlot(1).getItem().is(Items.ENCHANTED_BOOK) && !a.getSlot(2).hasItem()) {
            Component component = Component.translatable(ExoticDrops.getCatalystProgress(a.getSlot(0).getItem()) >= 0 && a.getSlot(1).getItem().getOrDefault(DataComponents.STORED_ENCHANTMENTS, ItemEnchantments.EMPTY).entrySet().stream().anyMatch(p -> p.getKey().is(ExoticDrops.EXOTIC_CATALYST_ID)) ? "container.repair.exotic_catalyst_dupe" : "container.repair.exotic_catalyst_only");
            int m = this.imageWidth - 8 - this.font.width(component) - 2;
            guiGraphics.fill(m - 2, 67, this.imageWidth - 8, 79, 1325400064);
            guiGraphics.drawString(this.font, component, m, 69, 16736352);
            ci.cancel();
        }
    }
}

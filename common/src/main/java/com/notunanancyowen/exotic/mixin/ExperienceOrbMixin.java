package com.notunanancyowen.exotic.mixin;

import com.notunanancyowen.exotic.ExoticDrops;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ExperienceOrb.class)
public abstract class ExperienceOrbMixin {
    @Shadow public abstract int getValue();
    @Inject(method = "playerTouch", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/player/Player;giveExperiencePoints(I)V"))
    private void progressExoticCatalyst(Player player, CallbackInfo ci) {
        if(player.level() instanceof ServerLevel server) player.getHandSlots().forEach(stack -> {
            if(stack.is(ExoticDrops.EXOTIC_WEAPON) && stack.getEnchantments().entrySet().stream().anyMatch(p -> p.getKey().is(ExoticDrops.EXOTIC_CATALYST_ID)) && ExoticDrops.progressCatalyst(stack, getValue()) >= ExoticDrops.REQUIRED_XP_FOR_CATALYST) {
                ItemEnchantments.Mutable enchants = new ItemEnchantments.Mutable(stack.getEnchantments());
                enchants.removeIf(p -> p.is(ExoticDrops.EXOTIC_CATALYST_ID));
                stack.set(DataComponents.ENCHANTMENTS, enchants.toImmutable());
                CompoundTag compoundTag = stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag();
                compoundTag.remove(ExoticDrops.CATALYST_PROGRESS);
                stack.set(DataComponents.CUSTOM_DATA, CustomData.of(compoundTag));
                stack.remove(DataComponents.ENCHANTMENT_GLINT_OVERRIDE);
                var r = ResourceKey.create(Registries.ENCHANTMENT_PROVIDER, BuiltInRegistries.ITEM.getKey(stack.getItem()).withPrefix("exotic_catalysts/"));
                EnchantmentHelper.enchantItemFromProvider(stack, server.registryAccess(), r, server.getCurrentDifficultyAt(player.blockPosition()), player.getRandom());
            }
        });
    }
}

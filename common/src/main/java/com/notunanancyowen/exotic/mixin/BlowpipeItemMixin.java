package com.notunanancyowen.exotic.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.notunanancyowen.exotic.ExoticDrops;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemCooldowns;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Pseudo
@Mixin(targets = "com.notunanancyowen.darts.items.BlowpipeItem")
public abstract class BlowpipeItemMixin {
    @Inject(method = "use", at = @At("TAIL"))
    private void handleWindSong(Level level, Player player, InteractionHand interactionHand, CallbackInfoReturnable<InteractionResultHolder<ItemStack>> cir) {
        if(ExoticDrops.WIND_SONG != null && player.getItemInHand(interactionHand).is(ExoticDrops.WIND_SONG) && !player.getCooldowns().isOnCooldown(ExoticDrops.WIND_SONG) && player.addEffect(new MobEffectInstance(BuiltInRegistries.MOB_EFFECT.getHolder(ExoticDrops.SWIFT_GETAWAY_ID).orElseThrow(), 20, 0, true, true))) level.playSound(null, player.blockPosition(), ExoticDrops.WIND_SONG_USE, player.getSoundSource());
    }
    @Inject(method = "releaseUsing", at = @At("TAIL"))
    private void syncCooldowns(ItemStack itemStack, Level level, LivingEntity livingEntity, int i, CallbackInfo ci) {
        if(ExoticDrops.WIND_SONG != null && itemStack.is(ExoticDrops.WIND_SONG) && livingEntity.fallDistance <= 0F) livingEntity.addEffect(new MobEffectInstance(BuiltInRegistries.MOB_EFFECT.getHolder(ExoticDrops.SWIFT_GETAWAY_ID).orElseThrow(), 20 + i, 0, true, true));
    }
    @WrapOperation(method = "releaseUsing", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/ItemCooldowns;addCooldown(Lnet/minecraft/world/item/Item;I)V"), require = 0)
    private void syncCooldowns(ItemCooldowns itemCooldowns, Item item, int i, Operation<Void> original) {
        if(ExoticDrops.WIND_SONG != null) itemCooldowns.addCooldown(BuiltInRegistries.ITEM.get(ResourceLocation.fromNamespaceAndPath("darts", "blowpipe")) instanceof Item b && item != b ? b : ExoticDrops.WIND_SONG, i);
        original.call(itemCooldowns, item, i);
    }
}

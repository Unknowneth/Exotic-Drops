package com.notunanancyowen.exotic.mixin;

import com.mojang.datafixers.util.Function11;
import com.mojang.datafixers.util.Function3;
import com.mojang.datafixers.util.Function4;
import com.mojang.datafixers.util.Function6;
import com.notunanancyowen.exotic.ExoticDrops;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.item.Item;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import oshi.util.tuples.Triplet;

import java.util.Optional;

@Pseudo
@Mixin(targets = "com.notunanancyowen.spears.PseudoMixinTargets")
public class SpearsCompatMixin {
    @Shadow @Final private static Function3<Item.Properties, Float, Float, Item.Properties> addAttackRangeToDefaultItem;
    @Shadow @Final private static Function3<Item.Properties, Integer, String, Item.Properties> addSwingAnimationToDefaultItem;
    @Shadow @Final private static Function4<Item.Properties, Float, Boolean, Boolean, Item.Properties> addUseEffectsToDefaultItem;
    @Shadow @Final private static Function6<Item.Properties, Float, Boolean, Boolean, Optional<Holder<SoundEvent>>, Optional<Holder<SoundEvent>>, Item.Properties> addPiercingWeaponToDefaultItem;
    @Shadow @Final private static Function11<Item.Properties, Float, Integer, Integer, Optional<Triplet<Integer, Float, Float>>, Optional<Triplet<Integer, Float, Float>>, Optional<Triplet<Integer, Float, Float>>, Float, Float, Optional<Holder<SoundEvent>>, Optional<Holder<SoundEvent>>, Item.Properties> addKineticWeaponToDefaultItem;
    @Inject(method = "onFabricLoad", at = @At("TAIL"))
    private static void exoticDropsSpearCompatFabric(CallbackInfo ci) {
        ExoticDrops.SpearCompat.addAttackRangeToDefaultItem = addAttackRangeToDefaultItem;
        ExoticDrops.SpearCompat.addSwingAnimationToDefaultItem = addSwingAnimationToDefaultItem;
        ExoticDrops.SpearCompat.addUseEffectsToDefaultItem = addUseEffectsToDefaultItem;
        ExoticDrops.SpearCompat.addPiercingWeaponToDefaultItem = addPiercingWeaponToDefaultItem;
        ExoticDrops.SpearCompat.addKineticWeaponToDefaultItem = addKineticWeaponToDefaultItem;
        if(ExoticDrops.PHANTOM_PAIN_USE == null) Registry.register(BuiltInRegistries.SOUND_EVENT, ResourceLocation.fromNamespaceAndPath(ExoticDrops.MOD_ID, "item.phantom_spear.use"), ExoticDrops.PHANTOM_PAIN_USE = SoundEvent.createVariableRangeEvent(ResourceLocation.fromNamespaceAndPath(ExoticDrops.MOD_ID, "item.phantom_spear.use")));
        if(ExoticDrops.PHANTOM_PAIN_HIT == null) Registry.register(BuiltInRegistries.SOUND_EVENT, ResourceLocation.fromNamespaceAndPath(ExoticDrops.MOD_ID, "item.phantom_spear.hit"), ExoticDrops.PHANTOM_PAIN_HIT = SoundEvent.createVariableRangeEvent(ResourceLocation.fromNamespaceAndPath(ExoticDrops.MOD_ID, "item.phantom_spear.hit")));
        Registry.register(BuiltInRegistries.ITEM, ResourceLocation.fromNamespaceAndPath(ExoticDrops.MOD_ID, "phantom_spear"), ExoticDrops.makePhantomSpear());
    }
    @Inject(method = "onNeoForgeLoad", at = @At("TAIL"))
    private static void exoticDropsSpearCompatNeoForge(CallbackInfo ci) {
        ExoticDrops.SpearCompat.addAttackRangeToDefaultItem = addAttackRangeToDefaultItem;
        ExoticDrops.SpearCompat.addSwingAnimationToDefaultItem = addSwingAnimationToDefaultItem;
        ExoticDrops.SpearCompat.addUseEffectsToDefaultItem = addUseEffectsToDefaultItem;
        ExoticDrops.SpearCompat.addPiercingWeaponToDefaultItem = addPiercingWeaponToDefaultItem;
        ExoticDrops.SpearCompat.addKineticWeaponToDefaultItem = addKineticWeaponToDefaultItem;
    }
}

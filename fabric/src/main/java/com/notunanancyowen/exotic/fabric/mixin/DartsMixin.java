package com.notunanancyowen.exotic.fabric.mixin;

import com.notunanancyowen.exotic.ExoticDrops;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.function.Function;

@Pseudo
@Mixin(targets = "com.notunanancyowen.darts.Darts")
public class DartsMixin {
    @Shadow @Final private static Function<Item.Properties, Item> makeBlowpipe;
    @Inject(method = "makeDefaultBlowpipe", at = @At("HEAD"))
    private static void forceLoadWindSong(CallbackInfoReturnable<Item> cir) {
        if(ExoticDrops.WIND_SONG == null) Registry.register(BuiltInRegistries.ITEM, ResourceLocation.fromNamespaceAndPath(ExoticDrops.MOD_ID, "wind_song"), ExoticDrops.WIND_SONG = makeBlowpipe.apply(ExoticDrops.defaultExoticItemProperties()));
    }
}


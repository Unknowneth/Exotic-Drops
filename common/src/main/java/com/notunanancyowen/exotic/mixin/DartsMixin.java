package com.notunanancyowen.exotic.mixin;

import com.notunanancyowen.exotic.ExoticDrops;
import net.minecraft.world.item.Item;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;

import java.util.function.Function;

@Pseudo
@Mixin(targets = "com.notunanancyowen.darts.Darts")
public class DartsMixin {
    @Shadow @Final private static Function<Item.Properties, Item> makeBlowpipe;
    static {
        ExoticDrops.DartsCompat.blowpipeSupplier = makeBlowpipe;
    }
}


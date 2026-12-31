package com.notunanancyowen.exotic.fabric;

import com.notunanancyowen.exotic.entities.SonicBoomerangEntity;
import com.notunanancyowen.exotic.entities.WitheringEdgeEntity;
import com.notunanancyowen.exotic.packets.RocketBootsFlyPacket;
import com.notunanancyowen.exotic.packets.ShootBlackCleaverPacket;
import net.fabricmc.api.ModInitializer;

import com.notunanancyowen.exotic.ExoticDrops;
import net.fabricmc.fabric.api.client.item.v1.ItemTooltipCallback;
import net.fabricmc.fabric.api.item.v1.DefaultItemComponentEvents;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.fabricmc.fabric.api.loot.v3.LootTableEvents;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.fabricmc.fabric.api.object.builder.v1.trade.TradeOfferHelper;
import net.fabricmc.fabric.api.particle.v1.FabricParticleTypes;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.npc.VillagerTrades;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.storage.loot.BuiltInLootTables;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.providers.number.UniformGenerator;

public final class ExoticDropsFabric implements ModInitializer {
    @SuppressWarnings("unchecked") @Override public void onInitialize() {
        ExoticDrops.ExtraBowsMod = FabricLoader.getInstance().isModLoaded("bows");
        ExoticDrops.Modefite = FabricLoader.getInstance().isModLoaded("modefite");
        Registry.register(BuiltInRegistries.ITEM, ResourceLocation.fromNamespaceAndPath(ExoticDrops.MOD_ID, "black_cleaver"), ExoticDrops.makeBlackCleaver());
        Registry.register(BuiltInRegistries.ITEM, ResourceLocation.fromNamespaceAndPath(ExoticDrops.MOD_ID, "blaze_bow"), ExoticDrops.makeBlazeBow());
        Registry.register(BuiltInRegistries.ITEM, ResourceLocation.fromNamespaceAndPath(ExoticDrops.MOD_ID, "redstone_re_repeater"), ExoticDrops.makeAutoCrossbow());
        Registry.register(BuiltInRegistries.ITEM, ResourceLocation.fromNamespaceAndPath(ExoticDrops.MOD_ID, "sonic_boomerang"), ExoticDrops.makeSonicBoomerang());
        Registry.register(BuiltInRegistries.ITEM, ResourceLocation.fromNamespaceAndPath(ExoticDrops.MOD_ID, "rocket_boots"), ExoticDrops.makeRocketBoots());
        if(ExoticDrops.DartsCompat.blowpipeSupplier != null) Registry.register(BuiltInRegistries.ITEM, ResourceLocation.fromNamespaceAndPath(ExoticDrops.MOD_ID, "wind_song"), ExoticDrops.makeWindSong());
        Registry.register(BuiltInRegistries.SOUND_EVENT, ResourceLocation.fromNamespaceAndPath(ExoticDrops.MOD_ID, "item.black_spindle.shoot"), ExoticDrops.BLACK_SPINDLE_SHOOT = SoundEvent.createVariableRangeEvent(ResourceLocation.fromNamespaceAndPath(ExoticDrops.MOD_ID, "item.black_spindle.shoot")));
        Registry.register(BuiltInRegistries.SOUND_EVENT, ResourceLocation.fromNamespaceAndPath(ExoticDrops.MOD_ID, "item.blaze_bow.use"), ExoticDrops.BLAZE_BOW_USE = SoundEvent.createVariableRangeEvent(ResourceLocation.fromNamespaceAndPath(ExoticDrops.MOD_ID, "item.blaze_bow.use")));
        Registry.register(BuiltInRegistries.SOUND_EVENT, ResourceLocation.fromNamespaceAndPath(ExoticDrops.MOD_ID, "item.blaze_bow.ready"), ExoticDrops.BLAZE_BOW_READY = SoundEvent.createVariableRangeEvent(ResourceLocation.fromNamespaceAndPath(ExoticDrops.MOD_ID, "item.blaze_bow.ready")));
        Registry.register(BuiltInRegistries.SOUND_EVENT, ResourceLocation.fromNamespaceAndPath(ExoticDrops.MOD_ID, "item.redstone_re_repeater.ready"), ExoticDrops.REDSTONE_AUTO_CROSSBOW_READY = SoundEvent.createVariableRangeEvent(ResourceLocation.fromNamespaceAndPath(ExoticDrops.MOD_ID, "item.redstone_re_repeater.ready")));
        Registry.register(BuiltInRegistries.SOUND_EVENT, ResourceLocation.fromNamespaceAndPath(ExoticDrops.MOD_ID, "item.wind_song.use"), ExoticDrops.WIND_SONG_USE = SoundEvent.createVariableRangeEvent(ResourceLocation.fromNamespaceAndPath(ExoticDrops.MOD_ID, "item.wind_song.use")));
        Registry.register(BuiltInRegistries.SOUND_EVENT, ResourceLocation.fromNamespaceAndPath(ExoticDrops.MOD_ID, "item.sonic_boomerang.throw"), ExoticDrops.SONIC_BOOMERANG_THROW = SoundEvent.createVariableRangeEvent(ResourceLocation.fromNamespaceAndPath(ExoticDrops.MOD_ID, "item.sonic_boomerang.throw")));
        Registry.register(BuiltInRegistries.SOUND_EVENT, ResourceLocation.fromNamespaceAndPath(ExoticDrops.MOD_ID, "item.sonic_boomerang.hit"), ExoticDrops.SONIC_BOOMERANG_HIT = SoundEvent.createVariableRangeEvent(ResourceLocation.fromNamespaceAndPath(ExoticDrops.MOD_ID, "item.sonic_boomerang.hit")));
        if(ExoticDrops.PHANTOM_PAIN_USE == null) Registry.register(BuiltInRegistries.SOUND_EVENT, ResourceLocation.fromNamespaceAndPath(ExoticDrops.MOD_ID, "item.phantom_spear.use"), ExoticDrops.PHANTOM_PAIN_USE = SoundEvent.createVariableRangeEvent(ResourceLocation.fromNamespaceAndPath(ExoticDrops.MOD_ID, "item.phantom_spear.use")));
        if(ExoticDrops.PHANTOM_PAIN_HIT == null) Registry.register(BuiltInRegistries.SOUND_EVENT, ResourceLocation.fromNamespaceAndPath(ExoticDrops.MOD_ID, "item.phantom_spear.hit"), ExoticDrops.PHANTOM_PAIN_HIT = SoundEvent.createVariableRangeEvent(ResourceLocation.fromNamespaceAndPath(ExoticDrops.MOD_ID, "item.phantom_spear.hit")));
        Registry.register(BuiltInRegistries.SOUND_EVENT, ResourceLocation.fromNamespaceAndPath(ExoticDrops.MOD_ID, "item.rocket_boots.fly"), ExoticDrops.ROCKET_BOOTS_FLY = SoundEvent.createVariableRangeEvent(ResourceLocation.fromNamespaceAndPath(ExoticDrops.MOD_ID, "item.rocket_boots.fly")));
        Registry.register(BuiltInRegistries.ENTITY_TYPE, ResourceLocation.fromNamespaceAndPath(ExoticDrops.MOD_ID, "sonic_boomerang"), ExoticDrops.SONIC_BOOMERANG_ENTITY = EntityType.Builder.<SonicBoomerangEntity>of(SonicBoomerangEntity::new, MobCategory.MISC).sized(0.5F, 0.1F).eyeHeight(0.05F).clientTrackingRange(4).updateInterval(20).build("sonic_boomerang"));
        Registry.register(BuiltInRegistries.ENTITY_TYPE, ResourceLocation.fromNamespaceAndPath(ExoticDrops.MOD_ID, "withering_edge"), ExoticDrops.WITHERING_EDGE = EntityType.Builder.<WitheringEdgeEntity>of(WitheringEdgeEntity::new, MobCategory.MISC).sized(1.0F, 0.1F).eyeHeight(0.05F).clientTrackingRange(4).updateInterval(20).build("withering_edge"));
        Registry.register(BuiltInRegistries.PARTICLE_TYPE, ResourceLocation.fromNamespaceAndPath(ExoticDrops.MOD_ID, "rocket_boots"), ExoticDrops.ROCKET_BOOTS_THRUST = FabricParticleTypes.simple());
        Registry.registerForHolder(BuiltInRegistries.MOB_EFFECT, ExoticDrops.SWIFT_GETAWAY_ID, ExoticDrops.makeSwiftGetaway());
        Registry.registerForHolder(BuiltInRegistries.MOB_EFFECT, ExoticDrops.FLIGHT_RESPONSE_ID, ExoticDrops.makePhantomSpearBuffs(false));
        Registry.registerForHolder(BuiltInRegistries.MOB_EFFECT, ExoticDrops.FIGHT_RESPONSE_ID, ExoticDrops.makePhantomSpearBuffs(true));
        PayloadTypeRegistry.playC2S().register(RocketBootsFlyPacket.ID, RocketBootsFlyPacket.PACKET_CODEC);
        ServerPlayNetworking.registerGlobalReceiver(RocketBootsFlyPacket.ID, (packet, context) -> packet.trigger(context.player().level()));
        PayloadTypeRegistry.playC2S().register(ShootBlackCleaverPacket.ID, ShootBlackCleaverPacket.PACKET_CODEC);
        ServerPlayNetworking.registerGlobalReceiver(ShootBlackCleaverPacket.ID, (packet, context) -> packet.trigger(context.player().level()));
        if(ExoticDrops.ExtraBowsMod) DefaultItemComponentEvents.MODIFY.register((context) -> {
            context.modify(ExoticDrops.BLAZE_BOW, builder -> {
                if(BuiltInRegistries.DATA_COMPONENT_TYPE.containsKey(ResourceLocation.fromNamespaceAndPath("bows", "ranged_damage"))) builder.set((DataComponentType<Float>)BuiltInRegistries.DATA_COMPONENT_TYPE.get(ResourceLocation.fromNamespaceAndPath("bows", "ranged_damage")), 3F);
                if(BuiltInRegistries.DATA_COMPONENT_TYPE.containsKey(ResourceLocation.fromNamespaceAndPath("bows", "strafe_speed"))) builder.set((DataComponentType<Float>)BuiltInRegistries.DATA_COMPONENT_TYPE.get(ResourceLocation.fromNamespaceAndPath("bows", "strafe_speed")), 0.6F);
                builder.build();
            });
            context.modify(ExoticDrops.REDSTONE_AUTO_CROSSBOW, builder -> {
                if(BuiltInRegistries.DATA_COMPONENT_TYPE.containsKey(ResourceLocation.fromNamespaceAndPath("bows", "ranged_damage"))) builder.set((DataComponentType<Float>)BuiltInRegistries.DATA_COMPONENT_TYPE.get(ResourceLocation.fromNamespaceAndPath("bows", "ranged_damage")), 5F);
                if(BuiltInRegistries.DATA_COMPONENT_TYPE.containsKey(ResourceLocation.fromNamespaceAndPath("bows", "strafe_speed"))) builder.set((DataComponentType<Float>)BuiltInRegistries.DATA_COMPONENT_TYPE.get(ResourceLocation.fromNamespaceAndPath("bows", "strafe_speed")), 1F);
                builder.build();
            });
            context.modify(ExoticDrops.SONIC_BOOMERANG_ITEM, builder -> {
                if(BuiltInRegistries.DATA_COMPONENT_TYPE.containsKey(ResourceLocation.fromNamespaceAndPath("bows", "ranged_damage"))) builder.set((DataComponentType<Float>)BuiltInRegistries.DATA_COMPONENT_TYPE.get(ResourceLocation.fromNamespaceAndPath("bows", "ranged_damage")), 7F);
                if(BuiltInRegistries.DATA_COMPONENT_TYPE.containsKey(ResourceLocation.fromNamespaceAndPath("bows", "strafe_speed"))) builder.set((DataComponentType<Float>)BuiltInRegistries.DATA_COMPONENT_TYPE.get(ResourceLocation.fromNamespaceAndPath("bows", "strafe_speed")), 1F);
                builder.build();
            });
            if(ExoticDrops.WIND_SONG != null) context.modify(ExoticDrops.WIND_SONG, builder -> {
                if(BuiltInRegistries.DATA_COMPONENT_TYPE.containsKey(ResourceLocation.fromNamespaceAndPath("bows", "ranged_damage"))) builder.set((DataComponentType<Float>)BuiltInRegistries.DATA_COMPONENT_TYPE.get(ResourceLocation.fromNamespaceAndPath("bows", "ranged_damage")), 4F);
                if(BuiltInRegistries.DATA_COMPONENT_TYPE.containsKey(ResourceLocation.fromNamespaceAndPath("bows", "strafe_speed"))) builder.set((DataComponentType<Float>)BuiltInRegistries.DATA_COMPONENT_TYPE.get(ResourceLocation.fromNamespaceAndPath("bows", "strafe_speed")), 1F);
                builder.build();
            });
        });
        TradeOfferHelper.registerWanderingTraderOffers(1, itemListings -> {
            itemListings.add(new VillagerTrades.ItemsAndEmeraldsToItems(Items.BLAZE_ROD, 64, 64, ExoticDrops.BLAZE_BOW, 1, 1, 100, 1F));
            if(ExoticDrops.PHANTOM_SPEAR != null) itemListings.add(new VillagerTrades.ItemsAndEmeraldsToItems(Items.PHANTOM_MEMBRANE, 64, 64, ExoticDrops.PHANTOM_SPEAR, 1, 1, 100, 1F));
            if(ExoticDrops.WIND_SONG != null) itemListings.add(new VillagerTrades.ItemsAndEmeraldsToItems(Items.BREEZE_ROD, 64, 64, ExoticDrops.WIND_SONG, 1, 1, 100, 1F));
        });
        LootTableEvents.MODIFY.register((resourceKey, builder, source, provider) -> {
            if(resourceKey == EntityType.WITHER.getDefaultLootTable()) builder.withPool(LootPool.lootPool().add(LootItem.lootTableItem(ExoticDrops.BLACK_CLEAVER)).setRolls(UniformGenerator.between(1F, 1F)));
            if(resourceKey == EntityType.BLAZE.getDefaultLootTable()) builder.withPool(LootPool.lootPool().add(LootItem.lootTableItem(ExoticDrops.BLAZE_BOW)).setRolls(UniformGenerator.between(-99F, 1F)));
            if(resourceKey == EntityType.RAVAGER.getDefaultLootTable()) builder.withPool(LootPool.lootPool().add(LootItem.lootTableItem(ExoticDrops.REDSTONE_AUTO_CROSSBOW)).setRolls(UniformGenerator.between(-9F, 1F)));
            if(resourceKey == EntityType.WARDEN.getDefaultLootTable()) builder.withPool(LootPool.lootPool().add(LootItem.lootTableItem(ExoticDrops.SONIC_BOOMERANG_ITEM)).setRolls(UniformGenerator.between(0F, 1F)));
            if(resourceKey == BuiltInLootTables.BASTION_TREASURE) builder.withPool(LootPool.lootPool().add(LootItem.lootTableItem(BuiltInRegistries.ITEM.get(ResourceLocation.fromNamespaceAndPath(ExoticDrops.MOD_ID, "rocket_boots")))).setRolls(UniformGenerator.between(0F, 1F)));
            if(ExoticDrops.PHANTOM_SPEAR != null && resourceKey == EntityType.PHANTOM.getDefaultLootTable()) builder.withPool(LootPool.lootPool().add(LootItem.lootTableItem(ExoticDrops.PHANTOM_SPEAR)).setRolls(UniformGenerator.between(-99F, 1F)));
            if(ExoticDrops.WIND_SONG != null && resourceKey == EntityType.BREEZE.getDefaultLootTable()) builder.withPool(LootPool.lootPool().add(LootItem.lootTableItem(ExoticDrops.WIND_SONG)).setRolls(UniformGenerator.between(-99F, 1F)));
        });
        ItemGroupEvents.modifyEntriesEvent(CreativeModeTabs.COMBAT).register((itemGroup) -> {
            itemGroup.addAfter(Items.NETHERITE_SWORD, ExoticDrops.BLACK_CLEAVER);
            if(ExoticDrops.ExtraBowsMod && BuiltInRegistries.ITEM.get(ResourceLocation.fromNamespaceAndPath("bows", "netherite_bow")) instanceof Item item && itemGroup.getDisplayStacks().contains(item.getDefaultInstance())) itemGroup.addAfter(item, ExoticDrops.BLAZE_BOW);
            else itemGroup.addBefore(Items.CROSSBOW, ExoticDrops.BLAZE_BOW);
            if(ExoticDrops.ExtraBowsMod && BuiltInRegistries.ITEM.get(ResourceLocation.fromNamespaceAndPath("bows", "netherite_crossbow")) instanceof Item item && itemGroup.getDisplayStacks().contains(item.getDefaultInstance())) itemGroup.addAfter(item, ExoticDrops.REDSTONE_AUTO_CROSSBOW);
            else itemGroup.addBefore(Items.FIREWORK_ROCKET, ExoticDrops.REDSTONE_AUTO_CROSSBOW);
            itemGroup.addAfter(Items.MACE, ExoticDrops.SONIC_BOOMERANG_ITEM);
            if(ExoticDrops.PHANTOM_SPEAR != null) if(BuiltInRegistries.ITEM.get(ResourceLocation.withDefaultNamespace("netherite_spear")) instanceof Item item && itemGroup.getDisplayStacks().contains(item.getDefaultInstance())) itemGroup.addAfter(item, ExoticDrops.PHANTOM_SPEAR);
            else itemGroup.addBefore(Items.WOODEN_AXE, ExoticDrops.PHANTOM_SPEAR);
            if(ExoticDrops.WIND_SONG != null) if(FabricLoader.getInstance().isModLoaded("darts") && BuiltInRegistries.ITEM.get(ResourceLocation.fromNamespaceAndPath("darts", "blowpipe")) instanceof Item item && itemGroup.getDisplayStacks().contains(item.getDefaultInstance())) itemGroup.addAfter(item, ExoticDrops.WIND_SONG);
            else itemGroup.addBefore(Items.BOW, ExoticDrops.WIND_SONG);

        });
        ItemGroupEvents.modifyEntriesEvent(CreativeModeTabs.TOOLS_AND_UTILITIES).register((itemGroup) -> itemGroup.addAfter(Items.ELYTRA, ExoticDrops.ROCKET_BOOTS));
        ItemTooltipCallback.EVENT.register(ExoticDrops::handleTooltips);
    }
}

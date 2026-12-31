package com.notunanancyowen.exotic.neoforge;

import com.notunanancyowen.exotic.entities.SonicBoomerangEntity;
import com.notunanancyowen.exotic.entities.SonicBoomerangRenderer;
import com.notunanancyowen.exotic.entities.WitheringEdgeEntity;
import com.notunanancyowen.exotic.entities.WitheringEdgeRenderer;
import com.notunanancyowen.exotic.items.BlazeBowItem;
import com.notunanancyowen.exotic.packets.RocketBootsFlyPacket;
import com.notunanancyowen.exotic.packets.ShootBlackCleaverPacket;
import com.notunanancyowen.exotic.particles.RocketBootsFlames;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.item.ItemProperties;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.npc.VillagerTrades;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.ChargedProjectiles;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.storage.loot.BuiltInLootTables;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.providers.number.UniformGenerator;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.Mod;

import com.notunanancyowen.exotic.ExoticDrops;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.RegisterParticleProvidersEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.event.LootTableLoadEvent;
import net.neoforged.neoforge.event.ModifyDefaultComponentsEvent;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.village.WandererTradesEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.registries.RegisterEvent;


@Mod(ExoticDrops.MOD_ID)
public final class ExoticDropsNeoForge {
    public ExoticDropsNeoForge(IEventBus modEventBus) {
        ExoticDrops.ExtraBowsMod = ModList.get().isLoaded("bows");
        ExoticDrops.Modefite = ModList.get().isLoaded("modefite");
        modEventBus.addListener(this::registerItems);
        modEventBus.addListener(this::modifyComponents);
        modEventBus.addListener(this::buildCreativeTabs);
        modEventBus.addListener(this::registerPayloads);
        NeoForge.EVENT_BUS.addListener(this::modifyWandererTrades);
        NeoForge.EVENT_BUS.addListener(this::modifyLootTables);
        NeoForge.EVENT_BUS.addListener(this::modifyDescription);
    }
    private void registerItems(final RegisterEvent event) {
        event.register(Registries.ENTITY_TYPE, register -> {
            register.register(ResourceLocation.fromNamespaceAndPath(ExoticDrops.MOD_ID, "sonic_boomerang"), ExoticDrops.SONIC_BOOMERANG_ENTITY = EntityType.Builder.<SonicBoomerangEntity>of(SonicBoomerangEntity::new, MobCategory.MISC).sized(0.5F, 0.1F).eyeHeight(0.05F).clientTrackingRange(4).updateInterval(20).build("sonic_boomerang"));
            register.register(ResourceLocation.fromNamespaceAndPath(ExoticDrops.MOD_ID, "withering_edge"), ExoticDrops.WITHERING_EDGE = EntityType.Builder.<WitheringEdgeEntity>of(WitheringEdgeEntity::new, MobCategory.MISC).sized(1.0F, 0.1F).eyeHeight(0.05F).clientTrackingRange(4).updateInterval(20).build("withering_edge"));
        });
        event.register(Registries.ITEM, registry -> {
            registry.register(ResourceLocation.fromNamespaceAndPath(ExoticDrops.MOD_ID, "black_cleaver"), ExoticDrops.makeBlackCleaver());
            registry.register(ResourceLocation.fromNamespaceAndPath(ExoticDrops.MOD_ID, "blaze_bow"), ExoticDrops.makeBlazeBow());
            registry.register(ResourceLocation.fromNamespaceAndPath(ExoticDrops.MOD_ID, "redstone_re_repeater"), ExoticDrops.makeAutoCrossbow());
            if(ExoticDrops.makePhantomSpear() instanceof Item item) registry.register(ResourceLocation.fromNamespaceAndPath(ExoticDrops.MOD_ID, "phantom_spear"), item);
            registry.register(ResourceLocation.fromNamespaceAndPath(ExoticDrops.MOD_ID, "sonic_boomerang"), ExoticDrops.makeSonicBoomerang());
            registry.register(ResourceLocation.fromNamespaceAndPath(ExoticDrops.MOD_ID, "rocket_boots"), ExoticDrops.makeRocketBoots());
            if(ExoticDrops.makeWindSong() instanceof Item item) registry.register(ResourceLocation.fromNamespaceAndPath(ExoticDrops.MOD_ID, "wind_song"), item);
        });
        event.register(Registries.MOB_EFFECT, register -> {
            register.register(ExoticDrops.SWIFT_GETAWAY_ID, ExoticDrops.makeSwiftGetaway());
            register.register(ExoticDrops.FLIGHT_RESPONSE_ID, ExoticDrops.makePhantomSpearBuffs(false));
            register.register(ExoticDrops.FIGHT_RESPONSE_ID, ExoticDrops.makePhantomSpearBuffs(true));
        });
        event.register(Registries.SOUND_EVENT, registry -> {
            registry.register(ResourceLocation.fromNamespaceAndPath(ExoticDrops.MOD_ID, "item.black_spindle.shoot"), ExoticDrops.BLACK_SPINDLE_SHOOT = SoundEvent.createVariableRangeEvent(ResourceLocation.fromNamespaceAndPath(ExoticDrops.MOD_ID, "item.black_spindle.shoot")));
            registry.register(ResourceLocation.fromNamespaceAndPath(ExoticDrops.MOD_ID, "item.blaze_bow.use"), ExoticDrops.BLAZE_BOW_USE = SoundEvent.createVariableRangeEvent(ResourceLocation.fromNamespaceAndPath(ExoticDrops.MOD_ID, "item.blaze_bow.use")));
            registry.register(ResourceLocation.fromNamespaceAndPath(ExoticDrops.MOD_ID, "item.blaze_bow.ready"), ExoticDrops.BLAZE_BOW_READY = SoundEvent.createVariableRangeEvent(ResourceLocation.fromNamespaceAndPath(ExoticDrops.MOD_ID, "item.blaze_bow.ready")));
            registry.register(ResourceLocation.fromNamespaceAndPath(ExoticDrops.MOD_ID, "item.redstone_re_repeater.ready"), ExoticDrops.REDSTONE_AUTO_CROSSBOW_READY = SoundEvent.createVariableRangeEvent(ResourceLocation.fromNamespaceAndPath(ExoticDrops.MOD_ID, "item.redstone_re_repeater.ready")));
            registry.register(ResourceLocation.fromNamespaceAndPath(ExoticDrops.MOD_ID, "item.wind_song.use"), ExoticDrops.WIND_SONG_USE = SoundEvent.createVariableRangeEvent(ResourceLocation.fromNamespaceAndPath(ExoticDrops.MOD_ID, "item.wind_song.use")));
            registry.register(ResourceLocation.fromNamespaceAndPath(ExoticDrops.MOD_ID, "item.sonic_boomerang.throw"), ExoticDrops.SONIC_BOOMERANG_THROW = SoundEvent.createVariableRangeEvent(ResourceLocation.fromNamespaceAndPath(ExoticDrops.MOD_ID, "item.sonic_boomerang.throw")));
            registry.register(ResourceLocation.fromNamespaceAndPath(ExoticDrops.MOD_ID, "item.sonic_boomerang.hit"), ExoticDrops.SONIC_BOOMERANG_HIT = SoundEvent.createVariableRangeEvent(ResourceLocation.fromNamespaceAndPath(ExoticDrops.MOD_ID, "item.sonic_boomerang.hit")));
            registry.register(ResourceLocation.fromNamespaceAndPath(ExoticDrops.MOD_ID, "item.phantom_spear.use"), ExoticDrops.PHANTOM_PAIN_USE = SoundEvent.createVariableRangeEvent(ResourceLocation.fromNamespaceAndPath(ExoticDrops.MOD_ID, "item.phantom_spear.use")));
            registry.register(ResourceLocation.fromNamespaceAndPath(ExoticDrops.MOD_ID, "item.phantom_spear.hit"), ExoticDrops.PHANTOM_PAIN_HIT = SoundEvent.createVariableRangeEvent(ResourceLocation.fromNamespaceAndPath(ExoticDrops.MOD_ID, "item.phantom_spear.hit")));
            registry.register(ResourceLocation.fromNamespaceAndPath(ExoticDrops.MOD_ID, "item.rocket_boots.fly"), ExoticDrops.ROCKET_BOOTS_FLY = SoundEvent.createVariableRangeEvent(ResourceLocation.fromNamespaceAndPath(ExoticDrops.MOD_ID, "item.rocket_boots.fly")));
        });
        event.register(Registries.PARTICLE_TYPE, registry -> {
            registry.register(ResourceLocation.fromNamespaceAndPath(ExoticDrops.MOD_ID, "rocket_boots"), ExoticDrops.ROCKET_BOOTS_THRUST = new SimpleParticleType(false));
        });
    }
    @SuppressWarnings("unchecked")
    private void modifyComponents(ModifyDefaultComponentsEvent event) {
        if(!ExoticDrops.ExtraBowsMod) return;
        event.modify(ExoticDrops.BLAZE_BOW, builder -> {
            if(BuiltInRegistries.DATA_COMPONENT_TYPE.containsKey(ResourceLocation.fromNamespaceAndPath("bows", "ranged_damage"))) builder.set((DataComponentType<Float>)BuiltInRegistries.DATA_COMPONENT_TYPE.get(ResourceLocation.fromNamespaceAndPath("bows", "ranged_damage")), 3F);
            if(BuiltInRegistries.DATA_COMPONENT_TYPE.containsKey(ResourceLocation.fromNamespaceAndPath("bows", "strafe_speed"))) builder.set((DataComponentType<Float>)BuiltInRegistries.DATA_COMPONENT_TYPE.get(ResourceLocation.fromNamespaceAndPath("bows", "strafe_speed")), 0.6F);
            builder.build();
        });
        event.modify(ExoticDrops.REDSTONE_AUTO_CROSSBOW, builder -> {
            if(BuiltInRegistries.DATA_COMPONENT_TYPE.containsKey(ResourceLocation.fromNamespaceAndPath("bows", "ranged_damage"))) builder.set((DataComponentType<Float>)BuiltInRegistries.DATA_COMPONENT_TYPE.get(ResourceLocation.fromNamespaceAndPath("bows", "ranged_damage")), 5F);
            if(BuiltInRegistries.DATA_COMPONENT_TYPE.containsKey(ResourceLocation.fromNamespaceAndPath("bows", "strafe_speed"))) builder.set((DataComponentType<Float>)BuiltInRegistries.DATA_COMPONENT_TYPE.get(ResourceLocation.fromNamespaceAndPath("bows", "strafe_speed")), 1F);
            builder.build();
        });
        event.modify(ExoticDrops.SONIC_BOOMERANG_ITEM, builder -> {
            if(BuiltInRegistries.DATA_COMPONENT_TYPE.containsKey(ResourceLocation.fromNamespaceAndPath("bows", "ranged_damage"))) builder.set((DataComponentType<Float>)BuiltInRegistries.DATA_COMPONENT_TYPE.get(ResourceLocation.fromNamespaceAndPath("bows", "ranged_damage")), 7F);
            if(BuiltInRegistries.DATA_COMPONENT_TYPE.containsKey(ResourceLocation.fromNamespaceAndPath("bows", "strafe_speed"))) builder.set((DataComponentType<Float>)BuiltInRegistries.DATA_COMPONENT_TYPE.get(ResourceLocation.fromNamespaceAndPath("bows", "strafe_speed")), 1F);
            builder.build();
        });
        if(ExoticDrops.WIND_SONG != null) event.modify(ExoticDrops.WIND_SONG, builder -> {
            if(BuiltInRegistries.DATA_COMPONENT_TYPE.containsKey(ResourceLocation.fromNamespaceAndPath("bows", "ranged_damage"))) builder.set((DataComponentType<Float>)BuiltInRegistries.DATA_COMPONENT_TYPE.get(ResourceLocation.fromNamespaceAndPath("bows", "ranged_damage")), 4F);
            if(BuiltInRegistries.DATA_COMPONENT_TYPE.containsKey(ResourceLocation.fromNamespaceAndPath("bows", "strafe_speed"))) builder.set((DataComponentType<Float>)BuiltInRegistries.DATA_COMPONENT_TYPE.get(ResourceLocation.fromNamespaceAndPath("bows", "strafe_speed")), 1F);
            builder.build();
        });
    }
    private void buildCreativeTabs(BuildCreativeModeTabContentsEvent event) {
        if(event.getTabKey() == CreativeModeTabs.COMBAT) {
            event.insertAfter(Items.NETHERITE_SWORD.getDefaultInstance(), ExoticDrops.BLACK_CLEAVER.getDefaultInstance(), CreativeModeTab.TabVisibility.PARENT_AND_SEARCH_TABS);
            event.insertBefore(Items.CROSSBOW.getDefaultInstance(), ExoticDrops.BLAZE_BOW.getDefaultInstance(), CreativeModeTab.TabVisibility.PARENT_AND_SEARCH_TABS);
            event.insertBefore(Items.FIREWORK_ROCKET.getDefaultInstance(), ExoticDrops.REDSTONE_AUTO_CROSSBOW.getDefaultInstance(), CreativeModeTab.TabVisibility.PARENT_AND_SEARCH_TABS);
            event.insertAfter(Items.MACE.getDefaultInstance(), ExoticDrops.SONIC_BOOMERANG_ITEM.getDefaultInstance(), CreativeModeTab.TabVisibility.PARENT_AND_SEARCH_TABS);
            if(ExoticDrops.PHANTOM_SPEAR != null) event.insertBefore(Items.WOODEN_AXE.getDefaultInstance(), ExoticDrops.PHANTOM_SPEAR.getDefaultInstance(), CreativeModeTab.TabVisibility.PARENT_AND_SEARCH_TABS);
            if(ExoticDrops.WIND_SONG != null) event.insertBefore(Items.BOW.getDefaultInstance(), ExoticDrops.WIND_SONG.getDefaultInstance(), CreativeModeTab.TabVisibility.PARENT_AND_SEARCH_TABS);
        }
        if(event.getTabKey() == CreativeModeTabs.TOOLS_AND_UTILITIES) event.insertAfter(Items.ELYTRA.getDefaultInstance(), ExoticDrops.ROCKET_BOOTS.getDefaultInstance(), CreativeModeTab.TabVisibility.PARENT_AND_SEARCH_TABS);
    }
    private void modifyWandererTrades(WandererTradesEvent event) {
        event.getRareTrades().add(new VillagerTrades.ItemsAndEmeraldsToItems(Items.BLAZE_ROD, 64, 64, ExoticDrops.BLAZE_BOW, 1, 1, 100, 1F));
        if(ExoticDrops.PHANTOM_SPEAR != null) event.getRareTrades().add(new VillagerTrades.ItemsAndEmeraldsToItems(Items.PHANTOM_MEMBRANE, 64, 64, ExoticDrops.PHANTOM_SPEAR, 1, 1, 100, 1F));
        if(ExoticDrops.WIND_SONG != null) event.getRareTrades().add(new VillagerTrades.ItemsAndEmeraldsToItems(Items.BREEZE_ROD, 64, 64, ExoticDrops.WIND_SONG, 1, 1, 100, 1F));
    }
    private void modifyLootTables(LootTableLoadEvent event) {
        if(event.getKey() == EntityType.WITHER.getDefaultLootTable()) event.getTable().addPool(LootPool.lootPool().add(LootItem.lootTableItem(ExoticDrops.BLACK_CLEAVER)).setRolls(UniformGenerator.between(1F, 1F)).build());
        if(event.getKey() == EntityType.BLAZE.getDefaultLootTable()) event.getTable().addPool(LootPool.lootPool().add(LootItem.lootTableItem(ExoticDrops.BLAZE_BOW)).setRolls(UniformGenerator.between(-99F, 1F)).build());
        if(event.getKey() == EntityType.RAVAGER.getDefaultLootTable()) event.getTable().addPool(LootPool.lootPool().add(LootItem.lootTableItem(ExoticDrops.REDSTONE_AUTO_CROSSBOW)).setRolls(UniformGenerator.between(-9F, 1F)).build());
        if(event.getKey() == EntityType.WARDEN.getDefaultLootTable()) event.getTable().addPool(LootPool.lootPool().add(LootItem.lootTableItem(ExoticDrops.SONIC_BOOMERANG_ITEM)).setRolls(UniformGenerator.between(0F, 1F)).build());
        if(event.getKey() == BuiltInLootTables.BASTION_TREASURE) event.getTable().addPool(LootPool.lootPool().add(LootItem.lootTableItem(BuiltInRegistries.ITEM.get(ResourceLocation.fromNamespaceAndPath(ExoticDrops.MOD_ID, "rocket_boots")))).setRolls(UniformGenerator.between(0F, 1F)).build());
        if(ExoticDrops.PHANTOM_SPEAR != null && event.getKey() == EntityType.PHANTOM.getDefaultLootTable()) event.getTable().addPool(LootPool.lootPool().add(LootItem.lootTableItem(ExoticDrops.PHANTOM_SPEAR)).setRolls(UniformGenerator.between(-99F, 1F)).build());
        if(ExoticDrops.WIND_SONG != null && event.getKey() == EntityType.BREEZE.getDefaultLootTable()) event.getTable().addPool(LootPool.lootPool().add(LootItem.lootTableItem(ExoticDrops.WIND_SONG)).setRolls(UniformGenerator.between(-99F, 1F)).build());
    }
    private void modifyDescription(ItemTooltipEvent event) {
        ExoticDrops.handleTooltips(event.getItemStack(), event.getContext(), event.getFlags(), event.getToolTip());
    }
    private void registerPayloads(final RegisterPayloadHandlersEvent event) {
        var registry = event.registrar("1");
        registry.playToServer(RocketBootsFlyPacket.ID, RocketBootsFlyPacket.PACKET_CODEC, (packet, context) -> packet.trigger(context.player().level()));
        registry.playToServer(ShootBlackCleaverPacket.ID, ShootBlackCleaverPacket.PACKET_CODEC, (packet, context) -> packet.trigger(context.player().level()));
    }
    @EventBusSubscriber(modid = ExoticDrops.MOD_ID, value = Dist.CLIENT)
    public static class ClientModEvents {
        @SubscribeEvent public static void registerItemAnimations(final FMLClientSetupEvent clientSetupEvent) {
            clientSetupEvent.enqueueWork(() -> {
                ItemProperties.register(ExoticDrops.BLACK_CLEAVER, ResourceLocation.fromNamespaceAndPath(ExoticDrops.MOD_ID, "projectile"), (itemStack, clientLevel, livingEntity, i) -> livingEntity == null && clientLevel != null && itemStack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag().contains("projectile") ? Math.max(clientLevel.getGameTime() % 4F / 4F, 0.01F)  : 0.0F);
                ItemProperties.register(ExoticDrops.BLAZE_BOW, ResourceLocation.fromNamespaceAndPath(ExoticDrops.MOD_ID, "pull"), (itemStack, clientLevel, livingEntity, i) -> livingEntity == null ? 0.0F : livingEntity.getUseItem() != itemStack ? 0.0F : (float)(itemStack.getUseDuration(livingEntity) - livingEntity.getUseItemRemainingTicks()) / 20.0F);
                ItemProperties.register(ExoticDrops.BLAZE_BOW, ResourceLocation.fromNamespaceAndPath(ExoticDrops.MOD_ID, "cooldown"), (itemStack, clientLevel, livingEntity, i) -> livingEntity instanceof Player player ? player.getCooldowns().getCooldownPercent(itemStack.getItem(), Minecraft.getInstance().getTimer().getGameTimeDeltaPartialTick(!Minecraft.getInstance().isPaused())) : livingEntity != null ? (float)itemStack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag().getInt("cooldown") / (float)BlazeBowItem.getCooldown() : 0.0F);
                ItemProperties.register(ExoticDrops.REDSTONE_AUTO_CROSSBOW, ResourceLocation.fromNamespaceAndPath(ExoticDrops.MOD_ID, "pull"), (itemStack, clientLevel, livingEntity, i) -> livingEntity instanceof Player player ? 1F - player.getCooldowns().getCooldownPercent(itemStack.getItem(), Minecraft.getInstance().getTimer().getGameTimeDeltaPartialTick(!Minecraft.getInstance().isPaused())) : 0.0F);
                ItemProperties.register(ExoticDrops.REDSTONE_AUTO_CROSSBOW, ResourceLocation.fromNamespaceAndPath(ExoticDrops.MOD_ID, "charged"), (itemStack, clientLevel, livingEntity, i) -> itemStack.get(DataComponents.CHARGED_PROJECTILES) instanceof ChargedProjectiles c ? c.isEmpty() ? 0.0F : c.getItems().stream().anyMatch(a -> a.is(Items.FIREWORK_ROCKET)) ? 1.0F : 0.5F : 0.0F);
                if(ExoticDrops.PHANTOM_SPEAR != null) {
                    ItemProperties.register(ExoticDrops.PHANTOM_SPEAR, ResourceLocation.fromNamespaceAndPath(ExoticDrops.MOD_ID, "attacking"), (itemStack, clientLevel, livingEntity, i) -> livingEntity != null && livingEntity.swingingArm != null && livingEntity.getItemInHand(livingEntity.swingingArm) == itemStack ? livingEntity.attackAnim : 0.0F);
                    ItemProperties.register(ExoticDrops.PHANTOM_SPEAR, ResourceLocation.fromNamespaceAndPath(ExoticDrops.MOD_ID, "charging"), (itemStack, clientLevel, livingEntity, i) -> livingEntity != null && livingEntity.getUseItem() == itemStack ? livingEntity.getTicksUsingItem() / 8F : 0.0F);
                }
                if(ExoticDrops.WIND_SONG != null) ItemProperties.register(ExoticDrops.WIND_SONG, ResourceLocation.fromNamespaceAndPath(ExoticDrops.MOD_ID, "blown"), (itemStack, clientLevel, livingEntity, i) -> livingEntity != null && livingEntity.isUsingItem() ? 1.0F : 0.0F);
            });
        }
        @SubscribeEvent public static void addRenderers(EntityRenderersEvent.RegisterRenderers event) {
            event.registerEntityRenderer(ExoticDrops.SONIC_BOOMERANG_ENTITY, SonicBoomerangRenderer::new);
            event.registerEntityRenderer(ExoticDrops.WITHERING_EDGE, WitheringEdgeRenderer::new);
        }
        @SubscribeEvent public static void addParticleTextures(RegisterParticleProvidersEvent event) {
            event.registerSpriteSet(ExoticDrops.ROCKET_BOOTS_THRUST, RocketBootsFlames.Provider::new);
        }
        @SubscribeEvent public static void betterCombatBlackCleaverFix(PlayerInteractEvent.LeftClickEmpty event) {
            if(ModList.get().isLoaded("bettercombat") && event.getItemStack().is(ExoticDrops.BLACK_CLEAVER) && !event.getEntity().getCooldowns().isOnCooldown(ExoticDrops.BLACK_CLEAVER)) PacketDistributor.sendToServer(new ShootBlackCleaverPacket(event.getEntity().getId()));
        }
    }
}

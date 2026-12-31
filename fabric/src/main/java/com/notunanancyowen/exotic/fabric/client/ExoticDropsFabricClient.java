package com.notunanancyowen.exotic.fabric.client;

import com.notunanancyowen.exotic.ExoticDrops;
import com.notunanancyowen.exotic.entities.SonicBoomerangRenderer;
import com.notunanancyowen.exotic.entities.WitheringEdgeRenderer;
import com.notunanancyowen.exotic.items.BlazeBowItem;
import com.notunanancyowen.exotic.particles.RocketBootsFlames;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.particle.v1.ParticleFactoryRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.item.ItemProperties;
import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.ChargedProjectiles;
import net.minecraft.world.item.component.CustomData;

public final class ExoticDropsFabricClient implements ClientModInitializer {
    @Override public void onInitializeClient() {
        ItemProperties.register(ExoticDrops.BLACK_CLEAVER, ResourceLocation.fromNamespaceAndPath(ExoticDrops.MOD_ID, "projectile"), (itemStack, clientLevel, livingEntity, i) -> livingEntity == null && clientLevel != null && itemStack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag().contains("projectile") ? Math.max(clientLevel.getGameTime() % 4F / 4F, 0.01F)  : 0.0F);
        ItemProperties.register(ExoticDrops.BLAZE_BOW, ResourceLocation.fromNamespaceAndPath(ExoticDrops.MOD_ID, "pull"), (itemStack, clientLevel, livingEntity, i) -> livingEntity == null ? 0.0F : livingEntity.getUseItem() != itemStack ? 0.0F : (float)(itemStack.getUseDuration(livingEntity) - livingEntity.getUseItemRemainingTicks()) / 20.0F);
        ItemProperties.register(ExoticDrops.BLAZE_BOW, ResourceLocation.fromNamespaceAndPath(ExoticDrops.MOD_ID, "cooldown"), (itemStack, clientLevel, livingEntity, i) -> livingEntity instanceof Player player ? player.getCooldowns().getCooldownPercent(itemStack.getItem(), Minecraft.getInstance().getTimer().getGameTimeDeltaPartialTick(!Minecraft.getInstance().isPaused())) : livingEntity != null ? (float)itemStack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag().getInt("cooldown") / (float)BlazeBowItem.getCooldown() : 0.0F);
        ItemProperties.register(ExoticDrops.REDSTONE_AUTO_CROSSBOW, ResourceLocation.fromNamespaceAndPath(ExoticDrops.MOD_ID, "pull"), (itemStack, clientLevel, livingEntity, i) -> livingEntity instanceof Player player ? 1F - player.getCooldowns().getCooldownPercent(itemStack.getItem(), Minecraft.getInstance().getTimer().getGameTimeDeltaPartialTick(!Minecraft.getInstance().isPaused())) : 0.0F);
        ItemProperties.register(ExoticDrops.REDSTONE_AUTO_CROSSBOW, ResourceLocation.fromNamespaceAndPath(ExoticDrops.MOD_ID, "charged"), (itemStack, clientLevel, livingEntity, i) -> itemStack.get(DataComponents.CHARGED_PROJECTILES) instanceof ChargedProjectiles c ? c.isEmpty() ? 0.0F : c.getItems().stream().anyMatch(a -> a.is(Items.FIREWORK_ROCKET)) ? 1.0F : 0.5F : 0.0F);
        EntityRendererRegistry.register(ExoticDrops.SONIC_BOOMERANG_ENTITY, SonicBoomerangRenderer::new);
        EntityRendererRegistry.register(ExoticDrops.WITHERING_EDGE, WitheringEdgeRenderer::new);
        if(ExoticDrops.PHANTOM_SPEAR != null) {
            ItemProperties.register(ExoticDrops.PHANTOM_SPEAR, ResourceLocation.fromNamespaceAndPath(ExoticDrops.MOD_ID, "attacking"), (itemStack, clientLevel, livingEntity, i) -> livingEntity != null && livingEntity.swingingArm != null && livingEntity.getItemInHand(livingEntity.swingingArm) == itemStack ? livingEntity.attackAnim : 0.0F);
            ItemProperties.register(ExoticDrops.PHANTOM_SPEAR, ResourceLocation.fromNamespaceAndPath(ExoticDrops.MOD_ID, "charging"), (itemStack, clientLevel, livingEntity, i) -> livingEntity != null && livingEntity.getUseItem() == itemStack ? livingEntity.getTicksUsingItem() / 8F : 0.0F);
        }
        if(ExoticDrops.WIND_SONG != null) ItemProperties.register(ExoticDrops.WIND_SONG, ResourceLocation.fromNamespaceAndPath(ExoticDrops.MOD_ID, "blown"), (itemStack, clientLevel, livingEntity, i) -> livingEntity != null && livingEntity.isUsingItem() ? 1.0F : 0.0F);
        ParticleFactoryRegistry.getInstance().register(ExoticDrops.ROCKET_BOOTS_THRUST, RocketBootsFlames.Provider::new);
    }
}

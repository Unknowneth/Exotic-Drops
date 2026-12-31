package com.notunanancyowen.exotic;

import com.mojang.datafixers.util.Function11;
import com.mojang.datafixers.util.Function3;
import com.mojang.datafixers.util.Function4;
import com.mojang.datafixers.util.Function6;
import com.notunanancyowen.exotic.effects.PhantomSpearBuff;
import com.notunanancyowen.exotic.effects.SwiftGetaway;
import com.notunanancyowen.exotic.entities.SonicBoomerangEntity;
import com.notunanancyowen.exotic.entities.WitheringEdgeEntity;
import com.notunanancyowen.exotic.items.*;
import net.minecraft.ChatFormatting;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.tags.TagKey;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.*;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.item.component.Unbreakable;
import org.jetbrains.annotations.Nullable;
import oshi.util.tuples.Triplet;

import java.util.List;
import java.util.Optional;
import java.util.function.Function;

@SuppressWarnings("unused")
public final class ExoticDrops {
    public static final String MOD_ID = "exotic_drops";
    public static final String CATALYST_PROGRESS = "catalystProgress";
    public static final int REQUIRED_XP_FOR_CATALYST = 500;
    public static final ResourceLocation EXOTIC_CATALYST_ID = ResourceLocation.fromNamespaceAndPath(ExoticDrops.MOD_ID, "exotic_catalyst");
    public static final ResourceLocation SWIFT_GETAWAY_ID = ResourceLocation.fromNamespaceAndPath(ExoticDrops.MOD_ID, "swift_getaway");
    public static final ResourceLocation FLIGHT_RESPONSE_ID = ResourceLocation.fromNamespaceAndPath(ExoticDrops.MOD_ID, "flight_response");
    public static final ResourceLocation FIGHT_RESPONSE_ID = ResourceLocation.fromNamespaceAndPath(ExoticDrops.MOD_ID, "fight_response");
    public static final ResourceLocation SECOND_ATTACK_COOLDOWN_PROGRESS_ID = ResourceLocation.withDefaultNamespace("hud/crosshair_attack_indicator_progress");
    public static final TagKey<Item> EXOTIC_ITEM = TagKey.create(Registries.ITEM, ResourceLocation.fromNamespaceAndPath(ExoticDrops.MOD_ID, "exotic_item"));
    public static final TagKey<Item> EXOTIC_WEAPON = TagKey.create(Registries.ITEM, ResourceLocation.fromNamespaceAndPath(ExoticDrops.MOD_ID, "exotic_weapon"));
    public static SoundEvent BLACK_SPINDLE_SHOOT;
    public static SoundEvent BLAZE_BOW_USE;
    public static SoundEvent BLAZE_BOW_READY;
    public static SoundEvent REDSTONE_AUTO_CROSSBOW_READY;
    public static SoundEvent WIND_SONG_USE;
    public static SoundEvent SONIC_BOOMERANG_THROW;
    public static SoundEvent SONIC_BOOMERANG_HIT;
    public static SoundEvent PHANTOM_PAIN_USE;
    public static SoundEvent PHANTOM_PAIN_HIT;
    public static SoundEvent ROCKET_BOOTS_FLY;
    public static Item BLACK_CLEAVER;
    public static Item BLAZE_BOW;
    public static Item REDSTONE_AUTO_CROSSBOW;
    public static Item SONIC_BOOMERANG_ITEM;
    public static Item ROCKET_BOOTS;
    public static EntityType<SonicBoomerangEntity> SONIC_BOOMERANG_ENTITY;
    public static EntityType<WitheringEdgeEntity> WITHERING_EDGE;
    public static SimpleParticleType ROCKET_BOOTS_THRUST;
    @Nullable public static Item PHANTOM_SPEAR = null;
    @Nullable public static Item WIND_SONG = null;
    public static boolean ExtraBowsMod = false;
    public static boolean Modefite = false;
    public static Item.Properties defaultExoticItemProperties() {
        return new Item.Properties().stacksTo(1).rarity(Rarity.UNCOMMON).component(DataComponents.UNBREAKABLE, new Unbreakable(true)).component(DataComponents.CUSTOM_DATA, CustomData.EMPTY);
    }
    public static Item makeBlazeBow() {
        return BLAZE_BOW = new BlazeBowItem(defaultExoticItemProperties().fireResistant());
    }
    public static Item makeAutoCrossbow() {
        return REDSTONE_AUTO_CROSSBOW = new RedstoneAutoCrossbowItem(defaultExoticItemProperties());
    }
    public static Item makeSonicBoomerang() {
        return SONIC_BOOMERANG_ITEM = new SonicBoomerangItem(defaultExoticItemProperties().fireResistant());
    }
    public static Item makeBlackCleaver() {
        return BLACK_CLEAVER = new BlackCleaverItem(defaultExoticItemProperties().fireResistant());
    }
    public static Item makeRocketBoots() {
        CompoundTag compoundTag = new CompoundTag();
        compoundTag.putInt("heat", 0);
        compoundTag.putInt("flyTime", 0);
        return ROCKET_BOOTS = new RocketBootsItem(new Item.Properties().rarity(Rarity.UNCOMMON).attributes(ItemAttributeModifiers.builder().add(Attributes.SAFE_FALL_DISTANCE, new AttributeModifier(ResourceLocation.fromNamespaceAndPath(ExoticDrops.MOD_ID, "rocket_boots"), 1.0d, AttributeModifier.Operation.ADD_VALUE), EquipmentSlotGroup.FEET).build()).stacksTo(1).durability(400).fireResistant().component(DataComponents.CUSTOM_DATA, CustomData.of(compoundTag)));
    }
    public static MobEffect makeSwiftGetaway() {
        return new SwiftGetaway(MobEffectCategory.BENEFICIAL, 12345081).addAttributeModifier(Attributes.JUMP_STRENGTH, ResourceLocation.fromNamespaceAndPath(ExoticDrops.MOD_ID, "effect.swift_getaway"), 0.3F, AttributeModifier.Operation.ADD_VALUE).addAttributeModifier(Attributes.SAFE_FALL_DISTANCE, ResourceLocation.fromNamespaceAndPath(ExoticDrops.MOD_ID, "effect.swift_getaway"), 3.0F, AttributeModifier.Operation.ADD_VALUE);
    }
    public static MobEffect makePhantomSpearBuffs(boolean offense) {
        return new PhantomSpearBuff(MobEffectCategory.BENEFICIAL, 2093875).addAttributeModifier(offense ? Attributes.ATTACK_DAMAGE : Attributes.MOVEMENT_SPEED, ResourceLocation.fromNamespaceAndPath(ExoticDrops.MOD_ID, "effect.phantom_spear"), offense ? 0.5F : 0.3F, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL);
    }
    @SuppressWarnings("unchecked")
    @Nullable public static Item makePhantomSpear() {
        if(SpearCompat.addAttackRangeToDefaultItem == null || SpearCompat.addSwingAnimationToDefaultItem == null || SpearCompat.addUseEffectsToDefaultItem == null || SpearCompat.addPiercingWeaponToDefaultItem == null || SpearCompat.addKineticWeaponToDefaultItem == null) return null;
        return PHANTOM_SPEAR = new PhantomSpearItem(SpearCompat.addSwingAnimationToDefaultItem.apply(SpearCompat.addPiercingWeaponToDefaultItem.apply(SpearCompat.addUseEffectsToDefaultItem.apply(SpearCompat.addKineticWeaponToDefaultItem.apply(SpearCompat.addAttackRangeToDefaultItem.apply(defaultExoticItemProperties().attributes(ItemAttributeModifiers.builder().add(Attributes.ATTACK_DAMAGE, new AttributeModifier(Item.BASE_ATTACK_DAMAGE_ID, 4F, AttributeModifier.Operation.ADD_VALUE), EquipmentSlotGroup.MAINHAND).add(Attributes.ATTACK_SPEED, new AttributeModifier(Item.BASE_ATTACK_SPEED_ID, (double)(1.0F / 0.65F) - (double)4.0F, AttributeModifier.Operation.ADD_VALUE), EquipmentSlotGroup.MAINHAND).add(Attributes.ATTACK_KNOCKBACK, new AttributeModifier(ResourceLocation.fromNamespaceAndPath(MOD_ID, "phantom_spear"), -0.2F, AttributeModifier.Operation.ADD_VALUE), EquipmentSlotGroup.MAINHAND).build()).component((DataComponentType<Float>)BuiltInRegistries.DATA_COMPONENT_TYPE.get(ResourceLocation.withDefaultNamespace("minimum_attack_charge")), 1F), 1F, 4F), 0.125F, 10, 8, Optional.of(new Triplet<>(50, 7.0F, 0.0F)), Optional.of(new Triplet<>(70, 5.1F, 0.0F)), Optional.of(new Triplet<>(175, 0.0F, 2.3F)), 0.38F, 1.2F, Optional.of(BuiltInRegistries.SOUND_EVENT.wrapAsHolder(PHANTOM_PAIN_USE)), Optional.of((BuiltInRegistries.SOUND_EVENT.wrapAsHolder(PHANTOM_PAIN_HIT)))), 1.0F, true, false), 0.25F, true, false, Optional.of(BuiltInRegistries.SOUND_EVENT.wrapAsHolder(BuiltInRegistries.SOUND_EVENT.get(ResourceLocation.withDefaultNamespace("item.spear.attack")))), Optional.of(BuiltInRegistries.SOUND_EVENT.wrapAsHolder(PHANTOM_PAIN_HIT))), 13, "stab"));
    }
    @Nullable public static Item makeWindSong() {
        return DartsCompat.blowpipeSupplier == null ? null : (WIND_SONG = DartsCompat.blowpipeSupplier.apply(defaultExoticItemProperties()));
    }
    public static void handleTooltips(ItemStack itemStack, Item.TooltipContext context, TooltipFlag flags, List<Component> tooltip) {
        if(flags.isAdvanced() && itemStack.is(EXOTIC_ITEM)) if(tooltip.size() < 2) {
            tooltip.add(Component.translatable("item.exotic_drops.exotic").withStyle(ChatFormatting.YELLOW));
            var c = Component.translatable(itemStack.getDescriptionId() + ".tooltip");
            if(c.getContents() instanceof TranslatableContents t && t.visit(s -> {
                if(s.contains("\n")) {
                    String[] splitTooltips = s.split("\n");
                    for(String splitTooltip : splitTooltips) tooltip.add(Component.literal(splitTooltip).withStyle(ChatFormatting.DARK_GRAY));
                    return Optional.empty();
                }
                return Optional.of(s);
            }).isPresent()) tooltip.add(Component.translatable(itemStack.getDescriptionId() + ".tooltip").withStyle(ChatFormatting.DARK_GRAY));
        }
        else {
            var c = Component.translatable(itemStack.getDescriptionId() + ".tooltip");
            if(c.getContents() instanceof TranslatableContents t && t.visit(s -> {
                if(s.contains("\n")) {
                    String[] splitTooltips = s.split("\n");
                    for(int i = splitTooltips.length - 1; i >= 0; i--) tooltip.add(1, Component.literal(splitTooltips[i]).withStyle(ChatFormatting.DARK_GRAY));
                    return Optional.empty();
                }
                return Optional.of(s);
            }).isPresent()) tooltip.add(1, c.withStyle(ChatFormatting.DARK_GRAY));
            tooltip.add(1, Component.translatable("item.exotic_drops.exotic").withStyle(ChatFormatting.YELLOW));
        }
        if(itemStack.is(EXOTIC_WEAPON) && itemStack.isEnchanted()) {
            int i;
            for(i = 0; i < tooltip.size(); i++) if(tooltip.get(i).contains(Component.translatable("enchantment.exotic_drops.exotic_catalyst"))) break;
            if(i < tooltip.size()) tooltip.set(i, Component.translatable("item.exotic_drops.catalyst_progress", String.valueOf((int)(100F * getCatalystProgress(itemStack) / (float)REQUIRED_XP_FOR_CATALYST)).concat("%")).withStyle(ChatFormatting.GRAY));
            if(itemStack.is(BLACK_CLEAVER)) {
                for(i = 0; i < tooltip.size(); i++) if(tooltip.get(i).contains(Component.translatable("enchantment.exotic_drops.black_cleaver_catalyst"))) break;
                if(i < tooltip.size()) tooltip.set(i, Component.translatable("enchantment.exotic_drops.black_cleaver_catalyst.applied").withStyle(ChatFormatting.GRAY));
            }
            else if(itemStack.is(BLAZE_BOW)) {
                for(i = 0; i < tooltip.size(); i++) if(tooltip.get(i).contains(Component.translatable("enchantment.exotic_drops.blaze_bow_catalyst"))) break;
                if(i < tooltip.size()) tooltip.set(i, Component.translatable("enchantment.exotic_drops.blaze_bow_catalyst.applied").withStyle(ChatFormatting.GRAY));
            }
            else if(itemStack.is(SONIC_BOOMERANG_ITEM)) {
                for(i = 0; i < tooltip.size(); i++) if(tooltip.get(i).contains(Component.translatable("enchantment.exotic_drops.sonic_boomerang_catalyst"))) break;
                if(i < tooltip.size()) tooltip.set(i, Component.translatable("enchantment.exotic_drops.sonic_boomerang_catalyst.applied").withStyle(ChatFormatting.GRAY));
            }
        }
        else if(itemStack.is(Items.ENCHANTED_BOOK) && itemStack.has(DataComponents.STORED_ENCHANTMENTS)) {
            List<Integer> toBeChanged = new java.util.ArrayList<>(List.of());
            for(int i = 0; i < tooltip.size(); i++) if(tooltip.get(i).getContents() instanceof TranslatableContents t && t.getKey().startsWith("enchantment.exotic_drops.") && t.getKey().endsWith("_catalyst")) toBeChanged.add(i);
            if(!toBeChanged.isEmpty()) for(int j = 0; j < toBeChanged.size(); j++) if(j < tooltip.size()) tooltip.set(toBeChanged.get(j), tooltip.get(toBeChanged.get(j)).copy().withStyle(ChatFormatting.LIGHT_PURPLE));
        }
    }
    public static int progressCatalyst(ItemStack itemStack, int amount) {
        int progress = 0;
        CompoundTag compoundTag = itemStack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag();
        if(compoundTag.contains(CATALYST_PROGRESS)) {
            progress += compoundTag.getInt(CATALYST_PROGRESS);
            if(progress >= REQUIRED_XP_FOR_CATALYST) return REQUIRED_XP_FOR_CATALYST;
            progress += amount;
            if(progress > REQUIRED_XP_FOR_CATALYST) progress = REQUIRED_XP_FOR_CATALYST;
            compoundTag.putInt(CATALYST_PROGRESS, progress);
        }
        else compoundTag.putInt(CATALYST_PROGRESS, amount);
        itemStack.set(DataComponents.CUSTOM_DATA, CustomData.of(compoundTag));
        return progress;
    }
    public static int getCatalystProgress(ItemStack itemStack) {
        CompoundTag compoundTag = itemStack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag();
        return compoundTag.contains(CATALYST_PROGRESS) ? compoundTag.getInt(CATALYST_PROGRESS) : itemStack.isEnchanted() ? itemStack.getEnchantments().entrySet().stream().anyMatch(e -> e.getKey().is(ExoticDrops.EXOTIC_CATALYST_ID)) ? 0 : REQUIRED_XP_FOR_CATALYST : -1;
    }
    public static class DartsCompat {
        private DartsCompat() {}
        @Nullable public static Function<Item.Properties, Item> blowpipeSupplier = null;
    }
    public static class SpearCompat {
        private SpearCompat() {}
        @Nullable public static Function3<Item.Properties, Float, Float, Item.Properties> addAttackRangeToDefaultItem = null;
        @Nullable public static Function3<Item.Properties, Integer, String, Item.Properties> addSwingAnimationToDefaultItem = null;
        @Nullable public static Function4<Item.Properties, Float, Boolean, Boolean, Item.Properties> addUseEffectsToDefaultItem = null;
        @Nullable public static Function6<Item.Properties, Float, Boolean, Boolean, Optional<Holder<SoundEvent>>, Optional<Holder<SoundEvent>>, Item.Properties> addPiercingWeaponToDefaultItem = null;
        @Nullable public static Function11<Item.Properties, Float, Integer, Integer, Optional<Triplet<Integer, Float, Float>>, Optional<Triplet<Integer, Float, Float>>, Optional<Triplet<Integer, Float, Float>>, Float, Float, Optional<Holder<SoundEvent>>, Optional<Holder<SoundEvent>>, Item.Properties> addKineticWeaponToDefaultItem = null;
    }
}

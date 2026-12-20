package com.example.realsizes;

import java.util.Map;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerEntityEvents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;

/**
 * Масштабирует ванильных мобов до размеров из реальной жизни.
 * Масштаб 1 блок = 1 метр (игрок 1.8 блока = человек 1.8 м).
 * Используется атрибут minecraft:scale + временный (transient) модификатор:
 * в мир ничего не записывается, при удалении мода размеры вернутся к обычным.
 */
public class RealSizesMod implements ModInitializer {
    public static final String MOD_ID = "realsizes";

    private static final Identifier MODIFIER_ID = Identifier.fromNamespaceAndPath(MOD_ID, "real_size");

    // Минимум атрибута scale в ванильной игре
    private static final double MIN_SCALE = 0.0625;

    /**
     * Множитель относительно ванильного размера моба.
     * Фантастические существа (крипер, эндермен, гаст, блейз, голем, варден и т.д.)
     * не меняются: у них нет реального прототипа.
     */
    private static final Map<String, Double> SCALES = Map.ofEntries(
        // Фермерские и домашние (cow, pig, horse, mooshroom уже ~реального размера)
        Map.entry("chicken", 0.55),
        Map.entry("sheep", 0.6),
        Map.entry("donkey", 0.8),
        Map.entry("mule", 0.9),
        Map.entry("llama", 0.95),
        Map.entry("trader_llama", 0.95),
        Map.entry("camel", 0.9),
        Map.entry("camel_husk", 0.9),
        Map.entry("goat", 0.65),
        Map.entry("cat", 0.4),
        Map.entry("wolf", 0.95),

        // Дикие наземные
        Map.entry("ocelot", 0.65),
        Map.entry("fox", 0.55),
        Map.entry("rabbit", 0.5),
        Map.entry("panda", 0.8),
        Map.entry("polar_bear", 1.1),
        Map.entry("armadillo", 0.35),
        Map.entry("frog", 0.2),
        Map.entry("axolotl", 0.33),
        Map.entry("turtle", 0.9),

        // Птицы, летающие, насекомые (ниже MIN_SCALE не опустить)
        Map.entry("bat", 0.15),
        Map.entry("parrot", 0.4),
        Map.entry("bee", MIN_SCALE),
        Map.entry("silverfish", MIN_SCALE),
        Map.entry("endermite", MIN_SCALE),
        Map.entry("spider", MIN_SCALE),
        Map.entry("cave_spider", MIN_SCALE),

        // Водные
        Map.entry("squid", 0.6),
        Map.entry("glow_squid", 0.6),
        Map.entry("cod", 1.6),
        Map.entry("salmon", 1.1),
        Map.entry("pufferfish", 0.45),
        Map.entry("tropical_fish", 0.2),
        Map.entry("tadpole", 0.1),
        Map.entry("dolphin", 2.5),
        Map.entry("nautilus", 0.25),
        Map.entry("zombie_nautilus", 0.25),

        // Люди и нежить-люди (средний рост ~1.75 м, в игре у них ~1.95)
        Map.entry("villager", 0.9),
        Map.entry("wandering_trader", 0.9),
        Map.entry("zombie_villager", 0.9),
        Map.entry("zombie", 0.9),
        Map.entry("husk", 0.9),
        Map.entry("drowned", 0.9),
        Map.entry("skeleton", 0.9),
        Map.entry("stray", 0.9),
        Map.entry("bogged", 0.9),
        Map.entry("parched", 0.9),
        Map.entry("pillager", 0.9),
        Map.entry("vindicator", 0.9),
        Map.entry("evoker", 0.9),
        Map.entry("illusioner", 0.9),
        Map.entry("witch", 0.9)
    );

    @Override
    public void onInitialize() {
        // Срабатывает при добавлении сущности в мир, в том числе при загрузке чанка
        ServerEntityEvents.ENTITY_LOAD.register((entity, level) -> applyRealSize(entity));
    }

    private static void applyRealSize(Entity entity) {
        if (!(entity instanceof LivingEntity living)) {
            return;
        }

        Identifier key = BuiltInRegistries.ENTITY_TYPE.getKey(living.getType());
        if (!"minecraft".equals(key.getNamespace())) {
            return; // моды других авторов не трогаем
        }

        Double scale = SCALES.get(key.getPath());
        if (scale == null || Math.abs(scale - 1.0) < 1.0E-3) {
            return;
        }

        AttributeInstance attribute = living.getAttribute(Attributes.SCALE);
        if (attribute == null || attribute.hasModifier(MODIFIER_ID)) {
            return;
        }

        // итог = база(1.0) * (1 + amount) = scale
        attribute.addTransientModifier(new AttributeModifier(
            MODIFIER_ID,
            scale - 1.0,
            AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL
        ));
    }
}

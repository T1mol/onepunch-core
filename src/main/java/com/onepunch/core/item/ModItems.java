package com.onepunch.core.item;

import com.onepunch.core.api.*;
import net.fabricmc.fabric.api.itemgroup.v1.FabricItemGroup;
import net.minecraft.item.*;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.registry.*;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import java.util.List;

public class ModItems {
    public static final Item SAITAMA_GLOVES = register("saitama_gloves", new HeroGloveItem(new Item.Settings().maxCount(1).registryKey(key("saitama_gloves"))));
    public static final Item SAITAMA_HEAD = register("saitama_head", new Item(new Item.Settings().maxCount(1).registryKey(key("saitama_head"))));
    public static final Item SAITAMA_CHEST = register("saitama_chest", new Item(new Item.Settings().maxCount(1).registryKey(key("saitama_chest"))));
    public static final Item SAITAMA_LEGS = register("saitama_legs", new Item(new Item.Settings().maxCount(1).registryKey(key("saitama_legs"))));
    public static final Item SAITAMA_BOOTS = register("saitama_boots", new Item(new Item.Settings().maxCount(1).registryKey(key("saitama_boots"))));

    private static RegistryKey<Item> key(String name) {
        return RegistryKey.of(RegistryKeys.ITEM, Identifier.of("onepunchcore", name));
    }

    private static <T extends Item> T register(String name, T item) {
        return Registry.register(Registries.ITEM, Identifier.of("onepunchcore", name), item);
    }

    public static void init() {
        HeroGloveRegistry.register(SAITAMA_GLOVES, new HeroGloveProfile(
            "saitama",
            "Сайтама (Лысый плащ)",
            0xFFE51C23,
            0xFFE51C23,
            0xFFFFD700,
            0.18f,
            3,
            List.of(
                new AbilitySpec("Сверхскоростной рывок", AbilitySpec.Archetype.DASH, 50, 8.0f, 2.4f, 6.0f, false, ParticleTypes.CLOUD),
                new AbilitySpec("Последовательные удары", AbilitySpec.Archetype.BARRAGE, 100, 12.0f, 1.5f, 5.5f, false, ParticleTypes.EXPLOSION),
                new AbilitySpec("Переворот стола", AbilitySpec.Archetype.AOE_SLAM, 120, 18.0f, 1.6f, 8.0f, false, ParticleTypes.CAMPFIRE_COSY_SMOKE),
                new AbilitySpec("Обычный удар", AbilitySpec.Archetype.HEAVY_STRIKE, 80, 45.0f, 3.8f, 6.0f, false, ParticleTypes.SWEEP_ATTACK),
                new AbilitySpec("Смертельный серьёзный удар", AbilitySpec.Archetype.BEAM_WAVE, 240, 9999.0f, 4.0f, 35.0f, true, ParticleTypes.EXPLOSION_EMITTER)
            )
        ));

        Registry.register(Registries.ITEM_GROUP, Identifier.of("onepunchcore", "main_group"),
            FabricItemGroup.builder()
                .icon(() -> new ItemStack(SAITAMA_GLOVES))
                .displayName(Text.literal("One-Punch Core"))
                .entries((ctx, entries) -> {
                    entries.add(SAITAMA_GLOVES);
                    entries.add(SAITAMA_HEAD);
                    entries.add(SAITAMA_CHEST);
                    entries.add(SAITAMA_LEGS);
                    entries.add(SAITAMA_BOOTS);
                }).build()
        );
    }
}
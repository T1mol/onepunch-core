package com.onepunch.core.api;

import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import java.util.HashMap;
import java.util.Map;

public class HeroGloveRegistry {
    private static final Map<Item, HeroGloveProfile> PROFILES = new HashMap<>();

    public static void register(Item gloveItem, HeroGloveProfile profile) {
        PROFILES.put(gloveItem, profile);
    }

    public static HeroGloveProfile getProfile(ItemStack stack) {
        if (stack == null || stack.isEmpty()) return null;
        return PROFILES.get(stack.getItem());
    }

    public static boolean isGlove(ItemStack stack) {
        return getProfile(stack) != null;
    }
}
package com.onepunch.core.api;

import net.minecraft.inventory.SimpleInventory;
import net.minecraft.item.ItemStack;

public interface GloveHolder {
    SimpleInventory onepunch$getGloveInventory();
    default ItemStack onepunch$getEquippedGlove() {
        return onepunch$getGloveInventory().getStack(0);
    }
}
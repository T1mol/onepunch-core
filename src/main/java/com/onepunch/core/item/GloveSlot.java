package com.onepunch.core.item;

import com.onepunch.core.api.HeroGloveRegistry;
import net.minecraft.inventory.Inventory;
import net.minecraft.item.ItemStack;
import net.minecraft.screen.slot.Slot;

public class GloveSlot extends Slot {
    public GloveSlot(Inventory inventory, int index, int x, int y) {
        super(inventory, index, x, y);
    }
    @Override public boolean canInsert(ItemStack stack) { return HeroGloveRegistry.isGlove(stack); }
    @Override public int getMaxItemCount() { return 1; }
}
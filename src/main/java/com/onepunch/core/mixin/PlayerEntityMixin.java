package com.onepunch.core.mixin;

import com.onepunch.core.api.GloveHolder;
import com.onepunch.core.item.GloveSlot;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.inventory.SimpleInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.screen.PlayerScreenHandler;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(PlayerEntity.class)
public abstract class PlayerEntityMixin implements GloveHolder {
    @Shadow @Final public PlayerScreenHandler playerScreenHandler;
    @Unique private final SimpleInventory gloveInv = new SimpleInventory(1);

    @Override public SimpleInventory onepunch$getGloveInventory() { return this.gloveInv; }

    @Inject(method = "<init>", at = @At("RETURN"))
    private void addGloveSlot(CallbackInfo ci) {
        this.playerScreenHandler.addSlot(new GloveSlot(this.gloveInv, 0, -18, 26));
    }

    @Inject(method = "writeCustomDataToNbt", at = @At("TAIL"))
    private void writeGlove(NbtCompound nbt, CallbackInfo ci) {
        ItemStack s = this.gloveInv.getStack(0);
        if (!s.isEmpty()) nbt.put("OnePunchGlove", s.toNbt(((PlayerEntity)(Object)this).getRegistryManager()));
    }

    @Inject(method = "readCustomDataFromNbt", at = @At("TAIL"))
    private void readGlove(NbtCompound nbt, CallbackInfo ci) {
        if (nbt.contains("OnePunchGlove")) {
            ItemStack.fromNbt(((PlayerEntity)(Object)this).getRegistryManager(), nbt.getCompoundOrEmpty("OnePunchGlove"))
                .ifPresent(s -> this.gloveInv.setStack(0, s));
        }
    }
}
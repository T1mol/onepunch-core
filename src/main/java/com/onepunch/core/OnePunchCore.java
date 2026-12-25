package com.onepunch.core;

import com.onepunch.core.api.*;
import com.onepunch.core.item.ModItems;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.*;
import net.minecraft.block.Blocks;
import net.minecraft.entity.*;
import net.minecraft.entity.effect.*;
import net.minecraft.item.ItemStack;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.*;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.*;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.*;
import java.util.*;

public class OnePunchCore implements ModInitializer {
    public static final String MOD_ID = "onepunchcore";
    private static final Map<UUID, int[]> COOLDOWNS = new HashMap<>();

    public record UseAbilityPayload(int slotIndex) implements CustomPayload {
        public static final Id<UseAbilityPayload> ID = new Id<>(Identifier.of(MOD_ID, "use_ability"));
        public static final PacketCodec<RegistryByteBuf, UseAbilityPayload> CODEC = PacketCodec.tuple(PacketCodecs.VAR_INT, UseAbilityPayload::slotIndex, UseAbilityPayload::new);
        @Override public Id<? extends CustomPayload> getId() { return ID; }
    }

    public record SyncGlovePayload(ItemStack glove, int[] cooldowns) implements CustomPayload {
        public static final Id<SyncGlovePayload> ID = new Id<>(Identifier.of(MOD_ID, "sync_glove"));
        public static final PacketCodec<RegistryByteBuf, SyncGlovePayload> CODEC = PacketCodec.tuple(
            ItemStack.OPTIONAL_PACKET_CODEC, SyncGlovePayload::glove,
            PacketCodecs.INTEGER.collect(PacketCodecs.toList()).xmap(l -> l.stream().mapToInt(i->i).toArray(), a -> Arrays.stream(a).boxed().toList()),
            SyncGlovePayload::cooldowns, SyncGlovePayload::new);
        @Override public Id<? extends CustomPayload> getId() { return ID; }
    }

    @Override
    public void onInitialize() {
        ModItems.init();
        PayloadTypeRegistry.playC2S().register(UseAbilityPayload.ID, UseAbilityPayload.CODEC);
        PayloadTypeRegistry.playS2C().register(SyncGlovePayload.ID, SyncGlovePayload.CODEC);
        ServerPlayNetworking.registerGlobalReceiver(UseAbilityPayload.ID, (payload, ctx) -> {
            ServerPlayerEntity sp = ctx.player();
            sp.getEntityWorld().getServer().execute(() -> triggerAbility(sp, payload.slotIndex()));
        });
        ServerTickEvents.END_SERVER_TICK.register(server -> {
            for (ServerPlayerEntity sp : server.getPlayerManager().getPlayerList()) {
                int[] cds = COOLDOWNS.computeIfAbsent(sp.getUuid(), k -> new int[5]);
                for (int i = 0; i < 5; i++) if (cds[i] > 0) cds[i]--;
                ItemStack glove = ((GloveHolder) sp).onepunch$getEquippedGlove();
                HeroGloveProfile prof = HeroGloveRegistry.getProfile(glove);
                if (prof != null) {
                    sp.fallDistance = 0;
                    sp.addStatusEffect(new StatusEffectInstance(StatusEffects.SPEED, 15, 2, false, false));
                    sp.addStatusEffect(new StatusEffectInstance(StatusEffects.JUMP_BOOST, 15, prof.passiveJumpAmplifier(), false, false));
                    sp.addStatusEffect(new StatusEffectInstance(StatusEffects.STRENGTH, 15, 15, false, false));
                }
                if (sp.age % 4 == 0) ServerPlayNetworking.send(sp, new SyncGlovePayload(glove, cds));
            }
        });
    }

    private void triggerAbility(ServerPlayerEntity sp, int idx) {
        if (idx < 0 || idx >= 5) return;
        ItemStack glove = ((GloveHolder) sp).onepunch$getEquippedGlove();
        HeroGloveProfile prof = HeroGloveRegistry.getProfile(glove);
        if (prof == null || idx >= prof.abilities().size()) return;
        int[] cds = COOLDOWNS.computeIfAbsent(sp.getUuid(), k -> new int[5]);
        if (cds[idx] > 0) return;

        AbilitySpec spec = prof.abilities().get(idx);
        cds[idx] = spec.cooldownTicks();
        ServerWorld w = (ServerWorld) sp.getEntityWorld();
        Vec3d look = sp.getRotationVector();

        switch (spec.type()) {
            case DASH -> {
                sp.setVelocity(look.multiply(spec.power()).add(0, 0.35, 0));
                w.spawnParticles(spec.particle(), sp.getX(), sp.getY() + 1, sp.getZ(), 20, 0.5, 0.5, 0.5, 0.1);
                w.playSound(null, sp.getBlockPos(), SoundEvents.ENTITY_WIND_CHARGE_WIND_BURST.value(), SoundCategory.PLAYERS, 1.2f, 1.1f);
            }
            case BARRAGE -> {
                for (int i = 1; i <= 4; i++) {
                    Vec3d p = sp.getEyePos().add(look.multiply(i * 1.2));
                    w.spawnParticles(spec.particle(), p.x, p.y, p.z, 15, 1.2, 1.0, 1.2, 0.05);
                    for (Entity e : w.getOtherEntities(sp, Box.of(p, 3.5, 3.5, 3.5)))
                        if (e instanceof LivingEntity le) le.damage(w, sp.getDamageSources().playerAttack(sp), spec.damage());
                }
                w.playSound(null, sp.getBlockPos(), SoundEvents.ENTITY_PLAYER_ATTACK_SWEEP, SoundCategory.PLAYERS, 1.5f, 1.5f);
            }
            case AOE_SLAM -> {
                w.spawnParticles(spec.particle(), sp.getX(), sp.getY() + 0.2, sp.getZ(), 45, spec.range() * 0.5, 0.3, spec.range() * 0.5, 0.15);
                for (Entity e : w.getOtherEntities(sp, sp.getBoundingBox().expand(spec.range())))
                    if (e instanceof LivingEntity le) { le.damage(w, sp.getDamageSources().playerAttack(sp), spec.damage()); le.setVelocity(0, spec.power(), 0); }
                w.playSound(null, sp.getBlockPos(), SoundEvents.ENTITY_GENERIC_EXPLODE.value(), SoundCategory.PLAYERS, 1.2f, 0.8f);
            }
            case HEAVY_STRIKE -> {
                Vec3d p = sp.getEyePos().add(look.multiply(3.0));
                w.spawnParticles(spec.particle(), p.x, p.y, p.z, 10, 1.0, 1.0, 1.0, 0.1);
                for (Entity e : w.getOtherEntities(sp, Box.of(p, spec.range(), spec.range(), spec.range())))
                    if (e instanceof LivingEntity le) { le.damage(w, sp.getDamageSources().playerAttack(sp), spec.damage()); le.setVelocity(look.multiply(spec.power()).add(0, 0.8, 0)); }
                w.playSound(null, sp.getBlockPos(), SoundEvents.ENTITY_GENERIC_EXPLODE.value(), SoundCategory.PLAYERS, 1.4f, 0.7f);
            }
            case BEAM_WAVE -> {
                for (int i = 1; i <= (int) spec.range(); i++) {
                    Vec3d p = sp.getEyePos().add(look.multiply(i));
                    w.spawnParticles(spec.particle(), p.x, p.y, p.z, 2, 1.0, 1.0, 1.0, 0.05);
                    for (Entity e : w.getOtherEntities(sp, Box.of(p, 5, 5, 5)))
                        if (e instanceof LivingEntity le) le.damage(w, sp.getDamageSources().playerAttack(sp), spec.damage());
                    if (spec.breakBlocks()) {
                        BlockPos bp = BlockPos.ofFloored(p);
                        for (int x = -3; x <= 3; x++) for (int y = -3; y <= 3; y++) for (int z = -3; z <= 3; z++) {
                            BlockPos t = bp.add(x, y, z);
                            if (!w.getBlockState(t).isOf(Blocks.BEDROCK) && !w.getBlockState(t).isAir()) w.setBlockState(t, Blocks.AIR.getDefaultState(), 3);
                        }
                    }
                }
                w.playSound(null, sp.getBlockPos(), SoundEvents.ENTITY_GENERIC_EXPLODE.value(), SoundCategory.PLAYERS, 2.0f, 0.5f);
            }
        }
        ServerPlayNetworking.send(sp, new SyncGlovePayload(glove, cds));
    }
}
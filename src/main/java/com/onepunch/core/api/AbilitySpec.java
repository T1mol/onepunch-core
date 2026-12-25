package com.onepunch.core.api;

import net.minecraft.particle.ParticleEffect;

public record AbilitySpec(
    String name,
    Archetype type,
    int cooldownTicks,
    float damage,
    float power,
    float range,
    boolean breakBlocks,
    ParticleEffect particle
) {
    public enum Archetype {
        DASH, BARRAGE, AOE_SLAM, HEAVY_STRIKE, BEAM_WAVE
    }
}
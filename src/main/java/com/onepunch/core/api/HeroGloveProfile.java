package com.onepunch.core.api;

import java.util.List;

public record HeroGloveProfile(
    String id,
    String heroName,
    int hudColor,
    int gloveColorPrimary,
    int gloveColorCuff,
    float passiveSpeed,
    int passiveJumpAmplifier,
    List<AbilitySpec> abilities
) {}
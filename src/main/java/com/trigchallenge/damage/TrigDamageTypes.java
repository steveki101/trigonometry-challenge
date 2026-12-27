package com.trigchallenge.damage;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;

public final class TrigDamageTypes {
    public static final ResourceKey<DamageType> TRIGONOMETRY = ResourceKey.create(
            Registries.DAMAGE_TYPE,
            Identifier.fromNamespaceAndPath("trigchallenge", "trigonometry")
    );

    private TrigDamageTypes() {}

    public static DamageSource createSource(ServerLevel level) {
        return level.damageSources().source(TRIGONOMETRY);
    }
}
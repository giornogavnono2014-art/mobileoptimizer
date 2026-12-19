package com.mobileoptimizer.util;

import net.minecraft.particle.ParticleType;
import net.minecraft.particle.ParticleTypes;

import java.util.HashSet;
import java.util.Set;

/** Список «тяжёлых» частиц: дым, взрывы, порталы, пузыри. */
public final class HeavyParticles {
    private static Set<ParticleType<?>> heavy;

    private HeavyParticles() {}

    public static boolean isHeavy(ParticleType<?> type) {
        Set<ParticleType<?>> set = heavy;
        if (set == null) {
            // Собираем один раз и лениво, когда реестры уже загружены
            set = new HashSet<>();
            set.add(ParticleTypes.SMOKE);
            set.add(ParticleTypes.LARGE_SMOKE);
            set.add(ParticleTypes.CAMPFIRE_COSY_SMOKE);
            set.add(ParticleTypes.CAMPFIRE_SIGNAL_SMOKE);
            set.add(ParticleTypes.EXPLOSION);
            set.add(ParticleTypes.EXPLOSION_EMITTER);
            set.add(ParticleTypes.PORTAL);
            set.add(ParticleTypes.BUBBLE);
            set.add(ParticleTypes.BUBBLE_POP);
            set.add(ParticleTypes.BUBBLE_COLUMN_UP);
            heavy = set;
        }
        return set.contains(type);
    }
}

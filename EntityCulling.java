package com.mobileoptimizer.util;

import com.mobileoptimizer.config.MobileOptimizerConfig;
import net.minecraft.entity.Entity;
import net.minecraft.entity.ExperienceOrbEntity;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.boss.WitherEntity;
import net.minecraft.entity.boss.dragon.EnderDragonEntity;
import net.minecraft.entity.decoration.ArmorStandEntity;
import net.minecraft.entity.decoration.ItemFrameEntity;
import net.minecraft.entity.player.PlayerEntity;

public final class EntityCulling {
    private EntityCulling() {}

    /**
     * true, если сущность нужно НЕ рисовать.
     * cx, cy, cz — позиция камеры. Метод не создаёт объектов: только проверки и арифметика.
     * Frustum-проверку (вне поля зрения) ванильный shouldRender делает сам.
     */
    public static boolean shouldCull(Entity entity, double cx, double cy, double cz) {
        MobileOptimizerConfig cfg = MobileOptimizerConfig.get();
        if (!cfg.enableEntityCulling) return false;

        // Игроков и боссов не трогаем: их видно издалека
        if (entity instanceof PlayerEntity
                || entity instanceof EnderDragonEntity
                || entity instanceof WitherEntity) {
            return false;
        }

        boolean candidate;
        if (entity instanceof ArmorStandEntity) {
            candidate = cfg.cullArmorStands;   // стойка — это LivingEntity, поэтому проверяем её раньше мобов
        } else if (entity instanceof LivingEntity) {
            candidate = cfg.cullMobs;
        } else if (entity instanceof ItemEntity || entity instanceof ExperienceOrbEntity) {
            candidate = cfg.cullItems;
        } else if (entity instanceof ItemFrameEntity) {
            candidate = cfg.cullItemFrames;    // включает светящиеся рамки
        } else {
            candidate = false;
        }

        return candidate && entity.squaredDistanceTo(cx, cy, cz) > cfg.entityDistanceSq;
    }
}

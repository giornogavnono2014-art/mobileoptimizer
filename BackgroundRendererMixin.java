package com.mobileoptimizer.mixin;

import com.mobileoptimizer.config.MobileOptimizerConfig;
import net.minecraft.client.render.BackgroundRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(BackgroundRenderer.class)
public abstract class BackgroundRendererMixin {

    /**
     * applyFog(Camera, FogType, Vector4f, float viewDistance, boolean, float tickDelta).
     * Подменяем первый float-аргумент (viewDistance): туман ближе, границы чанков скрыты.
     * Новых объектов не создаём, меняется только число.
     */
    @ModifyVariable(method = "applyFog", at = @At("HEAD"), argsOnly = true, ordinal = 0)
    private static float mobileOptimizer$shrinkFog(float viewDistance) {
        MobileOptimizerConfig cfg = MobileOptimizerConfig.get();
        return cfg.enableAggressiveFog ? viewDistance * (float) cfg.fogScale : viewDistance;
    }
}

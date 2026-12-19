package com.mobileoptimizer.mixin;

import com.mobileoptimizer.config.MobileOptimizerConfig;
import net.minecraft.client.texture.SpriteAtlasTexture;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(SpriteAtlasTexture.class)
public abstract class SpriteAtlasTextureMixin {

    @Unique
    private int mobileOptimizer$counter;

    /** Обновляем кадры анимации (вода, лава, огонь) только раз в N тиков. */
    @Inject(method = "tickAnimatedSprites", at = @At("HEAD"), cancellable = true)
    private void mobileOptimizer$throttle(CallbackInfo ci) {
        MobileOptimizerConfig cfg = MobileOptimizerConfig.get();
        if (!cfg.throttleAnimatedTextures || cfg.textureAnimationInterval <= 1) return;

        if (++this.mobileOptimizer$counter < cfg.textureAnimationInterval) {
            ci.cancel();
        } else {
            this.mobileOptimizer$counter = 0;
        }
    }
}

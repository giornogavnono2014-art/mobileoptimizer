package com.mobileoptimizer.mixin;

import com.mobileoptimizer.config.MobileOptimizerConfig;
import com.mobileoptimizer.util.HeavyParticles;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleManager;
import net.minecraft.client.particle.ParticleTextureSheet;
import net.minecraft.particle.ParticleEffect;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.Map;
import java.util.Queue;

@Mixin(ParticleManager.class)
public abstract class ParticleManagerMixin {

    @Shadow @Final private Map<ParticleTextureSheet, Queue<Particle>> particles;
    @Shadow @Final private Queue<Particle> newParticles;

    /** Число живых частиц, пересчитывается раз в тик. */
    @Unique
    private int mobileOptimizer$activeCount;

    /** Не создаём «тяжёлые» частицы. Возврат null штатный: ванилла это допускает. */
    @Inject(
            method = "addParticle(Lnet/minecraft/particle/ParticleEffect;DDDDDD)Lnet/minecraft/client/particle/Particle;",
            at = @At("HEAD"),
            cancellable = true)
    private void mobileOptimizer$filterHeavy(ParticleEffect parameters,
                                             double x, double y, double z,
                                             double vx, double vy, double vz,
                                             CallbackInfoReturnable<Particle> cir) {
        MobileOptimizerConfig cfg = MobileOptimizerConfig.get();
        if (cfg.disableHeavyParticles && HeavyParticles.isHeavy(parameters.getType())) {
            cir.setReturnValue(null);
        }
    }

    /** Жёсткий лимит: при переполнении новые частицы отбрасываются. */
    @Inject(
            method = "addParticle(Lnet/minecraft/client/particle/Particle;)V",
            at = @At("HEAD"),
            cancellable = true)
    private void mobileOptimizer$limit(Particle particle, CallbackInfo ci) {
        MobileOptimizerConfig cfg = MobileOptimizerConfig.get();
        if (cfg.limitParticles
                && this.mobileOptimizer$activeCount + this.newParticles.size() >= cfg.maxParticles) {
            ci.cancel();
        }
    }

    /** Раз в тик пересчитываем количество частиц. */
    @Inject(method = "tick", at = @At("TAIL"))
    private void mobileOptimizer$countParticles(CallbackInfo ci) {
        int total = 0;
        for (Queue<Particle> queue : this.particles.values()) {
            total += queue.size();
        }
        this.mobileOptimizer$activeCount = total;
    }
}

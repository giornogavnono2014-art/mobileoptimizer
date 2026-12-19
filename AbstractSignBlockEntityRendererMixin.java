package com.mobileoptimizer.mixin;

import com.mobileoptimizer.config.MobileOptimizerConfig;
import net.minecraft.block.entity.SignText;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.block.entity.AbstractSignBlockEntityRenderer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(AbstractSignBlockEntityRenderer.class)
public abstract class AbstractSignBlockEntityRendererMixin {

    /** Отсекаем только текст. Сама табличка (модель) рисуется как обычно. */
    @Inject(method = "renderText", at = @At("HEAD"), cancellable = true)
    private void mobileOptimizer$cullSignText(BlockPos pos, SignText text, MatrixStack matrices,
                                              VertexConsumerProvider vertexConsumers, int light,
                                              int textLineHeight, int maxTextWidth, boolean front,
                                              CallbackInfo ci) {
        MobileOptimizerConfig cfg = MobileOptimizerConfig.get();
        if (!cfg.enableSignTextCulling) return;

        // getPos() возвращает готовый объект камеры, новых объектов не создаём
        Vec3d cam = MinecraftClient.getInstance().gameRenderer.getCamera().getPos();
        double dx = pos.getX() + 0.5 - cam.x;
        double dy = pos.getY() + 0.5 - cam.y;
        double dz = pos.getZ() + 0.5 - cam.z;

        if (dx * dx + dy * dy + dz * dz > cfg.signDistanceSq) {
            ci.cancel();
        }
    }
}

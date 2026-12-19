package com.mobileoptimizer.mixin;

import com.mobileoptimizer.util.EntityCulling;
import net.minecraft.client.render.Frustum;
import net.minecraft.client.render.entity.EntityRenderDispatcher;
import net.minecraft.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(EntityRenderDispatcher.class)
public abstract class EntityRenderDispatcherMixin {

    /** Если сущность дальше лимита, говорим рендереру «не рисовать». x, y, z — позиция камеры. */
    @Inject(method = "shouldRender", at = @At("HEAD"), cancellable = true)
    private void mobileOptimizer$distanceCull(Entity entity, Frustum frustum,
                                              double x, double y, double z,
                                              CallbackInfoReturnable<Boolean> cir) {
        if (EntityCulling.shouldCull(entity, x, y, z)) {
            cir.setReturnValue(false);
        }
    }
}

package com.example.armorvisibility.mixin;

import com.example.armorvisibility.ArmorRenderContext;
import com.example.armorvisibility.SkullOpacityRenderBuffers;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.SkullBlockRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(SkullBlockRenderer.class)
public abstract class SkullBlockEntityRendererMixin {
    @ModifyVariable(method = "renderSkull", at = @At("HEAD"), argsOnly = true, ordinal = 0)
    private static MultiBufferSource armorvisibility$applySkullOpacity(MultiBufferSource buffers) {
        float opacity = ArmorRenderContext.getSkullOpacity();
        return opacity < 1.0F
                ? SkullOpacityRenderBuffers.withOpacity(buffers, opacity)
                : buffers;
    }
}

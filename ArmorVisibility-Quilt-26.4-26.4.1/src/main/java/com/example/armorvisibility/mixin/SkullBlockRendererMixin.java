package com.example.armorvisibility.mixin;

import com.example.armorvisibility.ArmorRenderContext;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.Model;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.SkullBlockRenderer;
import net.minecraft.client.renderer.rendertype.RenderType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(SkullBlockRenderer.class)
public abstract class SkullBlockRendererMixin {
    @Redirect(
            method = "submitSkull(FLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;ILnet/minecraft/client/model/object/skull/SkullModelBase;Lnet/minecraft/client/renderer/rendertype/RenderType;ILnet/minecraft/client/renderer/feature/ModelFeatureRenderer$CrumblingOverlay;)V",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/renderer/SubmitNodeCollector;submitModel(Lnet/minecraft/client/model/Model;Ljava/lang/Object;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/rendertype/RenderType;III)V"
            )
    )
    private static <S> void armorvisibility$applySkullOpacity(
            SubmitNodeCollector collector, Model<? super S> model, S state, PoseStack poseStack,
            RenderType renderType, int light, int overlay, int color
    ) {
        float opacity = ArmorRenderContext.getSkullOpacity();
        int tint = opacity >= 1.0F ? -1
                : ((Math.round(255.0F * Math.max(0.0F, Math.min(1.0F, opacity))) << 24)
                        | 0x00FFFFFF);
        collector.submitModel(model, state, poseStack, renderType, light, overlay,
                tint, null, color);
    }
}

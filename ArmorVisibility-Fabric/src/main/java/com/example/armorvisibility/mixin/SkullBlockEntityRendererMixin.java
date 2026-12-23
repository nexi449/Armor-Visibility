package com.example.armorvisibility.mixin;

import com.example.armorvisibility.ArmorRenderContext;
import net.minecraft.client.model.Model;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.block.entity.SkullBlockEntityRenderer;
import net.minecraft.client.render.command.ModelCommandRenderer;
import net.minecraft.client.render.command.OrderedRenderCommandQueue;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.client.texture.Sprite;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(SkullBlockEntityRenderer.class)
public abstract class SkullBlockEntityRendererMixin {
    @Redirect(
            method = "render(Lnet/minecraft/util/math/Direction;FFLnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/command/OrderedRenderCommandQueue;ILnet/minecraft/client/render/block/entity/SkullBlockEntityModel;Lnet/minecraft/client/render/RenderLayer;ILnet/minecraft/client/render/command/ModelCommandRenderer$CrumblingOverlayCommand;)V",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/render/command/OrderedRenderCommandQueue;submitModel(Lnet/minecraft/client/model/Model;Ljava/lang/Object;Lnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/RenderLayer;IIILnet/minecraft/client/render/command/ModelCommandRenderer$CrumblingOverlayCommand;)V"
            )
    )
    private static <S> void armorvisibility$applySkullOpacity(
            OrderedRenderCommandQueue queue,
            Model<? super S> model,
            S modelState,
            MatrixStack matrices,
            RenderLayer renderLayer,
            int light,
            int overlay,
            int outlineColor,
            ModelCommandRenderer.CrumblingOverlayCommand crumblingOverlay
    ) {
        float opacity = ArmorRenderContext.getSkullOpacity();
        if (opacity <= 0.0F) {
            return;
        }
        if (opacity >= 1.0F) {
            queue.submitModel(model, modelState, matrices, renderLayer,
                    light, overlay, outlineColor, crumblingOverlay);
            return;
        }

        int tintedColor = (Math.round(255.0F * opacity) << 24) | 0x00FFFFFF;
        queue.getBatchingQueue(99).submitModel(model, modelState, matrices, renderLayer, light, overlay,
                tintedColor, (Sprite) null, outlineColor, crumblingOverlay);
    }
}

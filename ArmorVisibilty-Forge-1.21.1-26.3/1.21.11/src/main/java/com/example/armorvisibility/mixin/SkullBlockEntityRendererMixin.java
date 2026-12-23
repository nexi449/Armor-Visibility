package com.example.armorvisibility.mixin;

import com.example.armorvisibility.ArmorRenderContext;
import com.example.armorvisibility.ArmorVisibilityRenderTypes;
import net.minecraft.client.renderer.rendertype.RenderType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArgs;
import org.spongepowered.asm.mixin.injection.invoke.arg.Args;

@Mixin(net.minecraft.client.renderer.blockentity.SkullBlockRenderer.class)
public abstract class SkullBlockEntityRendererMixin {
    @ModifyArgs(
            method = "submitSkull",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/renderer/SubmitNodeCollector;submitModel("
                            + "Lnet/minecraft/client/model/Model;Ljava/lang/Object;"
                            + "Lcom/mojang/blaze3d/vertex/PoseStack;"
                            + "Lnet/minecraft/client/renderer/rendertype/RenderType;IIILnet/minecraft/client/renderer/feature/ModelFeatureRenderer$CrumblingOverlay;)V"
            ), remap = false
    )
    private static void armorvisibility$applySkullOpacity(Args args) {
        float opacity = ArmorRenderContext.getSkullOpacity();
        if (opacity >= 1.0F) {
            return;
        }
        RenderType renderType = args.get(3);
        args.set(3, ArmorVisibilityRenderTypes.translucentEntity(renderType));
        int color = args.get(6);
        int alpha = Math.round(((color >>> 24) & 0xFF) * opacity);
        args.set(6, (color & 0x00FFFFFF) | (alpha << 24));
    }
}

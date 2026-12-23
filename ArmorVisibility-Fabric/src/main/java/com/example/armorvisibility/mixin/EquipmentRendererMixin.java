package com.example.armorvisibility.mixin;

import com.example.armorvisibility.ArmorConfig;
import com.example.armorvisibility.ArmorRenderContext;
import com.example.armorvisibility.ArmorVisibilityRenderTypes;
import net.minecraft.client.model.Model;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.RenderLayers;
import net.minecraft.client.render.TexturedRenderLayers;
import net.minecraft.client.render.command.ModelCommandRenderer;
import net.minecraft.client.render.command.OrderedRenderCommandQueue;
import net.minecraft.client.render.command.RenderCommandQueue;
import net.minecraft.client.texture.Sprite;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.client.render.entity.equipment.EquipmentRenderer;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(EquipmentRenderer.class)
public abstract class EquipmentRendererMixin {
    @Redirect(
            method = "render(Lnet/minecraft/client/render/entity/equipment/EquipmentModel$LayerType;Lnet/minecraft/registry/RegistryKey;Lnet/minecraft/client/model/Model;Ljava/lang/Object;Lnet/minecraft/item/ItemStack;Lnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/command/OrderedRenderCommandQueue;ILnet/minecraft/util/Identifier;II)V",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/render/RenderLayers;armorCutoutNoCull(Lnet/minecraft/util/Identifier;)Lnet/minecraft/client/render/RenderLayer;"
            )
    )
    private RenderLayer armorvisibility$useTranslucentLayer(Identifier texture) {
        EquipmentSlot slot = ArmorRenderContext.getCurrentSlot();
        if (slot != null && ArmorRenderContext.getCurrentOpacity() < 1.0F) {
            if (ArmorRenderContext.isElytra()) {
                return ArmorVisibilityRenderTypes.translucentArmor(texture);
            }
            return RenderLayers.armorTranslucent(texture);
        }
        return RenderLayers.armorCutoutNoCull(texture);
    }

    @Redirect(
            method = "render(Lnet/minecraft/client/render/entity/equipment/EquipmentModel$LayerType;Lnet/minecraft/registry/RegistryKey;Lnet/minecraft/client/model/Model;Ljava/lang/Object;Lnet/minecraft/item/ItemStack;Lnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/command/OrderedRenderCommandQueue;ILnet/minecraft/util/Identifier;II)V",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/render/command/OrderedRenderCommandQueue;getBatchingQueue(I)Lnet/minecraft/client/render/command/RenderCommandQueue;"
            )
    )
    private RenderCommandQueue armorvisibility$setElytraRenderPriority(
            OrderedRenderCommandQueue queue,
            int order
    ) {
        return queue.getBatchingQueue(ArmorRenderContext.isElytra() ? order + 100 : order);
    }

    @Redirect(
            method = "render(Lnet/minecraft/client/render/entity/equipment/EquipmentModel$LayerType;Lnet/minecraft/registry/RegistryKey;Lnet/minecraft/client/model/Model;Ljava/lang/Object;Lnet/minecraft/item/ItemStack;Lnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/command/OrderedRenderCommandQueue;ILnet/minecraft/util/Identifier;II)V",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/item/ItemStack;hasGlint()Z"
            )
    )
    private boolean armorvisibility$respectGlintSetting(ItemStack stack) {
        EquipmentSlot slot = ArmorRenderContext.getCurrentSlot();
        return stack.hasGlint() && (slot == null
                || !ArmorRenderContext.shouldApplySettings()
                || ArmorConfig.INSTANCE.shouldShowGlint(slot));
    }

    @Redirect(
            method = "render(Lnet/minecraft/client/render/entity/equipment/EquipmentModel$LayerType;Lnet/minecraft/registry/RegistryKey;Lnet/minecraft/client/model/Model;Ljava/lang/Object;Lnet/minecraft/item/ItemStack;Lnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/command/OrderedRenderCommandQueue;ILnet/minecraft/util/Identifier;II)V",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/render/command/RenderCommandQueue;submitModel(Lnet/minecraft/client/model/Model;Ljava/lang/Object;Lnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/RenderLayer;IIILnet/minecraft/client/texture/Sprite;ILnet/minecraft/client/render/command/ModelCommandRenderer$CrumblingOverlayCommand;)V"
            )
    )
    private <S> void armorvisibility$applyIndependentOpacities(
            RenderCommandQueue queue,
            Model<? super S> model,
            S modelState,
            MatrixStack matrices,
            RenderLayer renderLayer,
            int light,
            int overlay,
            int color,
            Sprite sprite,
            int spriteColor,
            ModelCommandRenderer.CrumblingOverlayCommand crumblingOverlay
    ) {
        EquipmentSlot slot = ArmorRenderContext.getCurrentSlot();
        if (slot != null && ArmorRenderContext.shouldApplySettings()) {
            boolean trimLayer = renderLayer == TexturedRenderLayers.getArmorTrims(false)
                    || renderLayer == TexturedRenderLayers.getArmorTrims(true);
            if (trimLayer) {
                if (!ArmorRenderContext.shouldShowTrim()) {
                    return;
                }

                float opacity = ArmorRenderContext.getTrimOpacity();
                if (opacity <= 0.0F) {
                    return;
                }

                if (opacity < 1.0F) {
                    int alpha = Math.round(((color >>> 24) & 0xFF) * opacity);
                    color = (color & 0x00FFFFFF) | (alpha << 24);
                    if (sprite != null) {
                        renderLayer = ArmorRenderContext.isElytra()
                                ? ArmorVisibilityRenderTypes.translucentArmor(sprite.getAtlasId())
                                : RenderLayers.armorTranslucent(sprite.getAtlasId());
                    }
                }
            } else if (renderLayer != RenderLayers.armorEntityGlint()) {
                float opacity = ArmorRenderContext.getCurrentOpacity();
                int alpha = Math.round(((color >>> 24) & 0xFF) * opacity);
                color = (color & 0x00FFFFFF) | (alpha << 24);
            }
        }

        queue.submitModel(model, modelState, matrices, renderLayer, light, overlay,
                color, sprite, spriteColor, crumblingOverlay);
    }

}

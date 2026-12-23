package com.example.armorvisibility.mixin;

import com.example.armorvisibility.ArmorConfig;
import com.example.armorvisibility.ArmorRenderContext;
import com.example.armorvisibility.ArmorVisibilityRenderTypes;
import net.minecraft.client.renderer.OrderedSubmitNodeCollector;
import net.minecraft.client.renderer.entity.layers.EquipmentLayerRenderer;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArgs;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.invoke.arg.Args;

@Mixin(EquipmentLayerRenderer.class)
public abstract class EquipmentLayerRendererMixin {
    private static final String RENDER_LAYERS_METHOD =
            "renderLayers(Lnet/minecraft/client/resources/model/EquipmentClientInfo$LayerType;"
                    + "Lnet/minecraft/resources/ResourceKey;Lnet/minecraft/client/model/Model;"
                    + "Ljava/lang/Object;Lnet/minecraft/world/item/ItemStack;"
                    + "Lcom/mojang/blaze3d/vertex/PoseStack;"
                    + "Lnet/minecraft/client/renderer/SubmitNodeCollector;ILnet/minecraft/resources/Identifier;II)V";

    @Redirect(
            method = RENDER_LAYERS_METHOD,
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/renderer/rendertype/RenderTypes;"
                            + "armorCutoutNoCull(Lnet/minecraft/resources/Identifier;)"
                            + "Lnet/minecraft/client/renderer/rendertype/RenderType;"
            ), remap = false
    )
    private RenderType armorvisibility$useTranslucentLayer(Identifier texture) {
        if (ArmorRenderContext.getCurrentSlot() != null
                && ArmorRenderContext.getCurrentOpacity() < 1.0F) {
            return ArmorRenderContext.isElytra() ? ArmorVisibilityRenderTypes.translucentArmor(texture) : RenderTypes.armorTranslucent(texture);
        }
        return RenderTypes.armorCutoutNoCull(texture);
    }

    @Redirect(
            method = RENDER_LAYERS_METHOD,
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/item/ItemStack;hasFoil()Z"
            ), remap = false
    )
    private boolean armorvisibility$respectGlintSetting(ItemStack stack) {
        var slot = ArmorRenderContext.getCurrentSlot();
        return stack.hasFoil() && (slot == null
                || !ArmorRenderContext.shouldApplySettings()
                || ArmorConfig.INSTANCE.shouldShowGlint(slot));
    }

    @ModifyArg(
            method = RENDER_LAYERS_METHOD,
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/renderer/OrderedSubmitNodeCollector;"
                            + "submitModel(Lnet/minecraft/client/model/Model;Ljava/lang/Object;"
                            + "Lcom/mojang/blaze3d/vertex/PoseStack;"
                            + "Lnet/minecraft/client/renderer/rendertype/RenderType;IIILnet/minecraft/client/renderer/texture/TextureAtlasSprite;"
                            + "ILnet/minecraft/client/renderer/feature/ModelFeatureRenderer$CrumblingOverlay;)V",
                    ordinal = 0
            ),
            index = 6, remap = false
    )
    private int armorvisibility$applyOpacity(int color) {
        if (ArmorRenderContext.getCurrentSlot() == null) {
            return color;
        }

        int alpha = Math.round((color >>> 24) * ArmorRenderContext.getCurrentOpacity());
        return (color & 0x00FFFFFF) | (alpha << 24);
    }

    @ModifyArgs(
            method = RENDER_LAYERS_METHOD,
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/renderer/OrderedSubmitNodeCollector;"
                            + "submitModel(Lnet/minecraft/client/model/Model;Ljava/lang/Object;"
                            + "Lcom/mojang/blaze3d/vertex/PoseStack;"
                            + "Lnet/minecraft/client/renderer/rendertype/RenderType;IIILnet/minecraft/client/renderer/texture/TextureAtlasSprite;"
                            + "ILnet/minecraft/client/renderer/feature/ModelFeatureRenderer$CrumblingOverlay;)V",
                    ordinal = 2
            ), remap = false
    )
    private void armorvisibility$applyTrimSettings(Args args) {
        if (ArmorRenderContext.getCurrentSlot() == null || !ArmorRenderContext.shouldApplySettings()) {
            return;
        }

        float opacity = ArmorRenderContext.shouldShowTrim()
                ? ArmorRenderContext.getTrimOpacity() : 0.0F;
        TextureAtlasSprite sprite = args.get(7);
        args.set(3, ArmorRenderContext.isElytra() ? ArmorVisibilityRenderTypes.translucentArmor(sprite.atlasLocation()) : RenderTypes.armorTranslucent(sprite.atlasLocation()));
        int color = args.get(6);
        int alpha = Math.round(((color >>> 24) & 0xFF) * opacity);
        args.set(6, (color & 0x00FFFFFF) | (alpha << 24));
    }
}

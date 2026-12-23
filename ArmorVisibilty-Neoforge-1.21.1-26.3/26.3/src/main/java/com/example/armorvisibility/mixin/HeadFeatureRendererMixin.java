package com.example.armorvisibility.mixin;

import com.example.armorvisibility.ArmorConfig;
import com.example.armorvisibility.ArmorVisibilityRenderTypes;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.entity.layers.CustomHeadLayer;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.client.renderer.blockentity.SkullBlockRenderer;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArgs;
import org.spongepowered.asm.mixin.injection.invoke.arg.Args;

import java.util.Map;

@Mixin(CustomHeadLayer.class)
public abstract class HeadFeatureRendererMixin {
    @ModifyArgs(
            method = "submit",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/renderer/blockentity/SkullBlockRenderer;submitSkull(FLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;ILnet/minecraft/client/model/object/skull/SkullModelBase;Lnet/minecraft/client/renderer/rendertype/RenderType;ILnet/minecraft/client/renderer/feature/ModelFeatureRenderer$CrumblingOverlay;)V"
            )
    )
    private void armorvisibility$applySkullVisibility(
            Args args,
            com.mojang.blaze3d.vertex.PoseStack poseStack,
            net.minecraft.client.renderer.SubmitNodeCollector collector,
            int light,
            LivingEntityRenderState state,
            float yRot,
            float xRot
    ) {
        float opacity = armorvisibility$getSkullOpacity(state);
        if (opacity >= 1.0F) {
            return;
        }

        RenderType renderType = args.get(5);
        RenderSetupAccessor setup = (RenderSetupAccessor) (Object)
                ((RenderTypeAccessor) (Object) renderType).armorvisibility$getRenderSetup();
        Object textureBinding = setup.armorvisibility$getTextures().values().stream()
                .findFirst().orElseThrow(() -> new IllegalStateException("Skull render type has no texture"));
        Identifier texture = ((RenderSetupTextureAccessor) textureBinding).armorvisibility$getLocation();
        args.set(5, ArmorVisibilityRenderTypes.translucentEntity(texture));
        int color = args.get(6);
        int alpha = Math.round(((color >>> 24) & 0xFF) * opacity);
        args.set(6, (color & 0x00FFFFFF) | (alpha << 24));
    }

    @Unique
    private float armorvisibility$getSkullOpacity(LivingEntityRenderState state) {
        if (state.wornHeadType == null || !ArmorConfig.INSTANCE.shouldAffectSkulls()
                || !armorvisibility$shouldApplySettings(state)) {
            return 1.0F;
        }
        return ArmorConfig.INSTANCE.isArmorVisible()
                ? ArmorConfig.INSTANCE.getArmorOpacity(EquipmentSlot.HEAD)
                : 0.0F;
    }

    @Unique
    private boolean armorvisibility$shouldApplySettings(LivingEntityRenderState state) {
        Minecraft client = Minecraft.getInstance();
        if (client == null || client.player == null) {
            return !ArmorConfig.INSTANCE.isPlayerOnly();
        }
        boolean isPlayer = state.entityType == client.player.getType();
        if (!isPlayer) {
            return !ArmorConfig.INSTANCE.isPlayerOnly();
        }
        boolean isOtherPlayer = state.nameTag != null
                && !state.nameTag.equals(client.player.getDisplayName());
        return !isOtherPlayer || ArmorConfig.INSTANCE.shouldHideForOtherPlayers();
    }
}

package com.example.armorvisibility.mixin;

import com.example.armorvisibility.ArmorConfig;
import com.example.armorvisibility.ArmorRenderContext;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.Model;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.layers.EquipmentLayerRenderer;
import net.minecraft.client.renderer.entity.layers.WingsLayer;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.client.resources.model.EquipmentClientInfo;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.equipment.EquipmentAsset;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(WingsLayer.class)
public abstract class ElytraFeatureRendererMixin {
    @Redirect(
            method = "submit(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;ILnet/minecraft/client/renderer/entity/state/HumanoidRenderState;FF)V",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/renderer/entity/layers/EquipmentLayerRenderer;renderLayers(Lnet/minecraft/client/resources/model/EquipmentClientInfo$LayerType;Lnet/minecraft/resources/ResourceKey;Lnet/minecraft/client/model/Model;Ljava/lang/Object;Lnet/minecraft/world/item/ItemStack;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;ILnet/minecraft/resources/Identifier;II)V"
            )
    )
    private <S> void armorvisibility$renderElytraWithOpacity(
            EquipmentLayerRenderer renderer,
            EquipmentClientInfo.LayerType layerType,
            ResourceKey<EquipmentAsset> equipmentAsset,
            Model<? super S> model,
            S modelState,
            ItemStack elytraStack,
            PoseStack poseStack,
            SubmitNodeCollector collector,
            int light,
            Identifier texture,
            int outlineColor,
            int flags,
            PoseStack originalPoseStack,
            SubmitNodeCollector originalCollector,
            int originalLight,
            HumanoidRenderState state,
            float limbAngle,
            float limbDistance
    ) {
        Minecraft client = Minecraft.getInstance();
        boolean isPlayer = client.player != null && state.entityType == client.player.getType();
        boolean isOtherPlayer = isPlayer && state.nameTag != null
                && !state.nameTag.equals(client.player.getDisplayName());
        boolean appliesSettings = ArmorConfig.INSTANCE.isArmorVisible()
                && (!ArmorConfig.INSTANCE.isPlayerOnly() || isPlayer)
                && (!isOtherPlayer || ArmorConfig.INSTANCE.shouldHideForOtherPlayers());
        float opacity = appliesSettings ? ArmorConfig.INSTANCE.getElytraOpacity() : 1.0F;
        if (state.isFallFlying && ArmorConfig.INSTANCE.shouldForceElytraVisibleWhileGliding()) {
            opacity = 1.0F;
        }

        ArmorRenderContext.ArmorState previous =
                ArmorRenderContext.setArmorState(EquipmentSlot.CHEST, opacity, appliesSettings, true, opacity, true);
        try {
            renderer.renderLayers(layerType, equipmentAsset, model, modelState, elytraStack,
                    poseStack, collector, light, texture, outlineColor, flags);
        } finally {
            ArmorRenderContext.restoreArmorState(previous);
        }
    }
}

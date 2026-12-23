package com.example.armorvisibility.mixin;

import com.example.armorvisibility.ArmorConfig;
import com.example.armorvisibility.ArmorRenderContext;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.Model;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.layers.EquipmentLayerRenderer;
import net.minecraft.client.renderer.entity.layers.WingsLayer;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.client.resources.model.EquipmentClientInfo;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.client.renderer.entity.state.PlayerRenderState;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.equipment.EquipmentAsset;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(WingsLayer.class)
public abstract class WingsLayerMixin {
    @Redirect(method = "render", at = @At(value = "INVOKE", target =
            "Lnet/minecraft/client/renderer/entity/layers/EquipmentLayerRenderer;renderLayers("
                    + "Lnet/minecraft/client/resources/model/EquipmentClientInfo$LayerType;"
                    + "Lnet/minecraft/resources/ResourceKey;Lnet/minecraft/client/model/Model;"
                    + "Lnet/minecraft/world/item/ItemStack;Lcom/mojang/blaze3d/vertex/PoseStack;"
                    + "Lnet/minecraft/client/renderer/MultiBufferSource;ILnet/minecraft/resources/ResourceLocation;)V"), remap = false)
    private void armorvisibility$renderElytraWithOpacity(
            EquipmentLayerRenderer renderer, EquipmentClientInfo.LayerType layerType,
            ResourceKey<EquipmentAsset> asset, Model model, ItemStack stack,
            PoseStack matrices, MultiBufferSource buffers, int light, ResourceLocation texture,
            PoseStack originalMatrices, MultiBufferSource originalBuffers, int originalLight,
            HumanoidRenderState state, float limbAngle, float limbDistance
    ) {
        boolean applies = armorvisibility$shouldApplySettings(state);
        float opacity = applies ? ArmorConfig.INSTANCE.getElytraOpacity() : 1.0F;
        if (state.isFallFlying && ArmorConfig.INSTANCE.shouldForceElytraVisibleWhileGliding()) opacity = 1.0F;
        ArmorRenderContext.State previous = ArmorRenderContext.setCurrentState(
                EquipmentSlot.CHEST, opacity, applies, true, opacity, true);
        try {
            renderer.renderLayers(layerType, asset, model, stack, matrices, buffers, light, texture);
        } finally {
            ArmorRenderContext.restoreState(previous);
        }
    }

    @Unique
    private boolean armorvisibility$shouldApplySettings(HumanoidRenderState state) {
        if (!ArmorConfig.INSTANCE.isArmorVisible() || (ArmorConfig.INSTANCE.isPlayerOnly() && !(state instanceof PlayerRenderState))) return false;
        if (!(state instanceof PlayerRenderState) || !ArmorConfig.INSTANCE.shouldHideForOtherPlayers()) return true;
        Minecraft client = Minecraft.getInstance();
        return client.player == null || state.nameTag == null || state.nameTag.equals(client.player.getDisplayName());
    }
}

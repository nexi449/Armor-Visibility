package com.example.armorvisibility.mixin;

import com.example.armorvisibility.ArmorConfig;
import com.example.armorvisibility.ArmorRenderContext;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.model.Model;
import net.minecraft.client.render.command.OrderedRenderCommandQueue;
import net.minecraft.client.render.entity.equipment.EquipmentModel;
import net.minecraft.client.render.entity.equipment.EquipmentRenderer;
import net.minecraft.client.render.entity.feature.ElytraFeatureRenderer;
import net.minecraft.client.render.entity.state.BipedEntityRenderState;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.EntityType;
import net.minecraft.item.ItemStack;
import net.minecraft.item.equipment.EquipmentAsset;
import net.minecraft.registry.RegistryKey;
import net.minecraft.util.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(ElytraFeatureRenderer.class)
public abstract class ElytraFeatureRendererMixin {
    @Redirect(
            method = "render(Lnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/command/OrderedRenderCommandQueue;ILnet/minecraft/client/render/entity/state/BipedEntityRenderState;FF)V",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/render/entity/equipment/EquipmentRenderer;render(Lnet/minecraft/client/render/entity/equipment/EquipmentModel$LayerType;Lnet/minecraft/registry/RegistryKey;Lnet/minecraft/client/model/Model;Ljava/lang/Object;Lnet/minecraft/item/ItemStack;Lnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/command/OrderedRenderCommandQueue;ILnet/minecraft/util/Identifier;II)V"
            )
    )
    private <S> void armorvisibility$renderElytraWithOpacity(
            EquipmentRenderer renderer, EquipmentModel.LayerType layerType,
            RegistryKey<EquipmentAsset> equipmentAsset, Model<? super S> model, S modelState,
            ItemStack elytra, MatrixStack matrices, OrderedRenderCommandQueue queue,
            int light, Identifier texture, int overlay, int flags, MatrixStack featureMatrices,
            OrderedRenderCommandQueue featureQueue, int featureLight, BipedEntityRenderState state,
            float limbAngle, float limbDistance
    ) {
        MinecraftClient client = MinecraftClient.getInstance();
        boolean isPlayer = state.entityType == EntityType.PLAYER;
        boolean isOtherPlayer = isPlayer && state.displayName != null
                && client.player != null && !state.displayName.equals(client.player.getDisplayName());
        boolean appliesSettings = ArmorConfig.INSTANCE.isArmorVisible()
                && (!ArmorConfig.INSTANCE.isPlayerOnly() || isPlayer)
                && (!isOtherPlayer || ArmorConfig.INSTANCE.shouldHideForOtherPlayers());
        float opacity = appliesSettings ? ArmorConfig.INSTANCE.getElytraOpacity() : 1.0F;
        if (state.isGliding && ArmorConfig.INSTANCE.shouldForceElytraVisibleWhileGliding()) opacity = 1.0F;
        ArmorRenderContext.State previous =
                ArmorRenderContext.setCurrentState(EquipmentSlot.CHEST, opacity, appliesSettings,
                        true, opacity, true);
        try {
            renderer.render(layerType, equipmentAsset, model, modelState, elytra, matrices, queue,
                    light, texture, overlay, flags);
        } finally {
            ArmorRenderContext.restoreState(previous);
        }
    }
}

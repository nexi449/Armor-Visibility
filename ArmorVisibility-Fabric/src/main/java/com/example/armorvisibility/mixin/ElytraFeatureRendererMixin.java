package com.example.armorvisibility.mixin;

import com.example.armorvisibility.ArmorConfig;
import com.example.armorvisibility.ArmorRenderContext;
import net.minecraft.client.render.entity.equipment.EquipmentModel;
import net.minecraft.client.render.entity.equipment.EquipmentRenderer;
import net.minecraft.client.render.entity.feature.ElytraFeatureRenderer;
import net.minecraft.client.render.entity.state.BipedEntityRenderState;
import net.minecraft.client.render.command.OrderedRenderCommandQueue;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.item.ItemStack;
import net.minecraft.item.equipment.EquipmentAsset;
import net.minecraft.client.model.Model;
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
            EquipmentRenderer equipmentRenderer,
            EquipmentModel.LayerType layerType,
            RegistryKey<EquipmentAsset> equipmentAsset,
            Model<? super S> model,
            S modelState,
            ItemStack elytraStack,
            MatrixStack matrices,
            OrderedRenderCommandQueue queue,
            int light,
            Identifier texture,
            int outlineColor,
            int flags,
            MatrixStack featureMatrices,
            OrderedRenderCommandQueue featureQueue,
            int featureLight,
            BipedEntityRenderState state,
            float limbAngle,
            float limbDistance
    ) {
        boolean appliesSettings = ArmorConfig.INSTANCE.isArmorVisible()
                && armorvisibility$shouldApplySettings(state);
        float opacity = appliesSettings
                ? ArmorConfig.INSTANCE.getElytraOpacity()
                : 1.0F;
        if (state.isGliding && ArmorConfig.INSTANCE.shouldForceElytraVisibleWhileGliding()) {
            opacity = 1.0F;
        }
        ArmorRenderContext.State previousState =
                ArmorRenderContext.setCurrentState(EquipmentSlot.CHEST, opacity, appliesSettings, true, opacity, true);
        try {
            equipmentRenderer.render(layerType, equipmentAsset, model, modelState, elytraStack,
                    matrices, queue, light, texture, outlineColor, flags);
        } finally {
            ArmorRenderContext.restoreState(previousState);
        }
    }

    private boolean armorvisibility$shouldApplySettings(BipedEntityRenderState state) {
        if (ArmorConfig.INSTANCE.isPlayerOnly() && state.entityType != EntityType.PLAYER) {
            return false;
        }
        if (state.entityType != EntityType.PLAYER) {
            return true;
        }

        net.minecraft.client.MinecraftClient client = net.minecraft.client.MinecraftClient.getInstance();
        if (client == null || client.player == null || client.player.getDisplayName() == null) {
            return false;
        }

        boolean isOtherPlayer = state.displayName != null
                && !state.displayName.equals(client.player.getDisplayName());
        return !isOtherPlayer || ArmorConfig.INSTANCE.shouldHideForOtherPlayers();
    }
}
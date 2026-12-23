package com.example.armorvisibility.mixin;

import com.example.armorvisibility.ArmorConfig;
import com.example.armorvisibility.ArmorOpacityRenderBuffers;
import com.example.armorvisibility.ArmorRenderContext;
import com.example.armorvisibility.ArmorVisibilityRenderTypes;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.layers.ElytraLayer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import com.mojang.blaze3d.vertex.VertexConsumer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Optional;

@Mixin(ElytraLayer.class)
public abstract class WingsLayerMixin {
    @Unique
    private final ThreadLocal<Deque<Optional<ArmorRenderContext.State>>> armorvisibility$previousState =
            ThreadLocal.withInitial(ArrayDeque::new);

    @Inject(method = "render", at = @At("HEAD"), remap = false)
    private void armorvisibility$setElytraOpacity(
            PoseStack poseStack,
            MultiBufferSource bufferSource,
            int packedLight,
            LivingEntity entity,
            float limbAngle,
            float limbDistance,
            float partialTick,
            float ageInTicks,
            float netHeadYaw,
            float headPitch,
            CallbackInfo ci
    ) {
        float opacity = armorvisibility$shouldApplySettings(entity)
                ? ArmorConfig.INSTANCE.getElytraOpacity() : 1.0F;
        if (entity.isFallFlying() && ArmorConfig.INSTANCE.shouldForceElytraVisibleWhileGliding()) {
            opacity = 1.0F;
        }
        ArmorRenderContext.State previous = ArmorRenderContext.setCurrentState(
                EquipmentSlot.CHEST, opacity, armorvisibility$shouldApplySettings(entity),
                true, opacity, true);
        armorvisibility$previousState.get().push(Optional.ofNullable(previous));
    }

    @Inject(method = "render", at = @At("RETURN"), remap = false)
    private void armorvisibility$restoreElytraOpacity(
            PoseStack poseStack,
            MultiBufferSource bufferSource,
            int packedLight,
            LivingEntity entity,
            float limbAngle,
            float limbDistance,
            float partialTick,
            float ageInTicks,
            float netHeadYaw,
            float headPitch,
            CallbackInfo ci
    ) {
        Deque<Optional<ArmorRenderContext.State>> previous = armorvisibility$previousState.get();
        ArmorRenderContext.restoreState(previous.pop().orElse(null));
        if (previous.isEmpty()) {
            armorvisibility$previousState.remove();
        }
    }

    @Redirect(
            method = "render",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/renderer/RenderType;armorCutoutNoCull("
                            + "Lnet/minecraft/resources/ResourceLocation;)"
                            + "Lnet/minecraft/client/renderer/RenderType;"
            ), remap = false
    )
    private RenderType armorvisibility$useTranslucentElytraType(
            net.minecraft.resources.ResourceLocation texture
    ) {
        if (ArmorRenderContext.isElytra() && ArmorRenderContext.shouldApplySettings()
                && ArmorRenderContext.getCurrentOpacity() < 1.0F) {
            return ArmorVisibilityRenderTypes.translucentEntity(texture);
        }
        return RenderType.armorCutoutNoCull(texture);
    }

    @Redirect(
            method = "render",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/renderer/entity/ItemRenderer;getArmorFoilBuffer("
                            + "Lnet/minecraft/client/renderer/MultiBufferSource;"
                            + "Lnet/minecraft/client/renderer/RenderType;Z)"
                            + "Lcom/mojang/blaze3d/vertex/VertexConsumer;"
            ), remap = false
    )
    private VertexConsumer armorvisibility$applyElytraOpacity(
            MultiBufferSource buffers, RenderType renderType, boolean hasFoil
    ) {
        VertexConsumer consumer = ItemRenderer.getArmorFoilBuffer(buffers, renderType, hasFoil);
        if (!ArmorRenderContext.isElytra() || !ArmorRenderContext.shouldApplySettings()) {
            return consumer;
        }
        return ArmorOpacityRenderBuffers.withOpacity(consumer, ArmorRenderContext.getCurrentOpacity());
    }

    @Unique
    private boolean armorvisibility$shouldApplySettings(LivingEntity entity) {
        if (!ArmorConfig.INSTANCE.isArmorVisible()) {
            return false;
        }
        if (ArmorConfig.INSTANCE.isPlayerOnly() && !(entity instanceof Player)) {
            return false;
        }
        if (!(entity instanceof Player player) || !ArmorConfig.INSTANCE.shouldHideForOtherPlayers()) {
            return true;
        }
        Minecraft client = Minecraft.getInstance();
        return client.player == null || player == client.player
                || player.getDisplayName().equals(client.player.getDisplayName());
    }
}

package com.example.armorvisibility.mixin;

import com.example.armorvisibility.ArmorConfig;
import com.example.armorvisibility.ArmorRenderContext;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.layers.WingsLayer;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Optional;

@Mixin(WingsLayer.class)
public abstract class ElytraFeatureRendererMixin {
    @Unique
    private final ThreadLocal<Deque<Optional<ArmorRenderContext.ArmorState>>> armorvisibility$previousState =
            ThreadLocal.withInitial(ArrayDeque::new);

    @Inject(method = "submit", at = @At("HEAD"))
    private void armorvisibility$applyElytraOpacity(PoseStack poseStack, SubmitNodeCollector collector,
                                                     int light, HumanoidRenderState state,
                                                     float limbAngle, float limbDistance, CallbackInfo ci) {
        boolean appliesSettings = ArmorConfig.INSTANCE.isArmorVisible()
                && armorvisibility$shouldApplySettings(state);
        float opacity = appliesSettings ? ArmorConfig.INSTANCE.getElytraOpacity() : 1.0F;
        if (state.isFallFlying && ArmorConfig.INSTANCE.shouldForceElytraVisibleWhileGliding()) {
            opacity = 1.0F;
        }
        ArmorRenderContext.ArmorState previous = ArmorRenderContext.setArmorState(
                EquipmentSlot.CHEST, opacity, appliesSettings, true, opacity, true);
        armorvisibility$previousState.get().push(Optional.ofNullable(previous));
    }

    @Inject(method = "submit", at = @At("RETURN"))
    private void armorvisibility$restoreElytraState(PoseStack poseStack, SubmitNodeCollector collector,
                                                     int light, HumanoidRenderState state,
                                                     float limbAngle, float limbDistance, CallbackInfo ci) {
        Deque<Optional<ArmorRenderContext.ArmorState>> previousStates = armorvisibility$previousState.get();
        ArmorRenderContext.restoreArmorState(previousStates.pop().orElse(null));
        if (previousStates.isEmpty()) {
            armorvisibility$previousState.remove();
        }
    }

    @Unique
    private boolean armorvisibility$shouldApplySettings(HumanoidRenderState state) {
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

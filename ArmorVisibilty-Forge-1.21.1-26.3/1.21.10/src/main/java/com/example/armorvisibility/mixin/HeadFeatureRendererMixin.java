package com.example.armorvisibility.mixin;

import com.example.armorvisibility.ArmorConfig;
import com.example.armorvisibility.ArmorRenderContext;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.layers.CustomHeadLayer;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.EntityType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Optional;

@Mixin(CustomHeadLayer.class)
public abstract class HeadFeatureRendererMixin {
    @Unique
    private final ThreadLocal<Deque<Optional<Float>>> armorvisibility$previousOpacity =
            ThreadLocal.withInitial(ArrayDeque::new);

    @Inject(method = "submit", at = @At("HEAD"), remap = false)
    private void armorvisibility$setSkullOpacity(
            PoseStack poseStack, SubmitNodeCollector collector, int light,
            LivingEntityRenderState state, float limbAngle, float limbDistance, CallbackInfo ci
    ) {
        Float previous = ArmorRenderContext.setSkullOpacity(armorvisibility$getSkullOpacity(state));
        armorvisibility$previousOpacity.get().push(Optional.ofNullable(previous));
    }

    @Inject(method = "submit", at = @At("RETURN"), remap = false)
    private void armorvisibility$restoreSkullOpacity(
            PoseStack poseStack, SubmitNodeCollector collector, int light,
            LivingEntityRenderState state, float limbAngle, float limbDistance, CallbackInfo ci
    ) {
        Deque<Optional<Float>> previous = armorvisibility$previousOpacity.get();
        ArmorRenderContext.restoreSkullOpacity(previous.pop().orElse(null));
        if (previous.isEmpty()) armorvisibility$previousOpacity.remove();
    }

    @Unique
    private float armorvisibility$getSkullOpacity(LivingEntityRenderState state) {
        if (state.wornHeadType == null || !ArmorConfig.INSTANCE.shouldAffectSkulls()
                || !armorvisibility$shouldApplySettings(state)) {
            return 1.0F;
        }
        return ArmorConfig.INSTANCE.isArmorVisible()
                ? ArmorConfig.INSTANCE.getArmorOpacity(EquipmentSlot.HEAD) : 0.0F;
    }

    @Unique
    private boolean armorvisibility$shouldApplySettings(LivingEntityRenderState state) {
        if (ArmorConfig.INSTANCE.isPlayerOnly() && state.entityType != EntityType.PLAYER) {
            return false;
        }
        if (state.entityType != EntityType.PLAYER || !ArmorConfig.INSTANCE.shouldHideForOtherPlayers()) {
            return true;
        }
        Minecraft client = Minecraft.getInstance();
        return client.player == null || state.nameTag == null
                || state.nameTag.equals(client.player.getDisplayName());
    }
}

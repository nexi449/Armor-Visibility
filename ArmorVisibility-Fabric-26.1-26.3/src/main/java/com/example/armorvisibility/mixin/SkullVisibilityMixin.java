package com.example.armorvisibility.mixin;

import com.example.armorvisibility.ArmorConfig;
import com.example.armorvisibility.ArmorRenderContext;
import com.example.armorvisibility.ArmorVisibilityRenderTypes;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.layers.CustomHeadLayer;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.EquipmentSlot;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Map;
import java.util.Optional;

@Mixin(CustomHeadLayer.class)
public abstract class SkullVisibilityMixin {
    private static final String SUBMIT =
            "submit(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;"
                    + "ILnet/minecraft/client/renderer/entity/state/LivingEntityRenderState;FF)V";

    @Unique
    private final ThreadLocal<Deque<Optional<Float>>> armorvisibility$previousSkullOpacity =
            ThreadLocal.withInitial(ArrayDeque::new);

    @Inject(method = SUBMIT, at = @At("HEAD"), cancellable = true)
    private void armorvisibility$setSkullOpacity(
            PoseStack poseStack, SubmitNodeCollector collector, int light,
            LivingEntityRenderState state, float limbAngle, float limbDistance, CallbackInfo ci
    ) {
        float opacity = armorvisibility$getSkullOpacity(state);
        if (opacity <= 0.0F) {
            ci.cancel();
            return;
        }

        Float previousOpacity = ArmorRenderContext.setSkullOpacity(opacity);
        armorvisibility$previousSkullOpacity.get().push(Optional.ofNullable(previousOpacity));
    }

    @Inject(method = SUBMIT, at = @At("RETURN"))
    private void armorvisibility$restoreSkullOpacity(
            PoseStack poseStack, SubmitNodeCollector collector, int light,
            LivingEntityRenderState state, float limbAngle, float limbDistance, CallbackInfo ci
    ) {
        Deque<Optional<Float>> previousValues = armorvisibility$previousSkullOpacity.get();
        ArmorRenderContext.restoreSkullOpacity(previousValues.pop().orElse(null));
        if (previousValues.isEmpty()) {
            armorvisibility$previousSkullOpacity.remove();
        }
    }

    @ModifyArg(
            method = SUBMIT,
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/renderer/blockentity/SkullBlockRenderer;submitSkull(FLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;ILnet/minecraft/client/model/object/skull/SkullModelBase;Lnet/minecraft/client/renderer/rendertype/RenderType;ILnet/minecraft/client/renderer/feature/ModelFeatureRenderer$CrumblingOverlay;)V"
            ),
            index = 5
    )
    private RenderType armorvisibility$useTranslucentSkullLayer(RenderType renderType) {
        if (ArmorRenderContext.getSkullOpacity() >= 1.0F) {
            return renderType;
        }

        Object setup = ((RenderTypeAccessor) (Object) renderType).armorvisibility$getState();
        Map<String, ?> textures =
                ((RenderSetupAccessor) setup).armorvisibility$getTextures();
        Object textureBinding = textures.values().stream().findFirst().orElse(null);
        if (textureBinding == null) {
            return renderType;
        }

        Identifier texture = ((RenderSetupTextureBindingAccessor) textureBinding)
                .armorvisibility$getLocation();
        return ArmorVisibilityRenderTypes.translucentEntity(texture);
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
        boolean isPlayer = client.player != null && state.entityType == client.player.getType();
        boolean isOtherPlayer = isPlayer && state.nameTag != null
                && !state.nameTag.equals(client.player.getDisplayName());
        return (!ArmorConfig.INSTANCE.isPlayerOnly() || isPlayer)
                && (!isOtherPlayer || ArmorConfig.INSTANCE.shouldHideForOtherPlayers());
    }
}

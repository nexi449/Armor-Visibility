package com.example.armorvisibility.mixin;

import com.example.armorvisibility.ArmorConfig;
import com.example.armorvisibility.ArmorRenderContext;
import com.example.armorvisibility.ArmorVisibilityRenderTypes;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.entity.feature.HeadFeatureRenderer;
import net.minecraft.client.render.entity.state.LivingEntityRenderState;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.util.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArgs;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.invoke.arg.Args;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Optional;

@Mixin(HeadFeatureRenderer.class)
public abstract class HeadFeatureRendererMixin {
    @Unique
    private final ThreadLocal<Deque<Optional<Float>>> armorvisibility$previousSkullOpacity =
            ThreadLocal.withInitial(ArrayDeque::new);

    @Inject(
            method = "render(Lnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/command/OrderedRenderCommandQueue;ILnet/minecraft/client/render/entity/state/LivingEntityRenderState;FF)V",
            at = @At("HEAD")
    )
    private void armorvisibility$setSkullOpacity(
            net.minecraft.client.util.math.MatrixStack matrices,
            net.minecraft.client.render.command.OrderedRenderCommandQueue queue,
            int light,
            LivingEntityRenderState state,
            float limbAngle,
            float limbDistance,
            CallbackInfo ci
    ) {
        Float previousOpacity = ArmorRenderContext.setSkullOpacity(armorvisibility$getSkullOpacity(state));
        armorvisibility$previousSkullOpacity.get().push(Optional.ofNullable(previousOpacity));
    }

    @Inject(
            method = "render(Lnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/command/OrderedRenderCommandQueue;ILnet/minecraft/client/render/entity/state/LivingEntityRenderState;FF)V",
            at = @At("RETURN")
    )
    private void armorvisibility$restoreSkullOpacity(
            net.minecraft.client.util.math.MatrixStack matrices,
            net.minecraft.client.render.command.OrderedRenderCommandQueue queue,
            int light,
            LivingEntityRenderState state,
            float limbAngle,
            float limbDistance,
            CallbackInfo ci
    ) {
        Deque<Optional<Float>> previousValues = armorvisibility$previousSkullOpacity.get();
        ArmorRenderContext.restoreSkullOpacity(previousValues.pop().orElse(null));
        if (previousValues.isEmpty()) {
            armorvisibility$previousSkullOpacity.remove();
        }
    }

    @ModifyArgs(
            method = "render(Lnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/command/OrderedRenderCommandQueue;ILnet/minecraft/client/render/entity/state/LivingEntityRenderState;FF)V",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/render/block/entity/SkullBlockEntityRenderer;render(Lnet/minecraft/util/math/Direction;FFLnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/command/OrderedRenderCommandQueue;ILnet/minecraft/client/render/block/entity/SkullBlockEntityModel;Lnet/minecraft/client/render/RenderLayer;ILnet/minecraft/client/render/command/ModelCommandRenderer$CrumblingOverlayCommand;)V"
            )
    )
    private void armorvisibility$applySkullOpacity(
            Args args,
            net.minecraft.client.util.math.MatrixStack matrices,
            net.minecraft.client.render.command.OrderedRenderCommandQueue queue,
            int light,
            LivingEntityRenderState state,
            float limbAngle,
            float limbDistance
    ) {
        float opacity = ArmorRenderContext.getSkullOpacity();
        if (opacity >= 1.0F) {
            return;
        }

        RenderLayer renderLayer = args.get(7);
        Object textureSpec = ((RenderSetupAccessor) (Object)
                ((RenderLayerAccessor) (Object) renderLayer).armorvisibility$getRenderSetup())
                .armorvisibility$getTextures().values().stream().findFirst()
                .orElseThrow(() -> new IllegalStateException("Skull render layer has no texture"));
        Identifier texture = ((RenderSetupTextureSpecAccessor) textureSpec).armorvisibility$getLocation();
        args.set(7, ArmorVisibilityRenderTypes.translucentEntity(texture));
    }

    @Unique
    private float armorvisibility$getSkullOpacity(LivingEntityRenderState state) {
        if (state.wearingSkullType == null || !ArmorConfig.INSTANCE.shouldAffectSkulls()
                || !armorvisibility$shouldApplySettings(state)) {
            return 1.0F;
        }
        return ArmorConfig.INSTANCE.isArmorVisible()
                ? ArmorConfig.INSTANCE.getArmorOpacity(EquipmentSlot.HEAD)
                : 0.0F;
    }

    @Unique
    private boolean armorvisibility$shouldApplySettings(LivingEntityRenderState state) {
        if (ArmorConfig.INSTANCE.isPlayerOnly() && state.entityType != EntityType.PLAYER) {
            return false;
        }

        if (state.entityType != EntityType.PLAYER) {
            return true;
        }

        MinecraftClient client = MinecraftClient.getInstance();
        if (client == null || client.player == null || client.player.getDisplayName() == null) {
            return false;
        }

        boolean isOtherPlayer = state.displayName != null
                && !state.displayName.equals(client.player.getDisplayName());
        return !isOtherPlayer || ArmorConfig.INSTANCE.shouldHideForOtherPlayers();
    }
}

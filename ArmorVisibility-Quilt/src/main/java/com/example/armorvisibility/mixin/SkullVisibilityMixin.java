package com.example.armorvisibility.mixin;

import com.example.armorvisibility.ArmorConfig;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.command.OrderedRenderCommandQueue;
import net.minecraft.client.render.entity.feature.HeadFeatureRenderer;
import net.minecraft.client.render.entity.state.LivingEntityRenderState;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.EquipmentSlot;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(HeadFeatureRenderer.class)
public abstract class SkullVisibilityMixin {
    @Inject(method = "render(Lnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/command/OrderedRenderCommandQueue;ILnet/minecraft/client/render/entity/state/LivingEntityRenderState;FF)V",
            at = @At("HEAD"), cancellable = true)
    private void armorvisibility$hideSkullWithHelmet(
            MatrixStack matrices, OrderedRenderCommandQueue queue, int light,
            LivingEntityRenderState state, float limbAngle, float limbDistance, CallbackInfo ci
    ) {
        if (state.wearingSkullType == null || !ArmorConfig.INSTANCE.shouldAffectSkulls()) return;
        if (ArmorConfig.INSTANCE.isPlayerOnly() && state.entityType != EntityType.PLAYER) return;
        if (state.entityType == EntityType.PLAYER) {
            MinecraftClient client = MinecraftClient.getInstance();
            if (client.player == null || state.displayName == null) return;
            boolean isOtherPlayer = !state.displayName.equals(client.player.getDisplayName());
            if (isOtherPlayer && !ArmorConfig.INSTANCE.shouldHideForOtherPlayers()) return;
        }
        if (!ArmorConfig.INSTANCE.isArmorVisible()
                || ArmorConfig.INSTANCE.getArmorOpacity(EquipmentSlot.HEAD) <= 0.0F) {
            ci.cancel();
        }
    }
}

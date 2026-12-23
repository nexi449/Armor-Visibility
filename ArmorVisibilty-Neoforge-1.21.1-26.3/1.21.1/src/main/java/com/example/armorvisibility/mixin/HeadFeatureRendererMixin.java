package com.example.armorvisibility.mixin;

import com.example.armorvisibility.ArmorConfig;
import com.example.armorvisibility.ArmorRenderContext;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.layers.CustomHeadLayer;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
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

    @Inject(method = "render", at = @At("HEAD"))
    private void armorvisibility$setSkullOpacity(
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
        Float previous = ArmorRenderContext.setSkullOpacity(armorvisibility$getSkullOpacity(entity));
        armorvisibility$previousOpacity.get().push(Optional.ofNullable(previous));
    }

    @Inject(method = "render", at = @At("RETURN"))
    private void armorvisibility$restoreSkullOpacity(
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
        Deque<Optional<Float>> previous = armorvisibility$previousOpacity.get();
        ArmorRenderContext.restoreSkullOpacity(previous.pop().orElse(null));
        if (previous.isEmpty()) {
            armorvisibility$previousOpacity.remove();
        }
    }

    @Unique
    private float armorvisibility$getSkullOpacity(LivingEntity entity) {
        if (!entity.getItemBySlot(EquipmentSlot.HEAD).is(ItemTags.SKULLS)
                || !ArmorConfig.INSTANCE.shouldAffectSkulls()
                || !armorvisibility$shouldApplySettings(entity)) {
            return 1.0F;
        }
        return ArmorConfig.INSTANCE.isArmorVisible()
                ? ArmorConfig.INSTANCE.getArmorOpacity(EquipmentSlot.HEAD) : 0.0F;
    }

    @Unique
    private boolean armorvisibility$shouldApplySettings(LivingEntity entity) {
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

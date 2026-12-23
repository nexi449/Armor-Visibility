package com.example.armorvisibility.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

import com.mojang.blaze3d.pipeline.RenderPipeline;
import net.minecraft.client.renderer.oit.OitStage;
import net.minecraft.client.renderer.rendertype.LayeringTransform;
import net.minecraft.client.renderer.rendertype.RenderSetup.OutlineProperty;
import net.minecraft.client.renderer.rendertype.TextureTransform;

import java.util.Map;
import java.util.function.Function;

@Mixin(targets = "net.minecraft.client.renderer.rendertype.RenderSetup")
public interface RenderSetupAccessor {
    @Accessor("textures")
    Map<String, ?> armorvisibility$getTextures();

    @Accessor("pipelineProvider")
    Function<OitStage, RenderPipeline> armorvisibility$getPipelineProvider();

    @Accessor("useLightmap")
    boolean armorvisibility$usesLightmap();

    @Accessor("useOverlay")
    boolean armorvisibility$usesOverlay();

    @Accessor("affectsCrumbling")
    boolean armorvisibility$affectsCrumbling();

    @Accessor("sortOnUpload")
    boolean armorvisibility$sortsOnUpload();

    @Accessor("layeringTransform")
    LayeringTransform armorvisibility$getLayeringTransform();

    @Accessor("textureTransform")
    TextureTransform armorvisibility$getTextureTransform();

    @Accessor("outlineProperty")
    OutlineProperty armorvisibility$getOutlineProperty();

    @Accessor("outlineTextureName")
    String armorvisibility$getOutlineTextureName();

    @Accessor("forceSolidModelPhase")
    boolean armorvisibility$forcesSolidModelPhase();
}

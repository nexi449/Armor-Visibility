package com.example.armorvisibility.mixin;

import com.mojang.blaze3d.pipeline.RenderPipeline;
import net.minecraft.client.renderer.rendertype.LayeringTransform;
import net.minecraft.client.renderer.rendertype.OutputTarget;
import net.minecraft.client.renderer.rendertype.RenderSetup;
import net.minecraft.client.renderer.rendertype.RenderSetup.OutlineProperty;
import net.minecraft.client.renderer.rendertype.TextureTransform;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

import java.util.Map;

@Mixin(RenderSetup.class)
public interface RenderSetupAccessor {
    @Accessor("pipeline")
    RenderPipeline armorvisibility$getPipeline();

    @Accessor("textures")
    Map<String, ?> armorvisibility$getTextures();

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

    @Accessor("outputTarget")
    OutputTarget armorvisibility$getOutputTarget();

    @Accessor("textureTransform")
    TextureTransform armorvisibility$getTextureTransform();

    @Accessor("outlineProperty")
    OutlineProperty armorvisibility$getOutlineProperty();

    @Accessor("bufferSize")
    int armorvisibility$getBufferSize();
}

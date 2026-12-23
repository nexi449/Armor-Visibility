package com.example.armorvisibility.mixin;

import net.minecraft.client.renderer.RenderStateShard;
import net.minecraft.client.renderer.RenderType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(RenderType.CompositeState.class)
public interface RenderTypeCompositeStateAccessor {
    @Accessor("textureState")
    RenderStateShard.EmptyTextureStateShard armorvisibility$getTextureState();

    @Accessor("shaderState")
    RenderStateShard.ShaderStateShard armorvisibility$getShaderState();

    @Accessor("transparencyState")
    RenderStateShard.TransparencyStateShard armorvisibility$getTransparencyState();

    @Accessor("depthTestState")
    RenderStateShard.DepthTestStateShard armorvisibility$getDepthTestState();

    @Accessor("cullState")
    RenderStateShard.CullStateShard armorvisibility$getCullState();

    @Accessor("lightmapState")
    RenderStateShard.LightmapStateShard armorvisibility$getLightmapState();

    @Accessor("overlayState")
    RenderStateShard.OverlayStateShard armorvisibility$getOverlayState();

    @Accessor("layeringState")
    RenderStateShard.LayeringStateShard armorvisibility$getLayeringState();

    @Accessor("outputState")
    RenderStateShard.OutputStateShard armorvisibility$getOutputState();

    @Accessor("texturingState")
    RenderStateShard.TexturingStateShard armorvisibility$getTexturingState();

}

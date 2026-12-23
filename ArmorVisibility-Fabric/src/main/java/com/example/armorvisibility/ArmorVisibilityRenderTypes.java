package com.example.armorvisibility;

import com.mojang.blaze3d.pipeline.RenderPipeline;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.render.LayeringTransform;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.RenderLayers;
import net.minecraft.client.render.RenderSetup;
import net.minecraft.util.Identifier;

import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

public final class ArmorVisibilityRenderTypes {
    private static final RenderPipeline ENTITY_TRANSLUCENT_NO_DEPTH =
            cloneWithoutDepthWrite(RenderPipelines.ENTITY_TRANSLUCENT, "pipeline/entity_translucent_no_depth");
    private static final RenderPipeline ARMOR_TRANSLUCENT_NO_DEPTH =
            cloneWithoutDepthWrite(RenderPipelines.ARMOR_TRANSLUCENT, "pipeline/armor_translucent_no_depth");
    private static final ConcurrentMap<Identifier, RenderLayer> ENTITY_LAYERS = new ConcurrentHashMap<>();
    private static final ConcurrentMap<Identifier, RenderLayer> ARMOR_LAYERS = new ConcurrentHashMap<>();
    private static volatile boolean useVanillaFallback;

    private ArmorVisibilityRenderTypes() {
    }

    public static RenderLayer translucentEntity(Identifier texture) {
        if (useVanillaFallback) {
            return RenderLayers.entityTranslucent(texture);
        }
        return ENTITY_LAYERS.computeIfAbsent(texture, identifier ->
                RenderLayer.of("armorvisibility_entity_translucent_no_depth",
                        RenderSetup.builder(ENTITY_TRANSLUCENT_NO_DEPTH)
                                .texture("Sampler0", identifier)
                                .useLightmap()
                                .useOverlay()
                                .crumbling()
                                .translucent()
                                .outlineMode(RenderSetup.OutlineMode.AFFECTS_OUTLINE)
                                .build()));
    }

    public static RenderLayer translucentArmor(Identifier texture) {
        if (useVanillaFallback) {
            return RenderLayers.armorTranslucent(texture);
        }
        return ARMOR_LAYERS.computeIfAbsent(texture, identifier ->
                RenderLayer.of("armorvisibility_armor_translucent_no_depth",
                        RenderSetup.builder(ARMOR_TRANSLUCENT_NO_DEPTH)
                                .texture("Sampler0", identifier)
                                .useLightmap()
                                .useOverlay()
                                .layeringTransform(LayeringTransform.VIEW_OFFSET_Z_LAYERING)
                                .crumbling()
                                .translucent()
                                .outlineMode(RenderSetup.OutlineMode.AFFECTS_OUTLINE)
                                .build()));
    }

    public static void useVanillaFallback() {
        useVanillaFallback = true;
    }

    public static RenderPipeline[] pipelines() {
        return new RenderPipeline[] {ENTITY_TRANSLUCENT_NO_DEPTH, ARMOR_TRANSLUCENT_NO_DEPTH};
    }

    private static RenderPipeline cloneWithoutDepthWrite(RenderPipeline source, String location) {
        RenderPipeline.Snippet snippet = new RenderPipeline.Snippet(
                Optional.of(source.getVertexShader()),
                Optional.of(source.getFragmentShader()),
                Optional.of(source.getShaderDefines()),
                Optional.of(source.getSamplers()),
                Optional.of(source.getUniforms()),
                source.getBlendFunction(),
                Optional.of(source.getDepthTestFunction()),
                Optional.of(source.getPolygonMode()),
                Optional.of(source.isCull()),
                Optional.of(source.isWriteColor()),
                Optional.of(source.isWriteAlpha()),
                Optional.of(false),
                Optional.of(source.getColorLogic()),
                Optional.of(source.getVertexFormat()),
                Optional.of(source.getVertexFormatMode()));
        return RenderPipeline.builder(snippet)
                .withLocation(Identifier.of("armorvisibility", location))
                .withDepthBias(source.getDepthBiasScaleFactor(), source.getDepthBiasConstant())
                .build();
    }
}

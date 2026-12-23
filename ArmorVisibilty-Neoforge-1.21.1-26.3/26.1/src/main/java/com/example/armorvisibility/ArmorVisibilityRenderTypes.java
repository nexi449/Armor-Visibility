package com.example.armorvisibility;

import com.example.armorvisibility.mixin.RenderSetupAccessor;
import com.example.armorvisibility.mixin.RenderSetupTextureAccessor;
import com.example.armorvisibility.mixin.RenderTypeAccessor;
import com.mojang.blaze3d.pipeline.DepthStencilState;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import net.minecraft.client.renderer.rendertype.RenderSetup;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.resources.Identifier;

import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

public final class ArmorVisibilityRenderTypes {
    private static final ConcurrentMap<String, RenderPipeline> PIPELINES = new ConcurrentHashMap<>();
    private static final ConcurrentMap<RenderType, RenderType> LAYERS = new ConcurrentHashMap<>();

    private ArmorVisibilityRenderTypes() {
    }

    public static RenderType translucentEntity(Identifier texture) {
        return createLayer(RenderTypes.entityTranslucent(texture), "entity");
    }

    public static RenderType translucentArmor(Identifier texture) {
        return createLayer(RenderTypes.armorTranslucent(texture), "armor");
    }

    public static RenderType translucentEntity(RenderType source) {
        RenderSetup setup = ((RenderTypeAccessor) (Object) source).armorvisibility$getRenderSetup();
        RenderSetupAccessor state = (RenderSetupAccessor) (Object) setup;
        Object textureBinding = state.armorvisibility$getTextures().values().stream()
                .findFirst().orElse(null);
        if (textureBinding == null) {
            return source;
        }
        Identifier texture = ((RenderSetupTextureAccessor) textureBinding).armorvisibility$getLocation();
        return translucentEntity(texture);
    }

    private static RenderType createLayer(RenderType source, String kind) {
        RenderSetup setup = ((RenderTypeAccessor) (Object) source).armorvisibility$getRenderSetup();
        RenderSetupAccessor state = (RenderSetupAccessor) (Object) setup;
        String pipelineKey = kind + ":" + state.armorvisibility$getPipeline().getLocation();
        return LAYERS.computeIfAbsent(source, ignored -> {
            RenderPipeline pipeline = PIPELINES.computeIfAbsent(pipelineKey,
                    unused -> cloneWithoutDepthWrite(state.armorvisibility$getPipeline(), kind));
            RenderSetup.RenderSetupBuilder builder = RenderSetup.builder(pipeline);
            for (Map.Entry<String, ?> entry : state.armorvisibility$getTextures().entrySet()) {
                RenderSetupTextureAccessor binding = (RenderSetupTextureAccessor) entry.getValue();
                builder.withTexture(entry.getKey(), binding.armorvisibility$getLocation(),
                        binding.armorvisibility$getSampler());
            }
            if (state.armorvisibility$usesLightmap()) builder.useLightmap();
            if (state.armorvisibility$usesOverlay()) builder.useOverlay();
            if (state.armorvisibility$affectsCrumbling()) builder.affectsCrumbling();
            if (state.armorvisibility$sortsOnUpload()) builder.sortOnUpload();
            if (state.armorvisibility$getLayeringTransform() != null) {
                builder.setLayeringTransform(state.armorvisibility$getLayeringTransform());
            }
            if (state.armorvisibility$getOutputTarget() != null) {
                builder.setOutputTarget(state.armorvisibility$getOutputTarget());
            }
            if (state.armorvisibility$getTextureTransform() != null) {
                builder.setTextureTransform(state.armorvisibility$getTextureTransform());
            }
            builder.setOutline(state.armorvisibility$getOutlineProperty());
            builder.bufferSize(state.armorvisibility$getBufferSize());
            return RenderType.create("armorvisibility_" + kind + "_translucent_no_depth",
                    builder.createRenderSetup());
        });
    }

    private static RenderPipeline cloneWithoutDepthWrite(RenderPipeline source, String kind) {
        Optional<DepthStencilState> depthState = Optional.ofNullable(source.getDepthStencilState())
                .map(state -> new DepthStencilState(
                        state.depthTest(), false,
                        state.depthBiasScaleFactor(), state.depthBiasConstant()));
        RenderPipeline.Snippet snippet = new RenderPipeline.Snippet(
                Optional.of(source.getVertexShader()),
                Optional.of(source.getFragmentShader()),
                Optional.of(source.getShaderDefines()),
                Optional.of(source.getSamplers()),
                Optional.of(source.getUniforms()),
                Optional.of(source.getColorTargetState()),
                depthState,
                Optional.ofNullable(source.getPolygonMode()),
                Optional.of(source.isCull()),
                Optional.of(source.getVertexFormat()),
                Optional.of(source.getVertexFormatMode()));
        return RenderPipeline.builder(snippet)
                .withLocation(Identifier.fromNamespaceAndPath(
                        "armorvisibility", "pipeline/" + kind + "_translucent_no_depth"))
                .build();
    }
}

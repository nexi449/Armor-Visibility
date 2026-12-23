package com.example.armorvisibility;

import com.example.armorvisibility.mixin.RenderSetupAccessor;
import com.example.armorvisibility.mixin.RenderSetupTextureBindingAccessor;
import com.example.armorvisibility.mixin.RenderTypeAccessor;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.mojang.renderpearl.api.pipeline.ColorTargetState;
import com.mojang.renderpearl.api.pipeline.DepthStencilState;
import net.minecraft.client.renderer.oit.OitStage;
import net.minecraft.client.renderer.rendertype.RenderSetup;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.resources.Identifier;

import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import java.util.function.Function;

public final class ArmorVisibilityRenderTypes {
    private static final ConcurrentMap<Identifier, RenderType> ENTITY_LAYERS = new ConcurrentHashMap<>();
    private static final ConcurrentMap<Identifier, RenderType> ARMOR_LAYERS = new ConcurrentHashMap<>();
    private static final ConcurrentMap<String, RenderPipeline> PIPELINES = new ConcurrentHashMap<>();

    private ArmorVisibilityRenderTypes() {
    }

    public static RenderType translucentEntity(Identifier texture) {
        return ENTITY_LAYERS.computeIfAbsent(texture, identifier ->
                withoutDepthWrite(RenderTypes.entityTranslucent(identifier), "entity"));
    }

    public static RenderType translucentArmor(Identifier texture) {
        return ARMOR_LAYERS.computeIfAbsent(texture, identifier ->
                withoutDepthWrite(RenderTypes.entityTranslucentCull(identifier), "armor"));
    }

    private static RenderType withoutDepthWrite(RenderType source, String kind) {
        RenderSetup sourceSetup = ((RenderTypeAccessor) (Object) source).armorvisibility$getRenderSetup();
        RenderSetupAccessor sourceState = (RenderSetupAccessor) (Object) sourceSetup;
        Function<OitStage, RenderPipeline> sourceProvider = sourceState.armorvisibility$getPipelineProvider();
        Function<OitStage, RenderPipeline> noDepthProvider = stage -> {
            RenderPipeline pipeline = sourceProvider.apply(stage);
            String stageKey = stage == null ? "default" : stage.name().toLowerCase(Locale.ROOT);
            String key = kind + "_" + stageKey + "_" + pipeline.getLocation();
            return PIPELINES.computeIfAbsent(
                    key, ignored -> cloneWithoutDepthWrite(pipeline, kind, stageKey));
        };

        RenderSetup.RenderSetupBuilder builder = RenderSetup.builder(noDepthProvider);
        for (Map.Entry<String, ?> entry : sourceState.armorvisibility$getTextures().entrySet()) {
            RenderSetupTextureBindingAccessor binding =
                    (RenderSetupTextureBindingAccessor) entry.getValue();
            builder.withTexture(entry.getKey(), binding.armorvisibility$getLocation(),
                    binding.armorvisibility$getSampler());
        }
        if (sourceState.armorvisibility$usesLightmap()) builder.useLightmap();
        if (sourceState.armorvisibility$usesOverlay()) builder.useOverlay();
        if (sourceState.armorvisibility$affectsCrumbling()) builder.affectsCrumbling();
        if (sourceState.armorvisibility$sortsOnUpload()) builder.sortOnUpload();
        if (sourceState.armorvisibility$getLayeringTransform() != null) {
            builder.setLayeringTransform(sourceState.armorvisibility$getLayeringTransform());
        }
        if (sourceState.armorvisibility$getTextureTransform() != null) {
            builder.setTextureTransform(sourceState.armorvisibility$getTextureTransform());
        }
        String outlineTexture = sourceState.armorvisibility$getOutlineTextureName();
        if (outlineTexture == null) {
            builder.setOutline(sourceState.armorvisibility$getOutlineProperty());
        } else {
            builder.setOutline(sourceState.armorvisibility$getOutlineProperty(), outlineTexture);
        }
        if (sourceState.armorvisibility$forcesSolidModelPhase()) {
            builder.withForcedSolidModelPhase();
        }
        return RenderType.create("armorvisibility_" + kind + "_translucent_no_depth",
                builder.createRenderSetup());
    }

    private static RenderPipeline cloneWithoutDepthWrite(
            RenderPipeline source, String kind, String stageKey
    ) {
        DepthStencilState depthState = source.getDepthStencilState();
        Optional<DepthStencilState> noDepthState = depthState == null
                ? Optional.empty()
                : Optional.of(new DepthStencilState(
                        depthState.depthTest(),
                        false,
                        depthState.depthBiasScaleFactor(),
                        depthState.depthBiasConstant(),
                        depthState.stencilTest()));
        var colorTargets = source.getColorTargetStates();
        RenderPipeline.Snippet snippet = new RenderPipeline.Snippet(
                source.getShaders(),
                Optional.ofNullable(source.getShaderDefines()),
                Optional.of(source.getBindGroupLayouts()),
                colorTargets.toArray(new ColorTargetState[0]),
                colorTargets.size(),
                noDepthState,
                Optional.ofNullable(source.getPolygonMode()),
                Optional.of(source.isCull()),
                source.getVertexFormatBindings().toArray(new VertexFormat[0]),
                Optional.ofNullable(source.getPrimitiveTopology()),
                source.pushConstantSize());
        Identifier location = Identifier.fromNamespaceAndPath(
                "armorvisibility",
                "pipeline/" + kind + "_translucent_no_depth_" + stageKey);
        return RenderPipeline.builder(snippet).withLocation(location).build();
    }
}

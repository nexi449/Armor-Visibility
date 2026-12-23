package com.example.armorvisibility;

import com.example.armorvisibility.mixin.RenderStateTextureAccessor;
import com.example.armorvisibility.mixin.RenderTypeCompositeAccessor;
import com.example.armorvisibility.mixin.RenderTypeCompositeStateAccessor;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;

import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

public final class ArmorVisibilityRenderTypes {
    private static final ConcurrentMap<String, RenderPipeline> PIPELINES = new ConcurrentHashMap<>();
    private static final ConcurrentMap<String, RenderType> LAYERS = new ConcurrentHashMap<>();

    private ArmorVisibilityRenderTypes() {
    }

    public static RenderType translucentEntity(ResourceLocation texture) {
        return createLayer(texture, RenderPipelines.ENTITY_TRANSLUCENT, "entity");
    }

    public static RenderType translucentArmor(ResourceLocation texture) {
        return createLayer(texture, RenderPipelines.ARMOR_TRANSLUCENT, "armor");
    }

    public static RenderType translucentEntity(RenderType source) {
        if (!(source instanceof RenderTypeCompositeAccessor composite)) {
            return source;
        }
        RenderTypeCompositeStateAccessor state =
                (RenderTypeCompositeStateAccessor) (Object) composite.armorvisibility$getState();
        RenderStateTextureAccessor textureState =
                (RenderStateTextureAccessor) (Object) state.armorvisibility$getTextureState();
        Optional<ResourceLocation> texture = textureState.armorvisibility$getTexture();
        return texture.map(thisTexture -> translucentEntity(thisTexture)).orElse(source);
    }

    private static RenderType createLayer(
            ResourceLocation texture, RenderPipeline sourcePipeline, String kind
    ) {
        String key = kind + ":" + texture;
        return LAYERS.computeIfAbsent(key, ignored -> {
            RenderType source = kind.equals("armor")
                    ? RenderType.armorTranslucent(texture)
                    : RenderType.entityTranslucent(texture);
            RenderType.CompositeState state =
                    ((RenderTypeCompositeAccessor) (Object) source).armorvisibility$getState();
            RenderPipeline pipeline = PIPELINES.computeIfAbsent(
                    kind, unused -> cloneWithoutDepthWrite(sourcePipeline, kind));
            return RenderType.create(
                    "armorvisibility_" + kind + "_translucent_no_depth",
                    source.bufferSize(),
                    source.affectsCrumbling(),
                    source.sortOnUpload(),
                    pipeline,
                    state
            );
        });
    }

    private static RenderPipeline cloneWithoutDepthWrite(RenderPipeline source, String kind) {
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
                Optional.of(source.getVertexFormatMode())
        );
        return RenderPipeline.builder(snippet)
                .withLocation(ResourceLocation.fromNamespaceAndPath(
                        "armorvisibility", "pipeline/" + kind + "_translucent_no_depth"))
                .withDepthBias(source.getDepthBiasScaleFactor(), source.getDepthBiasConstant())
                .build();
    }
}

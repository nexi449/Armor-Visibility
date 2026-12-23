package com.example.armorvisibility;

import com.example.armorvisibility.mixin.RenderStateShardAccessor;
import com.example.armorvisibility.mixin.RenderStateTextureAccessor;
import com.example.armorvisibility.mixin.RenderTypeCompositeAccessor;
import com.example.armorvisibility.mixin.RenderTypeCompositeStateAccessor;
import net.minecraft.client.renderer.RenderStateShard;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;

import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

public final class ArmorVisibilityRenderTypes {
    private static final ConcurrentMap<RenderType, RenderType> NO_DEPTH_WRITE =
            new ConcurrentHashMap<>();

    private ArmorVisibilityRenderTypes() {
    }

    public static RenderType translucentEntity(ResourceLocation texture) {
        return withoutDepthWrite(RenderType.entityTranslucent(texture));
    }

    public static RenderType translucentEntity(RenderType renderType) {
        if (!(renderType instanceof RenderTypeCompositeAccessor composite)) {
            return renderType;
        }
        RenderStateShard.EmptyTextureStateShard textureState =
                ((RenderTypeCompositeStateAccessor) (Object) composite.armorvisibility$getState())
                        .armorvisibility$getTextureState();
        Optional<ResourceLocation> texture =
                ((RenderStateTextureAccessor) (Object) textureState).armorvisibility$getTexture();
        return texture.map(ArmorVisibilityRenderTypes::translucentEntity).orElse(renderType);
    }

    public static RenderType withoutDepthWrite(RenderType source) {
        return NO_DEPTH_WRITE.computeIfAbsent(source, ArmorVisibilityRenderTypes::createWithoutDepthWrite);
    }

    private static RenderType createWithoutDepthWrite(RenderType source) {
        RenderType.CompositeState sourceState =
                ((RenderTypeCompositeAccessor) (Object) source).armorvisibility$getState();
        RenderTypeCompositeStateAccessor state =
                (RenderTypeCompositeStateAccessor) (Object) sourceState;

        RenderType.CompositeState noDepthState = RenderType.CompositeState.builder()
                .setTextureState(state.armorvisibility$getTextureState())
                .setShaderState(state.armorvisibility$getShaderState())
                .setTransparencyState(state.armorvisibility$getTransparencyState())
                .setDepthTestState(state.armorvisibility$getDepthTestState())
                .setCullState(state.armorvisibility$getCullState())
                .setLightmapState(state.armorvisibility$getLightmapState())
                .setOverlayState(state.armorvisibility$getOverlayState())
                .setLayeringState(state.armorvisibility$getLayeringState())
                .setOutputState(state.armorvisibility$getOutputState())
                .setTexturingState(state.armorvisibility$getTexturingState())
                .setWriteMaskState(RenderStateShardAccessor.armorvisibility$getColorWrite())
                .createCompositeState(true);

        return RenderType.create(
                "armorvisibility_translucent_no_depth_" + source,
                source.format(),
                source.mode(),
                source.bufferSize(),
                source.affectsCrumbling(),
                source.sortOnUpload(),
                noDepthState
        );
    }
}

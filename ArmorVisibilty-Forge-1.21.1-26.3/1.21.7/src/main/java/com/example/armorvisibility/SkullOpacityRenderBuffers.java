package com.example.armorvisibility;

import net.minecraft.client.renderer.MultiBufferSource;

public final class SkullOpacityRenderBuffers {
    private SkullOpacityRenderBuffers() {
    }

    public static MultiBufferSource withOpacity(MultiBufferSource buffers, float opacity) {
        if (opacity >= 1.0F) {
            return buffers;
        }
        return renderType -> ArmorOpacityRenderBuffers.withOpacity(
                buffers.getBuffer(ArmorVisibilityRenderTypes.translucentEntity(renderType)), opacity);
    }
}

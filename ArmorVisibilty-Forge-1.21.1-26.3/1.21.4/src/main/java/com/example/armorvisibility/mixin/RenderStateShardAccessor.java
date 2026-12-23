package com.example.armorvisibility.mixin;

import net.minecraft.client.renderer.RenderStateShard;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(RenderStateShard.class)
public interface RenderStateShardAccessor {
    @Accessor("COLOR_WRITE")
    static RenderStateShard.WriteMaskStateShard armorvisibility$getColorWrite() {
        throw new AssertionError();
    }
}

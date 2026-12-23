package com.example.armorvisibility.mixin;

import net.minecraft.resources.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

import com.mojang.renderpearl.api.textures.GpuSampler;
import java.util.function.Supplier;

@Mixin(targets = "net.minecraft.client.renderer.rendertype.RenderSetup$TextureBinding")
public interface RenderSetupTextureBindingAccessor {
    @Accessor("location")
    Identifier armorvisibility$getLocation();

    @Accessor("sampler")
    Supplier<GpuSampler> armorvisibility$getSampler();
}

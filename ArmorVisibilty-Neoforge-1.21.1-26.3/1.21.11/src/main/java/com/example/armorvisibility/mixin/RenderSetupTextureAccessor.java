package com.example.armorvisibility.mixin;

import net.minecraft.resources.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

import com.mojang.blaze3d.textures.GpuSampler;
import java.util.function.Supplier;

@Mixin(targets = "net.minecraft.client.renderer.rendertype.RenderSetup$TextureBinding")
public interface RenderSetupTextureAccessor {
    @Invoker("location")
    Identifier armorvisibility$getLocation();

    @Invoker("sampler")
    Supplier<GpuSampler> armorvisibility$getSampler();
}

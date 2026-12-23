package com.example.armorvisibility.mixin;

import net.minecraft.client.renderer.rendertype.RenderSetup;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(targets = "net.minecraft.client.renderer.rendertype.RenderType")
public interface RenderTypeAccessor {
    @Accessor("state")
    RenderSetup armorvisibility$getRenderSetup();
}

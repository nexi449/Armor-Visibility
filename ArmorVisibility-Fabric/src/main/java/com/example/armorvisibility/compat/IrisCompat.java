package com.example.armorvisibility.compat;

import com.example.armorvisibility.ArmorVisibilityRenderTypes;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import net.fabricmc.loader.api.FabricLoader;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.lang.reflect.Method;

public final class IrisCompat {
    private static final Logger LOGGER = LoggerFactory.getLogger("ArmorVisibility");

    private IrisCompat() {
    }

    public static void registerPipelines() {
        if (!FabricLoader.getInstance().isModLoaded("iris")) {
            return;
        }

        try {
            Class<?> irisApiType = Class.forName("net.irisshaders.iris.api.v0.IrisApi");
            Object irisApi = irisApiType.getMethod("getInstance").invoke(null);
            int minorRevision = (Integer) irisApiType.getMethod("getMinorApiRevision").invoke(irisApi);
            if (minorRevision < 3) {
                ArmorVisibilityRenderTypes.useVanillaFallback();
                LOGGER.warn("Iris API revision {} cannot register custom render pipelines; using vanilla layers",
                        minorRevision);
                return;
            }

            Class<?> irisProgramType = Class.forName("net.irisshaders.iris.api.v0.IrisProgram");
            Object translucentEntities = irisProgramType.getField("ENTITIES_TRANSLUCENT").get(null);
            Method assignPipeline = irisApiType.getMethod("assignPipeline", RenderPipeline.class, irisProgramType);
            for (RenderPipeline pipeline : ArmorVisibilityRenderTypes.pipelines()) {
                assignPipeline.invoke(irisApi, pipeline, translucentEntities);
            }
        } catch (ReflectiveOperationException exception) {
            ArmorVisibilityRenderTypes.useVanillaFallback();
            LOGGER.warn("Could not register Armor Visibility render pipelines with Iris; using vanilla layers",
                    exception);
        }
    }
}

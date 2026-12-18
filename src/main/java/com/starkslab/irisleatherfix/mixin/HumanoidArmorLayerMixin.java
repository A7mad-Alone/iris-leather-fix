package com.starkslab.irisleatherfix.mixin;

import com.mojang.blaze3d.platform.NativeImage;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.layers.HumanoidArmorLayer;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.Resource;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

import java.io.IOException;
import java.io.InputStream;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

@Mixin(HumanoidArmorLayer.class)
public class HumanoidArmorLayerMixin {

    @Unique
    private static final Map<ResourceLocation, ResourceLocation> IRIS_LEATHER_FIX$SLICE_CACHE = new ConcurrentHashMap<>();

    @Redirect(
        method = "renderModel(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;ILnet/minecraft/client/model/Model;ILnet/minecraft/resources/ResourceLocation;)V",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/renderer/RenderType;armorCutoutNoCull(Lnet/minecraft/resources/ResourceLocation;)Lnet/minecraft/client/renderer/RenderType;"
        )
    )
    private RenderType irisLeatherFix$redirectArmorCutoutNoCull(ResourceLocation texture) {
        if (texture.getPath().contains("leather_layer_")) {
            ResourceLocation resolved = irisLeatherFix$getOrSliceTexture(texture);
            return RenderType.armorCutoutNoCull(resolved);
        }
        return RenderType.armorCutoutNoCull(texture);
    }

    @Unique
    private static ResourceLocation irisLeatherFix$getOrSliceTexture(ResourceLocation original) {
        return IRIS_LEATHER_FIX$SLICE_CACHE.computeIfAbsent(original, tex -> {
            Minecraft mc = Minecraft.getInstance();
            Optional<Resource> resOpt = mc.getResourceManager().getResource(tex);
            if (resOpt.isEmpty()) {
                return tex;
            }
            try (InputStream in = resOpt.get().open();
                 NativeImage full = NativeImage.read(in)) {
                int w = full.getWidth();
                int h = full.getHeight();
                int frameW = h * 2;
                if (w <= frameW) {
                    return tex;
                }
                NativeImage slice = new NativeImage(frameW, h, true);
                for (int y = 0; y < h; y++) {
                    for (int x = 0; x < frameW; x++) {
                        slice.setPixelRGBA(x, y, full.getPixelRGBA(x, y));
                    }
                }
                String safeName = "iris_leather_fix_" + tex.getPath().replace('/', '_').replace('.', '_');
                return mc.getTextureManager().register(safeName, new DynamicTexture(slice));
            } catch (IOException e) {
                return tex;
            }
        });
    }
}

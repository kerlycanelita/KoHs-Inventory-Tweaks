package dev.zymekoh.herzium.compat;

import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.renderpearl.api.textures.FilterMode;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Supplier;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.ExternalTextureProvider;
import net.minecraft.client.renderer.texture.TextureResources;
import net.minecraft.resources.Identifier;

/**
 * A picture made in code, for 26.4, which has no {@code DynamicTexture}: the build points Herzium's pictures here.
 * The pixels stay in it, to be changed and uploaded again, and the texture manager holds a handle to them. It lets
 * go of a handle without freeing what it points at, so freeing it, as {@code DynamicTexture} did, is done here.
 */
public final class LiveTexture {
    private static final Map<Identifier, LiveTexture> REGISTERED = new HashMap<>();

    private final NativeImage pixels;
    private final TextureResources resources;

    public LiveTexture(Supplier<String> label, NativeImage image) {
        this.pixels = image;
        this.resources = TextureResources.from2dImage(label, image, RenderSystem.getSamplerCache().getRepeat(FilterMode.NEAREST));
    }

    public NativeImage getPixels() {
        return this.pixels;
    }

    /** Sends the pixels, as they are now, to the graphics card. */
    public void upload() {
        this.pixels.writeToGpuTexture(RenderSystem.getDevice().createCommandEncoder(), this.resources.texture());
    }

    public static void register(Identifier id, LiveTexture texture) {
        LiveTexture before = REGISTERED.put(id, texture);
        Minecraft.getInstance().getTextureManager().registerProvider(id, new ExternalTextureProvider(texture.resources));
        if (before != null && before != texture) {
            before.free();
        }
    }

    public static void release(Identifier id) {
        LiveTexture texture = REGISTERED.remove(id);
        Minecraft.getInstance().getTextureManager().release(id);
        if (texture != null) {
            texture.free();
        }
    }

    private void free() {
        this.pixels.close();
        this.resources.close();
    }
}

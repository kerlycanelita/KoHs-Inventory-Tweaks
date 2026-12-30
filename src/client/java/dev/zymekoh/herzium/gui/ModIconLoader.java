package dev.zymekoh.herzium.gui;

import com.mojang.blaze3d.platform.NativeImage;
import dev.zymekoh.herzium.Herzium;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import net.fabricmc.loader.api.FabricLoader;
import net.fabricmc.loader.api.ModContainer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.resources.Identifier;

/**
 * Draws another mod's own icon, and only its own.
 *
 * <p>Nothing is fetched from anywhere. The icon comes out of the jar the player
 * already installed, at the path that mod declares in its own
 * {@code fabric.mod.json}. If the mod is not installed, or ships no icon, or
 * ships one that cannot be decoded, there is simply no icon and the caller
 * draws its row without one.</p>
 *
 * <p>Textures are registered once and kept for the process. This screen is
 * shown once at start-up and lists at most a handful of mods, so there is
 * nothing here worth reclaiming later.</p>
 */
public final class ModIconLoader {
    private static final Map<String, Identifier> CACHE = new HashMap<>();
    private static final int PREFERRED_SIZE = 64;

    private ModIconLoader() {
    }

    /** Herzium's own icon: the mod it comes in answers to its id too, and has another. */
    public static final String HERZIUM = "kohs_herzium";

    /** The icon as large as an item. */
    public static Identifier iconFor(String modId) {
        return iconFor(modId, 16);
    }

    /**
     * Returns a texture for the installed mod's icon, or {@code null}.
     *
     * <p>It is made for {@code size} GUI pixels at the scale of now, so it is drawn pixel by pixel: the game would
     * squeeze a picture of 512 into 48 by skipping rows, and the lines of the icon would break.</p>
     *
     * <p>Must be called on the render thread: it registers a texture.</p>
     */
    public static Identifier iconFor(String modId, int size) {
        int pixels = size * Math.max(1, (int) Minecraft.getInstance().getWindow().getGuiScale());
        String key = modId + '/' + pixels;
        if (CACHE.containsKey(key)) {
            return CACHE.get(key);
        }

        Identifier texture = load(modId, pixels);
        CACHE.put(key, texture);
        return texture;
    }

    private static Identifier load(String modId, int pixels) {
        Optional<ModContainer> container = FabricLoader.getInstance().getModContainer(modId);
        if (container.isEmpty()) {
            return null;
        }

        Optional<String> iconPath = container.get().getMetadata().getIconPath(PREFERRED_SIZE);
        if (iconPath.isEmpty()) {
            return null;
        }

        Optional<Path> file = container.get().findPath(iconPath.get());
        if (file.isEmpty()) {
            return null;
        }

        try (InputStream stream = Files.newInputStream(file.get())) {
            NativeImage image = shrunk(NativeImage.read(stream), pixels);
            Identifier id = Identifier.fromNamespaceAndPath(
                    "herzium",
                    "mod_icon/" + pixels + "/" + modId.toLowerCase(java.util.Locale.ROOT).replaceAll("[^a-z0-9_.-]", "_"));
            Minecraft.getInstance().getTextureManager().register(id, new DynamicTexture(() -> "Herzium mod icon: " + modId, image));
            return id;
        } catch (IOException | RuntimeException failure) {
            // A mod shipping an icon Minecraft cannot decode is that mod's
            // business, not a reason to fail the advisory it appears on.
            Herzium.LOGGER.debug("Could not read the installed icon for {}.", modId, failure);
            return null;
        }
    }

    /** Each pixel is the average of all the ones it stands for, by the area it takes of each; a smaller picture is left as it is. */
    private static NativeImage shrunk(NativeImage source, int size) {
        int width = source.getWidth();
        int height = source.getHeight();
        if (width <= size || height <= size) {
            return source;
        }
        NativeImage small = new NativeImage(size, size, true);
        float wide = (float) width / size;
        float tall = (float) height / size;
        for (int y = 0; y < size; y++) {
            float top = y * tall;
            float bottom = Math.min(height, top + tall);
            for (int x = 0; x < size; x++) {
                float left = x * wide;
                float right = Math.min(width, left + wide);
                float area = 0.0F;
                float alpha = 0.0F;
                float red = 0.0F;
                float green = 0.0F;
                float blue = 0.0F;
                for (int row = (int) top; row < bottom; row++) {
                    float share = Math.min(bottom, row + 1) - Math.max(top, row);
                    for (int column = (int) left; column < right; column++) {
                        float part = share * (Math.min(right, column + 1) - Math.max(left, column));
                        int color = source.getPixel(column, row);
                        float seen = part * (color >>> 24);
                        area += part;
                        alpha += seen;
                        red += seen * (color >> 16 & 0xFF);
                        green += seen * (color >> 8 & 0xFF);
                        blue += seen * (color & 0xFF);
                    }
                }
                if (alpha > 0.0F) {
                    small.setPixel(x, y, Math.round(alpha / area) << 24 | Math.round(red / alpha) << 16 | Math.round(green / alpha) << 8 | Math.round(blue / alpha));
                }
            }
        }
        source.close();
        return small;
    }
}

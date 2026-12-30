package dev.zymekoh.herzium.mixin;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/** The logical key Vanilla has for a mapping, and the clicks of it still waiting. */
@Mixin(KeyMapping.class)
public interface KeyMappingAccessor {
    @Accessor("key")
    InputConstants.Key herzium$getBoundKey();

    /**
     * Read-only view of Vanilla's pending logical-click counter.
     *
     * <p>Herzium uses this only to predict what the next unmodified
     * {@code handleKeybinds} hotbar pass can resolve, and never consumes or
     * clears the queue.</p>
     */
    @Accessor("clickCount")
    int herzium$getPendingClickCount();

    /** Only {@code OwedPass}: gives back the clicks that opening a window took, never more than there were. */
    @Accessor("clickCount")
    void herzium$setPendingClickCount(int clicks);
}

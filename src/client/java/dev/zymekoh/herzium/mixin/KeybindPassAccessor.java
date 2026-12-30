package dev.zymekoh.herzium.mixin;

import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.gen.Invoker;

/** How long Minecraft still ignores the attack key, and its keybind pass, for {@code OwedPass}. */
@Mixin(Minecraft.class)
public interface KeybindPassAccessor {
    @Accessor("missTime")
    int herzium$getMissTime();

    @Accessor("missTime")
    void herzium$setMissTime(int ticks);

    @Invoker("handleKeybinds")
    void herzium$handleKeybinds();
}

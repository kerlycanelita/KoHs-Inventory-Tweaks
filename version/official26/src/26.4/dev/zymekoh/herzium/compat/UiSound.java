package dev.zymekoh.herzium.compat;

import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.core.Holder;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvent;

/** 26.4's interface sounds take a holder, and the blocks' own sounds became data: these are asked for by name. */
public final class UiSound {
    public static final SoundEvent AMETHYST_BLOCK_RESONATE = named("block.amethyst_block.resonate");
    public static final SoundEvent AMETHYST_BLOCK_CHIME = named("block.amethyst_block.chime");
    public static final SoundEvent RESPAWN_ANCHOR_CHARGE = named("block.respawn_anchor.charge");

    private UiSound() {
    }

    public static SimpleSoundInstance forUI(SoundEvent sound, float pitch, float volume) {
        return SimpleSoundInstance.forUI(Holder.direct(sound), pitch, volume);
    }

    private static SoundEvent named(String path) {
        return SoundEvent.createVariableRangeEvent(Identifier.withDefaultNamespace(path));
    }
}

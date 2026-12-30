package dev.zymekoh.herzium;

import dev.zymekoh.herzium.compat.CompanionMod;
import dev.zymekoh.herzium.compat.ExternalInputCompatibility;
import dev.zymekoh.herzium.compat.KoHsiumIntegration;
import dev.zymekoh.herzium.config.HerziumConfig;
import java.util.Locale;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.loader.api.FabricLoader;

public final class HerziumClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        HerziumConfig.loadAsync();
        StringBuilder beside = new StringBuilder();
        for (CompanionMod mod : CompanionMod.values()) {
            if (mod.present()) {
                beside.append(beside.isEmpty() ? "" : ", ").append(mod.name().toLowerCase(Locale.ROOT)).append(' ').append(mod.version());
            }
        }
        Herzium.LOGGER.info("Herzium is inside: at the speed of light. The hotbar and the inventory are its business; beside it: {}.",
                beside.isEmpty() ? "no other KoHs mod with a door here" : beside);
        Herzium.LOGGER.info(
                "Priority Hotbar: Herzium order (last pressed key) is the default; it and Vanilla reversed change the real "
                        + "slot during Minecraft's own keybind pass. Clicks, cooldowns and packets keep their Vanilla paths.");

        if (FabricLoader.getInstance().isModLoaded("exordium")) {
            Herzium.LOGGER.info("Exordium detected; its HUD frame buffer will be bypassed.");
        }

        if (KoHsiumIntegration.present()) {
            Herzium.LOGGER.info(
                    "KoHsium detected. Herzium does not change Raw Input, Smooth Camera, or cursor placement; "
                            + "KoHsium and Vanilla retain their normal ownership.");
        }
        // These detections are informational only. Herzium does not attempt to
        // arm, disarm, mediate, or repair any mouse-input pipeline.
        if (ExternalInputCompatibility.competingExternalPipelinesPresent()) {
            Herzium.LOGGER.warn(
                    "Raw Input Buffer and Ixeris are both loaded. Their external pipelines overlap and one "
                            + "should be removed; Herzium did not change either pipeline or Vanilla Raw Input.");
        } else if (ExternalInputCompatibility.rawInputBufferPresent()) {
            Herzium.LOGGER.info(
                    "Raw Input Buffer detected. Herzium did not change its pipeline or Vanilla Raw Input.");
        } else if (ExternalInputCompatibility.ixerisPresent()) {
            Herzium.LOGGER.info(
                    "Ixeris detected. Herzium did not change its pipeline or Vanilla Raw Input.");
        }
    }
}

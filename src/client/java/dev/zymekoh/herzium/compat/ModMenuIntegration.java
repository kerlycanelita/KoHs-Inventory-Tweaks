package dev.zymekoh.herzium.compat;

import com.terraformersmc.modmenu.api.ConfigScreenFactory;
import com.terraformersmc.modmenu.api.ModMenuApi;
import dev.zymekoh.kohsinventorytweaks.integration.SettingsDoor;
import java.util.Map;

public final class ModMenuIntegration implements ModMenuApi {
    @Override
    public ConfigScreenFactory<?> getModConfigScreenFactory() {
        return SettingsDoor::open;
    }

    /** Herzium has a line of its own under the mod it comes in: its settings are the same window, on its page. */
    @Override
    public Map<String, ConfigScreenFactory<?>> getProvidedConfigScreenFactories() {
        return Map.of("kohs_herzium", SettingsDoor::openHerzium);
    }
}

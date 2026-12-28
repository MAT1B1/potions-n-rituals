package com.matibi.potionsnrituals.config;

import com.matibi.potionsnrituals.screen.ConfigBookScreen;
import com.terraformersmc.modmenu.api.ConfigScreenFactory;
import com.terraformersmc.modmenu.api.ModMenuApi;

public class ModMenuIntegration implements ModMenuApi {
    @Override
    public ConfigScreenFactory<?> getModConfigScreenFactory() {
        return ConfigBookScreen::new;
    }
}

package com.matibi.potionsnrituals.aging;

import java.util.Locale;

public enum AgeStage {
    YOUTH,
    ADULT,
    MATURE,
    SENESCENCE;

    public String translationKey() {
        return "message.potions-n-rituals.aging.stage." + name().toLowerCase(Locale.ROOT);
    }
}

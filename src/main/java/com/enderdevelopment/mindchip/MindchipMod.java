package com.enderdevelopment.mindchip;

import net.fabricmc.api.ModInitializer;

public final class MindchipMod implements ModInitializer {
    public static final String MOD_ID = "mindchip";

    @Override
    public void onInitialize() {
        ModItems.init();
        MindControl.init();
    }
}

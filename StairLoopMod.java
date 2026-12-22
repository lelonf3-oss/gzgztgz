package dev.stairloop;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;

public class StairLoopMod implements ModInitializer {
    public static final String MOD_ID = "stairloop";

    @Override
    public void onInitialize() {
        PayloadTypeRegistry.playS2C().register(AutopilotPayload.ID, AutopilotPayload.CODEC);
        StairCommands.register();
    }
}

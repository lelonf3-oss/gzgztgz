package dev.stairloop.client;

import dev.stairloop.AutopilotPayload;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;

public class StairLoopClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        ClientPlayNetworking.registerGlobalReceiver(AutopilotPayload.ID, (payload, context) ->
                context.client().execute(() -> {
                    if (payload.active()) Autopilot.start(payload.x(), payload.y(), payload.z());
                    else Autopilot.stop();
                }));
        ClientTickEvents.END_CLIENT_TICK.register(Autopilot::tick);
        ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> Autopilot.stop());
    }
}

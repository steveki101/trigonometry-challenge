package com.trigchallenge.client;

import com.trigchallenge.client.screen.TrigChallengeScreen;
import com.trigchallenge.client.screen.TrigConfigScreen;
import com.trigchallenge.network.StartTrigChallengePayload;
import com.trigchallenge.network.SyncTrigConfigPayload;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;

public class TrigChallengeClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        ClientPlayNetworking.registerGlobalReceiver(StartTrigChallengePayload.TYPE, (payload, context) -> {
            context.client().execute(() ->
                    context.client().setScreenAndShow(new TrigChallengeScreen(
                            payload.angleLabel(),
                            payload.durationTicks()
                    ))
            );
        });

        ClientPlayNetworking.registerGlobalReceiver(SyncTrigConfigPayload.TYPE, (payload, context) -> {
            context.client().execute(() ->
                    context.client().setScreenAndShow(new TrigConfigScreen(payload, context.client().gui.screen()))
            );
        });
    }
}
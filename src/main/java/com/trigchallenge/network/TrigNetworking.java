package com.trigchallenge.network;

import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;

public final class TrigNetworking {
    private TrigNetworking() {}

    public static void registerPayloads() {
        // Server -> Client
        PayloadTypeRegistry.clientboundPlay().register(
                StartTrigChallengePayload.TYPE,
                StartTrigChallengePayload.CODEC
        );
        PayloadTypeRegistry.clientboundPlay().register(
                SyncTrigConfigPayload.TYPE,
                SyncTrigConfigPayload.CODEC
        );

        // Client -> Server
        PayloadTypeRegistry.serverboundPlay().register(
                SubmitTrigAnswerPayload.TYPE,
                SubmitTrigAnswerPayload.CODEC
        );
        PayloadTypeRegistry.serverboundPlay().register(
                UpdateTrigConfigPayload.TYPE,
                UpdateTrigConfigPayload.CODEC
        );
    }
}
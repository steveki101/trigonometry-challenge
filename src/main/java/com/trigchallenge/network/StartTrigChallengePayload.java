package com.trigchallenge.network;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

public record StartTrigChallengePayload(String angleLabel, int durationTicks) implements CustomPacketPayload {
    public static final Type<StartTrigChallengePayload> TYPE =
            new Type<>(Identifier.fromNamespaceAndPath("trigchallenge", "start_challenge"));

    public static final StreamCodec<RegistryFriendlyByteBuf, StartTrigChallengePayload> CODEC =
            StreamCodec.composite(
                    ByteBufCodecs.STRING_UTF8, StartTrigChallengePayload::angleLabel,
                    ByteBufCodecs.VAR_INT, StartTrigChallengePayload::durationTicks,
                    StartTrigChallengePayload::new
            );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
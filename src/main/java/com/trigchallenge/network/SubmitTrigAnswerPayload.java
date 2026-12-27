package com.trigchallenge.network;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

public record SubmitTrigAnswerPayload(double chosenAngleRad) implements CustomPacketPayload {
    public static final Type<SubmitTrigAnswerPayload> TYPE =
            new Type<>(Identifier.fromNamespaceAndPath("trigchallenge", "submit_answer"));

    public static final StreamCodec<RegistryFriendlyByteBuf, SubmitTrigAnswerPayload> CODEC =
            StreamCodec.composite(
                    ByteBufCodecs.DOUBLE, SubmitTrigAnswerPayload::chosenAngleRad,
                    SubmitTrigAnswerPayload::new
            );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
package com.trigchallenge.network;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

public record UpdateTrigConfigPayload(
        boolean personalEnabled,
        boolean updateServerConfig,
        int minIntervalMinutes,
        int maxIntervalMinutes,
        int minAnswerSeconds,
        int maxAnswerSeconds,
        double toleranceDegrees,
        int maxAnglePiMultiplier,
        boolean bypassTotem,
        boolean enableInCreative,
        boolean enabledByDefault,
        boolean hardcoreMode
) implements CustomPacketPayload {

    public static final Type<UpdateTrigConfigPayload> TYPE = new Type<>(
            Identifier.fromNamespaceAndPath("trigchallenge", "update_config")
    );

    public static final StreamCodec<RegistryFriendlyByteBuf, UpdateTrigConfigPayload> CODEC = StreamCodec.of(
            (buf, val) -> {
                buf.writeBoolean(val.personalEnabled);
                buf.writeBoolean(val.updateServerConfig);
                buf.writeVarInt(val.minIntervalMinutes);
                buf.writeVarInt(val.maxIntervalMinutes);
                buf.writeVarInt(val.minAnswerSeconds);
                buf.writeVarInt(val.maxAnswerSeconds);
                buf.writeDouble(val.toleranceDegrees);
                buf.writeVarInt(val.maxAnglePiMultiplier);
                buf.writeBoolean(val.bypassTotem);
                buf.writeBoolean(val.enableInCreative);
                buf.writeBoolean(val.enabledByDefault);
                buf.writeBoolean(val.hardcoreMode);
            },
            buf -> new UpdateTrigConfigPayload(
                    buf.readBoolean(),
                    buf.readBoolean(),
                    buf.readVarInt(),
                    buf.readVarInt(),
                    buf.readVarInt(),
                    buf.readVarInt(),
                    buf.readDouble(),
                    buf.readVarInt(),
                    buf.readBoolean(),
                    buf.readBoolean(),
                    buf.readBoolean(),
                    buf.readBoolean()
            )
    );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}

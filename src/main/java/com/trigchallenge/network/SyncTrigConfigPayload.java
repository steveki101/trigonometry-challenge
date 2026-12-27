package com.trigchallenge.network;

import com.trigchallenge.config.TrigConfig;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

public record SyncTrigConfigPayload(
        boolean personalEnabled,
        boolean canEditServerConfig,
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

    public static final Type<SyncTrigConfigPayload> TYPE = new Type<>(
            Identifier.fromNamespaceAndPath("trigchallenge", "sync_config")
    );

    public static final StreamCodec<RegistryFriendlyByteBuf, SyncTrigConfigPayload> CODEC = StreamCodec.of(
            (buf, val) -> {
                buf.writeBoolean(val.personalEnabled);
                buf.writeBoolean(val.canEditServerConfig);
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
            buf -> new SyncTrigConfigPayload(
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

    public static SyncTrigConfigPayload fromConfig(TrigConfig cfg, boolean personalEnabled, boolean canEdit) {
        return new SyncTrigConfigPayload(
                personalEnabled,
                canEdit,
                cfg.minIntervalMinutes,
                cfg.maxIntervalMinutes,
                cfg.minAnswerSeconds,
                cfg.maxAnswerSeconds,
                cfg.toleranceDegrees,
                cfg.maxAnglePiMultiplier,
                cfg.bypassTotem,
                cfg.enableInCreative,
                cfg.enabledByDefault,
                cfg.hardcoreMode
        );
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}

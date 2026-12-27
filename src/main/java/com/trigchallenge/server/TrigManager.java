package com.trigchallenge.server;

import com.trigchallenge.config.TrigConfig;
import com.trigchallenge.damage.TrigDamageTypes;
import com.trigchallenge.math.TrigAngles;
import com.trigchallenge.network.StartTrigChallengePayload;
import com.trigchallenge.network.SyncTrigConfigPayload;
import com.trigchallenge.network.UpdateTrigConfigPayload;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.permissions.Permissions;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.phys.Vec3;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.UUID;

public final class TrigManager {
    private static final int SERVER_PING_BUFFER_TICKS = 15; // 0.75 сек буфер на пинг
    private static final int POST_SUCCESS_INVULN_TICKS = 40; // 2 секунды неуязвимости после верного ответа

    private final TrigPlayerState playerState = new TrigPlayerState();
    private final Map<UUID, Integer> nextChallengeTicks = new HashMap<>();
    private final Map<UUID, ActiveChallenge> activeChallenges = new HashMap<>();
    private final Map<UUID, Integer> postSuccessInvulnTicks = new HashMap<>();

    private record ActiveChallenge(
            double targetRad,
            String label,
            int remainingTicks,
            boolean wasNoGravity,
            Vec3 frozenPos
    ) {
        ActiveChallenge decrement() {
            return new ActiveChallenge(targetRad, label, remainingTicks - 1, wasNoGravity, frozenPos);
        }
    }

    public TrigPlayerState playerState() {
        return playerState;
    }

    public void onServerStarted(MinecraftServer server) {
        nextChallengeTicks.clear();
        activeChallenges.clear();
        postSuccessInvulnTicks.clear();
        playerState.load(server);
    }

    public void onServerStopping() {
        playerState.save();
        nextChallengeTicks.clear();
        activeChallenges.clear();
        postSuccessInvulnTicks.clear();
    }

    public void onPlayerDisconnect(ServerPlayer player) {
        UUID playerId = player.getUUID();
        ActiveChallenge active = activeChallenges.remove(playerId);
        if (active != null) {
            restorePlayerState(player, active);
        }
        nextChallengeTicks.remove(playerId);
        postSuccessInvulnTicks.remove(playerId);
    }

    public boolean hasActiveChallenge(UUID playerId) {
        return activeChallenges.containsKey(playerId);
    }

    public boolean isProtected(UUID playerId) {
        return activeChallenges.containsKey(playerId) || postSuccessInvulnTicks.containsKey(playerId);
    }

    public void tick(MinecraftServer server) {
        // Тикаем таймер пост-неуязвимости (2 сек после верного ответа)
        Iterator<Map.Entry<UUID, Integer>> invulnIt = postSuccessInvulnTicks.entrySet().iterator();
        while (invulnIt.hasNext()) {
            Map.Entry<UUID, Integer> entry = invulnIt.next();
            int left = entry.getValue() - 1;
            if (left <= 0) {
                invulnIt.remove();
            } else {
                entry.setValue(left);
            }
        }

        TrigConfig cfg = TrigConfig.get();

        for (ServerPlayer player : server.getPlayerList().getPlayers()) {
            UUID id = player.getUUID();

            // 1. Обработка активного челленджа
            ActiveChallenge active = activeChallenges.get(id);
            if (active != null) {
                if (!player.isAlive()) {
                    activeChallenges.remove(id);
                    restorePlayerState(player, active);
                    scheduleNext(id, player.getRandom());
                    continue;
                }

                // Удерживаем игрока в воздухе и гасим скорость
                keepFrozen(player, active);

                ActiveChallenge next = active.decrement();
                if (next.remainingTicks() <= 0) {
                    activeChallenges.remove(id);
                    restorePlayerState(player, active);
                    killPlayer(player);
                    scheduleNext(id, player.getRandom());
                } else {
                    activeChallenges.put(id, next);
                }
                continue;
            }

            // 2. Проверка, должен ли идти таймер ожидания
            if (!isEligible(player, cfg)) {
                continue;
            }

            int ticksLeft = nextChallengeTicks.computeIfAbsent(
                    id,
                    k -> randomIntervalTicks(player.getRandom(), cfg)
            );

            if (ticksLeft <= 1) {
                startChallenge(player);
            } else {
                nextChallengeTicks.put(id, ticksLeft - 1);
            }
        }
    }

    public void startChallenge(ServerPlayer player) {
        TrigConfig cfg = TrigConfig.get();
        RandomSource random = player.getRandom();

        TrigAngles.AngleEntry angle = TrigAngles.pickRandom(random, cfg.maxAnglePiMultiplier, cfg.hardcoreMode);
        int minTicks = cfg.minAnswerTicks();
        int maxTicks = cfg.maxAnswerTicks();
        int durationTicks = (maxTicks > minTicks)
                ? minTicks + random.nextInt(maxTicks - minTicks + 1)
                : minTicks;

        boolean wasNoGravity = player.isNoGravity();
        Vec3 frozenPos = player.position();

        // Включаем заморозку в воздухе (неуязвимость обрабатывается через ServerLivingEntityEvents.ALLOW_DAMAGE)
        player.setNoGravity(true);
        player.setDeltaMovement(Vec3.ZERO);
        player.resetFallDistance();

        activeChallenges.put(
                player.getUUID(),
                new ActiveChallenge(
                        angle.radians(),
                        angle.label(),
                        durationTicks + SERVER_PING_BUFFER_TICKS,
                        wasNoGravity,
                        frozenPos
                )
        );
        nextChallengeTicks.remove(player.getUUID());

        ServerPlayNetworking.send(player, new StartTrigChallengePayload(angle.label(), durationTicks));
    }

    public void handleAnswer(ServerPlayer player, double chosenAngleRad) {
        ActiveChallenge active = activeChallenges.remove(player.getUUID());
        if (active == null) {
            return;
        }

        // Сначала возвращаем гравитацию
        restorePlayerState(player, active);

        boolean correct = TrigAngles.isWithinTolerance(
                active.targetRad(),
                chosenAngleRad,
                TrigConfig.get().toleranceDegrees
        );

        if (correct) {
            postSuccessInvulnTicks.put(player.getUUID(), POST_SUCCESS_INVULN_TICKS);
            player.sendSystemMessage(Component.literal("§aВерно! (" + active.label() + ")"), true);
        } else {
            killPlayer(player);
        }

        scheduleNext(player.getUUID(), player.getRandom());
    }

    public void sendConfigScreen(ServerPlayer player) {
        boolean personalEnabled = playerState.isEnabled(player.getUUID());
        boolean canEdit = player.permissions().hasPermission(Permissions.COMMANDS_GAMEMASTER);
        ServerPlayNetworking.send(
                player,
                SyncTrigConfigPayload.fromConfig(TrigConfig.get(), personalEnabled, canEdit)
        );
    }

    public void handleConfigUpdate(ServerPlayer player, UpdateTrigConfigPayload payload) {
        UUID id = player.getUUID();

        // Не даём отключить мод прямо во время активного теста
        if (!hasActiveChallenge(id)) {
            playerState.setEnabled(id, payload.personalEnabled());
            if (!payload.personalEnabled()) {
                nextChallengeTicks.remove(id);
            }
        }

        if (payload.updateServerConfig() && player.permissions().hasPermission(Permissions.COMMANDS_GAMEMASTER)) {
            TrigConfig cfg = TrigConfig.get();
            cfg.minIntervalMinutes = payload.minIntervalMinutes();
            cfg.maxIntervalMinutes = payload.maxIntervalMinutes();
            cfg.minAnswerSeconds = payload.minAnswerSeconds();
            cfg.maxAnswerSeconds = payload.maxAnswerSeconds();
            cfg.toleranceDegrees = payload.toleranceDegrees();
            cfg.maxAnglePiMultiplier = payload.maxAnglePiMultiplier();
            cfg.bypassTotem = payload.bypassTotem();
            cfg.enableInCreative = payload.enableInCreative();
            cfg.enabledByDefault = payload.enabledByDefault();
            cfg.hardcoreMode = payload.hardcoreMode();
            TrigConfig.save();
        }
    }

    private void keepFrozen(ServerPlayer player, ActiveChallenge active) {
        player.setDeltaMovement(Vec3.ZERO);
        player.resetFallDistance();

        // Если игрок успел сместиться по инерции — возвращаем в точку заморозки
        if (player.position().distanceToSqr(active.frozenPos()) > 0.01) {
            player.teleportTo(active.frozenPos().x, active.frozenPos().y, active.frozenPos().z);
        }
    }

    private void restorePlayerState(ServerPlayer player, ActiveChallenge active) {
        player.setNoGravity(active.wasNoGravity());
    }

    private void killPlayer(ServerPlayer player) {
        ServerLevel level = player.level();

        // Звук молнии (слышен игроку и всем рядом)
        level.playSound(
                null,
                player.blockPosition(),
                SoundEvents.LIGHTNING_BOLT_THUNDER,
                SoundSource.WEATHER,
                1.0f,
                1.0f
        );
        level.playSound(
                null,
                player.blockPosition(),
                SoundEvents.LIGHTNING_BOLT_IMPACT,
                SoundSource.WEATHER,
                0.8f,
                1.0f
        );

        // Тег bypasses_invulnerability в JSON также обходит тотем бессмертия
        player.hurtServer(level, TrigDamageTypes.createSource(level), Float.MAX_VALUE);
    }

    private boolean isEligible(ServerPlayer player, TrigConfig cfg) {
        if (!player.isAlive() || player.isSpectator()) {
            return false;
        }
        if (player.isCreative() && !cfg.enableInCreative) {
            return false;
        }
        return playerState.isEnabled(player.getUUID());
    }

    private void scheduleNext(UUID playerId, RandomSource random) {
        nextChallengeTicks.put(playerId, randomIntervalTicks(random, TrigConfig.get()));
    }

    private int randomIntervalTicks(RandomSource random, TrigConfig cfg) {
        int min = cfg.minIntervalTicks();
        int max = cfg.maxIntervalTicks();
        return (max > min) ? min + random.nextInt(max - min + 1) : min;
    }
}

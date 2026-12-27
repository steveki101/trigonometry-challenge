package com.trigchallenge;

import com.trigchallenge.config.TrigConfig;
import com.trigchallenge.network.SubmitTrigAnswerPayload;
import com.trigchallenge.network.TrigNetworking;
import com.trigchallenge.network.UpdateTrigConfigPayload;
import com.trigchallenge.server.TrigCommands;
import com.trigchallenge.server.TrigManager;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.minecraft.server.level.ServerPlayer;

public class TrigChallengeMod implements ModInitializer {
    public static final String MOD_ID = "trigchallenge";
    public static final TrigManager MANAGER = new TrigManager();

    @Override
    public void onInitialize() {
        TrigConfig.load();
        TrigNetworking.registerPayloads();

        ServerLivingEntityEvents.ALLOW_DAMAGE.register((entity, source, amount) -> {
            if (entity instanceof ServerPlayer player && MANAGER.isProtected(player.getUUID())) {
                return false;
            }
            return true;
        });


        // Приём ответа от клиента
        ServerPlayNetworking.registerGlobalReceiver(SubmitTrigAnswerPayload.TYPE, (payload, context) -> {
            context.server().execute(() ->
                    MANAGER.handleAnswer(context.player(), payload.chosenAngleRad())
            );
        });

        // Приём обновлений из меню конфига
        ServerPlayNetworking.registerGlobalReceiver(UpdateTrigConfigPayload.TYPE, (payload, context) -> {
            context.server().execute(() ->
                    MANAGER.handleConfigUpdate(context.player(), payload)
            );
        });

        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) ->
                TrigCommands.register(dispatcher, MANAGER)
        );

        ServerLifecycleEvents.SERVER_STARTED.register(MANAGER::onServerStarted);
        ServerLifecycleEvents.SERVER_STOPPING.register(server -> MANAGER.onServerStopping());
        ServerPlayConnectionEvents.DISCONNECT.register((handler, server) ->
                MANAGER.onPlayerDisconnect(handler.player)
        );

        ServerTickEvents.END_SERVER_TICK.register(MANAGER::tick);
    }
}
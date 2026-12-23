package com.pixy.hardcoredeath;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.world.scores.PlayerTeam;
import net.minecraft.world.scores.Team;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Vanilla sends its own death message inside ServerPlayer.die(). Fabric's AFTER_DEATH
 * event fires after that, so this mod only has to add the leave line. No mixins.
 */
public final class PixyDeathMod implements ModInitializer {
    private static final Logger LOG = LoggerFactory.getLogger("PixyHardcoreDeath");

    private final DeathGuard guard = new DeathGuard();
    private final DelayQueue queue = new DelayQueue();
    private ModConfig config;

    @Override
    public void onInitialize() {
        config = ModConfig.load(LOG);

        ServerLivingEntityEvents.AFTER_DEATH.register((entity, source) -> {
            if (entity instanceof ServerPlayer player) onDeath(player);
        });
        ServerTickEvents.END_SERVER_TICK.register(server -> queue.tick());
        ServerPlayConnectionEvents.DISCONNECT.register((handler, server) -> {
            // A real leave message is shown by vanilla, so drop any pending fake one.
            queue.cancel(handler.getPlayer().getUUID());
            guard.forget(handler.getPlayer().getUUID());
        });
        ServerLifecycleEvents.SERVER_STOPPING.register(server -> {
            queue.clear();
            guard.clear();
        });
    }

    private void onDeath(ServerPlayer player) {
        if (!config.enableDeathMessages || !config.enableFakeLeaveMessage) return;
        // No vanilla death message means there is nothing to follow.
        if (!player.level().getGameRules().get(GameRules.SHOW_DEATH_MESSAGES)) return;
        if (config.preventDuplicateMessages && !guard.firstTime(player.getUUID(), player)) return;

        MinecraftServer server = player.level().getServer();
        Component leave = Component.translatable("multiplayer.player.left", player.getDisplayName())
                .withStyle(ChatFormatting.YELLOW);
        PlayerTeam team = player.getTeam();

        queue.add(player.getUUID(), config.messageDelayTicks, () -> send(server, player, team, leave));
    }

    private void send(MinecraftServer server, ServerPlayer player, PlayerTeam team, Component message) {
        Team.Visibility visibility = team == null ? Team.Visibility.ALWAYS : team.getDeathMessageVisibility();
        if (config.broadcastToAllPlayers || visibility == Team.Visibility.ALWAYS) {
            server.getPlayerList().broadcastSystemMessage(message, false);
        } else if (visibility == Team.Visibility.HIDE_FOR_OTHER_TEAMS) {
            server.getPlayerList().broadcastSystemToTeam(player, message);
        } else if (visibility == Team.Visibility.HIDE_FOR_OWN_TEAM) {
            server.getPlayerList().broadcastSystemToAllExceptTeam(player, message);
        }
    }
}

package dev.stairloop;

import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.command.CommandManager;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.GameMode;
import net.minecraft.world.GameRules;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public final class StairCommands {
    /** Fixed height: enough room below and above, no terrain in the way. */
    private static final int BASE_Y = 150;
    /** Feet height above the stair ramp. */
    private static final double FOOT_OFFSET = 0.85; // high enough that the hitbox never touches a step

    private record Session(GameMode previousMode, BlockPos origin) {}

    private static final Map<UUID, Session> SESSIONS = new HashMap<>();

    private StairCommands() {}

    public static void register() {
        CommandRegistrationCallback.EVENT.register((dispatcher, access, environment) -> {
            if (environment.dedicated) return; // singleplayer / LAN only
            dispatcher.register(CommandManager.literal("start").executes(ctx -> start(ctx.getSource())));
            dispatcher.register(CommandManager.literal("stop").executes(ctx -> stop(ctx.getSource())));
        });

        ServerPlayConnectionEvents.DISCONNECT.register((handler, server) -> {
            Session session = SESSIONS.remove(handler.player.getUuid());
            if (session != null) handler.player.changeGameMode(session.previousMode());
        });
    }

    private static int start(ServerCommandSource source) throws CommandSyntaxException {
        ServerPlayerEntity player = source.getPlayerOrThrow();
        if (SESSIONS.containsKey(player.getUuid())) return 0;

        ServerWorld world = player.getServerWorld();
        freezeWorld(source.getServer(), world);

        BlockPos origin = new BlockPos(player.getBlockX(), BASE_Y, player.getBlockZ());
        StaircaseGenerator.generate(world, origin);

        SESSIONS.put(player.getUuid(), new Session(player.interactionManager.getGameMode(), origin));
        // Creative: normal hand, hotbar and crosshair; tolerates the loop jump.
        player.changeGameMode(GameMode.CREATIVE);

        double x = origin.getX() + 0.5;
        double y = origin.getY() + FOOT_OFFSET;
        double z = origin.getZ();
        player.teleport(world, x, y, z, 0.0f, -18.0f);
        ServerPlayNetworking.send(player, new AutopilotPayload(true, x, y, z));
        return 1;
    }

    private static int stop(ServerCommandSource source) throws CommandSyntaxException {
        ServerPlayerEntity player = source.getPlayerOrThrow();
        ServerPlayNetworking.send(player, new AutopilotPayload(false, 0, 0, 0));

        Session session = SESSIONS.remove(player.getUuid());
        if (session == null) return 0;

        BlockPos o = session.origin();
        player.teleport(player.getServerWorld(), o.getX() + 0.5, o.getY() + FOOT_OFFSET, o.getZ(), 0.0f, 0.0f);
        player.changeGameMode(session.previousMode());
        return 1;
    }

    private static void freezeWorld(MinecraftServer server, ServerWorld world) {
        GameRules rules = world.getGameRules();
        rules.get(GameRules.DO_DAYLIGHT_CYCLE).set(false, server);
        rules.get(GameRules.DO_WEATHER_CYCLE).set(false, server);
        rules.get(GameRules.DO_MOB_SPAWNING).set(false, server);
        rules.get(GameRules.RANDOM_TICK_SPEED).set(0, server);
        world.setTimeOfDay(6000L);
        world.setWeather(1_000_000, 0, false, false);
    }
}

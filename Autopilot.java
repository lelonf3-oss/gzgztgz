package dev.stairloop.client;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.math.Vec3d;

/**
 * Position, bobbing and step sounds are pure functions of an integer tick
 * counter (0..15). The last frame of a loop therefore leads exactly into the first.
 */
public final class Autopilot {
    /** 4 blocks in 16 ticks = 5 blocks per second. */
    private static final int LOOP_TICKS = 16;
    private static final double SPEED = 4.0 / LOOP_TICKS;
    private static final int STEP_TICKS = 8;
    private static final float YAW = 0.0f;
    private static final float PITCH = -18.0f;
    private static final float BOB_STRENGTH = 0.07f;

    private static boolean active;
    private static double startX, startY, startZ;
    private static int ticks;

    private Autopilot() {}

    public static boolean isActive() {
        return active;
    }

    public static void start(double x, double y, double z) {
        startX = x;
        startY = y;
        startZ = z;
        ticks = 0;
        active = true;
    }

    public static void stop() {
        active = false;
    }

    public static void tick(MinecraftClient client) {
        ClientPlayerEntity player = client.player;
        if (!active || player == null || client.world == null || client.isPaused()) return;

        ticks = (ticks + 1) % LOOP_TICKS;
        double now = ticks * SPEED;
        // May be slightly negative right after the wrap. That is intended:
        // previous and current position jump back together, so nothing is visible.
        double before = (ticks - 1) * SPEED;

        player.setPosition(startX, startY + now, startZ + now);
        player.prevX = player.lastRenderX = startX;
        player.prevY = player.lastRenderY = startY + before;
        player.prevZ = player.lastRenderZ = startZ + before;
        player.setVelocity(Vec3d.ZERO);
        player.getAbilities().flying = false;

        player.setYaw(YAW);
        player.setPitch(PITCH);
        player.prevYaw = YAW;
        player.prevPitch = PITCH;
        player.headYaw = player.prevHeadYaw = YAW;
        player.bodyYaw = player.prevBodyYaw = YAW;

        // View bobbing: one footstep every 8 ticks, two per loop.
        player.horizontalSpeed = (float) ticks / STEP_TICKS;
        player.prevHorizontalSpeed = (float) (ticks - 1) / STEP_TICKS;
        player.strideDistance = BOB_STRENGTH;
        player.prevStrideDistance = BOB_STRENGTH;

        if (ticks % STEP_TICKS == 0) {
            client.world.playSound(player.getX(), player.getY(), player.getZ(),
                    SoundEvents.BLOCK_WOOD_STEP, SoundCategory.PLAYERS, 0.15f, 1.0f, false);
        }
    }
}

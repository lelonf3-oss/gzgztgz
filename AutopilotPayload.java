package dev.stairloop;

import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;

public record AutopilotPayload(boolean active, double x, double y, double z) implements CustomPayload {
    public static final CustomPayload.Id<AutopilotPayload> ID =
            new CustomPayload.Id<>(Identifier.of(StairLoopMod.MOD_ID, "autopilot"));

    public static final PacketCodec<RegistryByteBuf, AutopilotPayload> CODEC = PacketCodec.of(
            (value, buf) -> {
                buf.writeBoolean(value.active());
                buf.writeDouble(value.x());
                buf.writeDouble(value.y());
                buf.writeDouble(value.z());
            },
            buf -> new AutopilotPayload(buf.readBoolean(), buf.readDouble(), buf.readDouble(), buf.readDouble()));

    @Override
    public CustomPayload.Id<? extends CustomPayload> getId() {
        return ID;
    }
}

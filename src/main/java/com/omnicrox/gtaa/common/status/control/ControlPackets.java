package com.omnicrox.gtaa.common.status.control;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.NetworkEvent;
import net.minecraftforge.network.simple.SimpleChannel;

import org.jetbrains.annotations.Nullable;

import java.util.Optional;
import java.util.function.Supplier;

/** The control screen's packets ({@link ControlCenter}). Access is checked again for every one that arrives. */
public final class ControlPackets {

    private ControlPackets() {}

    public static void register(SimpleChannel ch, int first) {
        ch.registerMessage(first, View.class, View::write, View::read, View::handle, Optional.of(NetworkDirection.PLAY_TO_CLIENT));
        ch.registerMessage(first + 1, Ask.class, Ask::write, Ask::read, Ask::handle, Optional.of(NetworkDirection.PLAY_TO_SERVER));
    }

    /** what the screen shows; open = open it when it isn't */
    public record View(CompoundTag data, boolean open) {
        void write(FriendlyByteBuf b) {
            b.writeNbt(data);
            b.writeBoolean(open);
        }

        static View read(FriendlyByteBuf b) {
            CompoundTag t = b.readNbt();
            return new View(t == null ? new CompoundTag() : t, b.readBoolean());
        }

        void handle(Supplier<NetworkEvent.Context> ctx) {
            ctx.get().enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT,
                    () -> () -> com.omnicrox.gtaa.client.status.control.ControlScreen.receive(data, open)));
            ctx.get().setPacketHandled(true);
        }
    }

    /** asks for fresh numbers, after doing act (when it isn't empty) */
    public record Ask(@Nullable BlockPos desk, CompoundTag ask, CompoundTag act, boolean open) {
        void write(FriendlyByteBuf b) {
            b.writeBoolean(desk != null);
            if (desk != null) b.writeBlockPos(desk);
            b.writeNbt(ask);
            b.writeNbt(act);
            b.writeBoolean(open);
        }

        static Ask read(FriendlyByteBuf b) {
            BlockPos desk = b.readBoolean() ? b.readBlockPos() : null;
            CompoundTag ask = b.readNbt(), act = b.readNbt();
            return new Ask(desk, ask == null ? new CompoundTag() : ask, act == null ? new CompoundTag() : act, b.readBoolean());
        }

        void handle(Supplier<NetworkEvent.Context> ctx) {
            ServerPlayer p = ctx.get().getSender();
            ctx.get().enqueueWork(() -> {
                if (p == null) return;
                String message = act.isEmpty() ? "" : ControlCenter.act(p, desk, act);
                ControlCenter.send(p, desk, ask, open, message);
            });
            ctx.get().setPacketHandled(true);
        }
    }
}

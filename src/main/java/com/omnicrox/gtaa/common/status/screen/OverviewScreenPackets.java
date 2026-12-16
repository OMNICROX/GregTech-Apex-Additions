package com.omnicrox.gtaa.common.status.screen;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.NetworkEvent;
import net.minecraftforge.network.simple.SimpleChannel;

import java.util.List;
import java.util.Optional;
import java.util.function.Supplier;

/** Overview Screen packets: what a screen shows (to players near it), its settings screen and the changes made there. */
public final class OverviewScreenPackets {

    private OverviewScreenPackets() {}

    public static void register(SimpleChannel ch, int first) {
        ch.registerMessage(first, Data.class, Data::write, Data::read, Data::handle, Optional.of(NetworkDirection.PLAY_TO_CLIENT));
        ch.registerMessage(first + 1, Open.class, Open::write, Open::read, Open::handle, Optional.of(NetworkDirection.PLAY_TO_CLIENT));
        ch.registerMessage(first + 2, Save.class, Save::write, Save::read, Save::handle, Optional.of(NetworkDirection.PLAY_TO_SERVER));
    }

    /** the data of the screen group whose origin is at pos */
    public record Data(BlockPos pos, CompoundTag data) {
        void write(FriendlyByteBuf b) {
            b.writeBlockPos(pos);
            b.writeNbt(data);
        }

        static Data read(FriendlyByteBuf b) {
            return new Data(b.readBlockPos(), b.readNbt());
        }

        void handle(Supplier<NetworkEvent.Context> ctx) {
            ctx.get().enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT,
                    () -> () -> com.omnicrox.gtaa.client.status.screen.ScreenView.receive(pos, data)));
            ctx.get().setPacketHandled(true);
        }
    }

    /** opens (or refreshes) the settings screen; types = machine ids of the team, names their names */
    public record Open(BlockPos pos, CompoundTag settings, List<String> types, List<String> names, boolean canEdit, int width,
                       int height, String bound) {
        void write(FriendlyByteBuf b) {
            b.writeBlockPos(pos);
            b.writeNbt(settings);
            b.writeCollection(types, FriendlyByteBuf::writeUtf);
            b.writeCollection(names, FriendlyByteBuf::writeUtf);
            b.writeBoolean(canEdit);
            b.writeVarInt(width);
            b.writeVarInt(height);
            b.writeUtf(bound);
        }

        static Open read(FriendlyByteBuf b) {
            return new Open(b.readBlockPos(), b.readNbt(), b.readList(FriendlyByteBuf::readUtf), b.readList(FriendlyByteBuf::readUtf),
                    b.readBoolean(), b.readVarInt(), b.readVarInt(), b.readUtf());
        }

        void handle(Supplier<NetworkEvent.Context> ctx) {
            ctx.get().enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT,
                    () -> () -> com.omnicrox.gtaa.client.status.screen.OverviewSettingsScreen.open(this)));
            ctx.get().setPacketHandled(true);
        }
    }

    /** new settings from the settings screen; action 0 = just save, 1 = bind to the nearest controller, 2 = unbind */
    public record Save(BlockPos pos, CompoundTag settings, int action) {
        void write(FriendlyByteBuf b) {
            b.writeBlockPos(pos);
            b.writeNbt(settings);
            b.writeVarInt(action);
        }

        static Save read(FriendlyByteBuf b) {
            return new Save(b.readBlockPos(), b.readNbt(), b.readVarInt());
        }

        void handle(Supplier<NetworkEvent.Context> ctx) {
            ServerPlayer p = ctx.get().getSender();
            ctx.get().enqueueWork(() -> {
                if (p == null || settings == null || !p.level().isLoaded(pos)) return;
                if (p.distanceToSqr(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5) > 32 * 32) return;
                if (p.level().getBlockEntity(pos) instanceof OverviewScreenBlockEntity be) be.origin().applySettings(p, settings, action);
            });
            ctx.get().setPacketHandled(true);
        }
    }
}

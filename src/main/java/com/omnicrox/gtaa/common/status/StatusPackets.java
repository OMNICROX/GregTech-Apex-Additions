package com.omnicrox.gtaa.common.status;

import com.gregtechceu.gtceu.api.machine.MetaMachine;
import com.gregtechceu.gtceu.api.machine.feature.multiblock.IMultiController;


import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.core.registries.Registries;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.NetworkEvent;
import net.minecraftforge.network.simple.SimpleChannel;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.function.Supplier;

/** The packets behind machine alerts, the Configurator's machine overview and block highlights. */
public final class StatusPackets {

    private StatusPackets() {}

    public static void register(SimpleChannel ch, int first) {
        ch.registerMessage(first, Alert.class, Alert::write, Alert::read, Alert::handle, Optional.of(NetworkDirection.PLAY_TO_CLIENT));
        ch.registerMessage(first + 1, Overview.class, Overview::write, Overview::read, Overview::handle,
                Optional.of(NetworkDirection.PLAY_TO_CLIENT));
        ch.registerMessage(first + 2, Highlight.class, Highlight::write, Highlight::read, Highlight::handle,
                Optional.of(NetworkDirection.PLAY_TO_CLIENT));
        ch.registerMessage(first + 3, OverviewRequest.class, OverviewRequest::write, OverviewRequest::read,
                OverviewRequest::handle, Optional.of(NetworkDirection.PLAY_TO_SERVER));
        ch.registerMessage(first + 4, OverviewAction.class, OverviewAction::write, OverviewAction::read,
                OverviewAction::handle, Optional.of(NetworkDirection.PLAY_TO_SERVER));
    }

    private static <T> void client(Supplier<NetworkEvent.Context> ctx, Runnable r) {
        ctx.get().enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> r));
        ctx.get().setPacketHandled(true);
    }

    // ---------------------------------------------------------------- server -> client

    /** a machine of the player's team stopped for a reason the player has to fix */
    public record Alert(MachineStatus status) {
        void write(FriendlyByteBuf b) {
            b.writeNbt(status.save());
        }

        static Alert read(FriendlyByteBuf b) {
            return new Alert(MachineStatus.load(b.readNbt()));
        }

        void handle(Supplier<NetworkEvent.Context> ctx) {
            client(ctx, () -> com.omnicrox.gtaa.client.status.StatusClient.alert(status));
        }
    }

    /** the team's machines for the Configurator's overview; remote = the Configurator can open them from afar */
    public record Overview(List<MachineStatus> machines, boolean remote, boolean open) {
        void write(FriendlyByteBuf b) {
            b.writeBoolean(open);
            b.writeBoolean(remote);
            b.writeVarInt(machines.size());
            for (MachineStatus s : machines) b.writeNbt(s.save());
        }

        static Overview read(FriendlyByteBuf b) {
            boolean open = b.readBoolean();
            boolean remote = b.readBoolean();
            int n = b.readVarInt();
            List<MachineStatus> l = new ArrayList<>();
            for (int i = 0; i < n; i++) l.add(MachineStatus.load(b.readNbt()));
            return new Overview(l, remote, open);
        }

        void handle(Supplier<NetworkEvent.Context> ctx) {
            client(ctx, () -> com.omnicrox.gtaa.client.status.StatusClient.overview(this));
        }
    }

    /** outline blocks in the world for a while: color ARGB, beam = a light column on the first one */
    public record Highlight(ResourceLocation dimension, List<BlockPos> positions, int color, int seconds, boolean beam) {
        void write(FriendlyByteBuf b) {
            b.writeResourceLocation(dimension);
            b.writeCollection(positions, FriendlyByteBuf::writeBlockPos);
            b.writeInt(color);
            b.writeVarInt(seconds);
            b.writeBoolean(beam);
        }

        static Highlight read(FriendlyByteBuf b) {
            return new Highlight(b.readResourceLocation(), b.readList(FriendlyByteBuf::readBlockPos), b.readInt(), b.readVarInt(), b.readBoolean());
        }

        void handle(Supplier<NetworkEvent.Context> ctx) {
            client(ctx, () -> com.omnicrox.gtaa.client.status.StatusClient.highlight(this));
        }
    }

    // ---------------------------------------------------------------- client -> server

    /** the overview screen asks for (fresh) numbers; only answered while the player carries a Configurator */
    public record OverviewRequest() {
        void write(FriendlyByteBuf b) {}

        static OverviewRequest read(FriendlyByteBuf b) {
            return new OverviewRequest();
        }

        void handle(Supplier<NetworkEvent.Context> ctx) {
            ServerPlayer p = ctx.get().getSender();
            ctx.get().enqueueWork(() -> {
                if (p != null && Overviews.carries(p)) sendOverview(p, false);
            });
            ctx.get().setPacketHandled(true);
        }
    }

    public static void sendOverview(ServerPlayer p, boolean open) {
        List<MachineStatus> list = MachineTracker.statuses(Teams.networkOfPlayer(p.getUUID()));
        BlockPos at = p.blockPosition();
        ResourceLocation dim = p.level().dimension().location();
        // problems first, then this dimension by distance, then the rest by name
        list.sort(Comparator.<MachineStatus>comparingInt(s -> s.state().problem ? 0 : 1)
                .thenComparingInt(s -> s.dimension().equals(dim) ? 0 : 1)
                .thenComparingDouble(s -> s.pos().distSqr(at))
                .thenComparing(s -> s.name().getString()));
        com.omnicrox.gtaa.common.network.GTAANetwork.send(p, new Overview(list, Overviews.remote(p), open));
    }

    /** a click in the overview: 0 = point to it, 1 = open its screen (needs the Remote Access upgrade) */
    public record OverviewAction(ResourceLocation dimension, BlockPos pos, int action) {
        void write(FriendlyByteBuf b) {
            b.writeResourceLocation(dimension);
            b.writeBlockPos(pos);
            b.writeVarInt(action);
        }

        static OverviewAction read(FriendlyByteBuf b) {
            return new OverviewAction(b.readResourceLocation(), b.readBlockPos(), b.readVarInt());
        }

        void handle(Supplier<NetworkEvent.Context> ctx) {
            ServerPlayer p = ctx.get().getSender();
            ctx.get().enqueueWork(() -> {
                if (p != null) Overviews.act(p, dimension, pos, action);
            });
            ctx.get().setPacketHandled(true);
        }
    }

    /** server side of the overview */
    public static final class Overviews {
        private Overviews() {}

        public static boolean carries(ServerPlayer p) {
            return !com.omnicrox.gtaa.common.item.StructureUpgrader.configuratorOf(p).isEmpty();
        }

        public static boolean remote(ServerPlayer p) {
            return com.omnicrox.gtaa.common.item.StructureUpgrader.hasRemote(com.omnicrox.gtaa.common.item.StructureUpgrader.configuratorOf(p));
        }

        static void act(ServerPlayer p, ResourceLocation dim, BlockPos pos, int action) {
            ServerLevel level = p.server.getLevel(ResourceKey.create(Registries.DIMENSION, dim));
            if (level == null || !level.isLoaded(pos)) return;
            MetaMachine m = MetaMachine.getMachine(level, pos);
            if (!(m instanceof IMultiController)) return;
            // only your team's machines
            var team = Teams.networkOfPlayer(p.getUUID());
            if (team == null || !team.equals(Teams.networkOf(m))) return;
            if (action == 0) {
                com.omnicrox.gtaa.common.network.GTAANetwork.send(p, new Highlight(dim, List.of(pos), 0xFF55FFFF, 30, true));
            } else if (action == 1 && carries(p) && remote(p) && level == p.level()) {
                com.gregtechceu.gtceu.api.gui.factory.MachineUIFactory.INSTANCE.openUI(m, p);
            }
        }
    }
}

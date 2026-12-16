package com.omnicrox.gtaa.common.gui.gtnh;

import com.lowdragmc.lowdraglib.gui.widget.Widget;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;

import java.util.Objects;
import java.util.function.Supplier;

/**
 * An invisible widget that keeps a piece of server data (as NBT) in step with the screen: worked out every
 * {@code interval} ticks while the screen is open, and sent only when it changed. Other widgets read {@link #tag()}
 * on the client. Costs nothing once the screen closes.
 */
public class GtnhData extends Widget {

    private final Supplier<CompoundTag> server;
    private final int interval;
    private CompoundTag tag = new CompoundTag();
    private int timer;
    /** client: the client tick when the last update arrived (for smooth progress between updates) */
    private long receivedAt;

    public GtnhData(Supplier<CompoundTag> server, int interval) {
        super(0, 0, 0, 0);
        this.server = server;
        this.interval = Math.max(1, interval);
        setVisible(false);
    }

    public CompoundTag tag() {
        return tag;
    }

    /** ticks since the last update reached the client */
    public long age() {
        var mc = net.minecraft.client.Minecraft.getInstance();
        return mc.level == null ? 0 : mc.level.getGameTime() - receivedAt;
    }

    private CompoundTag compute() {
        try {
            CompoundTag t = server.get();
            return t == null ? new CompoundTag() : t;
        } catch (Throwable e) {
            return new CompoundTag();
        }
    }

    @Override
    public void writeInitialData(FriendlyByteBuf buf) {
        super.writeInitialData(buf);
        tag = compute();
        buf.writeNbt(tag);
    }

    @Override
    public void readInitialData(FriendlyByteBuf buf) {
        super.readInitialData(buf);
        tag = buf.readNbt();
        if (tag == null) tag = new CompoundTag();
        stamp();
    }

    @Override
    public void detectAndSendChanges() {
        super.detectAndSendChanges();
        if (++timer % interval != 0) return;
        CompoundTag t = compute();
        if (!Objects.equals(t, tag)) {
            tag = t;
            writeUpdateInfo(7, b -> b.writeNbt(t));
        }
    }

    @Override
    public void readUpdateInfo(int id, FriendlyByteBuf buf) {
        if (id == 7) {
            CompoundTag t = buf.readNbt();
            tag = t == null ? new CompoundTag() : t;
            stamp();
        } else super.readUpdateInfo(id, buf);
    }

    private void stamp() {
        try {
            var mc = net.minecraft.client.Minecraft.getInstance();
            receivedAt = mc.level == null ? 0 : mc.level.getGameTime();
        } catch (Throwable ignored) {}
    }
}

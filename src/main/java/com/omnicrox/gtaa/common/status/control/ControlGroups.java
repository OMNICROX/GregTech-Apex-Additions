package com.omnicrox.gtaa.common.status.control;

import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.saveddata.SavedData;

import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/** The machine groups each team made at a Machine Control Unit (a name and its controllers' positions), saved with the world. */
public final class ControlGroups extends SavedData {

    public static final int MAX_GROUPS = 32, MAX_MEMBERS = 256, MAX_NAME = 32;
    private static final String NAME = "gtapexadditions_control_groups";

    public static final class Group {
        public final int id;
        public String name;
        public final Set<GlobalPos> members = new LinkedHashSet<>();

        Group(int id, String name) {
            this.id = id;
            this.name = name;
        }
    }

    private final Map<UUID, List<Group>> teams = new HashMap<>();
    private int nextId = 1;

    public static ControlGroups get(MinecraftServer server) {
        return server.overworld().getDataStorage().computeIfAbsent(ControlGroups::load, ControlGroups::new, NAME);
    }

    public List<Group> of(UUID team) {
        return teams.getOrDefault(team, List.of());
    }

    @Nullable
    public Group find(UUID team, int id) {
        for (Group g : of(team)) if (g.id == id) return g;
        return null;
    }

    /** null when the team has {@link #MAX_GROUPS} already */
    @Nullable
    public Group create(UUID team, String name) {
        List<Group> l = teams.computeIfAbsent(team, k -> new ArrayList<>());
        if (l.size() >= MAX_GROUPS) return null;
        Group g = new Group(nextId++, clean(name, "Group " + (l.size() + 1)));
        l.add(g);
        setDirty();
        return g;
    }

    public void rename(Group g, String name) {
        g.name = clean(name, g.name);
        setDirty();
    }

    public void delete(UUID team, Group g) {
        List<Group> l = teams.get(team);
        if (l != null && l.remove(g)) setDirty();
    }

    /** puts a machine in the group or takes it out; false when nothing changed (or the group is full) */
    public boolean member(Group g, GlobalPos pos, boolean in) {
        if (in && g.members.size() >= MAX_MEMBERS) return false;
        boolean changed = in ? g.members.add(pos) : g.members.remove(pos);
        if (changed) setDirty();
        return changed;
    }

    private static String clean(String name, String fallback) {
        String s = net.minecraft.SharedConstants.filterText(name == null ? "" : name).replace("§", "").trim();
        if (s.length() > MAX_NAME) s = s.substring(0, MAX_NAME).trim();
        return s.isEmpty() ? fallback : s;
    }

    @Override
    public CompoundTag save(CompoundTag tag) {
        tag.putInt("next", nextId);
        ListTag all = new ListTag();
        teams.forEach((team, groups) -> {
            for (Group g : groups) {
                CompoundTag t = new CompoundTag();
                t.putUUID("team", team);
                t.putInt("id", g.id);
                t.putString("name", g.name);
                ListTag m = new ListTag();
                for (GlobalPos p : g.members) m.add(pos(p));
                t.put("members", m);
                all.add(t);
            }
        });
        tag.put("groups", all);
        return tag;
    }

    public static ControlGroups load(CompoundTag tag) {
        ControlGroups c = new ControlGroups();
        c.nextId = Math.max(1, tag.getInt("next"));
        ListTag all = tag.getList("groups", Tag.TAG_COMPOUND);
        for (int i = 0; i < all.size(); i++) {
            CompoundTag t = all.getCompound(i);
            if (!t.hasUUID("team")) continue;
            Group g = new Group(t.getInt("id"), t.getString("name"));
            ListTag m = t.getList("members", Tag.TAG_COMPOUND);
            for (int k = 0; k < m.size(); k++) {
                GlobalPos p = pos(m.getCompound(k));
                if (p != null) g.members.add(p);
            }
            c.teams.computeIfAbsent(t.getUUID("team"), k -> new ArrayList<>()).add(g);
            c.nextId = Math.max(c.nextId, g.id + 1);
        }
        return c;
    }

    public static CompoundTag pos(GlobalPos p) {
        CompoundTag t = new CompoundTag();
        t.putString("d", p.dimension().location().toString());
        t.putLong("p", p.pos().asLong());
        return t;
    }

    @Nullable
    public static GlobalPos pos(CompoundTag t) {
        ResourceLocation d = ResourceLocation.tryParse(t.getString("d"));
        return d == null || !t.contains("p") ? null
                : GlobalPos.of(ResourceKey.create(Registries.DIMENSION, d), BlockPos.of(t.getLong("p")));
    }
}

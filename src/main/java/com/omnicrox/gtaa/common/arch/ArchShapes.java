package com.omnicrox.gtaa.common.arch;

import com.omnicrox.gtaa.GTAA;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.EmptyBlockGetter;
import net.minecraft.world.level.block.AbstractGlassBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.StainedGlassBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.fml.ModList;
import org.jetbrains.annotations.Nullable;

import java.util.Set;
import java.util.stream.Collectors;

/**
 * RE:Architecture Craft (mod id gtnh_arch) without a compile-time dependency: its shape table (gtnharch.geom.ShapeTable,
 * the same public fields in 1.6.x and 1.7.x) read by reflection, and its items built the way its sawbench builds them
 * (gtnharch.ShapeItems: gtnh_arch:shape with BlockEntityTag {Shape, Base} and BlockStateTag {glow} for light blocks,
 * gtnh_arch:cladding = the Face Panel with {Material}). Also Chipped's variant groups: Chipped's workbenches turn any item
 * of an item tag in the "chipped" namespace into any other item of that tag.
 */
public final class ArchShapes {

    private ArchShapes() {}

    public static final String MOD = "gtnh_arch";
    /** the sawbench's Face Panel slot */
    public static final int FACE_PANEL = 60;

    private static boolean loaded;
    private static int[] used = {}, made = {};
    private static int[][] pages = {};
    private static String[] pageNames = {}, titles = {};

    private static void load() {
        if (loaded) return;
        loaded = true;
        if (!ModList.get().isLoaded(MOD)) return;
        try {
            Class<?> t = Class.forName("gtnharch.geom.ShapeTable");
            used = (int[]) t.getField("USED").get(null);
            made = (int[]) t.getField("MADE").get(null);
            pages = (int[][]) t.getField("PAGES").get(null);
            pageNames = (String[]) t.getField("PAGE_NAMES").get(null);
            titles = (String[]) t.getField("TITLE").get(null);
        } catch (Throwable e) {
            GTAA.LOGGER.warn("[GTAA] RE:Architecture Craft's shape table could not be read: {}", e.toString());
            used = made = new int[0];
            pages = new int[0][];
            pageNames = titles = new String[0];
        }
    }

    public static boolean available() {
        load();
        return used.length > 0;
    }

    public static int[][] pages() {
        load();
        return pages;
    }

    public static String[] pageNames() {
        load();
        return pageNames;
    }

    public static boolean valid(int shape) {
        load();
        return shape >= 0 && shape < used.length && shape < made.length && used[shape] > 0;
    }

    /** blocks the sawbench takes for one craft (twice as many for a slab) */
    public static int used(int shape, boolean slab) {
        load();
        return valid(shape) ? used[shape] * (slab ? 2 : 1) : 0;
    }

    public static int made(int shape) {
        load();
        return valid(shape) ? made[shape] : 0;
    }

    public static String title(int shape) {
        load();
        return shape >= 0 && shape < titles.length ? titles[shape] : "?";
    }

    /** SawbenchMenu.acceptable: glass, stained glass, slabs, or a full cube without a block entity */
    public static boolean acceptable(ItemStack stack) {
        if (!(stack.getItem() instanceof BlockItem bi)) return false;
        Block b = bi.getBlock();
        if (b instanceof AbstractGlassBlock || b instanceof StainedGlassBlock || b instanceof SlabBlock) return true;
        BlockState s = b.defaultBlockState();
        if (s.hasBlockEntity()) return false;
        try {
            return Block.isShapeFullBlock(s.getShape(EmptyBlockGetter.INSTANCE, BlockPos.ZERO));
        } catch (Exception e) {
            return false;
        }
    }

    public static boolean isSlab(ItemStack stack) {
        return stack.getItem() instanceof BlockItem bi && bi.getBlock() instanceof SlabBlock;
    }

    private static boolean emitsLight(BlockState s) {
        try {
            return s.getLightEmission() > 0;
        } catch (Exception e) {
            return false;
        }
    }

    private static @Nullable Item item(String path) {
        Item i = BuiltInRegistries.ITEM.get(new ResourceLocation(MOD, path));
        return i == net.minecraft.world.item.Items.AIR ? null : i;
    }

    /** what the sawbench gives for this shape and material (the Face Panel for slot 60) */
    public static ItemStack result(int shape, BlockState base, int count) {
        if (shape == FACE_PANEL) {
            Item c = item("cladding");
            if (c == null) return ItemStack.EMPTY;
            ItemStack st = new ItemStack(c, count);
            st.getOrCreateTag().put("Material", NbtUtils.writeBlockState(base));
            return st;
        }
        Item s = item("shape");
        if (s == null) return ItemStack.EMPTY;
        ItemStack st = new ItemStack(s, count);
        CompoundTag be = new CompoundTag();
        be.putInt("Shape", shape);
        be.put("Base", NbtUtils.writeBlockState(base));
        st.getOrCreateTag().put("BlockEntityTag", be);
        if (emitsLight(base)) {
            CompoundTag bs = new CompoundTag();
            bs.putString("glow", "true");
            st.getOrCreateTag().put("BlockStateTag", bs);
        }
        return st;
    }

    /** an RE:Arch shape or Face Panel: its shape number (Face Panel = 60), else -1 */
    public static int shapeOf(ItemStack stack) {
        if (stack.isEmpty()) return -1;
        var key = BuiltInRegistries.ITEM.getKey(stack.getItem());
        if (!MOD.equals(key.getNamespace())) return -1;
        if ("cladding".equals(key.getPath())) return FACE_PANEL;
        if (!"shape".equals(key.getPath())) return -1;
        CompoundTag t = stack.getTag();
        return t != null && t.contains("BlockEntityTag") ? t.getCompound("BlockEntityTag").getInt("Shape") : -1;
    }

    /** the material block of an RE:Arch shape or Face Panel */
    public static @Nullable Block baseOf(ItemStack stack) {
        CompoundTag t = stack.getTag();
        if (t == null) return null;
        CompoundTag s = t.contains("BlockEntityTag") ? t.getCompound("BlockEntityTag") : t;
        String key = t.contains("BlockEntityTag") ? "Base" : "Material";
        if (!s.contains(key)) return null;
        return NbtUtils.readBlockState(BuiltInRegistries.BLOCK.asLookup(), s.getCompound(key)).getBlock();
    }

    public static BlockState stateOf(ItemStack stack) {
        return stack.getItem() instanceof BlockItem bi ? bi.getBlock().defaultBlockState() : Blocks.AIR.defaultBlockState();
    }

    /** Chipped variant groups of an item (its item tags in the "chipped" namespace) */
    public static Set<TagKey<Item>> chippedGroups(ItemStack stack) {
        return stack.getItem().builtInRegistryHolder().tags()
                .filter(t -> "chipped".equals(t.location().getNamespace()))
                .collect(Collectors.toSet());
    }

    /** a Chipped workbench can turn {@code from} into {@code to} */
    public static boolean chippable(ItemStack from, ItemStack to) {
        if (from.isEmpty() || to.isEmpty() || from.getItem() == to.getItem()) return false;
        Set<TagKey<Item>> a = chippedGroups(from);
        if (a.isEmpty()) return false;
        for (TagKey<Item> t : chippedGroups(to)) if (a.contains(t)) return true;
        return false;
    }
}

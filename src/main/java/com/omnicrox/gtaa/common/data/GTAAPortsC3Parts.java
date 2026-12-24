package com.omnicrox.gtaa.common.data;

import com.gregtechceu.gtceu.data.recipe.CustomTags;
import com.omnicrox.gtaa.GTAA;
import com.tterrag.registrate.util.entry.BlockEntry;
import com.tterrag.registrate.util.nullness.NonNullBiConsumer;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SoundType;
import net.minecraftforge.fml.ModList;

import java.util.Set;

import static com.omnicrox.gtaa.GTAA.REGISTRATE;

/**
 * The blocks of GT-Not-Leisure's Blood Soul Sacrificial Array that GTAA has to bring itself: GT++'s Matter Fabricator
 * Casing, the Rune of Quickness and Crystal Cluster of GT New Horizons' Blood Magic fork (Blood Magic 1.20 has neither;
 * CC BY 4.0 art, CREDITS.md) and Blood Arsenal's Blood Lamp, LP Materializer and Life Infuser (GTAA's own art). Same ids as in
 * GTAA 0.3.0, whose class of this name holds more blocks. Registered with or without Blood Magic, so a world keeps them
 * when Blood Magic goes; without it they are hidden and have no recipes.
 */
public final class GTAAPortsC3Parts {

    private GTAAPortsC3Parts() {}

    public static final boolean BLOOD_MAGIC = ModList.get().isLoaded("bloodmagic");

    public static final BlockEntry<Block> MATTER_FABRICATOR_CASING = casing("matter_fabricator_casing", "Matter Fabricator Casing"),
            RUNE_OF_QUICKNESS = casing("rune_of_quickness", "Rune of Quickness"),
            CRYSTAL_CLUSTER = casing("crystal_cluster", "Crystal Cluster"),
            LP_MATERIALIZER = casing("lp_materializer", "LP Materializer"),
            LIFE_INFUSER = casing("life_infuser", "Life Infuser");
    public static final BlockEntry<Block> BLOOD_LAMP = REGISTRATE.block("blood_lamp", Block::new)
            .initialProperties(() -> Blocks.GLOWSTONE)
            .properties(p -> p.lightLevel(s -> 15).sound(SoundType.GLASS))
            .blockstate(NonNullBiConsumer.noop())
            .lang("Blood Lamp")
            .item(BlockItem::new).model(NonNullBiConsumer.noop()).build()
            .register();

    private static final Set<String> IDS = Set.of("matter_fabricator_casing", "rune_of_quickness", "crystal_cluster", "lp_materializer",
            "life_infuser", "blood_lamp");

    public static void init() {}

    /** true for these blocks while Blood Magic is missing: nothing takes them then */
    public static boolean isHidden(ItemStack stack) {
        if (BLOOD_MAGIC || stack.isEmpty()) return false;
        var id = net.minecraftforge.registries.ForgeRegistries.ITEMS.getKey(stack.getItem());
        return id != null && GTAA.MOD_ID.equals(id.getNamespace()) && IDS.contains(id.getPath());
    }

    private static BlockEntry<Block> casing(String id, String lang) {
        return REGISTRATE.block(id, Block::new)
                .initialProperties(() -> Blocks.IRON_BLOCK)
                .properties(p -> p.strength(5.0f, 10.0f).isValidSpawn((s, l, pos, e) -> false))
                .blockstate(NonNullBiConsumer.noop())
                .tag(CustomTags.MINEABLE_WITH_CONFIG_VALID_PICKAXE_WRENCH)
                .lang(lang)
                .item(BlockItem::new).model(NonNullBiConsumer.noop()).build()
                .register();
    }
}

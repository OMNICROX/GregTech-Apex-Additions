package com.omnicrox.gtaa.common.machine.multiblock;

import com.gregtechceu.gtceu.api.capability.recipe.IO;
import com.gregtechceu.gtceu.api.capability.recipe.ItemRecipeCapability;
import com.gregtechceu.gtceu.api.gui.GuiTextures;
import com.gregtechceu.gtceu.api.gui.fancy.ConfiguratorPanel;
import com.gregtechceu.gtceu.api.gui.fancy.IFancyConfigurator;
import com.gregtechceu.gtceu.api.gui.widget.PhantomSlotWidget;
import com.gregtechceu.gtceu.api.machine.IMachineBlockEntity;
import com.gregtechceu.gtceu.api.machine.feature.multiblock.IMultiPart;
import com.gregtechceu.gtceu.api.machine.trait.RecipeLogic;
import com.gregtechceu.gtceu.api.recipe.GTRecipe;
import com.gregtechceu.gtceu.api.transfer.item.CustomItemStackHandler;
import com.gregtechceu.gtceu.data.recipe.builder.GTRecipeBuilder;
import com.lowdragmc.lowdraglib.gui.texture.ColorBorderTexture;
import com.lowdragmc.lowdraglib.gui.texture.GuiTextureGroup;
import com.lowdragmc.lowdraglib.gui.texture.IGuiTexture;
import com.lowdragmc.lowdraglib.gui.texture.ItemStackTexture;
import com.lowdragmc.lowdraglib.gui.texture.TextTexture;
import com.lowdragmc.lowdraglib.gui.widget.ButtonWidget;
import com.lowdragmc.lowdraglib.gui.widget.ImageWidget;
import com.lowdragmc.lowdraglib.gui.widget.LabelWidget;
import com.lowdragmc.lowdraglib.gui.widget.Widget;
import com.lowdragmc.lowdraglib.gui.widget.WidgetGroup;
import com.lowdragmc.lowdraglib.syncdata.annotation.DescSynced;
import com.lowdragmc.lowdraglib.syncdata.annotation.Persisted;
import com.lowdragmc.lowdraglib.syncdata.field.ManagedFieldHolder;
import com.omnicrox.gtaa.GTAA;
import com.omnicrox.gtaa.common.arch.ArchPatterns;
import com.omnicrox.gtaa.common.arch.ArchShapes;
import com.omnicrox.gtaa.common.data.GTAARecipeTypes;
import com.omnicrox.gtaa.common.machine.multiblock.gtpp.GTPPIndustrialMachine;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraftforge.fml.ModList;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static com.gregtechceu.gtceu.api.GTValues.*;

/**
 * GTAA's own (V's design): the Architecture Fabricator mass-produces RE:Architecture Craft shapes and Chipped block
 * variants. The target is picked in the controller ("Target" button): a sawbench shape (by page, like the sawbench) or a
 * Chipped variant (a ghost item). Every block in its input buses, ME stocking input buses included, is then cut into the
 * shape at the sawbench's own ratio (slabs take twice the blocks), or turned into the variant when Chipped groups it with
 * it. An ME Pattern Buffer works per pattern: a pattern whose output is a shape, Face Panel or variant makes exactly that
 * from the blocks its slot holds, whatever the controller's target.
 * Amazon Warehousing Depot numbers: 16 parallels per voltage tier, +100% speed per Item Pipe Casing tier, 75% EU.
 */
public class ArchitectureFabricatorMachine extends GTPPIndustrialMachine {

    protected static final ManagedFieldHolder MANAGED_FIELD_HOLDER = new ManagedFieldHolder(
            ArchitectureFabricatorMachine.class, GTPPIndustrialMachine.MANAGED_FIELD_HOLDER);

    public static final Spec SPEC = new Spec().perTier(16).duration(m -> 1.0 / (m.itemPipeTier() + 1)).eu(0.75);

    /** one sawbench craft / one Chipped swap */
    public static final int SHAPE_TICKS = 40, CHISEL_TICKS = 20;
    public static final long SHAPE_EUT = VA[MV], CHISEL_EUT = VA[LV];

    @Persisted @DescSynced
    private int shape = -1;
    @Persisted
    private final CustomItemStackHandler variant = new CustomItemStackHandler(1);

    public ArchitectureFabricatorMachine(IMachineBlockEntity holder) {
        super(holder, SPEC);
        variant.setOnContentsChanged(() -> {
            if (!variant.getStackInSlot(0).isEmpty()) shape = -1;
            targetChanged();
        });
    }

    @Override
    public @NotNull ManagedFieldHolder getFieldHolder() {
        return MANAGED_FIELD_HOLDER;
    }

    @Override
    protected @NotNull RecipeLogic createRecipeLogic(Object... args) {
        return new FabricatorLogic(this);
    }

    public int shape() {
        return shape;
    }

    public ItemStack variant() {
        return variant.getStackInSlot(0);
    }

    public CustomItemStackHandler variantHandler() {
        return variant;
    }

    /** the block the screen draws the shapes in: the first block in the input buses the target can be made from */
    public ItemStack previewMaterial() {
        ItemStack v = variant();
        for (ItemStack st : busItems()) {
            if (shape >= 0 && ArchShapes.acceptable(st)) return st;
            if (!v.isEmpty() && ArchShapes.chippable(st, v)) return st;
            if (shape < 0 && v.isEmpty() && ArchShapes.acceptable(st)) return st;
        }
        return ItemStack.EMPTY;
    }

    /** the drafting-sheet screen; GregTech's own (with the Target configurator) when the server turns GTAA's screens off */
    @Override
    public com.lowdragmc.lowdraglib.gui.modular.ModularUI createUI(net.minecraft.world.entity.player.Player player) {
        if (com.omnicrox.gtaa.config.GTAAServerConfig.screens() == com.omnicrox.gtaa.config.GTAAServerConfig.Screens.OFF)
            return super.createUI(player);
        return com.omnicrox.gtaa.common.gui.arch.ArchitectureFabricatorUI.create(this, player);
    }

    public void setShape(int s) {
        shape = ArchShapes.valid(s) ? s : -1;
        if (shape >= 0) variant.setStackInSlot(0, ItemStack.EMPTY);
        targetChanged();
    }

    private void targetChanged() {
        if (getLevel() == null || getLevel().isClientSide) return;
        getRecipeLogic().markLastRecipeDirty();
        getRecipeLogic().updateTickSubscription();
    }

    // ---------------- recipes ----------------

    private static GTRecipe recipe(String id, ItemStack in, ItemStack out, int ticks, long eut) {
        GTRecipeBuilder b = GTAARecipeTypes.ARCHITECTURE_FABRICATOR.recipeBuilder(GTAA.id("architecture/" + id))
                .inputItems(in).outputItems(out).duration(ticks).EUt(eut);
        return b.buildRawRecipe();
    }

    /** the sawbench craft of {@code shapeId} from this block stack, or null */
    public static GTRecipe shapeRecipe(int shapeId, ItemStack block) {
        if (!ArchShapes.acceptable(block)) return null;
        boolean slab = ArchShapes.isSlab(block);
        int used = ArchShapes.used(shapeId, slab), made = ArchShapes.made(shapeId);
        if (used <= 0 || made <= 0) return null;
        ItemStack out = ArchShapes.result(shapeId, ArchShapes.stateOf(block), made);
        if (out.isEmpty()) return null;
        return recipe("shape_" + shapeId, block.copyWithCount(used), out, SHAPE_TICKS, SHAPE_EUT);
    }

    /** a Chipped swap of one block into the variant, or null */
    public static GTRecipe chiselRecipe(ItemStack target, ItemStack block) {
        if (!ArchShapes.chippable(block, target)) return null;
        return recipe("chisel", block.copyWithCount(1), target.copyWithCount(1), CHISEL_TICKS, CHISEL_EUT);
    }

    /** the recipe for whatever {@code target} is (shape, Face Panel or variant) from the first fitting stack */
    public static GTRecipe forTarget(ItemStack target, Iterable<ItemStack> available) {
        int s = ArchShapes.shapeOf(target);
        if (s >= 0) {
            Block base = ArchShapes.baseOf(target);
            for (ItemStack st : available)
                if (base != null && ArchShapes.stateOf(st).getBlock() == base) {
                    GTRecipe r = shapeRecipe(s, st);
                    if (r != null) return r;
                }
            return null;
        }
        for (ItemStack st : available) {
            GTRecipe r = chiselRecipe(target, st);
            if (r != null) return r;
        }
        return null;
    }

    /** the different items in the machine's input buses (not the pattern buffers: their slots go by their patterns) */
    private List<ItemStack> busItems() {
        Map<Item, ItemStack> seen = new LinkedHashMap<>();
        for (IMultiPart part : getParts()) {
            if (ModList.get().isLoaded("ae2") && ArchPatterns.isPatternPart(part)) continue;
            for (var list : part.getRecipeHandlers()) {
                if (list.getHandlerIO() != IO.IN) continue;
                for (var h : list.getCapability(ItemRecipeCapability.CAP))
                    for (Object o : h.getContents())
                        if (o instanceof ItemStack st && !st.isEmpty() && !st.hasTag()) seen.putIfAbsent(st.getItem(), st);
            }
        }
        return new ArrayList<>(seen.values());
    }

    List<GTRecipe> candidates() {
        List<GTRecipe> out = new ArrayList<>();
        if (ModList.get().isLoaded("ae2")) out.addAll(ArchPatterns.recipes(this));
        List<ItemStack> items = busItems();
        ItemStack v = variant();
        for (ItemStack st : items) {
            GTRecipe r = shape >= 0 ? shapeRecipe(shape, st) : !v.isEmpty() ? chiselRecipe(v, st) : null;
            if (r != null) out.add(r);
        }
        return out;
    }

    public static class FabricatorLogic extends RecipeLogic {

        public FabricatorLogic(ArchitectureFabricatorMachine machine) {
            super(machine);
        }

        @Override
        public @NotNull Iterator<GTRecipe> searchRecipe() {
            return ((ArchitectureFabricatorMachine) machine).candidates().iterator();
        }
    }

    // ---------------- display and the target picker ----------------

    private String targetText() {
        if (shape >= 0) return "Shape: " + ArchShapes.title(shape);
        if (!variant().isEmpty()) return "Variant: " + variant().getHoverName().getString();
        return "No target";
    }

    @Override
    public void addDisplayText(List<Component> textList) {
        super.addDisplayText(textList);
        if (!isFormed()) return;
        textList.add(Component.literal(targetText()).withStyle(shape >= 0 || !variant().isEmpty() ? ChatFormatting.AQUA : ChatFormatting.RED));
        if (!ArchShapes.available())
            textList.add(Component.literal("RE:Architecture Craft is not installed: Chipped variants only").withStyle(ChatFormatting.GRAY));
    }

    @Override
    public void attachConfigurators(ConfiguratorPanel panel) {
        super.attachConfigurators(panel);
        panel.attachConfigurators(new IFancyConfigurator() {

            @Override
            public Component getTitle() {
                return Component.literal("Target");
            }

            @Override
            public IGuiTexture getIcon() {
                int[][] pages = ArchShapes.pages();
                ItemStack icon = pages.length > 0 && pages[0].length > 0
                        ? ArchShapes.result(pages[0][0], net.minecraft.world.level.block.Blocks.OAK_PLANKS.defaultBlockState(), 1) : ItemStack.EMPTY;
                return icon.isEmpty() ? new ItemStackTexture(Items.OAK_STAIRS) : new ItemStackTexture(icon);
            }

            @Override
            public Widget createConfigurator() {
                return picker();
            }
        });
    }

    private Widget picker() {
        int[][] pages = ArchShapes.pages();
        String[] names = ArchShapes.pageNames();
        int tabs = pages.length + 1;   // + Chipped
        int w = 162;
        WidgetGroup root = new WidgetGroup(0, 0, w, 124);
        root.addWidget(new LabelWidget(4, 3, this::targetText));
        List<WidgetGroup> grids = new ArrayList<>();
        int[] current = { shape >= 0 ? pageOf(shape) : !variant().isEmpty() || pages.length == 0 ? pages.length : 0 };
        var oak = net.minecraft.world.level.block.Blocks.OAK_PLANKS.defaultBlockState();
        for (int p = 0; p < tabs; p++) {
            WidgetGroup g = new WidgetGroup(0, 62, w, 62);
            if (p < pages.length) {
                for (int i = 0; i < pages[p].length; i++) {
                    int id = pages[p][i], x = 4 + (i % 8) * 19, y = (i / 8) * 19;
                    ItemStack icon = ArchShapes.result(id, oak, 1);
                    g.addWidget(new ImageWidget(x - 1, y - 1, 20, 20,
                            () -> shape == id ? new ColorBorderTexture(1, 0xFF55FFFF) : IGuiTexture.EMPTY));
                    g.addWidget(new ButtonWidget(x, y, 18, 18, new GuiTextureGroup(GuiTextures.SLOT, new ItemStackTexture(icon)),
                            cd -> setShape(id)).setHoverTooltips(ArchShapes.title(id)));
                }
            } else {
                g.addWidget(new LabelWidget(4, 2, "Chipped variant to make:"));
                g.addWidget(new PhantomSlotWidget(variant, 0, 136, 0).setBackgroundTexture(GuiTextures.SLOT));
                g.addWidget(new LabelWidget(4, 22, "Blocks Chipped groups with it"));
                g.addWidget(new LabelWidget(4, 32, "are turned into it, 1 to 1."));
            }
            g.setVisible(p == current[0]);
            grids.add(g);
            root.addWidget(g);
        }
        for (int p = 0; p < tabs; p++) {
            int tab = p, x = 4 + (p % 3) * 53, y = 14 + (p / 3) * 15;
            String label = p < names.length ? names[p] : "Chipped";
            root.addWidget(new ImageWidget(x - 1, y - 1, 53, 15,
                    () -> current[0] == tab ? new ColorBorderTexture(1, 0xFFFFFFFF) : IGuiTexture.EMPTY));
            root.addWidget(new ButtonWidget(x, y, 51, 13, new GuiTextureGroup(GuiTextures.BUTTON, new TextTexture(label)), cd -> {
                current[0] = tab;
                for (int k = 0; k < grids.size(); k++) grids.get(k).setVisible(k == tab);
            }));
        }
        return root;
    }

    private static int pageOf(int shapeId) {
        int[][] pages = ArchShapes.pages();
        for (int p = 0; p < pages.length; p++) for (int s : pages[p]) if (s == shapeId) return p;
        return 0;
    }
}

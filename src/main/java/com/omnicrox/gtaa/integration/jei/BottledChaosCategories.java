package com.omnicrox.gtaa.integration.jei;

import com.gregtechceu.gtceu.api.GTValues;
import com.gregtechceu.gtceu.api.machine.MultiblockMachineDefinition;
import com.gregtechceu.gtceu.api.registry.GTRegistries;
import com.gregtechceu.gtceu.utils.GTUtil;
import com.omnicrox.gtaa.GTAA;
import com.omnicrox.gtaa.common.bottledchaos.BottledChaosRoutes;
import com.omnicrox.gtaa.common.bottledchaos.CredentialModel;
import com.omnicrox.gtaa.common.bottledchaos.RouteCatalog;
import com.omnicrox.gtaa.common.bottledchaos.StructureCatalog;
import com.omnicrox.gtaa.common.bottledchaos.Workspace;
import com.omnicrox.gtaa.common.data.GTAABottledChaosMachines;
import com.omnicrox.gtaa.common.data.GTAAItems;
import com.omnicrox.gtaa.common.item.BottledChaosMachineModuleItem;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.builder.IRecipeSlotBuilder;
import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeIngredientRole;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.recipe.category.IRecipeCategory;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.level.material.Fluid;

import java.util.ArrayList;
import java.util.List;

/**
 * JEI pages for Bottled Chaos (the original shows its routes and packaging on NEI pages): one page per recipe chain
 * a credential route can run, and one per structure profile a module can be packed from. The chains are resolved
 * against the recipes the client received, so the pages show this pack's recipes as the server sees them.
 */
public final class BottledChaosCategories {

    private BottledChaosCategories() {}

    private static void add(IRecipeSlotBuilder slot, Object key) {
        if (key instanceof Item i) slot.addItemStack(new ItemStack(i));
        else if (key instanceof Fluid f) slot.addFluidStack(f, 1000);
    }

    private static String name(Object key) {
        if (key instanceof Item i) return new ItemStack(i).getHoverName().getString();
        if (key instanceof Fluid f) return f.getFluidType().getDescription().getString();
        return String.valueOf(key);
    }

    private static String fit(Font font, String s, int width) {
        if (font.width(s) <= width) return s;
        while (s.length() > 1 && font.width(s + "..") > width) s = s.substring(0, s.length() - 1);
        return s + "..";
    }

    // ---------------------------------------------------------------- routes

    public record Route(String tag, RouteCatalog.Chain chain) {}

    public static final class RouteCategory implements IRecipeCategory<Route> {
        public static final RecipeType<Route> TYPE = RecipeType.create(GTAA.MOD_ID, "bottled_chaos_route", Route.class);
        static final int W = 170, H = 128;
        private final IDrawable icon, background;

        RouteCategory(IGuiHelper gui) {
            icon = gui.createDrawableItemStack(GTAAItems.BOTTLED_CHAOS_CREDENTIALS.get(0).asStack());
            background = gui.createBlankDrawable(W, H);
        }

        @Override public RecipeType<Route> getRecipeType() { return TYPE; }
        @Override public Component getTitle() { return Component.literal("Bottled Chaos Routes"); }
        @Override public int getWidth() { return W; }
        @Override public int getHeight() { return H; }
        @Override public IDrawable getIcon() { return icon; }
        @Override @SuppressWarnings("removal") public IDrawable getBackground() { return background; }

        @Override
        public void setRecipe(IRecipeLayoutBuilder builder, Route r, IFocusGroup focuses) {
            add(builder.addSlot(RecipeIngredientRole.INPUT, 1, 12), r.chain().def().root());
            int x = W - 18;
            for (Object p : r.chain().def().products()) {
                add(builder.addSlot(RecipeIngredientRole.OUTPUT, x, 12), p);
                x -= 18;
                if (x < 60) break;
            }
            builder.addSlot(RecipeIngredientRole.CATALYST, 22, 12).addItemStack(GTAABottledChaosMachines.BOTTLED_CHAOS.asStack());
        }

        @Override
        public void draw(Route r, IRecipeSlotsView slots, GuiGraphics g, double mouseX, double mouseY) {
            Font font = Minecraft.getInstance().font;
            int index = CredentialModel.indexForTag(r.tag());
            CredentialModel.Route route = CredentialModel.route(index);
            g.drawString(font, fit(font, route == null ? r.tag() : route.english(), W), 0, 0, 0xFF404040, false);
            int tier = GTUtil.getTierByVoltage(r.chain().def().voltage());
            g.drawString(font, "capacity " + r.chain().def().cost() + ", rated " + GTValues.VN[tier], 0, 32, 0xFF404040, false);
            if (index >= 0) g.drawString(font, fit(font, "writing it: " + price(index), W), 0, 41, 0xFF404040, false);
            int y = 53;
            var steps = r.chain().def().steps();
            for (int i = 0; i < steps.size() && y < H - 8; i++) {
                var s = steps.get(i);
                String pool = Component.translatable(s.pool().registryName.getNamespace() + "." + s.pool().registryName.getPath()).getString();
                g.drawString(font, fit(font, (i + 1) + ". " + pool + ": " + name(s.input()) + " > " + name(s.output()), W), 0, y, 0xFF205080, false);
                y += 9;
            }
        }

        @Override
        public ResourceLocation getRegistryName(Route r) {
            return GTAA.id("bc_route/" + r.tag() + "/" + Integer.toHexString(r.chain().stages().hashCode()));
        }
    }

    public static List<Route> routes() {
        List<Route> out = new ArrayList<>();
        try {
            var connection = Minecraft.getInstance().getConnection();
            if (connection != null) {
                RecipeManager manager = connection.getRecipeManager();
                BottledChaosRoutes.ensureRegistered();
                RouteCatalog.resolve(manager);
            }
            RouteCatalog.all().forEach((tag, chains) -> chains.forEach(c -> out.add(new Route(tag, c))));
        } catch (Throwable t) {
            GTAA.LOGGER.warn("Bottled Chaos: no route pages: {}", t.toString());
        }
        return out;
    }

    // ---------------------------------------------------------------- packaging

    public record Pack(MultiblockMachineDefinition machine, StructureCatalog.Structure structure, int profiles) {}

    public static final class PackCategory implements IRecipeCategory<Pack> {
        public static final RecipeType<Pack> TYPE = RecipeType.create(GTAA.MOD_ID, "bottled_chaos_packaging", Pack.class);
        static final int W = 170, H = 84;
        private final IDrawable icon, background;

        PackCategory(IGuiHelper gui) {
            icon = gui.createDrawableItemStack(GTAAItems.BOTTLED_CHAOS_MODULE.asStack());
            background = gui.createBlankDrawable(W, H);
        }

        @Override public RecipeType<Pack> getRecipeType() { return TYPE; }
        @Override public Component getTitle() { return Component.literal("Bottled Chaos Packaging"); }
        @Override public int getWidth() { return W; }
        @Override public int getHeight() { return H; }
        @Override public IDrawable getIcon() { return icon; }
        @Override @SuppressWarnings("removal") public IDrawable getBackground() { return background; }

        @Override
        public void setRecipe(IRecipeLayoutBuilder builder, Pack p, IFocusGroup focuses) {
            builder.addSlot(RecipeIngredientRole.INPUT, 1, 12).addItemStack(p.machine().asStack());
            builder.addSlot(RecipeIngredientRole.INPUT, 1, 32).addItemStack(GTAAItems.BOTTLED_CHAOS_MODULE.asStack());
            int i = 0;
            for (var e : p.structure().materials().entrySet()) {
                if (i >= 24) break;
                ItemStack stack = new ItemStack(e.getKey(), (int) Math.min(Integer.MAX_VALUE, e.getValue()));
                builder.addSlot(RecipeIngredientRole.INPUT, 24 + (i % 6) * 18, 12 + (i / 6) * 18).addItemStack(stack);
                i++;
            }
            ItemStack module = GTAAItems.BOTTLED_CHAOS_MODULE.asStack();
            List<ItemStack> mats = new ArrayList<>();
            List<Long> amounts = new ArrayList<>();
            p.structure().materials().forEach((item, n) -> { mats.add(new ItemStack(item)); amounts.add(n); });
            BottledChaosMachineModuleItem.pack(module, p.structure().machineKey(), p.structure().profile(), p.structure().heat(),
                    -1, 1, p.machine().asStack(), mats, amounts);
            builder.addSlot(RecipeIngredientRole.OUTPUT, W - 18, 32).addItemStack(module);
        }

        @Override
        public void draw(Pack p, IRecipeSlotsView slots, GuiGraphics g, double mouseX, double mouseY) {
            Font font = Minecraft.getInstance().font;
            String head = p.machine().asStack().getHoverName().getString();
            if (p.profiles() > 1) head += " (shape " + (p.structure().profile() + 1) + " of " + p.profiles() + ")";
            g.drawString(font, fit(font, head, W), 0, 0, 0xFF404040, false);
            g.drawString(font, "> one machine; N times the blocks for N", 0, H - 9, 0xFF606060, false);
        }

        @Override
        public ResourceLocation getRegistryName(Pack p) {
            return GTAA.id("bc_pack/" + p.machine().getId().getNamespace() + "/" + p.machine().getId().getPath() + "/" + p.structure().profile());
        }
    }

    public static List<Pack> packs() {
        List<Pack> out = new ArrayList<>();
        for (var def : GTRegistries.MACHINES.values()) {
            if (!(def instanceof MultiblockMachineDefinition m) || !StructureCatalog.isPackable(m)) continue;
            if (m == GTAABottledChaosMachines.BOTTLED_CHAOS) continue;
            try {
                List<StructureCatalog.Structure> all = StructureCatalog.profiles(m);
                for (int i = 0; i < Math.min(4, all.size()); i++) out.add(new Pack(m, all.get(i), all.size()));
            } catch (Throwable t) {
                GTAA.LOGGER.debug("Bottled Chaos: no packaging page for {}: {}", m.getId(), t.toString());
            }
        }
        return out;
    }

    /** what writing a route onto a frame costs */
    static String price(int index) {
        return Workspace.describe(Workspace.price(0, 1L << index));
    }
}

package com.omnicrox.gtaa.common.machine.multiblock.dsp;

import com.gregtechceu.gtceu.api.capability.recipe.IO;
import com.gregtechceu.gtceu.api.machine.IMachineBlockEntity;
import com.gregtechceu.gtceu.api.machine.TickableSubscription;
import com.gregtechceu.gtceu.api.machine.multiblock.WorkableElectricMultiblockMachine;
import com.gregtechceu.gtceu.api.machine.trait.NotifiableItemStackHandler;
import com.gregtechceu.gtceu.api.machine.trait.RecipeLogic;
import com.omnicrox.apexlib.multiblock.ApexHatches;
import com.omnicrox.apexlib.util.ApexFormat;
import com.omnicrox.gtaa.common.dsp.DspData;
import com.omnicrox.gtaa.common.dsp.DspLocation;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/**
 * Base of the Dyson Sphere Program machines (Twist Space Technology, GPL-3.0, by Nxer). They run their own logic, like
 * TST's, instead of GregTech's recipe logic, which only shows whether they are working. No maintenance.
 */
public abstract class DspMultiblockMachine extends WorkableElectricMultiblockMachine {

    protected static final com.lowdragmc.lowdraglib.syncdata.field.ManagedFieldHolder MANAGED_FIELD_HOLDER =
            new com.lowdragmc.lowdraglib.syncdata.field.ManagedFieldHolder(DspMultiblockMachine.class,
                    WorkableElectricMultiblockMachine.MANAGED_FIELD_HOLDER);

    private TickableSubscription tickSub;

    @Override
    public com.lowdragmc.lowdraglib.syncdata.field.ManagedFieldHolder getFieldHolder() {
        return MANAGED_FIELD_HOLDER;
    }

    public DspMultiblockMachine(IMachineBlockEntity holder, Object... args) {
        super(holder, args);
    }

    @Override
    protected RecipeLogic createRecipeLogic(Object... args) {
        return new RecipeLogic(this) {

            @Override
            public void serverTick() {}

            @Override
            public void findAndHandleRecipe() {}
        };
    }

    @Override
    public boolean beforeWorking(@Nullable com.gregtechceu.gtceu.api.recipe.GTRecipe recipe) {
        return false;
    }

    @Override
    public void onStructureFormed() {
        super.onStructureFormed();
        if (!isRemote()) tickSub = subscribeServerTick(tickSub, this::dspTick);
    }

    @Override
    public void onStructureInvalid() {
        super.onStructureInvalid();
        if (tickSub != null) {
            tickSub.unsubscribe();
            tickSub = null;
        }
        onStopped();
        setWorking(false);
    }

    @Override
    public void onUnload() {
        super.onUnload();
        onStopped();
    }

    protected abstract void dspTick();

    /** the structure broke or the controller unloaded */
    protected void onStopped() {}

    protected void setWorking(boolean working) {
        var logic = getRecipeLogic();
        var want = working ? RecipeLogic.Status.WORKING : RecipeLogic.Status.IDLE;
        if (logic.getStatus() != want) logic.setStatus(want);
    }

    protected boolean enabled() {
        return getRecipeLogic().isWorkingEnabled();
    }

    // ---------------- the sphere ----------------

    @Nullable
    protected DspData.Sphere sphere() {
        if (!(getLevel() instanceof ServerLevel level) || getOwnerUUID() == null) return null;
        return DspData.sphere(level.getServer(), getOwnerUUID(), DspLocation.of(level.dimension()).galaxy());
    }

    /** the controller GUI: the machine's own lines instead of GregTech's recipe lines (it runs no GT recipes) */
    @Override
    public void addDisplayText(List<Component> textList) {
        if (!isFormed()) {
            super.addDisplayText(textList);
            return;
        }
        boolean working = getRecipeLogic().getStatus() == RecipeLogic.Status.WORKING;
        textList.add(!enabled() ? Component.literal("Paused").withStyle(ChatFormatting.GOLD)
                : working ? Component.literal("Running").withStyle(ChatFormatting.GREEN)
                : Component.literal("Idle").withStyle(ChatFormatting.GRAY));
        addDspText(textList);
    }

    protected abstract void addDspText(List<Component> textList);

    protected void addSphereText(List<Component> textList) {
        if (getLevel() == null) return;
        DspLocation.Planet planet = DspLocation.of(getLevel().dimension());
        textList.add(Component.literal("Star system: " + planet.galaxy().displayName + " (×" + planet.galaxy().stellarCoefficient +
                "), planet: " + planet.displayName() + " (×" + planet.planetaryCoefficient() + ")").withStyle(ChatFormatting.GRAY));
        if (sphereSails < 0) {
            textList.add(Component.literal("This controller has no owner: break and place it yourself").withStyle(ChatFormatting.RED));
            return;
        }
        textList.add(Component.literal("Dyson Sphere: " + ApexFormat.num(sphereSails) + " Solar Sails, " +
                ApexFormat.num(sphereNodes) + " nodes").withStyle(ChatFormatting.GOLD));
        long room = DspData.SAILS_HELD_DEFAULT + DspData.SAILS_HELD_PER_NODE * sphereNodes - sphereSails;
        textList.add(room >= 0
                ? Component.literal("Room for " + ApexFormat.num(room) + " more sails").withStyle(ChatFormatting.GRAY)
                : Component.literal(ApexFormat.num(-room) + " sails can't be held and may be lost").withStyle(ChatFormatting.RED));
        textList.add(Component.literal("Power points: " + ApexFormat.num(sphereMaxPoints) + " (" + ApexFormat.num(sphereFreePoints) +
                " free)").withStyle(ChatFormatting.AQUA));
    }

    // synced copies of the sphere for the controller GUI (updated server side every second)
    @com.lowdragmc.lowdraglib.syncdata.annotation.DescSynced
    protected long sphereSails = -1, sphereNodes, sphereMaxPoints, sphereFreePoints;

    protected void syncSphere(@Nullable DspData.Sphere s, String self) {
        if (s == null) {
            sphereSails = -1;
            return;
        }
        sphereSails = s.sails();
        sphereNodes = s.nodes();
        sphereMaxPoints = s.maxPowerPoints();
        sphereFreePoints = s.freePowerPoints("");
    }

    // ---------------- items ----------------

    protected long count(Item item) {
        long n = 0;
        for (NotifiableItemStackHandler bus : ApexHatches.itemHandlers(this, IO.IN))
            for (int i = 0; i < bus.getSlots(); i++) {
                ItemStack s = bus.getStackInSlot(i);
                if (s.is(item)) n += s.getCount();
            }
        return n;
    }

    protected long take(Item item, long n) {
        long taken = 0;
        for (NotifiableItemStackHandler bus : ApexHatches.itemHandlers(this, IO.IN))
            for (int i = 0; i < bus.getSlots() && taken < n; i++) {
                ItemStack s = bus.getStackInSlot(i);
                if (!s.is(item)) continue;
                taken += bus.extractItemInternal(i, (int) Math.min(n - taken, s.getCount()), false).getCount();
            }
        return taken;
    }

    /** puts up to {@code n} of the item in the output buses; returns how many went in */
    protected long output(Item item, long n) {
        long put = 0;
        for (NotifiableItemStackHandler bus : ApexHatches.itemHandlers(this, IO.OUT))
            for (int i = 0; i < bus.getSlots() && put < n; i++) {
                int want = (int) Math.min(n - put, item.getMaxStackSize(item.getDefaultInstance()));
                ItemStack rest = bus.insertItemInternal(i, new ItemStack(item, want), false);
                put += want - rest.getCount();
            }
        return put;
    }
}

package com.omnicrox.gtaa.common.machine.multiblock.dsp;

import com.gregtechceu.gtceu.api.capability.IEnergyContainer;
import com.gregtechceu.gtceu.api.capability.recipe.EURecipeCapability;
import com.gregtechceu.gtceu.api.capability.recipe.IO;
import com.gregtechceu.gtceu.api.gui.GuiTextures;
import com.gregtechceu.gtceu.api.gui.fancy.ConfiguratorPanel;
import com.gregtechceu.gtceu.api.gui.fancy.IFancyConfigurator;
import com.gregtechceu.gtceu.api.gui.widget.IntInputWidget;
import com.gregtechceu.gtceu.api.gui.widget.SlotWidget;
import com.gregtechceu.gtceu.api.machine.IMachineBlockEntity;
import com.gregtechceu.gtceu.api.machine.feature.IMachineModifyDrops;
import com.gregtechceu.gtceu.api.machine.feature.multiblock.IMultiPart;
import com.gregtechceu.gtceu.api.misc.EnergyContainerList;
import com.gregtechceu.gtceu.api.transfer.item.CustomItemStackHandler;
import com.lowdragmc.lowdraglib.gui.texture.IGuiTexture;
import com.lowdragmc.lowdraglib.gui.texture.TextTexture;
import com.lowdragmc.lowdraglib.gui.widget.ButtonWidget;
import com.lowdragmc.lowdraglib.gui.widget.LabelWidget;
import com.lowdragmc.lowdraglib.gui.widget.Widget;
import com.lowdragmc.lowdraglib.gui.widget.WidgetGroup;
import com.lowdragmc.lowdraglib.syncdata.annotation.DescSynced;
import com.lowdragmc.lowdraglib.syncdata.annotation.Persisted;
import com.lowdragmc.lowdraglib.syncdata.field.ManagedFieldHolder;
import com.omnicrox.apexlib.compat.ApexWireless;
import com.omnicrox.apexlib.util.ApexFormat;
import com.omnicrox.gtaa.common.data.GTAAItems;
import com.omnicrox.gtaa.common.dsp.DspData;
import com.omnicrox.gtaa.common.dsp.DspLocation;
import com.omnicrox.gtaa.config.GTAACommonConfig;
import net.minecraft.ChatFormatting;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.math.BigInteger;
import java.util.ArrayList;
import java.util.List;

/**
 * Dyson Sphere Ray Receiving Station, ported from Twist Space Technology's TST_DSPReceiver (GPL-3.0, by Nxer).
 * <ul>
 * <li>Takes power points from the owner's Dyson Sphere of this star system: at most 1024 A of MAX, or n^2 x 2 times
 * that with n Astral Array Fabricators in the controller slot; a request limit (TST: an Integrated Circuit) caps it at
 * a share of the sphere</li>
 * <li>EU/t = power points x planet coefficient x star coefficient, x4 while a Gravitational Lens works (10 minutes
 * each, used up as soon as it is put in)</li>
 * <li>Mode EU: into Dynamo / Laser Source hatches if there are any (GTAA addition), else the wireless EU network;
 * mode Critical Photons: one Critical Photon per 2,147,483,647 EU</li>
 * </ul>
 */
public class DspReceiverMachine extends DspMultiblockMachine implements IMachineModifyDrops {

    protected static final ManagedFieldHolder MANAGED_FIELD_HOLDER = new ManagedFieldHolder(
            DspReceiverMachine.class, DspMultiblockMachine.MANAGED_FIELD_HOLDER);

    public static final long EU_PER_PHOTON = Integer.MAX_VALUE;
    public static final double LENS_MULTIPLIER = 4.0;
    public static final int LENS_SECONDS = 600;
    public static final int CYCLE = 128;
    private static final BigInteger PHOTON = BigInteger.valueOf(EU_PER_PHOTON);
    private static final BigInteger LONG_MAX = BigInteger.valueOf(Long.MAX_VALUE);

    /** 0 = EU, 1 = Critical Photons */
    @Persisted @DescSynced private int mode;
    @Persisted @DescSynced private int requestPercent = 100;
    @Persisted @DescSynced private long lensTicks;
    @Persisted private String bank = "0";
    @Persisted private long pendingPhotons;
    @DescSynced private long usedPoints;
    @DescSynced private long tickEU;
    @DescSynced private long sentLastCycle;
    @DescSynced private String problem = "";
    @DescSynced private boolean dynamoPresent;

    @Persisted
    private final CustomItemStackHandler controllerSlot = new CustomItemStackHandler(1);

    private BigInteger bankValue;
    private IEnergyContainer dynamos = new EnergyContainerList(new ArrayList<>());

    public DspReceiverMachine(IMachineBlockEntity holder, Object... args) {
        super(holder, args);
        controllerSlot.setFilter(s -> s.is(astralArrayFabricator()));
    }

    @Override
    public ManagedFieldHolder getFieldHolder() {
        return MANAGED_FIELD_HOLDER;
    }

    private static Item astralArrayFabricator() {
        Item i = BuiltInRegistries.ITEM.get(new ResourceLocation("gtna", "astral_array_fabricator"));
        return i == Items.AIR ? Items.BARRIER : i;
    }

    private String receiverId() {
        return getLevel().dimension().location() + "@" + getPos().asLong();
    }

    @Override
    public void onStructureFormed() {
        super.onStructureFormed();
        List<IEnergyContainer> list = new ArrayList<>();
        for (IMultiPart part : getParts())
            for (var handler : part.getRecipeHandlers())
                if (handler.getHandlerIO() == IO.OUT)
                    for (var h : handler.getCapability(EURecipeCapability.CAP))
                        if (h instanceof IEnergyContainer c) list.add(c);
        dynamos = new EnergyContainerList(list);
        dynamoPresent = hasDynamos();
    }

    @Override
    protected void onStopped() {
        if (getLevel() != null && !isRemote()) {
            DspData.Sphere s = sphere();
            if (s != null) DspData.release(s, receiverId());
        }
        usedPoints = 0;
        tickEU = 0;
    }

    private boolean hasDynamos() {
        return dynamos.getEnergyCapacity() > 0;
    }

    public int astralArrays() {
        ItemStack s = controllerSlot.getStackInSlot(0);
        return s.is(astralArrayFabricator()) ? s.getCount() : 0;
    }

    public long pointLimit(DspData.Sphere s) {
        int n = astralArrays();
        long cap = GTAACommonConfig.DSP_MAX_POINTS_PER_RECEIVER.get();
        if (n > 0) {
            long mult = 2L * n * n;
            cap = cap > Long.MAX_VALUE / mult ? Long.MAX_VALUE : cap * mult;
        }
        long share = (long) (s.maxPowerPoints() * (Math.max(0, Math.min(100, requestPercent)) / 100.0));
        return Math.min(cap, share);
    }

    private double coefficient() {
        return DspLocation.coefficient(getLevel().dimension());
    }

    private BigInteger bank() {
        if (bankValue == null) {
            try {
                bankValue = new BigInteger(bank);
            } catch (NumberFormatException e) {
                bankValue = BigInteger.ZERO;
            }
        }
        return bankValue;
    }

    private void setBank(BigInteger v) {
        bankValue = v;
        bank = v.toString();
    }

    @Override
    protected void dspTick() {
        if (lensTicks > 0) lensTicks--;
        long t = getOffsetTimer();
        if (t % CYCLE == 0) cycle();
        if (usedPoints <= 0 || !enabled()) {
            setWorking(false);
            return;
        }
        double lens = lensTicks > 0 ? LENS_MULTIPLIER : 1.0;
        double raw = coefficient() * lens * usedPoints;
        tickEU = raw >= Long.MAX_VALUE ? Long.MAX_VALUE : (long) raw;
        setWorking(true);
        if (mode == 0 && hasDynamos()) {
            dynamos.changeEnergy(tickEU);
            return;
        }
        setBank(bank().add(BigInteger.valueOf(tickEU)));
    }

    private void cycle() {
        long lenses = count(GTAAItems.GRAVITATIONAL_LENS.get());
        if (lenses > 0) lensTicks += 20L * LENS_SECONDS * take(GTAAItems.GRAVITATIONAL_LENS.get(), lenses);

        DspData.Sphere s = sphere();
        if (s == null) {
            problem = "This controller has no owner: break and place it yourself";
            usedPoints = 0;
            return;
        }
        if (enabled()) {
            usedPoints = DspData.reserve(s, receiverId(), pointLimit(s));
            problem = usedPoints > 0 ? "" : s.maxPowerPoints() > 0 ? "Every power point of the sphere is taken" :
                    "The Dyson Sphere has no power points: launch Solar Sails";
        } else {
            DspData.release(s, receiverId());
            usedPoints = 0;
        }
        syncSphere(s, receiverId());

        if (pendingPhotons > 0) pendingPhotons -= output(GTAAItems.CRITICAL_PHOTON.get(), pendingPhotons);
        BigInteger b = bank();
        if (b.signum() <= 0) {
            sentLastCycle = 0;
            return;
        }
        if (mode == 0) {
            if (!ApexWireless.isAvailable()) {
                problem = "No wireless EU network (GTM Things) and no Dynamo hatch: switch to Critical Photon mode";
                return;
            }
            long send = b.min(LONG_MAX).longValue();
            ApexWireless.addEU(getOwnerUUID(), send, this, true);
            sentLastCycle = send;
            setBank(b.subtract(BigInteger.valueOf(send)));
        } else {
            BigInteger[] qr = b.divideAndRemainder(PHOTON);
            long photons = qr[0].min(LONG_MAX).longValue();
            pendingPhotons = DspData.saturatedAdd(pendingPhotons, photons);
            setBank(b.subtract(BigInteger.valueOf(photons).multiply(PHOTON)));
            sentLastCycle = photons;
            pendingPhotons -= output(GTAAItems.CRITICAL_PHOTON.get(), pendingPhotons);
        }
    }

    /** dev test only */
    public void debugSetMode(int mode) {
        this.mode = mode;
    }

    @Override
    public void onDrops(List<ItemStack> drops) {
        ItemStack s = controllerSlot.getStackInSlot(0);
        if (!s.isEmpty()) drops.add(s.copy());
        controllerSlot.setStackInSlot(0, ItemStack.EMPTY);
    }

    @Override
    public void attachConfigurators(ConfiguratorPanel panel) {
        super.attachConfigurators(panel);
        panel.attachConfigurators(new IFancyConfigurator() {

            @Override
            public Component getTitle() {
                return Component.literal("Ray Receiving");
            }

            @Override
            public IGuiTexture getIcon() {
                return GuiTextures.BUTTON_POWER;
            }

            @Override
            public Widget createConfigurator() {
                WidgetGroup g = new WidgetGroup(0, 0, 170, 96);
                g.addWidget(new ButtonWidget(4, 4, 162, 18,
                        new TextTexture("").setSupplier(() -> mode == 0 ? "Mode: EU" : "Mode: Critical Photons"),
                        cd -> { if (!cd.isRemote) mode = 1 - mode; }));
                g.addWidget(new LabelWidget(4, 28, "Request limit (% of the sphere):"));
                g.addWidget(new IntInputWidget(4, 40, 162, 18, () -> requestPercent,
                        v -> requestPercent = Math.max(0, Math.min(100, v))).setMin(0).setMax(100));
                g.addWidget(new LabelWidget(4, 66, "Astral Array Fabricators:"));
                g.addWidget(new SlotWidget(controllerSlot, 0, 140, 62, true, true).setBackgroundTexture(GuiTextures.SLOT));
                g.addWidget(new LabelWidget(4, 80, () -> "Limit x" + Math.max(1, 2L * astralArrays() * astralArrays())));
                return g;
            }
        });
    }

    @Override
    protected void addDspText(List<Component> textList) {
        textList.add(Component.literal("Mode: " + (mode == 0 ? (dynamoPresent ? "EU to hatches" : "EU to the wireless network") :
                "Critical Photons")).withStyle(ChatFormatting.GRAY));
        textList.add(Component.literal("Power points used: " + ApexFormat.num(usedPoints)).withStyle(ChatFormatting.AQUA));
        textList.add(Component.literal("Output: " + ApexFormat.num(tickEU) + " EU/t").withStyle(ChatFormatting.GREEN));
        if (lensTicks > 0)
            textList.add(Component.literal("Gravitational Lens: x" + (int) LENS_MULTIPLIER + ", " + ApexFormat.num(lensTicks / 20) + " s left")
                    .withStyle(ChatFormatting.LIGHT_PURPLE));
        if (mode == 1 && sentLastCycle > 0)
            textList.add(Component.literal("Critical Photons last cycle: " + ApexFormat.num(sentLastCycle)).withStyle(ChatFormatting.GRAY));
        addSphereText(textList);
        if (!problem.isEmpty()) textList.add(Component.literal(problem).withStyle(ChatFormatting.RED));
    }
}

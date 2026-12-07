package com.omnicrox.gtaa.common.machine.multiblock;

import com.gregtechceu.gtceu.api.GTValues;
import com.gregtechceu.gtceu.api.capability.recipe.IO;
import com.gregtechceu.gtceu.api.machine.IMachineBlockEntity;
import com.gregtechceu.gtceu.api.machine.feature.multiblock.IMultiPart;
import com.gregtechceu.gtceu.api.pattern.BlockPattern;
import com.lowdragmc.lowdraglib.gui.util.ClickData;
import com.lowdragmc.lowdraglib.gui.widget.ComponentPanelWidget;
import com.lowdragmc.lowdraglib.syncdata.annotation.DescSynced;
import com.lowdragmc.lowdraglib.syncdata.annotation.Persisted;
import com.lowdragmc.lowdraglib.syncdata.field.ManagedFieldHolder;
import com.omnicrox.gtaa.common.beamline.BeamInformation;
import com.omnicrox.gtaa.common.beamline.Particle;
import com.omnicrox.gtaa.common.beamline.ParticleSet;
import com.omnicrox.gtaa.common.data.GTAABeamlineMachines;
import com.omnicrox.gtaa.common.data.GTAABlocks;
import com.omnicrox.gtaa.common.machine.part.AdvancedBeamOutputHatchPartMachine;
import com.omnicrox.gtaa.common.machine.part.BeamHatchPartMachine;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.ArrayList;
import java.util.List;

/**
 * Large Hadron Collider. Ported from GT New Horizons ({@code MTELargeHadronCollider}, GT5-Unofficial, LGPL-3.0): the
 * same ring, modules, constants and formulas.
 * <p>
 * Accelerator mode: the first beam that arrives is taken into the ring. Each second is one cycle. While the beam is
 * below the target energy a cycle adds energy (the power drawn x 20 ticks x 0.1 eV per EU, for one particle); above it,
 * a cycle multiplies the amount by 1.3 (past 15,000: only by a power of the gain). A cycle costs
 * 1 A UV x amount x (cycle number)^2 each tick. After the set number of cycles the machine turns to collider mode.
 * <p>
 * Collider mode: the beam is split and collided with itself at twice its energy. Every filtered output hatch of every
 * module rolls one particle among those its module's force can make and whose rest mass the collision energy reaches
 * (massless ones need 0.5 MeV), by the original's weights, and sends it out at the beam's amount if its switch is on.
 * <p>
 * The input beam must stay the same all through a run; a change, a power cut or switching the machine off loses the run.
 */
public class LargeHadronColliderMachine extends BeamlineMachine {

    protected static final ManagedFieldHolder MANAGED_FIELD_HOLDER = new ManagedFieldHolder(
            LargeHadronColliderMachine.class, BeamlineMachine.MANAGED_FIELD_HOLDER);

    public static final int MODE_ACCELERATOR = 0, MODE_COLLIDER = 1;
    public static final int BOOST_NONE = 0, BOOST_QGP = 1, BOOST_MAGMATTER = 2;
    public static final int EM = 1, WEAK = 2, STRONG = 4, GRAV = 8;

    public static final float MAXIMUM_PARTICLE_ENERGY_keV = 1_000_000_000;   // 2 TeV collision energy at most
    public static final double keV_EU_RATIO = 0.1 / 1000;                    // 1 EU = 0.1 eV
    public static final float RATE_SCALE_FACTOR = 1.3F;
    public static final int RATE_NERF_CUTOFF = 15000;
    public static final float RATE_NERF_POWER = 0.5F, RATE_NERF_POWER_QGP = 0.7F, RATE_NERF_POWER_MAGMATTER = 0.9F;
    public static final int POWER_TIER = GTValues.UV;
    public static final int COLLISION_ENERGY_MULTIPLIER = 2;
    public static final float MASSLESS_PARTICLE_THRESHOLD = 0.5F;
    public static final int CYCLE_TICKS = 20;

    private static final int NO_INPUT_CHANGE = 10, INTERRUPTED = 11, NO_BOOSTER = 12, ONE_HATCH = 13;

    /** which modules are built: bits EM, WEAK, STRONG, GRAV */
    @Persisted @DescSynced private int modules;
    @Persisted @DescSynced private int mode = MODE_ACCELERATOR;
    @Persisted @DescSynced private int boostMode = BOOST_NONE;
    @Persisted @DescSynced private int boostActive = BOOST_NONE;
    @Persisted @DescSynced private double targetEnergyEV = 1_000_000_000;
    @Persisted @DescSynced private int targetCycles = 10;
    @Persisted @DescSynced private int cycleCounter;
    // the beam in the ring
    @Persisted @DescSynced private boolean hasBeam;
    @Persisted @DescSynced private float ringEnergy;
    @Persisted @DescSynced private int ringRate;
    @Persisted @DescSynced private int ringParticle;
    @Persisted @DescSynced private float ringFocus;
    // the beam the run began with: the input must keep matching it
    @Persisted @DescSynced private float initialEnergy;
    @Persisted @DescSynced private int initialRate;
    @Persisted @DescSynced private int initialParticle;
    @Persisted @DescSynced private float initialFocus;
    @Persisted @DescSynced private String lastOutputs = "";
    /** what the last accelerator cycle cost each tick: the collider keeps drawing it */
    @Persisted private long ringCost;

    public LargeHadronColliderMachine(IMachineBlockEntity holder, Object... args) {
        super(holder, args);
    }

    @Override
    public ManagedFieldHolder getFieldHolder() {
        return MANAGED_FIELD_HOLDER;
    }

    // ---- structure: the ring, plus whichever of the four modules are built
    @Override
    public BlockPattern getPattern() {
        return GTAABeamlineMachines.lhcPattern(modules);
    }

    @Override
    public boolean checkPattern() {
        // the usual case first: nothing changed
        if (getPattern().checkPatternAt(getMultiblockState(), false)) return true;
        return probeModules();
    }

    /** finds which modules stand, leaves the match state on that layout; false when the ring itself is not complete */
    /** how long the last look for new modules took, for the performance check in BeamlineTest */
    public long lastProbeMicros;

    private boolean probeModules() {
        int known = modules;
        modules = 0;
        if (!getPattern().checkPatternAt(getMultiblockState(), false)) { modules = known; return false; }
        int found = 0;
        for (int bit = EM; bit <= GRAV; bit <<= 1) {
            modules = found | bit;
            if (getPattern().checkPatternAt(getMultiblockState(), false)) found |= bit;
        }
        modules = found;
        return getPattern().checkPatternAt(getMultiblockState(), false);
    }

    /**
     * A module built after the ring formed lies where the ring's own pattern checks nothing, so nothing tells the
     * controller about it. While a module is missing the controller therefore looks again every ten seconds.
     */
    private void lookForNewModules() {
        if (modules == 15 || isRemote() || probing) return;
        if (!(getLevel() instanceof net.minecraft.server.level.ServerLevel level)) return;
        if (!ASYNC_OK) { lookForNewModulesNow(); return; }
        probing = true;
        final int known = modules;
        // Six passes over a 115 x 16 x 125 pattern took 0.6 s when measured: far too long for the server thread.
        // GregTech checks every multiblock off the server thread under the pattern lock; this does the same.
        PROBE.execute(() -> {
            long t0 = System.nanoTime();
            int found = -2;
            getPatternLock().lock();
            try {
                found = probeMask();
            } catch (Throwable t) {
                com.omnicrox.gtaa.GTAA.LOGGER.debug("collider module probe failed: {}", t.toString());
            } finally {
                getPatternLock().unlock();
            }
            lastProbeMicros = (System.nanoTime() - t0) / 1000;
            final int result = found;
            level.getServer().execute(() -> {
                probing = false;
                if (isInValid() || result == -2 || modules != known) return;   // removed, failed, or changed meanwhile
                if (result < 0) { onStructureInvalid(); return; }
                if (result != known) {
                    modules = result;
                    onStructureFormed();   // takes the new hatches in, as GTCEu does after a block change
                }
            });
        });
    }

    /** the old way, on the server thread: only when the off-thread way is not available */
    private void lookForNewModulesNow() {
        int before = modules;
        boolean ok;
        getPatternLock().lock();
        try {
            ok = probeModules();
        } finally {
            getPatternLock().unlock();
        }
        if (!ok) { onStructureInvalid(); return; }
        if (modules != before) onStructureFormed();
    }

    /**
     * GregTech lets its own pattern-checking thread read block entities off the server thread by marking that thread
     * (the private thread-local {@code MultiblockWorldSavedData.IN_SERVICE}, see {@code isThreadService()}); without
     * the mark every hatch and the controller read as missing. The probe thread carries the same mark. If GregTech
     * changes that field, {@link #ASYNC_OK} goes false and the probe runs on the server thread as it used to.
     */
    private static final boolean ASYNC_OK;
    private static final ThreadLocal<Boolean> IN_SERVICE;

    static {
        ThreadLocal<Boolean> mark = null;
        try {
            var f = com.gregtechceu.gtceu.api.pattern.MultiblockWorldSavedData.class.getDeclaredField("IN_SERVICE");
            f.setAccessible(true);
            @SuppressWarnings("unchecked") ThreadLocal<Boolean> tl = (ThreadLocal<Boolean>) f.get(null);
            mark = tl;
        } catch (Throwable t) {
            com.omnicrox.gtaa.GTAA.LOGGER.warn("Collider module probe stays on the server thread: {}", t.toString());
        }
        IN_SERVICE = mark;
        ASYNC_OK = mark != null;
    }

    private static final java.util.concurrent.ExecutorService PROBE = java.util.concurrent.Executors.newSingleThreadExecutor(r -> {
        Thread t = new Thread(() -> {
            if (IN_SERVICE != null) IN_SERVICE.set(true);
            r.run();
        }, "GTAA collider module probe");
        t.setDaemon(true);
        return t;
    });
    private volatile boolean probing;

    /**
     * Which modules stand, without touching {@link #modules}: -1 when the ring itself is not complete. Leaves the match
     * state on the layout it returns. Call with the pattern lock held.
     */
    private int probeMask() {
        var state = getMultiblockState();
        if (!GTAABeamlineMachines.lhcPattern(0).checkPatternAt(state, false)) return -1;
        int found = 0;
        for (int bit = EM; bit <= GRAV; bit <<= 1)
            if (GTAABeamlineMachines.lhcPattern(found | bit).checkPatternAt(state, false)) found |= bit;
        return GTAABeamlineMachines.lhcPattern(found).checkPatternAt(state, false) ? found : -1;
    }

    @Override
    public void onStructureFormed() {
        super.onStructureFormed();
        if (isRemote()) return;
        for (IMultiPart part : getParts())
            if (part instanceof AdvancedBeamOutputHatchPartMachine hatch) {
                ParticleSet set = moduleOf(hatch.getPos());
                if (set != null) hatch.setInitialParticles(set);
            }
    }

    /** which module a hatch sits in: the module whose own casing is most common around it */
    private ParticleSet moduleOf(BlockPos pos) {
        Block[] casings = { GTAABlocks.CMS_CASING.get(), GTAABlocks.ATLAS_CASING.get(), GTAABlocks.ALICE_CASING.get(), GTAABlocks.LHCB_CASING.get() };
        ParticleSet[] sets = { ParticleSet.EM, ParticleSet.WEAK, ParticleSet.STRONG, ParticleSet.GRAVITY };
        int[] count = new int[4];
        for (BlockPos p : BlockPos.betweenClosed(pos.offset(-8, -8, -8), pos.offset(8, 8, 8))) {
            Block b = getLevel().getBlockState(p).getBlock();
            for (int i = 0; i < 4; i++) if (b == casings[i]) count[i]++;
        }
        int best = -1;
        for (int i = 0; i < 4; i++) if (count[i] > 0 && (best < 0 || count[i] > count[best])) best = i;
        return best < 0 ? null : sets[best];
    }

    @Override
    public void onStructureInvalid() {
        super.onStructureInvalid();
        resetRun(IDLE);
    }

    // ---- the original formulas
    public static long perCyclePowerCost(int rate, int cycleIndex) {
        // the counter starts at 0, so +1: the first cycle costs 1 A of UV per particle
        return (long) (GTValues.V[POWER_TIER] * Math.pow(cycleIndex + 1, 2) * rate);
    }

    public static double perCycleEnergyGainKeV(int cycleIndex, int progressTime) {
        return perCyclePowerCost(1, cycleIndex) * progressTime * keV_EU_RATIO;
    }

    public static float rateNerfPowerForBoost(int boostMode) {
        return switch (boostMode) {
            case BOOST_QGP -> RATE_NERF_POWER_QGP;
            case BOOST_MAGMATTER -> RATE_NERF_POWER_MAGMATTER;
            default -> RATE_NERF_POWER;
        };
    }

    /** energy (keV), amount and EU/t after this many cycles */
    public static double[] simulateAccelerator(double inputEnergyKeV, int inputRate, double targetEnergyKeV, int numCycles,
                                               int progressTime, int boostMode) {
        if (numCycles < 0) numCycles = 0;
        if (inputRate < 1) inputRate = 1;
        float nerfPower = rateNerfPowerForBoost(boostMode);
        double outEnergy = (boostMode == BOOST_NONE) ? inputEnergyKeV : MAXIMUM_PARTICLE_ENERGY_keV;
        int outRate = inputRate;
        long eut = 0;
        for (int c = 0; c < numCycles; c++) {
            if (outEnergy < targetEnergyKeV) {
                outEnergy += perCycleEnergyGainKeV(c, progressTime);
                if (outEnergy >= MAXIMUM_PARTICLE_ENERGY_keV) outEnergy = MAXIMUM_PARTICLE_ENERGY_keV;
            } else if (outRate < RATE_NERF_CUTOFF) {
                outRate = (int) Math.ceil(outRate * RATE_SCALE_FACTOR);
            } else {
                outRate = outRate + (int) Math.ceil(Math.pow(outRate * (RATE_SCALE_FACTOR - 1), nerfPower));
            }
            eut = perCyclePowerCost(outRate, c + 1);
        }
        return new double[] { outEnergy, outRate, eut };
    }

    /** the chance that a module's hatch rolls this particle at this collision energy */
    public static double particleProbability(Particle target, ParticleSet module, double collisionEnergyKeV) {
        if (!module.particles.contains(target)) return 0.0;
        double collisionEnergyMeV = collisionEnergyKeV / 1000.0;   // rest masses are in MeV
        if (collisionEnergyMeV < Math.max(target.getMass(), MASSLESS_PARTICLE_THRESHOLD)) return 0.0;
        double targetWeight = target.getLHCWeight();
        if (targetWeight <= 0) return 0.0;
        double total = 0.0;
        for (Particle p : module.particles) {
            if (collisionEnergyMeV < Math.max(p.getMass(), MASSLESS_PARTICLE_THRESHOLD)) continue;
            if (p.getLHCWeight() > 0) total += p.getLHCWeight();
        }
        return total <= 0.0 ? 0.0 : targetWeight / total;
    }

    /** rolls a particle for one hatch; null: nothing can be made at this energy */
    private Particle roll(float collisionEnergyKeV, AdvancedBeamOutputHatchPartMachine hatch) {
        double collisionEnergyMeV = collisionEnergyKeV / 1000;
        List<Particle> pool = hatch.allowedParticles();
        double[] cumulative = new double[pool.size()];
        double total = 0.0;
        for (int i = 0; i < pool.size(); i++) {
            Particle p = pool.get(i);
            double w = collisionEnergyMeV < Math.max(p.getMass(), MASSLESS_PARTICLE_THRESHOLD) ? 0.0 : p.getLHCWeight();
            total += Math.max(0, w);
            cumulative[i] = total;
        }
        if (total <= 0.0) return null;
        double r = getLevel().random.nextFloat() * total;
        for (int i = 0; i < cumulative.length; i++) if (r < cumulative[i]) return pool.get(i);
        return pool.get(pool.size() - 1);
    }

    private BeamInformation accelerate(BeamInformation beam) {
        float energy = beam.energy();
        int rate = beam.rate();
        if (energy < targetEnergyEV / 1000) {   // the target is kept in eV, beam energies in keV
            energy += (float) perCycleEnergyGainKeV(cycleCounter, CYCLE_TICKS);
            if (energy >= MAXIMUM_PARTICLE_ENERGY_keV) energy = MAXIMUM_PARTICLE_ENERGY_keV;
        } else if (rate < RATE_NERF_CUTOFF) {
            rate = (int) Math.ceil(rate * RATE_SCALE_FACTOR);
        } else {
            rate = rate + (int) Math.ceil(Math.pow(rate * (RATE_SCALE_FACTOR - 1), rateNerfPowerForBoost(boostActive)));
        }
        return new BeamInformation(energy, rate, beam.particle(), beam.focus());
    }

    // ---- booster fluids
    public static Fluid boostFluid(int boostMode) {
        String[] ids = boostMode == BOOST_QGP ? new String[] { "gtna:quark_gluon_plasma", "gtapexadditions:quark_gluon_plasma" }
                : boostMode == BOOST_MAGMATTER ? new String[] { "gtna:magmatter", "gtna:molten_magmatter" } : new String[0];
        for (String id : ids) {
            Fluid f = ForgeRegistries.FLUIDS.getValue(new ResourceLocation(id));
            if (f != null && f != Fluids.EMPTY) return f;
        }
        return null;
    }

    /** one litre of booster per particle each cycle */
    private boolean consumeBoostFluid(int rate) {
        Fluid f = boostFluid(boostActive);
        if (f == null) return false;
        var fluids = AntimatterMachineHelper.inputFluids(this);
        if (AntimatterMachineHelper.amountOf(fluids, f) < rate) return false;
        AntimatterMachineHelper.deplete(fluids, f, rate);
        return true;
    }

    // ---- running
    private BeamInformation ring() {
        return hasBeam ? new BeamInformation(ringEnergy, ringRate, Particle.byId(ringParticle), ringFocus) : BeamInformation.NONE;
    }

    private void setRing(BeamInformation beam) {
        hasBeam = true;
        ringEnergy = beam.energy(); ringRate = beam.rate(); ringParticle = beam.particle().getId(); ringFocus = beam.focus();
    }

    private void resetRun(int why) {
        hasBeam = false;
        cycleCounter = 0;
        mode = MODE_ACCELERATOR;
        boostActive = BOOST_NONE;
        ringCost = 0;
        lastOutputs = "";
        clear(why);
    }

    private boolean sameAsInitial(BeamInformation in) {
        return in.energy() == initialEnergy && in.rate() == initialRate && in.particle().getId() == initialParticle && in.focus() == initialFocus;
    }

    @Override
    protected void clear(int why) {
        // a power cut (the base class calls this) loses the run, as stopping the original does
        if (why == NO_POWER && hasBeam) { resetRun(INTERRUPTED); return; }
        super.clear(why);
    }

    @Override
    public void setWorkingEnabled(boolean enabled) {
        super.setWorkingEnabled(enabled);
        if (!enabled && !isRemote()) resetRun(IDLE);
    }

    @Override
    protected void cycle() {
        if (getOffsetTimer() % 200 == 0 && !hasBeam) lookForNewModules();
        BeamHatchPartMachine inHatch = beamHatch(IO.IN);
        BeamInformation in = inHatch == null ? BeamInformation.NONE : inHatch.takeBeam();
        if (in.isEmpty()) {   // nothing arriving: wait, the ring keeps what it has
            drain = 0; outRate = 0; status = hasBeam ? NO_INPUT_CHANGE : IDLE;
            return;
        }
        if (energyHatches().size() != 1) { resetRun(ONE_HATCH); return; }

        if (mode == MODE_ACCELERATOR) {
            if (!hasBeam) {
                initialEnergy = in.energy(); initialRate = in.rate(); initialParticle = in.particle().getId(); initialFocus = in.focus();
                cycleCounter = 0;
                boostActive = boostMode;   // locked for this run
                getLevel().playSound(null, getPos(), com.omnicrox.gtaa.common.data.GTAASounds.LHC_SPIN_UP.get(),
                        net.minecraft.sounds.SoundSource.BLOCKS, 1.0F, 1.0F);
                if (boostActive == BOOST_NONE) setRing(in);
                else {
                    if (!consumeBoostFluid(in.rate())) { resetRun(NO_BOOSTER); return; }
                    setRing(new BeamInformation(MAXIMUM_PARTICLE_ENERGY_keV, in.rate(), in.particle(), in.focus()));
                }
            } else {
                if (!ring().particle().canAccelerate()) { resetRun(NO_CHARGE); return; }
                if (!sameAsInitial(in)) { resetRun(INTERRUPTED); return; }
                if (boostActive != BOOST_NONE && !consumeBoostFluid(ringRate)) { resetRun(NO_BOOSTER); return; }
                if (cycleCounter < targetCycles) {
                    setRing(accelerate(ring()));
                    cycleCounter++;
                } else mode = MODE_COLLIDER;
            }
            long cost = perCyclePowerCost(ringRate, cycleCounter);
            // the power is checked every tick as it is drawn (BeamlineMachine): a cut loses the run
            drain = cost;
            ringCost = cost;
            outEnergy = ringEnergy; outRate = ringRate; outFocus = ringFocus; outParticle = ringParticle;
            status = RUNNING;
            return;
        }

        // collider
        if (!hasBeam || ringEnergy == 0) { clear(IDLE); return; }
        if (!sameAsInitial(in)) { resetRun(INTERRUPTED); return; }
        if (!ring().particle().canAccelerate()) { resetRun(NO_CHARGE); return; }
        if (boostActive != BOOST_NONE && !consumeBoostFluid(ringRate)) { resetRun(NO_BOOSTER); return; }
        if (ringRate <= 0) { resetRun(IDLE); return; }
        // the ring keeps drawing what its last cycle cost
        drain = ringCost;
        outEnergy = ringEnergy * COLLISION_ENERGY_MULTIPLIER;   // the collision energy
        outRate = ringRate;
        outFocus = ringFocus;
        status = RUNNING;
        StringBuilder made = new StringBuilder();
        for (IMultiPart part : getParts())
            if (part instanceof AdvancedBeamOutputHatchPartMachine hatch) {
                Particle rolled = roll(outEnergy, hatch);
                if (rolled == null || !hatch.accepts(rolled)) continue;   // a switched-off particle is lost
                hatch.setBeam(new BeamInformation(outEnergy, outRate, rolled, outFocus));
                made.append(made.length() == 0 ? "" : ", ").append(rolled.getShortName());
            }
        lastOutputs = made.toString();
    }

    // ---- settings
    public void setTargetCycles(int cycles) { targetCycles = Math.max(0, Math.min(1000, cycles)); }

    public void setTargetEnergyEV(double eV) { targetEnergyEV = Math.max(1, Math.min(MAXIMUM_PARTICLE_ENERGY_keV * 1000.0, eV)); }

    public void setBoostMode(int boost) { boostMode = Math.max(BOOST_NONE, Math.min(BOOST_MAGMATTER, boost)); }

    public int getModules() { return modules; }

    @Override
    public void handleDisplayClick(String data, ClickData click) {
        if (click.isRemote) return;
        switch (data) {
            case "cycles-10" -> setTargetCycles(targetCycles - 10);
            case "cycles-1" -> setTargetCycles(targetCycles - 1);
            case "cycles+1" -> setTargetCycles(targetCycles + 1);
            case "cycles+10" -> setTargetCycles(targetCycles + 10);
            case "energy/10" -> setTargetEnergyEV(targetEnergyEV / 10);
            case "energy/2" -> setTargetEnergyEV(targetEnergyEV / 2);
            case "energy*2" -> setTargetEnergyEV(targetEnergyEV * 2);
            case "energy*10" -> setTargetEnergyEV(targetEnergyEV * 10);
            case "boost" -> setBoostMode((boostMode + 1) % 3);
            case "mode" -> { if (hasBeam) mode = mode == MODE_ACCELERATOR ? MODE_COLLIDER : MODE_ACCELERATOR; }
            case "reset" -> resetRun(IDLE);
            default -> super.handleDisplayClick(data, click);
        }
    }

    public static String eV(double eV) {
        String[] units = { "eV", "keV", "MeV", "GeV", "TeV" };
        int u = 0;
        while (eV >= 1000 && u < units.length - 1) { eV /= 1000; u++; }
        return (eV == Math.rint(eV) ? String.format("%,.0f", eV) : String.format("%,.2f", eV)) + " " + units[u];
    }

    private static MutableComponent button(String label, String data) {
        return ComponentPanelWidget.withButton(Component.literal(label), data).copy();
    }

    private static String boostName(int boost) {
        return boost == BOOST_QGP ? "Quark-Gluon Plasma" : boost == BOOST_MAGMATTER ? "Molten Magmatter" : "none";
    }

    @Override
    public void addDisplayText(List<Component> text) {
        if (!isFormed()) { super.addDisplayText(text); return; }
        List<String> names = new ArrayList<>();
        if ((modules & EM) != 0) names.add("CMS");
        if ((modules & WEAK) != 0) names.add("ATLAS");
        if ((modules & STRONG) != 0) names.add("ALICE");
        if ((modules & GRAV) != 0) names.add("LHCb");
        text.add(Component.literal("§7Modules: §e" + (names.isEmpty() ? "none" : String.join(", ", names))));
        text.add(Component.literal("§7Mode: " + (mode == MODE_COLLIDER ? "§dCollider" : "§bAccelerator") + " ")
                .append(button("§e[switch]", "mode")).append(" ").append(button("§c[dump beam]", "reset")));
        text.add(Component.literal("§7Target energy: §a" + eV(targetEnergyEV) + " ")
                .append(button("§c[/10]", "energy/10")).append(" ").append(button("§c[/2]", "energy/2")).append(" ")
                .append(button("§a[x2]", "energy*2")).append(" ").append(button("§a[x10]", "energy*10")));
        text.add(Component.literal("§7Cycles: §e" + targetCycles + " ")
                .append(button("§c[-10]", "cycles-10")).append(" ").append(button("§c[-1]", "cycles-1")).append(" ")
                .append(button("§a[+1]", "cycles+1")).append(" ").append(button("§a[+10]", "cycles+10")));
        text.add(Component.literal("§7Booster: §e" + boostName(boostMode) + " ").append(button("§e[change]", "boost")));
        if (boostMode != BOOST_NONE && boostFluid(boostMode) == null) text.add(Component.literal("§cThat booster fluid does not exist in this pack"));

        if (hasBeam) {
            Particle p = Particle.byId(ringParticle);
            text.add(Component.literal("§7In the ring: §6").append(Component.translatable(p.translationKey()))
                    .append(Component.literal(" §7" + p.getShortName() + ", cycle §e" + cycleCounter + "§7/" + targetCycles)));
            text.add(Component.literal("§7Energy: §a" + eV(ringEnergy * 1000.0) + "§7   Amount: §b" + String.format("%,d", ringRate)));
            text.add(Component.literal("§7Power: §e" + String.format("%,d", drain) + " EU/t"));
            if (mode == MODE_COLLIDER) {
                text.add(Component.literal("§7Collision energy: §a" + eV(ringEnergy * 2000.0)));
                text.add(Component.literal("§7Last second: §f" + (lastOutputs.isEmpty() ? "nothing" : lastOutputs)));
            }
        }
        switch (status) {
            case NO_POWER -> text.add(Component.literal("§cNot enough power: the beam was lost"));
            case INTERRUPTED -> text.add(Component.literal("§cThe input beam changed or the power failed: the beam was lost"));
            case NO_CHARGE -> text.add(Component.literal("§cThis particle has no charge: it cannot be accelerated"));
            case NO_BOOSTER -> text.add(Component.literal("§cNot enough booster fluid (1 L per particle each cycle)"));
            case ONE_HATCH -> text.add(Component.literal("§cNeeds exactly one energy or laser hatch"));
            case NO_INPUT_CHANGE -> text.add(Component.literal("§eNo beam is arriving: waiting"));
            case IDLE -> { if (!hasBeam) text.add(Component.literal("§7Waiting for a beam")); }
            default -> {}
        }

        // what the settings would do to the beam that started this run, and what the modules can make from it
        if (initialRate > 0) {
            double[] sim = simulateAccelerator(initialEnergy, initialRate, targetEnergyEV / 1000, targetCycles, CYCLE_TICKS, boostMode);
            text.add(Component.literal("§8After " + targetCycles + " cycles: " + eV(sim[0] * 1000) + ", amount " + String.format("%,.0f", sim[1])
                    + ", " + String.format("%,.0f", sim[2]) + " EU/t"));
            double collision = sim[0] * COLLISION_ENERGY_MULTIPLIER;
            ParticleSet[] sets = { ParticleSet.EM, ParticleSet.WEAK, ParticleSet.STRONG, ParticleSet.GRAVITY };
            String[] labels = { "CMS", "ATLAS", "ALICE", "LHCb" };
            for (int i = 0; i < 4; i++) {
                if ((modules >> i & 1) == 0) continue;
                StringBuilder sb = new StringBuilder("§8" + labels[i] + " at " + eV(collision * 1000) + ":§7");
                boolean any = false;
                for (Particle p : sets[i].particles) {
                    double chance = particleProbability(p, sets[i], collision);
                    if (chance <= 0) continue;
                    any = true;
                    sb.append(' ').append(p.getShortName()).append(' ').append(String.format("%.1f%%", chance * 100));
                }
                text.add(Component.literal(any ? sb.toString() : sb + " nothing"));
            }
        }
    }

    @Override
    public String debugStatus() {
        return "modules=" + modules + " mode=" + mode + " cycle=" + cycleCounter + "/" + targetCycles + " ring="
                + (hasBeam ? ringEnergy + "keV x" + ringRate + " p" + ringParticle : "empty") + " outputs=[" + lastOutputs + "] " + super.debugStatus();
    }
}

package com.omnicrox.gtaa.common.machine.part;

import com.gregtechceu.gtceu.api.transfer.item.CustomItemStackHandler;

import com.gregtechceu.gtceu.api.machine.IMachineBlockEntity;
import com.gregtechceu.gtceu.api.machine.feature.IInteractedMachine;
import com.gregtechceu.gtceu.api.machine.feature.IMachineLife;
import com.gregtechceu.gtceu.api.machine.multiblock.part.MultiblockPartMachine;
import com.lowdragmc.lowdraglib.syncdata.annotation.DescSynced;
import com.lowdragmc.lowdraglib.syncdata.annotation.Persisted;
import com.lowdragmc.lowdraglib.syncdata.field.ManagedFieldHolder;
import com.omnicrox.gtaa.common.bottledchaos.CredentialModel;
import com.omnicrox.gtaa.common.bottledchaos.RouteCatalog;
import com.omnicrox.gtaa.common.item.BottledChaosCredentialItem;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Bottled Chaos Credential Hatch: one processing group of the controller. It holds the group's credential and the
 * group's buffer of intermediates (what a finished job left over that is not a product). Ported from Twist Space
 * Technology's TST_BottledChaosRecipeTokenHatch; its GUI holds the credential, pauses the group and shows its status and
 * buffer; right-clicking with a bound credential also puts it in, a screwdriver also pauses.
 */
public class CredentialHatchPartMachine extends MultiblockPartMachine implements IInteractedMachine, IMachineLife,
        com.gregtechceu.gtceu.api.machine.feature.IFancyUIMachine {

    protected static final ManagedFieldHolder MANAGED_FIELD_HOLDER = new ManagedFieldHolder(
            CredentialHatchPartMachine.class, MultiblockPartMachine.MANAGED_FIELD_HOLDER);

    @Persisted private final CustomItemStackHandler slot = new CustomItemStackHandler(1) {
        @Override public boolean isItemValid(int i, ItemStack stack) { return BottledChaosCredentialItem.isBound(stack); }
        @Override public int getSlotLimit(int i) { return 1; }
    };
    @Persisted private CompoundTag buffer = new CompoundTag();
    @Persisted @DescSynced private boolean executionEnabled = true;
    /** written by the controller every time the group's state changes; shown on right-click */
    @DescSynced private String status = "";

    public CredentialHatchPartMachine(IMachineBlockEntity holder) {
        super(holder);
    }

    @Override
    public ManagedFieldHolder getFieldHolder() {
        return MANAGED_FIELD_HOLDER;
    }

    public ItemStack getCredential() {
        return slot.getStackInSlot(0);
    }

    public long routeMask() {
        ItemStack credential = getCredential();
        return credential.isEmpty() ? 0 : BottledChaosCredentialItem.getRouteMask(credential);
    }

    public boolean isExecutionEnabled() {
        return executionEnabled;
    }

    public void setStatus(String s) {
        if (!s.equals(status)) status = s;
    }

    public String getStatus() {
        return status;
    }

    /** test hook and the future GUI: swaps the credential, returns the old one */
    public ItemStack setCredential(ItemStack stack) {
        ItemStack old = getCredential();
        slot.setStackInSlot(0, stack.isEmpty() ? ItemStack.EMPTY : stack.copyWithCount(1));
        markDirty();
        return old;
    }

    private String routesText() {
        long mask = routeMask();
        if (mask == 0) return "no credential";
        StringBuilder routes = new StringBuilder();
        for (CredentialModel.Route r : CredentialModel.grouped(mask)) routes.append(routes.length() == 0 ? "" : ", ").append(r.english());
        return routes.toString();
    }

    private String bufferText() {
        Map<Object, Long> held = bufferContents();
        if (held.isEmpty()) return "buffer empty";
        StringBuilder sb = new StringBuilder("buffer: ");
        int n = 0;
        for (var e : held.entrySet()) {
            if (n++ == 3) { sb.append(" +").append(held.size() - 3).append(" more"); break; }
            sb.append(n > 1 ? ", " : "").append(e.getValue()).append(' ').append(RouteCatalog.name(e.getKey()).replaceFirst("^.*:", ""));
        }
        return sb.toString();
    }

    @Override
    public com.lowdragmc.lowdraglib.gui.widget.Widget createUIWidget() {
        var g = new com.lowdragmc.lowdraglib.gui.widget.WidgetGroup(0, 0, 176, 74);
        g.setBackground(com.gregtechceu.gtceu.api.gui.GuiTextures.BACKGROUND_INVERSE);
        g.addWidget(new com.lowdragmc.lowdraglib.gui.widget.LabelWidget(6, 6, "Credential"));
        g.addWidget(new com.gregtechceu.gtceu.api.gui.widget.SlotWidget(slot, 0, 7, 18, true, true)
                .setBackgroundTexture(com.gregtechceu.gtceu.api.gui.GuiTextures.SLOT));
        var pause = new com.lowdragmc.lowdraglib.gui.widget.SwitchWidget(30, 19, 60, 16, (click, on) -> {
            if (!click.isRemote) { executionEnabled = on; markDirty(); }
        });
        pause.setTexture(new com.lowdragmc.lowdraglib.gui.texture.GuiTextureGroup(com.gregtechceu.gtceu.api.gui.GuiTextures.BUTTON,
                        new com.lowdragmc.lowdraglib.gui.texture.TextTexture("§cPaused")),
                new com.lowdragmc.lowdraglib.gui.texture.GuiTextureGroup(com.gregtechceu.gtceu.api.gui.GuiTextures.BUTTON,
                        new com.lowdragmc.lowdraglib.gui.texture.TextTexture("§aRunning")));
        pause.setSupplier(() -> executionEnabled);
        pause.setPressed(executionEnabled);
        g.addWidget(pause);
        g.addWidget(new com.lowdragmc.lowdraglib.gui.widget.LabelWidget(6, 40, this::routesText));
        g.addWidget(new com.lowdragmc.lowdraglib.gui.widget.LabelWidget(6, 51, () -> status.isEmpty() ? "idle" : status).setTextColor(0xFF55FFFF));
        g.addWidget(new com.lowdragmc.lowdraglib.gui.widget.LabelWidget(6, 62, this::bufferText));
        return g;
    }

    @Override
    public boolean hasPlayerInventory() { return true; }

    // ---- buffer: registry id -> amount, items under "i", fluids under "f" ----

    public Map<Object, Long> bufferContents() {
        Map<Object, Long> out = new LinkedHashMap<>();
        CompoundTag items = buffer.getCompound("i"), fluids = buffer.getCompound("f");
        for (String k : items.getAllKeys()) {
            Item item = ForgeRegistries.ITEMS.getValue(new ResourceLocation(k));
            if (item != null && item != net.minecraft.world.item.Items.AIR && items.getLong(k) > 0) out.put(item, items.getLong(k));
        }
        for (String k : fluids.getAllKeys()) {
            Fluid fluid = ForgeRegistries.FLUIDS.getValue(new ResourceLocation(k));
            if (fluid != null && fluid != Fluids.EMPTY && fluids.getLong(k) > 0) out.put(fluid, fluids.getLong(k));
        }
        return out;
    }

    public long buffered(Object key) {
        String k = RouteCatalog.name(key);
        return buffer.getCompound(key instanceof Fluid ? "f" : "i").getLong(k);
    }

    /** adds (or with a negative amount removes) from the buffer; never goes below zero */
    public void addToBuffer(Object key, long amount) {
        if (amount == 0 || !(key instanceof Item || key instanceof Fluid)) return;
        String group = key instanceof Fluid ? "f" : "i";
        CompoundTag tag = buffer.getCompound(group);
        String k = RouteCatalog.name(key);
        long now = Math.max(0, tag.getLong(k) + amount);
        if (now == 0) tag.remove(k); else tag.putLong(k, now);
        buffer.put(group, tag);
        markDirty();
    }

    /** right-click with a bound credential puts it in; anything else opens the GUI */
    @Override
    public InteractionResult onUse(BlockState state, Level world, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        ItemStack held = player.getItemInHand(hand);
        if (!(held.getItem() instanceof BottledChaosCredentialItem) || !getCredential().isEmpty()) return InteractionResult.PASS;
        if (world.isClientSide) return InteractionResult.SUCCESS;
        if (!BottledChaosCredentialItem.isBound(held)) {
            player.displayClientMessage(Component.literal("Write routes onto the credential first (controller GUI, Credentials tab)"), true);
            return InteractionResult.SUCCESS;
        }
        slot.setStackInSlot(0, held.split(1));
        markDirty();
        player.displayClientMessage(Component.literal("Credential installed"), true);
        return InteractionResult.SUCCESS;
    }

    @Override
    protected InteractionResult onScrewdriverClick(Player player, InteractionHand hand, net.minecraft.core.Direction gridSide, BlockHitResult hit) {
        if (!isRemote()) {
            executionEnabled = !executionEnabled;
            markDirty();
            player.displayClientMessage(Component.literal(executionEnabled ? "Group enabled" : "Group paused"), true);
        }
        return InteractionResult.SUCCESS;
    }

    @Override
    public void onMachineRemoved() {
        ItemStack credential = getCredential();
        if (!credential.isEmpty() && getLevel() != null) Block.popResource(getLevel(), getPos(), credential);
        slot.setStackInSlot(0, ItemStack.EMPTY);
    }
}

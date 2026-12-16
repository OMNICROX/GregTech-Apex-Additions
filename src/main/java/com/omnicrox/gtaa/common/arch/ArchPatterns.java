package com.omnicrox.gtaa.common.arch;

import appeng.api.crafting.IPatternDetails;
import appeng.api.stacks.AEItemKey;
import com.gregtechceu.gtceu.api.machine.feature.multiblock.IMultiPart;
import com.gregtechceu.gtceu.api.recipe.GTRecipe;
import com.gregtechceu.gtceu.integration.ae2.machine.MEPatternBufferPartMachine;
import com.gregtechceu.gtceu.integration.ae2.machine.MEPatternBufferProxyPartMachine;
import com.google.common.collect.BiMap;
import com.omnicrox.gtaa.GTAA;
import com.omnicrox.gtaa.common.machine.multiblock.ArchitectureFabricatorMachine;
import net.minecraft.world.item.ItemStack;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * The Architecture Fabricator's ME Pattern Buffer side (only touched when AE2 is loaded): each pattern slot of a GTCEu
 * pattern buffer (or a proxy of one) gets the recipe its pattern's first output asks for, made from that slot's blocks.
 */
public final class ArchPatterns {

    private ArchPatterns() {}

    private static Field detailsSlotMap;

    public static boolean isPatternPart(IMultiPart part) {
        try {
            return part instanceof MEPatternBufferPartMachine || part instanceof MEPatternBufferProxyPartMachine;
        } catch (Throwable e) {   // AE2 absent
            return false;
        }
    }

    @SuppressWarnings("unchecked")
    private static BiMap<IPatternDetails, MEPatternBufferPartMachine.InternalSlot> slots(MEPatternBufferPartMachine pb) {
        try {
            if (detailsSlotMap == null) {
                detailsSlotMap = MEPatternBufferPartMachine.class.getDeclaredField("detailsSlotMap");
                detailsSlotMap.setAccessible(true);
            }
            return (BiMap<IPatternDetails, MEPatternBufferPartMachine.InternalSlot>) detailsSlotMap.get(pb);
        } catch (Throwable e) {
            GTAA.LOGGER.warn("[GTAA] pattern buffer slots unreadable: {}", e.toString());
            return null;
        }
    }

    public static List<GTRecipe> recipes(ArchitectureFabricatorMachine m) {
        List<GTRecipe> out = new ArrayList<>();
        for (IMultiPart part : m.getParts()) {
            MEPatternBufferPartMachine pb = part instanceof MEPatternBufferPartMachine b ? b
                    : part instanceof MEPatternBufferProxyPartMachine px ? px.getBuffer() : null;
            if (pb == null) continue;
            var map = slots(pb);
            if (map == null) continue;
            for (Map.Entry<IPatternDetails, MEPatternBufferPartMachine.InternalSlot> e : map.entrySet()) {
                if (e.getKey() == null || e.getValue() == null || e.getValue().isItemEmpty()) continue;
                var outs = e.getKey().getOutputs();
                if (outs.length == 0 || !(outs[0].what() instanceof AEItemKey key)) continue;
                ItemStack target = key.toStack();
                GTRecipe r = ArchitectureFabricatorMachine.forTarget(target, e.getValue().getItems());
                if (r != null) out.add(r);
            }
        }
        return out;
    }
}

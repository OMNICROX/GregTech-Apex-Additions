package com.omnicrox.gtaa.common.machine.multiblock.gtnl;

import com.gregtechceu.gtceu.api.GTValues;
import com.gregtechceu.gtceu.api.machine.IMachineBlockEntity;
import com.omnicrox.gtaa.common.glass.GTAAGlass;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;

import java.util.List;

/**
 * Neutronium Wire Cutter, ported from GT-Not-Leisure (NeutroniumWireCutting, GT-Odyssey / 犰狳重工): GTNL's wireless
 * machine numbers, plus every glass tier: duration x0.95 and EU x0.95 (compounding).
 */
public class NeutroniumWireCutterMachine extends GTNLWirelessMultiMachine {

    public NeutroniumWireCutterMachine(IMachineBlockEntity holder, Object... args) {
        super(holder, args);
    }

    public int glassTier() {
        return Math.max(0, GTAAGlass.structureTier(this));
    }

    @Override
    public double glassFactor() {
        return Math.pow(0.95, glassTier());
    }

    @Override
    public void addDisplayText(List<Component> textList) {
        super.addDisplayText(textList);
        if (!isFormed()) return;
        int g = GTAAGlass.structureTier(this);
        textList.add(Component.literal("Glass tier: " + (g < 0 ? "-" : GTValues.VNF[g])).withStyle(ChatFormatting.GRAY));
    }
}

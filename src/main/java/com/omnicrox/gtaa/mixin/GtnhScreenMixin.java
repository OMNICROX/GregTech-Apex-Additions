package com.omnicrox.gtaa.mixin;

import com.gregtechceu.gtceu.api.machine.multiblock.WorkableElectricMultiblockMachine;
import com.lowdragmc.lowdraglib.gui.modular.ModularUI;
import com.omnicrox.gtaa.common.gui.gtnh.GtnhScreens;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Plain multiblocks open the GTNH-style screen (GtnhScreens decides which). */
@Mixin(value = WorkableElectricMultiblockMachine.class, remap = false)
public abstract class GtnhScreenMixin {

    @Inject(method = "createUI", at = @At("HEAD"), cancellable = true, remap = false, require = 0)
    private void gtaa$gtnhScreen(Player player, CallbackInfoReturnable<ModularUI> cir) {
        ModularUI ui = GtnhScreens.screenFor((WorkableElectricMultiblockMachine) (Object) this, player);
        if (ui != null) cir.setReturnValue(ui);
    }
}

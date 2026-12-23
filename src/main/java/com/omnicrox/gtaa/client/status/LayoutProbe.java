package com.omnicrox.gtaa.client.status;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

/**
 * Dev tests (GuiShotTest's expect / clickat steps) ask a GTAA screen what it shows: the layout in use, the selected
 * machine, the open tab, where the n-th card / marker / tab was drawn ("at:card:2" = "x y"), how many there are
 * ("count:card"). Never used by the game itself.
 */
@OnlyIn(Dist.CLIENT)
public interface LayoutProbe {

    /** the answer, or null when the screen knows no such key */
    String probe(String key);
}

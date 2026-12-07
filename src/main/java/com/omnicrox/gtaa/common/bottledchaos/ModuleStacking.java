package com.omnicrox.gtaa.common.bottledchaos;

/**
 * How many packaged structures a speed tier costs: 1x to 8x need 1, 3, 6, 10, 15, 21, 28 and 36 structures, every further
 * +1x another 8. Ported from Twist Space Technology (GPL-3.0), {@code BottledChaosModuleStacking}; authors: Nxer and the
 * Twist Space Technology contributors.
 */
public final class ModuleStacking {

    private ModuleStacking() {}

    public static long speed(long quantity) {
        if (quantity <= 0) return 0;
        if (quantity >= 36) return 8 + (quantity - 36) / 8;
        int speed = 1, threshold = 3;
        while (quantity >= threshold) {
            speed++;
            threshold += speed + 1;
        }
        return speed;
    }

    public static long cost(long speed) {
        return speed <= 8 ? speed * (speed + 1) / 2 : 36 + (speed - 8) * 8;
    }
}

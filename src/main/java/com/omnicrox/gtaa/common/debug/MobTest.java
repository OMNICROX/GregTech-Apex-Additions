package com.omnicrox.gtaa.common.debug;

import com.omnicrox.gtaa.GTAA;
import com.omnicrox.gtaa.common.entity.GTAAEntities;
import com.omnicrox.gtaa.config.GTAACommonConfig;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.SpawnPlacements;
import net.minecraft.world.entity.projectile.SmallFireball;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraftforge.common.util.FakePlayerFactory;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.server.ServerStartedEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.Map;
import java.util.TreeMap;

/** GTAA_MOBTEST=1 on the dev server: the Staballoy Construct and the Infected Zealot (health, targets, immunities, loot, spawning). */
@Mod.EventBusSubscriber(modid = GTAA.MOD_ID)
public final class MobTest {

    private MobTest() {}

    private static int t = -1, passed, failed;
    private static Mob golem, twin, creeper, zealot;
    private static LivingEntity bait;

    @SubscribeEvent
    public static void onStarted(ServerStartedEvent e) {
        if (System.getenv("GTAA_MOBTEST") != null) t = 0;
    }

    private static void check(boolean ok, String what, Object got) {
        if (ok) passed++;
        else failed++;
        GTAA.LOGGER.info("[mobtest] {} {} (got {})", ok ? "PASS" : "FAIL", what, got);
    }

    private static <T extends Mob> T spawn(ServerLevel level, EntityType<T> type, double x, double z) {
        T mob = type.create(level);
        mob.setPos(x, 101, z);
        mob.setPersistenceRequired();
        level.addFreshEntity(mob);
        return mob;
    }

    private static Map<String, Integer> loot(ServerLevel level, Mob mob, boolean player, int rolls) {
        var killer = FakePlayerFactory.getMinecraft(level);
        var params = new LootParams.Builder(level).withParameter(LootContextParams.THIS_ENTITY, mob).withParameter(LootContextParams.ORIGIN, mob.position())
                .withParameter(LootContextParams.DAMAGE_SOURCE, level.damageSources().playerAttack(killer));
        if (player) params.withParameter(LootContextParams.LAST_DAMAGE_PLAYER, killer);
        var table = level.getServer().getLootData().getLootTable(mob.getLootTable());
        Map<String, Integer> out = new TreeMap<>();
        for (int i = 0; i < rolls; i++)
            for (var s : table.getRandomItems(params.create(LootContextParamSets.ENTITY))) out.merge(s.getItem().toString(), s.getCount(), Integer::sum);
        return out;
    }

    private static boolean near(Integer count, int expected) {
        return count != null && Math.abs(count - expected) < expected / 5;
    }

    @SubscribeEvent
    public static void onTick(TickEvent.ServerTickEvent e) {
        if (t < 0 || e.phase != TickEvent.Phase.END) return;
        t++;
        ServerLevel level = e.getServer().overworld();
        if (t == 20) {
            level.setChunkForced(0, 0, true);
            level.setDayTime(18000);
            for (int x = 0; x < 16; x++) for (int z = 0; z < 16; z++) for (int y = 100; y < 106; y++)
                level.setBlockAndUpdate(new BlockPos(x, y, z), y == 100 || (x % 15 == 0 || z % 15 == 0) ? Blocks.GLASS.defaultBlockState() : Blocks.AIR.defaultBlockState());
            golem = spawn(level, GTAAEntities.STABALLOY_CONSTRUCT.get(), 3, 3);
            twin = spawn(level, GTAAEntities.STABALLOY_CONSTRUCT.get(), 4, 12);
            creeper = spawn(level, EntityType.CREEPER, 12, 4);
            check(golem.getMaxHealth() == 500 && golem.getHealth() == 500, "construct has 500 health", golem.getHealth());
            check(!golem.hurt(level.damageSources().lava(), 10), "construct ignores lava", golem.getHealth());
            golem.knockback(5, 1, 0);
            check(golem.getDeltaMovement().horizontalDistance() < 0.01, "construct is not knocked back", golem.getDeltaMovement());
            var drops = loot(level, golem, false, 1000);
            check(near(drops.get("staballoy_ingot"), 1000) && near(drops.get("dandelion"), 1000), "1000 constructs: about 1000 ingots and 1000 dandelions", drops);
        } else if (t == 40) {
            check(golem.hurt(level.damageSources().playerAttack(FakePlayerFactory.getMinecraft(level)), 10), "construct can be hurt by a player", golem.getHealth());
        } else if (t == 300) {
            check(!creeper.isAlive(), "constructs kill a creeper", creeper.getHealth());
            check(golem.getTarget() != twin && twin.getTarget() != golem, "constructs leave each other alone", golem.getTarget());
            golem.discard();
            twin.discard();
            zealot = spawn(level, GTAAEntities.INFECTED_ZEALOT.get(), 3, 3);
            bait = spawn(level, EntityType.PIG, 11, 11);
            zealot.setTarget(bait);
            var drops = loot(level, zealot, true, 1000);
            check(near(drops.get("slime_ball"), 500), "1000 zealots killed by a player: about 500 slimeballs", drops);
            check(loot(level, zealot, false, 1000).isEmpty(), "zealots killed by something else drop nothing", "");
        } else if (t > 300 && t < 500) {
            if (level.getEntitiesOfClass(SmallFireball.class, zealot.getBoundingBox().inflate(20)).stream().anyMatch(b -> b.getItem().is(net.minecraft.world.item.Items.SLIME_BALL)))
                spat = true;
            if (bait.getHealth() < bait.getMaxHealth()) hit = true;
        } else if (t == 500) {
            check(spat && hit, "zealot spits toxin balls and hits", spat + " " + hit);

            var biomes = e.getServer().registryAccess().registryOrThrow(Registries.BIOME);
            for (var key : java.util.List.of(Biomes.NETHER_WASTES, Biomes.CRIMSON_FOREST, Biomes.SOUL_SAND_VALLEY, Biomes.BASALT_DELTAS, Biomes.WARPED_FOREST, Biomes.PLAINS)) {
                String spawns = biomes.getOrThrow(key).getMobSettings().getMobs(MobCategory.MONSTER).unwrap().toString();
                boolean here = key != Biomes.WARPED_FOREST && key != Biomes.PLAINS;
                check(spawns.contains("staballoy_construct") == here && spawns.contains("infected_zealot") == here,
                        "both in the spawns of " + key.location() + ": " + here, spawns);
                if (here) check(spawns.contains("infected_zealot*(1-1):3") == (key == Biomes.CRIMSON_FOREST || key == Biomes.SOUL_SAND_VALLEY),
                        "rarer in the quiet biomes: " + key.location(), "");
            }
            level.setBlockAndUpdate(new BlockPos(8, 100, 8), Blocks.BASALT.defaultBlockState()); // nothing spawns on glass
            for (boolean on : new boolean[] { true, false }) {
                boolean before = GTAACommonConfig.TOXIC_MOBS.get();
                GTAACommonConfig.TOXIC_MOBS.set(on);
                for (EntityType<? extends Mob> type : java.util.List.of(GTAAEntities.STABALLOY_CONSTRUCT.get(), GTAAEntities.INFECTED_ZEALOT.get())) {
                    boolean may = SpawnPlacements.checkSpawnRules(type, level, MobSpawnType.NATURAL, new BlockPos(8, 101, 8), level.random);
                    check(may == on, type + " spawns by itself: switch " + on, may);
                }
                GTAACommonConfig.TOXIC_MOBS.set(before);
            }
            GTAA.LOGGER.info("[mobtest] SUMMARY {} passed, {} failed", passed, failed);
            level.setChunkForced(0, 0, false);
            e.getServer().halt(false);
            t = -1;
        }
    }

    private static boolean spat, hit;
}

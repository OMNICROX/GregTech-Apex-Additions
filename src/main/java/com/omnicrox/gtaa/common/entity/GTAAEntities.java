package com.omnicrox.gtaa.common.entity;

import com.omnicrox.gtaa.GTAA;
import com.omnicrox.gtaa.config.GTAACommonConfig;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.SpawnPlacements;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.AABB;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.event.entity.SpawnPlacementRegisterEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class GTAAEntities {

    private GTAAEntities() {}

    public static final DeferredRegister<EntityType<?>> ENTITIES = DeferredRegister.create(ForgeRegistries.ENTITY_TYPES, GTAA.MOD_ID);

    public static final RegistryObject<EntityType<AscendingMaxwellEntity>> ASCENDING_MAXWELL = ENTITIES.register("ascending_maxwell",
            () -> EntityType.Builder.<AscendingMaxwellEntity>of(AscendingMaxwellEntity::new, MobCategory.MISC)
                    .sized(0.8f, 0.6f).clientTrackingRange(10).updateInterval(1).fireImmune()
                    .build(GTAA.id("ascending_maxwell").toString()));

    public static final RegistryObject<EntityType<com.omnicrox.gtaa.common.timebottle.TimeAcceleratorEntity>> TIME_ACCELERATOR =
            ENTITIES.register("time_accelerator", () -> EntityType.Builder
                    .<com.omnicrox.gtaa.common.timebottle.TimeAcceleratorEntity>of(com.omnicrox.gtaa.common.timebottle.TimeAcceleratorEntity::new, MobCategory.MISC)
                    .sized(0.1f, 0.1f).clientTrackingRange(6).updateInterval(20).fireImmune().noSummon()
                    .build(GTAA.id("time_accelerator").toString()));

    /** GT++'s two Toxic Everglades mobs (sizes and tracking as there) */
    public static final RegistryObject<EntityType<StaballoyConstructEntity>> STABALLOY_CONSTRUCT = ENTITIES.register("staballoy_construct",
            () -> EntityType.Builder.of(StaballoyConstructEntity::new, MobCategory.MONSTER)
                    .sized(1.4f, 2.7f).clientTrackingRange(10).fireImmune().build(GTAA.id("staballoy_construct").toString()));

    public static final RegistryObject<EntityType<InfectedZealotEntity>> INFECTED_ZEALOT = ENTITIES.register("infected_zealot",
            () -> EntityType.Builder.of(InfectedZealotEntity::new, MobCategory.MONSTER)
                    .sized(0.6f, 1.8f).clientTrackingRange(8).fireImmune().build(GTAA.id("infected_zealot").toString()));

    public static void register(IEventBus bus) {
        ENTITIES.register(bus);
        bus.addListener(GTAAEntities::attributes);
        bus.addListener(GTAAEntities::spawnRules);
    }

    private static void attributes(EntityAttributeCreationEvent e) {
        e.put(STABALLOY_CONSTRUCT.get(), StaballoyConstructEntity.attributes().build());
        e.put(INFECTED_ZEALOT.get(), InfectedZealotEntity.attributes().build());
    }

    /** where: forge/biome_modifier/toxic_mobs.json and toxic_mobs_quiet.json, in the biomes of the tags with the same names */
    private static void spawnRules(SpawnPlacementRegisterEvent e) {
        e.register(STABALLOY_CONSTRUCT.get(), SpawnPlacements.Type.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                (type, level, reason, pos, random) -> maySpawn(type, level, reason, pos) && Mob.checkMobSpawnRules(type, level, reason, pos, random),
                SpawnPlacementRegisterEvent.Operation.REPLACE);
        e.register(INFECTED_ZEALOT.get(), SpawnPlacements.Type.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                (type, level, reason, pos, random) -> maySpawn(type, level, reason, pos) && Monster.checkAnyLightMonsterSpawnRules(type, level, reason, pos, random),
                SpawnPlacementRegisterEvent.Operation.REPLACE);
    }

    /** few of vanilla's mobs spawn here (they have a spawn cost in the Soul Sand Valley), so ours would fill the whole mob cap */
    private static final TagKey<Biome> QUIET = TagKey.create(Registries.BIOME, GTAA.id("toxic_mob_quiet_biomes"));
    /** in those biomes: no second one of the same kind within this many blocks */
    private static final int QUIET_DISTANCE = 64;

    private static boolean maySpawn(EntityType<? extends Mob> type, ServerLevelAccessor level, MobSpawnType reason, BlockPos pos) {
        if (reason != MobSpawnType.NATURAL && reason != MobSpawnType.CHUNK_GENERATION) return true;
        if (!GTAACommonConfig.TOXIC_MOBS.get()) return false;
        return !level.getBiome(pos).is(QUIET) || level.getEntities(type, new AABB(pos).inflate(QUIET_DISTANCE), e -> true).isEmpty();
    }
}

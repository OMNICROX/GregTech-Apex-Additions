import re
def norm(expr):
    e=expr
    if 'ofCoil' in e: return 'COIL'
    if 'chainAllGlasses' in e or 'ofGlass' in e.split('(')[0]: return 'GLASS'
    m=re.match(r'(Casings|GTNLCasings)\.(\w+)\.asElement\(\)$',e)
    if m: return m.group(1)+'.'+m.group(2)
    m=re.search(r'ofFrame\(Materials\.(\w+)\)',e)
    if m: return 'frame:'+m.group(1)
    m=re.search(r'ofBlock(?:AnyMeta)?\(\s*([\w.]+)\s*(?:,\s*(\d+))?\s*\)$',e)
    if m: return 'block:'+m.group(1).split('.')[-1]+':'+(m.group(2) or '0')
    m=re.search(r'MaterialsAlloy\.(\w+)\.getFrameBox',e)
    if m: return 'frame:'+m.group(1)
    return 'RAW:'+e
B='GTAABlocks.%s.get()'
def gtaa(n): return 'blocks(GTAABlocks.%s.get())'%n
def gt(n): return 'blocks(GTBlocks.%s.get())'%n
def gcym(n): return 'blocks(com.gregtechceu.gtceu.common.data.GCYMBlocks.%s.get())'%n
def mod(i,fb): return 'blocks(modBlock("%s", %s))'%(i,fb)
def frame(*mats): return 'frame(%s)'%', '.join('"%s"'%m for m in mats)
MAP={
 'COIL':'heatingCoils()',
 'GLASS':'com.omnicrox.gtaa.common.glass.GTAAGlass.tiered()',
 'Casings.AdvancedIridiumPlatedMachineCasing':gtaa('ADVANCED_IRIDIUM_PLATED_CASING'),
 'Casings.ContainmentFieldGenerator':mod('gtna:containment_field_generator','GTBlocks.FUSION_COIL::get'),
 'GTNLCasings.FusionGlass':gtaa('GTNL_FUSION_GLASS'),
 'GTNLCasings.NeutroniumPipeCasing':gtaa('GTNL_NEUTRON_PIPE_BLOCK'),
 'block:ELECTRODE_CASING:0':gtaa('ELECTRODE_CASING'),
 'Casings.HighPowerCasing':gt('HIGH_POWER_CASING'),
 'Casings.RadiantNaquadahAlloyCasing':mod('gtna:radiant_naquadah_alloy_casing','GTBlocks.FUSION_CASING_MK2::get'),
 'Casings.PressureContainmentCasing':mod('gtna:pressure_containment_casing','GTBlocks.CASING_TUNGSTENSTEEL_ROBUST::get'),
 'Casings.NaquadriaReinforcedWaterPlantCasing':gtaa('PUR_NAQUADRIA_CASING'),
 'GTNLCasings.NeutroniumGearbox':gtaa('GTNL_NEUTRON_GEARBOX_CASING'),
 'Casings.NeutroniumStabilizationCasing':mod('gtna:neutronium_stable_casing','GTBlocks.FUSION_CASING_MK3::get'),
 'Casings.MolecularCasing':mod('gtna:molecular_casing','GTBlocks.FUSION_CASING_MK3::get'),
 'Casings.FilterMachineCasing':gt('FILTER_CASING'),
 'Casings.GrateMachineCasing':gt('CASING_GRATE'),
 'Casings.ActiveNeutroniumCasing':gtaa('ACTIVE_NEUTRONIUM_CASING'),
 'Casings.TungstensteelTurbineCasing':gt('CASING_TUNGSTENSTEEL_TURBINE'),
 'block:sBlockCasingsDyson:9':gtaa('SE_CONCRETE_FLOOR'),
 'block:sBlockCasingsDyson:1':gtaa('DYSON_SWARM_RECEIVER_DISH'),
 'GTNLCasings.TungstensteelGearbox':gt('CASING_TUNGSTENSTEEL_GEARBOX'),
 'GTNLCasings.HeatVent':gtaa('GTNL_HEAT_SINK'),
 'Casings.ShieldedAcceleratorCasing':gtaa('SHIELDED_ACCELERATOR_CASING'),
 'GTNLCasings.HyperCore':gtaa('HYPER_CORE'),
 'Casings.QuantumGlass':gtaa('QUANTUM_GLASS'),
 'Casings.UHVMachineCasing':gt('MACHINE_CASING_UHV'),
 'Casings.UVMachineCasing':gt('MACHINE_CASING_UV'),
 'Casings.TungstensteelPipeCasing':gt('CASING_TUNGSTENSTEEL_PIPE'),
 'Casings.HollowCasing':mod('gtna:hollow_casing','GTBlocks.CASING_TUNGSTENSTEEL_ROBUST::get'),
 'Casings.DimensionalInjectionCasing':mod('gtna:dimension_injection_casing','GTBlocks.FUSION_CASING_MK3::get'),
 'Casings.AssemblyLineCasing':gt('CASING_ASSEMBLY_LINE'),
 'Casings.HastelloyXStructuralBlock':gtaa('HASTELLOY_X_STRUCTURAL_BLOCK'),
 'Casings.NeutroniumCasing':gtaa('NEUTRONIUM_CASING'),
 'Casings.SuperconductingCoilBlock':gt('SUPERCONDUCTING_COIL'),
 'Casings.ChemicallyInertMachineCasing':gt('CASING_PTFE_INERT'),
 'Casings.CleanStainlessSteelMachineCasing':gt('CASING_STAINLESS_CLEAN'),
 'Casings.StabilizedNaquadahWaterPlantCasing':gtaa('PUR_NAQUADAH_CASING'),
 'Casings.SlickSterileFlocculationCasing':gtaa('PUR_FLOCCULATION_CASING'),
 'Casings.ReinforcedSterileWaterPlantCasing':gtaa('PUR_STERILE_CASING'),
 'Casings.StainlessSteelTurbineCasing':gt('CASING_STAINLESS_TURBINE'),
 'Casings.TitaniumTurbineCasing':gt('CASING_TITANIUM_TURBINE'),
 'Casings.AdvancedFilterCasing':gtaa('ADVANCED_FILTER_CASING'),
 'Casings.ExtremeDensitySpaceBendingCasing':gtaa('EXTREME_DENSITY_CASING'),
 'block:compactFusionCoil:0':gtaa('COMPACT_FUSION_COIL_MK1'),
 'block:compactFusionCoil:1':gtaa('COMPACT_FUSION_COIL_MK2'),
 'block:compactFusionCoil:2':gtaa('COMPACT_FUSION_COIL_MK3'),
 'block:compactFusionCoil:3':gtaa('COMPACT_FUSION_COIL_MK4'),
 'block:compactFusionCoil:4':gtaa('COMPACT_FUSION_COIL_MK5'),
 'Casings.ThermallyInsulatedCasing':gtaa('THERMALLY_INSULATED_CASING'),
 'Casings.PTFEPipeCasing':gt('CASING_POLYTETRAFLUOROETHYLENE_PIPE'),
 'Casings.ProcessorMachineCasing':gtaa('PROCESSOR_MACHINE_CASING'),
 'Casings.HighEnergyUltravioletEmitterCasing':mod('gtca:high_energy_ultraviolet_emitter_casing','GTBlocks.HIGH_POWER_CASING::get'),
 'Casings.BackgroundRadiationAbsorbentCasing':gtaa('RADIATION_ABSORBENT_CASING'),
 'Casings.FrostProofMachineCasing':gt('CASING_ALUMINIUM_FROSTPROOF'),
 'Casings.MolecularCoil':mod('gtna:molecular_coil','GTBlocks.FUSION_COIL::get'),
 'Casings.QuarkExclusionCasing':gtaa('PUR_QUARK_PIPE'),
 'Casings.ExtremeEngineIntakeCasing':gt('CASING_EXTREME_ENGINE_INTAKE'),
 'Casings.ReinforcedSCTurbineCasing':gtaa('REINFORCED_SC_TURBINE_CASING'),
 'Casings.BlastSmelterCasing':gcym('CASING_HIGH_TEMPERATURE_SMELTING'),
 'Casings.OsmiumItemPipeCasing':gtaa('OSMIUM_ITEM_PIPE_CASING'),
 'Casings.DimensionalBridge':mod('gtna:plasma_forge_bridge_casing','GTBlocks.FUSION_CASING_MK3::get'),
 'Casings.TitaniumGearBoxCasing':gt('CASING_TITANIUM_GEARBOX'),
 'Casings.CompressionPipeCasing':gtaa('COMPRESSION_PIPE_CASING'),
 'block:sBlockCasingsSE:0':gtaa('SE_BASE_CASING'),
 'block:sBlockCasingsSE:1':gtaa('SE_SUPPORT_STRUCTURE'),
 'block:sBlockCasingsSE:2':gtaa('SE_INTERNAL_STRUCTURE'),
 'Casings.SolidSteelMachineCasing':gt('CASING_STEEL_SOLID'),
 'Casings.RobustTungstenSteelMachineCasing':gt('CASING_TUNGSTENSTEEL_ROBUST'),
 'block:NIOBIUM_CAVITY_CASING:0':gtaa('NIOBIUM_CAVITY_CASING'),
 'block:COOLANT_DELIVERY_CASING:0':gtaa('COOLANT_DELIVERY_CASING'),
 'block:FRF_Coil_1:0':gtaa('FIELD_RESTRICTION_COIL_T1'),
 'block:lscLapotronicEnergyUnit:0':gt('CASING_PALLADIUM_SUBSTATION'),
 'Casings.ReinforcedGlass':gtaa('REINFORCED_GLASS'),
 'Casings.HeatProofMachineCasing':gt('CASING_INVAR_HEATPROOF'),
 'Casings.FusionCoilBlock':gt('FUSION_COIL'),
 'Casings.AdvancedFusionCoil':gtaa('FUSION_COIL_MK4'),
 'Casings.FusionMachineCasingMKIV':gtaa('FUSION_CASING_MK4'),
 'block:sBlockTintedGlass:1':gtaa('TINTED_INDUSTRIAL_GLASS_LIGHT_GRAY'),
 'Casings.RadiationProofMachineCasing':gtaa('RADIATION_PROOF_MACHINE_CASING'),
 'Casings.PBIPipeCasing':gtaa('PBI_PIPE_CASING'),
 'Casings.HeatResistantTriniumPlatedCasing':mod('gtca:heat_resistant_trinium_plated_casing','com.gregtechceu.gtceu.common.data.GCYMBlocks.CASING_HIGH_TEMPERATURE_SMELTING::get'),
 'Casings.SuperplasticizerTreatedHighStrengthConcrete':gtaa('PUR_CONCRETE'),
 'Casings.IsaMillExteriorCasing':mod('gtca:isa_mill_casing','GTBlocks.CASING_TITANIUM_STABLE::get'),
 'Casings.ElectrolyzerCasing':gcym('CASING_NONCONDUCTING'),
 'Casings.CentrifugeCasing':gcym('CASING_VIBRATION_SAFE'),
 'Casings.MultitankExteriorCasing':gcym('CASING_WATERTIGHT'),
 'GTNLCasings.WhiteLamp':mod('gtceu:white_lamp','GTBlocks.CASING_STEEL_SOLID::get'),
 'GTNLCasings.SteelMachineFrame':frame('gtceu:steel'),
}
FRAMES={'TungstenSteel':'gtceu:tungsten_steel','Neutronium':'gtceu:neutronium','StainlessSteel':'gtceu:stainless_steel',
 'NaquadahAlloy':'gtceu:naquadah_alloy','Polytetrafluoroethylene':'gtceu:polytetrafluoroethylene','Naquadah':'gtceu:naquadah',
 'Naquadria':'gtceu:naquadria','Tritanium':'gtceu:tritanium','TungstenCarbide':'gtceu:tungsten_carbide','Ultimet':'gtceu:ultimet',
 'HSSS':'gtceu:hsss','Europium':'gtceu:europium','Trinium':'gtceu:trinium','CosmicNeutronium':'gtca:cosmic_neutronium',
 'EnrichedHolmium':'gtceu:holmium','Quantium':'gtceu:quantium','SuperconductorUEVBase':'gtceu:ruthenium_trinium_americium_neutronate',
 'DarkSteel':'gtceu:black_steel','HASTELLOY_N':'gtca:hastelloy_n','HASTELLOY_C276':'gtca:hastelloy_c_276','Infinity':'gtna:infinity'}
def java(key):
    if key in MAP: return MAP[key]
    if key.startswith('frame:'):
        m=key[6:]
        if m in FRAMES: return frame(FRAMES[m],'gtceu:neutronium')
    return None
MAP.update({
 'Casings.ReactiveGasContainmentCasing':gtaa('PUR_PRESSURE_CASING'),
 'Casings.ParticleBeamGuidancePipeCasing':gtaa('PUR_QUARK_PIPE'),
 'Casings.QuarkExclusionCasing':gtaa('PUR_QUARK_CONTAINMENT'),
 'Casings.SterileWaterPlantCasing':gtaa('PUR_INDUSTRIAL_CASING'),
 'Casings.HighEnergyUltravioletEmitterCasing':gtaa('PUR_UV_EMITTER'),
 'Casings.ChemicalGradeGlass':gtaa('PUR_PH_GLASS'),
 'Casings.ElectronPermeableNeutroniumCoatedGlass':gtaa('PUR_UV_GLASS'),
 'Casings.ZPMSuperconductorPrimaryTeslaWindings':gtaa('TESLA_BASE_CASING'),
 'Casings.ThermalContainmentCasing':gtaa('THERMAL_CONTAINMENT_CASING'),
 'Casings.DataDriveMachineCasing':gtaa('DATA_DRIVE_MACHINE_CASING'),
 'Casings.AssemblerMachineCasing':gtaa('ASSEMBLER_MACHINE_CASING'),
 'Casings.MotorMachineCasing':gtaa('MOTOR_MACHINE_CASING'),
 'Casings.MiningOsmiridiumCasing':gtaa('MINING_OSMIRIDIUM_CASING'),
 'Casings.HermeticCasing8':gtaa('HERMETIC_CASING_8'),
 'Casings.HermeticCasing9':gtaa('HERMETIC_CASING_9'),
 'Casings.HermeticCasing10':gtaa('HERMETIC_CASING_10'),
 'Casings.BasicPhotolithographicFrameworkCasing':gtaa('BASIC_PHOTOLITHOGRAPHIC_CASING'),
 'Casings.ReinforcedPhotolithographicFrameworkCasing':gtaa('REINFORCED_PHOTOLITHOGRAPHIC_CASING'),
 'Casings.MagTechCasing':gtaa('MAGTECH_CASING'),
 'Casings.LaserContainmentCasing':gtaa('LASER_CONTAINMENT_CASING'),
 'Casings.GraphiteModeratorCasing':gtaa('GRAPHITE_MODERATOR_CASING'),
 'Casings.NaquadahReinforcedBlock':gtaa('NAQUADAH_REINFORCED_BLOCK'),
 'Casings.InconelReinforcedCasing':gtaa('INCONEL_REINFORCED_CASING'),
 'Casings.MolecularContainmentCasing':gtaa('MOLECULAR_CONTAINMENT_CASING'),
 'Casings.VolcanusCasing':gtaa('VOLCANUS_CASING'),
 'Casings.RuggedBotmiumMachineCasing':gtaa('RUGGED_BOTMIUM_CASING'),
 'GTNLCasings.WashPlantCasing':gtaa('WASH_PLANT_CASING'),
 'block:speedingPipe:0':gtaa('SPEEDING_PIPE_CASING'),
 'GTNLCasings.Laser_Cooling_Casing':gtaa('LASER_COOLING_CASING'),
 'GTNLCasings.Antifreeze_Heatproof_Machine_Casing':gtaa('ANTIFREEZE_HEATPROOF_CASING'),
 'GTNLCasings.MolybdenumDisilicideCoil':gtaa('MOLYBDENUM_DISILICIDE_COIL'),
 'GTNLCasings.ChemicallyResistantCasing':gtaa('CHEMICALLY_RESISTANT_CASING'),
 'GTNLCasings.DraconicFusionCasing':gtaa('DEFC_CASING'),
 'block:defcCasingBlock:7':gtaa('DEFC_CASING'),
 'block:sBlockMetal5:1':'matBlock("gtceu:neodymium_magnetic", "gtceu:magnetic_neodymium")',
 'block:sBlockMetal5:2':'matBlock("gtceu:neutronium")',
 'block:sBlockGem2:11':'matBlock("gtceu:ruby")',
 'RAW:StructureUtility.isAir()':'air()',
 'COAL':'com.omnicrox.gtaa.common.machine.multiblock.ComponentAssemblyLineMachine.casings()',
 'MUFFLER':'abilities(PartAbility.MUFFLER)',
})
FRAMES.update({'AQUATIC_STEEL':'gtca:aquatic_steel','INCONEL_792':'gtca:inconel_792','DRAGON_METAL':'gtca:dragon_metal'})
_old=norm
def norm(expr):
    if 'COMPONENT_ASSEMBLYLINE_CASING' in expr: return 'COAL'
    if expr.startswith('HatchElement.Muffler'): return 'MUFFLER'
    m=re.search(r'MaterialsElements\.STANDALONE\.(\w+)\.getFrameBox',expr)
    if m: return 'frame:'+m.group(1)
    return _old(expr)

import sys,re,json,subprocess
sys.path.insert(0,__import__('os').path.dirname(__file__))
from parse import elements, hatch_info
import mapping
from mapping import java
R='/tmp/claude-0/-home-claude/e2e2a1ea-2802-5c5f-8206-9605d72f9e6a/scratchpad/gtnlrepo/repo/multiblock/'
GT='com.gregtechceu.gtceu.common.data.GTRecipeTypes.'
A='GTAARecipeTypes.'
def gt(p): return 'gt("%s")'%p
def ga(p): return 'GTAA.id("%s")'%p
# class, id, name, type label, recipe types, bonus, appearance supplier, base texture, overlay
S=[
 ('MegaWiremill','mega_wiremill','Mega Wiremill','Wiremill',[GT+'WIREMILL_RECIPES'],'Bonus.coil(0.85)','GTBlocks.CASING_INVAR_HEATPROOF',gt('block/casings/solid/machine_casing_heatproof'),gt('block/multiblock/gcym/large_wiremill')),
 ('EngravingLaserPlant','engraving_laser_plant','Engraving Laser Plant','Laser Engraver',[GT+'LASER_ENGRAVER_RECIPES'],'Bonus.glassCasing(0.95, null)','GTAABlocks.ADVANCED_IRIDIUM_PLATED_CASING',ga('block/casing/advanced_iridium_plated_casing'),gt('block/multiblock/gcym/large_engraving_laser')),
 ('IntegratedAssemblyFacility','integrated_assembly_facility','Integrated Assembly Facility','Assembler / Component Assembly Line',[GT+'ASSEMBLER_RECIPES',A+'COMPONENT_ASSEMBLY_LINE'],'Bonus.glassCasing(0.95, GTAARecipeTypes.COMPONENT_ASSEMBLY_LINE)','GTAABlocks.ADVANCED_IRIDIUM_PLATED_CASING',ga('block/casing/advanced_iridium_plated_casing'),gt('block/multiblock/gcym/large_assembler')),
 ('AetronPressor','aetron_pressor','Aetron Pressor','Extruder',[GT+'EXTRUDER_RECIPES'],'Bonus.NONE','GTAABlocks.ADVANCED_IRIDIUM_PLATED_CASING','"gtna:block/casings/molecular_casing"',gt('block/multiblock/gcym/large_extruder')),
 ('HeavyRolling','heavy_rolling','Heavy Rolling','Bender',[GT+'BENDER_RECIPES'],'Bonus.coil(0.85)','com.gregtechceu.gtceu.common.data.GCYMBlocks.CASING_HIGH_TEMPERATURE_SMELTING',gt('block/casings/gcym/high_temperature_smelting_casing'),gt('block/multiblock/gcym/large_material_press')),
 ('SuperconductingMagneticPresser','superconducting_magnetic_presser','Superconducting Magnetic Presser','Forming Press',[GT+'FORMING_PRESS_RECIPES'],'Bonus.glass(0.95)','GTAABlocks.ADVANCED_IRIDIUM_PLATED_CASING',ga('block/casing/advanced_iridium_plated_casing'),gt('block/multiblock/gcym/large_material_press')),
 ('FieldForgePress','field_forge_press','Field Forge Press','Forge Hammer',[GT+'FORGE_HAMMER_RECIPES'],'Bonus.NONE','GTAABlocks.ADVANCED_IRIDIUM_PLATED_CASING','"gtna:block/casings/molecular_casing"',gt('block/multiblock/gcym/large_material_press')),
 ('HighEnergyLaserLathe','high_energy_laser_lathe','High Energy Laser Lathe','Lathe',[GT+'LATHE_RECIPES'],'Bonus.glass(0.95)','GTAABlocks.ADVANCED_IRIDIUM_PLATED_CASING',ga('block/casing/advanced_iridium_plated_casing'),gt('block/multiblock/gcym/large_cutter')),
 ('GeminiContainmentSystem','gemini_containment_system','Gemini Containment System','Packer',[GT+'PACKER_RECIPES'],'Bonus.coil(0.85)','GTAABlocks.ADVANCED_IRIDIUM_PLATED_CASING',ga('block/casing/advanced_iridium_plated_casing'),gt('block/multiblock/gcym/large_packer')),
 ('MegaCanner','mega_canner','Mega Canner','Canner',[GT+'CANNER_RECIPES'],'Bonus.NONE','GTAABlocks.WASH_PLANT_CASING',ga('block/casing/wash_plant_casing'),gt('block/multiblock/gcym/large_extractor')),
 ('PhaseChangeCube','phase_change_cube','Phase Change Cube','Extractor / Fluid Solidifier',[GT+'EXTRACTOR_RECIPES',GT+'FLUID_SOLIDFICATION_RECIPES'],'Bonus.coilBoth(0.8)','GTBlocks.HIGH_POWER_CASING',gt('block/casings/hpca/high_power_casing'),gt('block/multiblock/gcym/large_solidifier')),
 ('ExtremeElectricFurnace','extreme_electric_furnace','Extreme Electric Furnace','Alloy Smelter',[GT+'ALLOY_SMELTER_RECIPES'],'Bonus.coil(0.85)','GTAABlocks.PUR_NAQUADRIA_CASING',ga('block/casing/pur_naquadria_casing'),gt('block/multiblock/gcym/blast_alloy_smelter')),
 ('MagneticEnergyReactionFurnace','magnetic_energy_reaction_furnace','Magnetic Energy Reaction Furnace','Arc Furnace',[GT+'ARC_FURNACE_RECIPES'],'Bonus.coilBoth(0.8)','GTAABlocks.GRAPHITE_MODERATOR_CASING',ga('block/casing/graphite_moderator_casing'),gt('block/multiblock/gcym/large_arc_smelter')),
 ('GiantElectrochemicalWorkstation','giant_electrochemical_workstation','Giant Electrochemical Workstation','Electrolyzer',[GT+'ELECTROLYZER_RECIPES'],'Bonus.coil(0.85)','GTAABlocks.PUR_NAQUADAH_CASING',ga('block/casing/pur_naquadah_casing'),gt('block/multiblock/gcym/large_electrolyzer')),
 ('SuperconductingElectromagnetism','superconducting_electromagnetism','Superconducting Electromagnetism','Electromagnetic Separator / Polarizer',[GT+'ELECTROMAGNETIC_SEPARATOR_RECIPES',GT+'POLARIZER_RECIPES'],'Bonus.glass(0.95)','GTAABlocks.ADVANCED_IRIDIUM_PLATED_CASING','"gtna:block/casings/molecular_casing"',gt('block/multiblock/gcym/large_electrolyzer')),
 ('SmartSiftingHub','smart_sifting_hub','Smart Sifting Hub','Sifter',[GT+'SIFTER_RECIPES'],'Bonus.NONE','GTAABlocks.ADVANCED_IRIDIUM_PLATED_CASING','"gtna:block/casings/radiant_naquadah_alloy_casing"',gt('block/multiblock/gcym/large_sifting_funnel')),
 ('MegaBathTank','mega_bath_tank','Mega Bath Tank','Chemical Bath / Ore Washer',[GT+'CHEMICAL_BATH_RECIPES',GT+'ORE_WASHER_RECIPES'],'Bonus.NONE','GTAABlocks.PUR_STERILE_CASING',ga('block/casing/pur_sterile_casing'),gt('block/multiblock/gcym/large_chemical_bath')),
 ('MegaBrewer','mega_brewer','Mega Brewer','Brewery / Fermenter',[GT+'BREWING_RECIPES',GT+'FERMENTING_RECIPES'],'Bonus.coil(0.85)','GTAABlocks.THERMAL_CONTAINMENT_CASING',ga('block/casing/thermal_containment_casing'),gt('block/multiblock/gcym/large_brewer')),
 ('MoltenCore','molten_core','Molten Core','Fluid Heater',[GT+'FLUID_HEATER_RECIPES'],'Bonus.coil(0.85)','GTAABlocks.ADVANCED_IRIDIUM_PLATED_CASING',ga('block/casing/advanced_iridium_plated_casing'),gt('block/multiblock/gcym/large_brewer')),
 ('CompoundDistillationFractionator','compound_distillation_fractionator','Compound Distillation Fractionator','Distillation Tower / Distillery',[GT+'DISTILLATION_RECIPES',GT+'DISTILLERY_RECIPES'],'Bonus.NONE','GTAABlocks.PUR_NAQUADAH_CASING',ga('block/casing/pur_naquadah_casing'),gt('block/multiblock/gcym/large_distillery')),
 ('NanoPhagocytosisPlant','nano_phagocytosis_plant','Nano Phagocytosis Plant','Macerator / IsaMill',[GT+'MACERATOR_RECIPES','isamillTypes()'],'Bonus.voltage(0.75)','GTAABlocks.PUR_NAQUADRIA_CASING',ga('block/casing/pur_naquadria_casing'),gt('block/multiblock/gcym/large_maceration_tower')),
 ('VortexMatterCentrifuge','vortex_matter_centrifuge','Vortex Matter Centrifuge','Centrifuge',[GT+'CENTRIFUGE_RECIPES'],'Bonus.NONE','GTAABlocks.ADVANCED_IRIDIUM_PLATED_CASING','"gtna:block/casings/molecular_casing"',gt('block/multiblock/gcym/large_centrifuge')),
 ('ChemicalComplex','chemical_complex','Chemical Complex','Large Chemical Reactor',[GT+'LARGE_CHEMICAL_RECIPES'],'Bonus.coil(0.85)','GTBlocks.CASING_PTFE_INERT',gt('block/casings/solid/machine_casing_inert_ptfe'),gt('block/multiblock/large_chemical_reactor')),
 ('CrackerHub','cracker_hub','Cracker Hub','Cracker',[GT+'CRACKING_RECIPES'],'Bonus.glass(0.95)','GTAABlocks.ADVANCED_IRIDIUM_PLATED_CASING','"gtna:block/casings/radiant_naquadah_alloy_casing"',gt('block/multiblock/cracking_unit')),
 ('CompoundExtremeCoolingUnit','compound_extreme_cooling_unit','Compound Extreme Cooling Unit','Vacuum Freezer',[GT+'VACUUM_RECIPES'],'Bonus.glass(0.95)','GTBlocks.CASING_ALUMINIUM_FROSTPROOF',gt('block/casings/solid/machine_casing_frost_proof'),gt('block/multiblock/gcym/mega_vacuum_freezer')),
 ('CrystalBuilder','crystal_builder','Crystal Builder','Autoclave',[GT+'AUTOCLAVE_RECIPES'],'Bonus.coil(0.85)','GTAABlocks.ADVANCED_IRIDIUM_PLATED_CASING','"gtna:block/casings/molecular_casing"',gt('block/multiblock/gcym/large_autoclave')),
 ('HorizontalCompressor','horizontal_compressor','Horizontal Compressor','Compressor',[GT+'COMPRESSOR_RECIPES'],'Bonus.NONE','GTBlocks.CASING_TUNGSTENSTEEL_ROBUST',gt('block/casings/solid/machine_casing_robust_tungstensteel'),gt('block/multiblock/gcym/large_material_press')),
]
ABIL={'Maintenance':'abilities(PartAbility.MAINTENANCE).setMaxGlobalLimited(1).setPreviewCount(1)',
 'InputBus':'abilities(PartAbility.IMPORT_ITEMS).setPreviewCount(1)','OutputBus':'abilities(PartAbility.EXPORT_ITEMS).setPreviewCount(1)',
 'InputHatch':'abilities(PartAbility.IMPORT_FLUIDS).setPreviewCount(1)','OutputHatch':'abilities(PartAbility.EXPORT_FLUIDS).setPreviewCount(1)',
 'Energy':'abilities(PartAbility.INPUT_ENERGY, PartAbility.INPUT_LASER).setPreviewCount(1)',
 'ParallelCon':'abilities(PartAbility.PARALLEL_HATCH).setMaxGlobalLimited(1).setPreviewCount(1)',
 'Muffler':'abilities(PartAbility.MUFFLER).setPreviewCount(1)'}
ORDER=['InputBus','OutputBus','InputHatch','OutputHatch','Maintenance','ParallelCon','Energy','Muffler']
def bonus_lines(b):
    if b=='Bonus.NONE': return []
    m=re.match(r'Bonus\.(\w+)\(([\d.]+)',b); kind,f=m.group(1),m.group(2); pct=round((1-float(f))*100)
    return {'coil':['Every heating coil tier: §a-%d%% time§7 (compounding)'%pct],
            'coilBoth':['Every heating coil tier: §a-%d%% time§7 and §b-%d%% EU§7 (compounding)'%(pct,pct)],
            'glass':['Every glass tier: §a-%d%% time§7 and §b-%d%% EU§7 (compounding)'%(pct,pct)],
            'glassCasing':['Every glass tier and every Component Assembly Line Casing tier:',' §a-%d%% time§7 and §b-%d%% EU§7 (compounding)'%(pct,pct)],
            'voltage':['Every voltage tier of the energy hatches: §a-%d%% time§7 and §b-%d%% EU§7 (compounding)'%(pct,pct)]}[kind]
out=[]; js={}
import importlib
for cls,mid,name,label,types,bonus,app,tex,ov in S:
    mb=open(R+mid+'.mb').read().rstrip('\n').split('\n')
    chars=set(''.join(mb))-set(', ~\n')
    rows=[l.split(',') for l in mb]
    js[mid]=[[rows[y][z] for y in range(len(rows))] for z in range(len(rows[0]))]
    w=[]
    for k,v in sorted(elements(cls).items()):
        if k not in chars: continue
        if 'buildHatchAdder' in v:
            hs,chain=hatch_info(v)
            base=java(mapping.norm(chain))
            hs=[h if h!='ExoticEnergy' else 'Energy' for h in hs]
            parts=[ABIL[h] for h in ORDER if h in hs]
            expr=base+''.join('\n                            .or(%s)'%p for p in parts)
        else:
            expr=java(mapping.norm(v))
        assert expr, (cls,k,v)
        w.append("                    .where('%s', %s)"%(k,expr))
    lines=bonus_lines(bonus)
    if 'slowType' in bonus or 'COMPONENT' in bonus: pass
    extra=''
    if cls=='IntegratedAssemblyFacility': lines.append('Component Assembly Line recipes get §61/16§7 of the parallels')
    tt='\n'.join('                    .info("%s")'%l for l in lines)
    types_j=', '.join(types)
    const=mid.upper()
    out.append(f'''    // ---------------- {name} (GT-Not-Leisure {cls}) ----------------
    public static final MultiblockMachineDefinition {const} = REGISTRATE
            .multiblock("{mid}", h -> new GTNLBonusMachine(h, {bonus}))
            .langValue("{name}")
            .rotationState(RotationState.NON_Y_AXIS)
            .recipeTypes({types_j})
            .recipeModifiers(GTNLWirelessMultiMachine::recipeModifier)
            .tooltips(ApexTooltips.of("{label}")
                    .info("§68 Parallels§7, §a500% Speed§7, §b60% EU Usage")
{tt + chr(10) if tt else ''}                    .info("A §bParallel Hatch§7 gives §616x§7 its parallels, and per hatch voltage tier:")
                    .info(" §a-25% time§7 (compounding), §b-2% EU")
                    .info("§aSupports Multi-Amp, Laser and Wireless Energy Hatches!")
                    .portedFrom("GT-Not-Leisure (GTNH addon)")
                    .author(GTAAGTNHMachines.GTNL_QYZG).build())
            .appearanceBlock({app})
            .pattern(definition -> GTAAStructures.pattern("gtnl_wireless", "{mid}")
                    .where('~', controller(blocks(definition.get())))
{chr(10).join(w)}
                    .where(' ', any())
                    .build())
            .modelProperty(GTMachineModelProperties.RECIPE_LOGIC_STATUS, RecipeLogic.Status.IDLE)
            .model(createWorkableCasingMachineModel({tex.replace(chr(34)+'gtna:', 'new ResourceLocation("gtna", "').replace(chr(34)+')', '")') if tex.startswith(chr(34)) else tex}{')' if tex.startswith(chr(34)) else ''}, {ov}))
            .register();
''')
open('/tmp/claude-0/gtnlgen/defs.java','w').write('\n'.join(out))
json.dump(js,open('/home/claude/gtaa/src/main/resources/gtapexadditions/structures/gtnl_wireless.json','w'),separators=(',',':'))
print(len(out),'machines')

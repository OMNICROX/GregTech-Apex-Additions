import sys; sys.path.insert(0,__import__('os').path.dirname(__file__))
from parse import *; from mapping import *
import collections
sel="AetronPressor ChemicalComplex CompoundDistillationFractionator CompoundExtremeCoolingUnit CrackerHub CrystalBuilder EngravingLaserPlant ExtremeElectricFurnace FieldForgePress GeminiContainmentSystem GiantElectrochemicalWorkstation HeavyRolling HighEnergyLaserLathe HorizontalCompressor IntegratedAssemblyFacility MagneticEnergyReactionFurnace MegaBathTank MegaBrewer MegaCanner MegaWiremill MoltenCore NanoPhagocytosisPlant PhaseChangeCube SmartSiftingHub SuperconductingElectromagnetism SuperconductingMagneticPresser VortexMatterCentrifuge".split()
need=collections.defaultdict(list)
for c in sel:
    miss=[]
    for k,v in elements(c).items():
        if 'buildHatchAdder' in v: v=hatch_info(v)[1]
        n=norm(v)
        if java(n) is None: miss.append(n); need[n].append(c)
    print(len(miss),c,miss)
print()
for k,v in sorted(need.items(),key=lambda kv:-len(kv[1])): print(len(v),k)

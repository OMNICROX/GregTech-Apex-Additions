"""GregTech add-ons on the tier pages, at the tier each one unlocks (V, 2026-12-10: "add the gt addons into the tiers
respective to when they unlock and importance"). Tiers come from the game's recipes (audit_tiers.py); texts from each
mod's own tooltips. Big ones are main quests, small ones optional.
Left out on purpose: GTCA's space miners / pumps and purification units (no recipes: GTAA's machines replace them), the
Mega LCR and SHD turbine (disabled duplicates). Extended Features' controllers that the mod leaves without a recipe get
theirs from apex_controller_recipes.js (2026-12-10)."""
GM, GU, EF, CA = 'gtmthings:', 'gtmutils:', 'extendedfeatures:', 'gtca:'

ROWS = {
    'lv': [
        ('gta_wireless', '&bWireless Energy', [GM + 'wireless_energy_binding_tool', GM + 'lv_wireless_energy_receive_cover'], [
            '&eGTM Things&r: power without cables. Every player has one wireless energy network. Energy goes in through a Wireless Energy Interface, and machines take it out again anywhere, in any dimension.',
            'A Wireless Energy Receiver is a cover for single-block machines (not below its own voltage). Bind receivers and hatches to your network with the binding tool or a data stick.',
        ], ['start'], 'main'),
        ('gta_interface', 'Wireless Energy Interface', [GM + 'wireless_energy_interface'], [
            'Receives energy from cables or generators and sends it into your wireless network. Put one next to your battery buffer.',
        ], ['gta_wireless'], 'quest'),
        ('gta_covers', 'Wireless Item and Fluid Covers', [GM + 'wireless_item_transfer_cover', GM + 'wireless_fluid_transfer_cover'], [
            'A cover that sends a machine\'s output straight to a container anywhere: sneak-right-click the container with the cover to bind it. The advanced ones take a filter card.',
        ], ['start'], 'opt'),
        ('gta_terminal', 'Advanced Terminal', [GM + 'advanced_terminal'], [
            'Builds a whole multiblock from your inventory when you use it on the controller. Its settings choose the coils, how many repeating layers (distillation towers, assembly lines), whether to leave out the hatches, and whether to take the blocks from your ME network.',
        ], ['start'], 'quest'),
        ('gta_huge_bus', 'Huge Input and Output Buses', [GM + 'lv_huge_item_import_bus', GM + 'lv_huge_item_export_bus'], [
            'Multiblock buses where each slot holds over two billion items. Every tier from LV to OpV; the dual hatch takes items and fluids in one.',
        ], ['start'], 'opt'),
        ('gta_miner', 'Digital Miner', [GM + 'lv_digital_miner'], [
            'GTM Things\' miner, built from the basic miner. LV, MV and HV versions.',
        ], ['start'], 'opt'),
        ('gta_universal', 'Universal Circuits', [EF + 'lv_universal_circuit'], [
            '&eExtended Features&r: a universal circuit counts as any circuit of its tier, so one stack fits every recipe. Made in the assembler from a circuit of that tier.',
        ], ['assembler'], 'opt'),
        ('gta_recycler', 'Recycler', [CA + 'lv_recycler'], [
            'Turns junk items into scrap. Scrap feeds the matter amplificator at IV.',
        ], ['start'], 'opt'),
    ],
    'mv': [
        ('gta_monitor', 'Wireless Energy Monitor', [GM + 'wireless_energy_monitor'], [
            'Shows what your wireless network holds and how much it used in the last minute, hour and day.',
        ], ['lv/gta_interface'], 'opt'),
        ('gta_greenhouse', 'Green House', [CA + 'green_house'], [
            'GTCA\'s multiblock farm: saplings and seeds in, logs and crops out, with no farm to build. MV.',
        ], ['start'], 'quest'),
        ('gta_coke_oven', 'Industrial Coke Oven', [CA + 'industrial_coke_oven'], [
            'Coke, charcoal, creosote and coal gas in bulk, from LV recipes up to HV.',
        ], ['start'], 'opt'),
    ],
    'hv': [
        ('gta_polymerizer', 'Polymerizer', [CA + 'polymerizer'], [
            '&eGTCA&r (GregTech Community Additions): an HV machine for plastics (it takes EV pumps), polyethylene to PTFE.',
        ], ['start'], 'opt'),
        ('gta_wireless_hatch', 'Wireless Energy Hatches', [GM + 'lv_2a_wireless_energy_input_hatch', GM + 'lv_2a_wireless_energy_output_hatch'], [
            'The multiblock version: a wireless energy hatch powers a multiblock from your network, and a wireless dynamo hatch puts a generator\'s output into it. Bind them with a data stick.',
            'From here every tier has them, up to 16 amps, and from IV wireless laser hatches of thousands of amps.',
        ], ['lv/gta_wireless'], 'main'),
        ('gta_programmable', 'Programmable Cover and Virtual Item Provider', [GM + 'programmable_cover', GM + 'virtual_item_provider'], [
            'The virtual item provider stands in for a catalyst or circuit in a programmable hatch (LuV and up); the programmable cover is its partner for single machines.',
        ], ['start'], 'opt'),
        ('gta_pressurizer', 'Steam Pressurizer', [CA + 'steam_pressurizer'], [
            'Makes high pressure steam for GTCA\'s machines.',
        ], ['start'], 'opt'),
        ('gta_thermal', 'Thermal Reactor', [CA + 'thermal_reactor'], [
            'Breaks red mud slurry, the waste of bauxite processing, back into aluminium, iron and nickel. Recipes from HV to ZPM.',
        ], ['start'], 'opt'),
        ('gta_mega_cracker', 'Mega Oil Cracking Unit', [CA + 'mega_oil_cracking_unit'], [
            'A much bigger cracker, made from the Cracker.',
        ], ['cracker'], 'opt'),
    ],
    'ev': [
        ('gta_rpp', 'Rock Processing Plant', [EF + 'rock_processing_plant'], [
            'Extended Features: turns the stone and rock a rock breaker makes into useful dusts and gases (silicon, magnesium, sulfur, oxygen...), every step in one machine, with parallels.',
        ], ['start'], 'quest'),
        ('gta_me_buffer', 'ME Export Buffer', [GM + 'me_export_buffer'], [
            'An output that puts a multiblock\'s products straight into your ME network.',
        ], ['start'], 'quest'),
        ('gta_isamill', '&eIsaMill and Flotation Cell', [CA + 'isamill', CA + 'flotation_cell_regulator'], [
            'The big ore line. The IsaMill grinds crushed ore into milled ore; the Flotation Cell turns milled ore into froth, which gives far more of an ore\'s rare metals than plain processing.',
            'The only machines for milled ores and froths in this pack. Recipes run from EV to ZPM.',
        ], ['start'], 'main'),
        ('gta_gas_collector', 'Large Gas Collector', [EF + 'large_gas_collector'], [
            'Extended Features: a bigger gas collector for air, nether air and ender air, with parallels.',
        ], ['start'], 'opt'),
    ],
    'iv': [
        ('gta_omnibreaker', 'Omni-breaker', [GU + 'omnibreaker'], [
            '&eGTM Utils&r: a powered tool that mines anything instantly, and holds several tools in one. Right-click breaks single blocks.',
        ], ['start'], 'quest'),
        ('gta_nano_forge', '&eNano Forge', [CA + 'nano_forge'], [
            'Makes nanites: silver, gold and carbon here, more kinds later. The only source of them.',
        ], ['start'], 'main'),
        ('gta_comet', 'COMET', [CA + 'comet'], [
            'A particle shooter laid out like a fusion reactor: protons, neutrons, electrons and ions for the recipes that need them. IV to UV.',
        ], ['start'], 'opt'),
        ('gta_uu', 'Matter Amplificator and Fabricator', [CA + 'iv_matter_amplificator', CA + 'iv_matter_fabricator'], [
            'Scrap becomes UU amplifier, and UU amplifier with power becomes UU-matter.',
        ], ['lv/gta_recycler'], 'opt'),
        ('gta_aebf', 'Advanced EBF', [CA + 'advanced_ebf'], [
            'A bigger, faster Electric Blast Furnace, crafted from the plain ones.',
        ], ['start'], 'opt'),
        ('gta_heat_exchanger', 'Extreme Heat Exchanger', [CA + 'extreme_heat_exchanger'], [
            'Cools hot fluids and turns water into supercritical steam.',
        ], ['start'], 'opt'),
    ],
    'luv': [
        ('gta_synthesis', '&eSynthesis Vessel', [EF + 'synthesis_vessel'], [
            'A chemical plant built on the Large Chemical Reactor: it runs whole chemical lines (the platinum group metals, for one) in a single cycle, with perfect overclocks.',
        ], ['start'], 'main'),
        ('gta_uda', 'Universal Disassembly Machine', [EF + 'universal_disassembly_machine'], [
            'Takes a machine or a component apart into what it was made of. Disassembling a machine needs an energy hatch of that machine\'s tier.',
        ], ['start'], 'opt'),
        ('gta_optical', 'Wireless Optical Hatches', [EF + 'luv_wireless_data_transmissor', EF + 'luv_wireless_data_receptor'], [
            'Research data without optical cable: a transmissor scans its range (right-click it with an empty hand) and links every receptor and data access hatch it finds. The Expanded Assembly Line takes its data through a receptor.',
        ], ['start'], 'quest'),
        ('gta_mdr', 'Matrix Data Relay', [EF + 'matrix_data_relay'], [
            'Your own wireless databank: up to six data access hatches, broadcast through the transmissors. It needs a constant supply of PCB coolant.',
        ], ['gta_optical'], 'opt'),
        ('gta_tag_stocking', 'ME Tag Stocking Bus and Hatch', [GU + 'me_tag_stocking_input_bus', GU + 'me_tag_stocking_input_hatch'], [
            'Stocking buses that take from your ME network by tag: whitelist "every ingot", and the multiblock always has them.',
        ], ['start'], 'opt'),
        ('gta_prog_hatch', 'Programmable Hatch', [GM + 'luv_programmablec_hatch'], [
            'One input hatch that runs many different recipes, each from its own circuit or catalyst, as the pattern says.',
        ], ['hv/gta_programmable'], 'opt'),
    ],
    'zpm': [
        ('gta_ram', 'Robust Alloy Materializer', [EF + 'robust_alloy_materializer'], [
            'The alloy blast smelter\'s recipes with perfect overclocks and batching.',
        ], ['start'], 'opt'),
        ('gta_ccm', 'Configurable Cleaning Maintenance Hatch', [EF + 'configurable_cleaning_maintenance_hatch'], [
            'A maintenance hatch that keeps a multiblock clean (no cleanroom needed) and lets you set its duration multiplier.',
        ], ['start'], 'opt'),
        ('gta_pattern_buffer', 'Expanded ME Pattern Buffer', [GU + 'expanded_me_pattern_buffer', GU + 'expanded_me_pattern_buffer_proxy'], [
            'A pattern buffer with far more patterns. Link proxies to it with a data stick and one buffer serves many machines.',
        ], ['start'], 'quest'),
        ('gta_expanded_assline', '&eExpanded Assembly Line', [EF + 'expanded_assembly_line'], [
            'An assembly line that does not need ordered inputs and works with AE2 stocking hatches. It takes its research data through a Wireless Optical Receptor and has parallels and batching.',
        ], ['luv/gta_optical'], 'main'),
        ('gta_wireless_computation', 'Wireless Computation Hatches', [GM + 'wireless_computation_transmitter_hatch', GM + 'wireless_computation_receiver_hatch'], [
            'Computation from your research station to a machine without optical cable. Bind the pair with a data stick.',
        ], ['start'], 'opt'),
    ],
    'uv': [
        ('gta_pcb', '&ePCB Factory', [CA + 'pcb_factory_mki'], [
            'Makes printed circuit boards in bulk, every kind from plastic to wetware. MK II and MK III do the later boards.',
        ], ['start'], 'main'),
    ],
    'uhv': [
        ('gta_web', 'WEB Hub and Receiver', [GU + 'web_hub', GU + 'web_receiver'], [
            'GTM Utils\' energy bridge: the hub puts energy into a wireless network on a frequency, receivers on the same frequency take it out. Give the hub its coolant before you turn it on.',
        ], ['start'], 'opt'),
        ('gta_tegmark', '&eTegmark Forge', [CA + 'tegmark_forge'], [
            'Builds ethereal metals out of particles: adamantium, orundum and ohriharukon.',
        ], ['start'], 'main'),
        ('gta_pcb3', 'PCB Factory MK III', [CA + 'pcb_factory_mkiii'], [
            'The last PCB factory, for the newest boards.',
        ], ['uv/gta_pcb'], 'opt'),
    ],
    'uev': [
        ('gta_optical', '&eOptical Circuits', [CA + 'optical_processor', CA + 'optical_mainframe'], [
            'GTCA\'s circuit line after wetware: optical boards, SMDs and CPUs make optical processors, assemblies, supercomputers and mainframes.',
        ], ['start'], 'main'),
    ],
}


def add(chapters):
    byc = {c.key: c for c in chapters}
    for ck, rows in ROWS.items():
        C = byc[ck]
        for key, title, tasks, desc, deps, kind in rows:
            C.q(key, title, tasks, desc, deps, kind=kind)

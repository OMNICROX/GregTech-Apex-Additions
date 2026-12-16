// Apex Ascension - controller recipes for multiblocks that have recipes but no way to build them (GTCA's Green House,
// Extended Features' Rock Processing Plant, Synthesis Vessel, Universal Disassembly Machine, Robust Alloy Materializer,
// Matrix Data Relay and their hatches;
// IsaMill, Flotation Cell Regulator and Nano Forge; GTNA's Cold Ice Freezer and Leap Forward One Blast Furnace).
// GTAA's jar adds the same recipes, but on 2026-11-30 the game dropped those six (and GTCA's own) without an error,
// while the Expanded Assembly Line's from the same code loaded. Adding them here, after the mods load, works around it.

ServerEvents.recipes(event => {
  let add = (out, mod, fn) => {
    if (!Platform.isLoaded(mod) || !Item.exists(out)) { console.info(`[APEX-CONTROLLERS] skipped ${out}`); return }
    try { fn(event.recipes.gtceu.assembler(`apex:controller/${out.replace(':', '_')}`)); console.info(`[APEX-CONTROLLERS] added ${out}`) }
    catch (e) { console.error(`[APEX-CONTROLLERS] failed ${out}: ${e}`) }
  }
  let V = GTValues.VA

  add('gtca:green_house', 'gtca', r => r
    .itemInputs('gtceu:mv_machine_hull', '4x gtceu:aluminium_plate', '4x gtceu:cupronickel_single_cable', '4x minecraft:glass', '2x #gtceu:circuits/mv')
    .itemOutputs('gtca:green_house').duration(400).EUt(V[GTValues.MV]))
  add('gtna:cold_ice_freezer', 'gtna', r => r
    .itemInputs('gtceu:mv_machine_hull', '2x gtceu:mv_electric_pump', '4x gtceu:aluminium_plate', '4x minecraft:blue_ice', '2x #gtceu:circuits/mv')
    .itemOutputs('gtna:cold_ice_freezer').duration(400).EUt(V[GTValues.MV]))
  add('gtna:leap_forward_one_blast_furnace', 'gtna', r => r
    .itemInputs('gtceu:primitive_blast_furnace', '4x gtceu:steel_plate', '#gtceu:circuits/lv')
    .itemOutputs('gtna:leap_forward_one_blast_furnace').duration(200).EUt(V[GTValues.LV]))
  add('gtca:isamill', 'gtca', r => r
    .itemInputs('gtceu:iv_machine_hull', '4x gtceu:iv_electric_motor', '4x gtceu:tungsten_steel_gear', '2x #gtceu:circuits/iv')
    .itemOutputs('gtca:isamill').duration(600).EUt(V[GTValues.EV]))
  // the IsaMill's structure takes this block; GTCA gives it no recipe
  add('gtca:isa_mill_airintake', 'gtca', r => r
    .itemInputs('gtceu:ev_machine_hull', '2x gtceu:tungsten_steel_rotor', 'gtceu:iv_electric_motor', '4x gtceu:tungsten_steel_plate')
    .itemOutputs('gtca:isa_mill_airintake').duration(400).EUt(V[GTValues.EV]))
  add('gtca:flotation_cell_regulator', 'gtca', r => r
    .itemInputs('gtceu:iv_machine_hull', '4x gtceu:iv_electric_pump', '8x gtceu:stainless_steel_plate', '2x #gtceu:circuits/iv')
    .itemOutputs('gtca:flotation_cell_regulator').duration(600).EUt(V[GTValues.EV]))
  add('gtca:nano_forge', 'gtca', r => r
    .itemInputs('gtceu:luv_machine_hull', '2x gtceu:luv_field_generator', '8x gtceu:hsss_plate', '4x #gtceu:circuits/luv')
    .itemOutputs('gtca:nano_forge').duration(800).EUt(V[GTValues.IV]))

  // ---- Extended Features (2026-12-10, V): turned on in config/extendedfeatures.yaml but the mod gives these no recipe.
  // Tiers follow the recipes each one runs; ingredients follow GregTech's own controllers of that tier.
  let A = (tier, n) => Fluid.of('gtceu:soldering_alloy', n)
  add('extendedfeatures:rock_processing_plant', 'extendedfeatures', r => r   // rock processing recipes are EV
    .itemInputs('gtceu:ev_machine_hull', 'gtceu:large_maceration_tower', '2x gtceu:ev_conveyor_module', '2x gtceu:ev_electric_motor', '4x #gtceu:circuits/ev', '8x gtceu:tungsten_steel_plate')
    .inputFluids(A('ev', 576)).itemOutputs('extendedfeatures:rock_processing_plant').duration(600).EUt(V[GTValues.EV]))
  add('extendedfeatures:synthesis_vessel', 'extendedfeatures', r => r   // whole chemical lines in one cycle: LuV
    .itemInputs('gtceu:luv_machine_hull', 'gtceu:large_chemical_reactor', '4x gtceu:luv_electric_pump', '2x gtceu:luv_field_generator', '4x #gtceu:circuits/luv', '8x gtceu:polybenzimidazole_plate')
    .inputFluids(A('luv', 1152)).itemOutputs('extendedfeatures:synthesis_vessel').duration(800).EUt(V[GTValues.LuV]))
  add('extendedfeatures:universal_disassembly_machine', 'extendedfeatures', r => r   // its recipes start at LuV
    .itemInputs('gtceu:luv_machine_hull', '4x gtceu:luv_robot_arm', '2x gtceu:luv_sensor', '4x #gtceu:circuits/luv', '8x gtceu:hsss_plate')
    .inputFluids(A('luv', 1152)).itemOutputs('extendedfeatures:universal_disassembly_machine').duration(800).EUt(V[GTValues.LuV]))
  add('extendedfeatures:robust_alloy_materializer', 'extendedfeatures', r => r   // alloy blast smelter with perfect overclocks: ZPM
    .itemInputs('gtceu:zpm_machine_hull', 'gtceu:alloy_blast_smelter', '4x gtceu:molybdenum_disilicide_coil_block', '2x gtceu:zpm_field_generator', '4x #gtceu:circuits/zpm', '8x gtceu:naquadah_alloy_plate')
    .inputFluids(A('zpm', 2304)).itemOutputs('extendedfeatures:robust_alloy_materializer').duration(1000).EUt(V[GTValues.ZPM]))
  add('extendedfeatures:matrix_data_relay', 'extendedfeatures', r => r   // wireless databank, LuV transmissors and up
    .itemInputs('gtceu:luv_machine_hull', 'gtceu:data_bank', '2x gtceu:advanced_data_access_hatch', '4x gtceu:luv_emitter', '4x #gtceu:circuits/luv', '16x gtceu:normal_optical_pipe')
    .inputFluids(A('luv', 1152)).itemOutputs('extendedfeatures:matrix_data_relay').duration(800).EUt(V[GTValues.LuV]))
  // the parts that go with them: wireless optical hatches (the Expanded Assembly Line needs a receptor), the bigger data
  // access hatches and the configurable cleaning maintenance hatch
  ;[['luv', 'luv', 'gtceu:advanced_data_access_hatch'], ['zpm', 'zpm', 'gtceu:advanced_data_access_hatch'], ['uv', 'uv', 'gtceu:advanced_data_access_hatch']].forEach(([t, c, hatch]) => {
    let T = { luv: GTValues.LuV, zpm: GTValues.ZPM, uv: GTValues.UV, uhv: GTValues.UHV }[t]
    add(`extendedfeatures:${t}_wireless_data_receptor`, 'extendedfeatures', r => r
      .itemInputs(`gtceu:${t}_machine_hull`, `2x gtceu:${t}_sensor`, `2x #gtceu:circuits/${c}`, '8x gtceu:normal_optical_pipe')
      .inputFluids(A(t, 576)).itemOutputs(`extendedfeatures:${t}_wireless_data_receptor`).duration(400).EUt(V[T]))
    add(`extendedfeatures:${t}_wireless_data_transmissor`, 'extendedfeatures', r => r
      .itemInputs(`gtceu:${t}_machine_hull`, hatch, `2x gtceu:${t}_emitter`, `2x #gtceu:circuits/${c}`, '8x gtceu:normal_optical_pipe')
      .inputFluids(A(t, 576)).itemOutputs(`extendedfeatures:${t}_wireless_data_transmissor`).duration(400).EUt(V[T]))
  })
  ;[['zpm', 'gtceu:advanced_data_access_hatch'], ['uv', 'extendedfeatures:zpm_data_access_hatch'], ['uhv', 'extendedfeatures:uv_data_access_hatch']].forEach(([t, prev]) => {
    let T = { luv: GTValues.LuV, zpm: GTValues.ZPM, uv: GTValues.UV, uhv: GTValues.UHV }[t]
    add(`extendedfeatures:${t}_data_access_hatch`, 'extendedfeatures', r => r
      .itemInputs(`gtceu:${t}_machine_hull`, prev, `4x #gtceu:circuits/${t}`, '16x gtceu:normal_optical_pipe')
      .inputFluids(A(t, 1152)).itemOutputs(`extendedfeatures:${t}_data_access_hatch`).duration(600).EUt(V[T]))
  })
  add('extendedfeatures:configurable_cleaning_maintenance_hatch', 'extendedfeatures', r => r
    .itemInputs('gtceu:cleaning_maintenance_hatch', 'gtceu:configurable_maintenance_hatch', '2x #gtceu:circuits/zpm')
    .inputFluids(A('zpm', 1152)).itemOutputs('extendedfeatures:configurable_cleaning_maintenance_hatch').duration(600).EUt(V[GTValues.ZPM]))
})

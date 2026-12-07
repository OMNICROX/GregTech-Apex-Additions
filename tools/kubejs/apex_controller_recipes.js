// Apex Ascension - controller recipes for multiblocks that have recipes but no way to build them (GTCA's Green House,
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
})

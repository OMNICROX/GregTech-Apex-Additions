// priority: -180
// Apex Ascension - Ender IO (added 2026-12-10, replaces Pipez): conduits for every stage, no free power.
// Tiers come from apex_v13_integration.js (MODS.enderio): item, fluid and redstone conduits stay on the crafting
// table, the Energy Conduit and Tier 1 extraction upgrade are LV, Pressurized Fluid Conduit and Tier 2 MV, Ender
// Fluid Conduit and Tier 3 HV, Tier 4 EV (Assembler, original ingredients + soldering alloy). Machines (and the
// Void / Ensouled Chassis they are built on) are early MV; the Basic Capacitor and Basic Capacitor Bank mid LV,
// Double Layer / Advanced bank MV, Octadic / Vibrant bank HV. The Primitive Alloy Smelter stays handcrafted.
// Removed here: every Ender IO generator (Stirling Generator, Soul Engine, the three Photovoltaic Modules and their
// plate / composite). Ender IO machines take GregTech power instead (GT cables and machines feed FE blocks).
// Hidden from JEI in client_scripts/apex_enderio_hide.js and from NEI in config/notenoughitems-hidden.txt.
const APEX_ENDERIO_REMOVED = ['enderio:stirling_generator', 'enderio:soul_engine', 'enderio:energetic_photovoltaic_module',
  'enderio:pulsating_photovoltaic_module', 'enderio:vibrant_photovoltaic_module', 'enderio:photovoltaic_plate',
  'enderio:photovoltaic_composite']

// Ender IO's own silicon only comes from the SAG Mill (MV here), and copper alloy, redstone alloy and conductive alloy
// all need it, so the Yeta Wrench, Redstone Conduit and Energy Conduit would wait for MV. GregTech's silicon dust (LV:
// ore byproducts in the centrifuge, asbestos and fuller's earth) counts as silicon for Ender IO's alloy smelting.
ServerEvents.tags('item', event => {
  if (!Platform.isLoaded('enderio')) return
  event.add('forge:silicon', 'gtceu:silicon_dust')
})

ServerEvents.recipes(event => {
  if (!Platform.isLoaded('enderio')) return
  APEX_ENDERIO_REMOVED.forEach(id => {
    event.remove({ output: id })
    event.remove({ input: id })
  })
  console.info('[APEX-ENDERIO] generators removed; conduit tiers come from apex_v13_integration.js')
})

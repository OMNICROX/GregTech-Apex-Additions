// priority: -180
// Apex Ascension - Extra Utilities Reborn cleanup (after apex_v13_integration.js at -160 and apex_exu_missing.js at
// -170, which make recipes for some of these).
// Gone: the compressed blocks (GregTech and storage mods cover bulk storage), the Ender Quarry with its upgrades,
// markers and pump (mining is GregTech's job: miners, the Space Elevator), and the FE-power blocks that have nothing
// left to power (Wireless FE Battery, Electrical Furnace, Resonator and its two stones), and the Mechanical Miner,
// Mechanical User and speed upgrades (they skip progression).
// Kept: Angel Block, both Chicken Wing Rings (the Advanced one goes into GTAA's Angel Ring), the tools, glass, drums,
// spikes, trash cans and the Enchanter.
// Hidden from JEI in client_scripts/apex_exu_cleanup_hide.js and from NEI in config/notenoughitems-hidden.txt.
// Delete this file (and those two) to bring everything back.
const APEX_EXU_REMOVED = [
  /^extrautilitiesreborn:(double_|triple_|quadruple_|quintuple_|sextuple_|septuple_|octuple_)?compressed_/,
  /^extrautilitiesreborn:ender_quarry/,
  'extrautilitiesreborn:ender_marker', 'extrautilitiesreborn:ender_thermic_pump', 'extrautilitiesreborn:ender_core',
  'extrautilitiesreborn:ender_infused_obsidian', 'extrautilitiesreborn:diamond_edged_computational_matrix',
  'extrautilitiesreborn:wireless_fe_battery', 'extrautilitiesreborn:electrical_furnace',
  'extrautilitiesreborn:resonator', 'extrautilitiesreborn:stoneburnt', 'extrautilitiesreborn:quartzburnt',
  // automation that skips GregTech progression: block breaker / clicker and the speed upgrades
  'extrautilitiesreborn:mechanical_miner', 'extrautilitiesreborn:mechanical_user',
  'extrautilitiesreborn:upgrade_base', 'extrautilitiesreborn:speed_upgrade',
  'extrautilitiesreborn:enchanted_speed_upgrade', 'extrautilitiesreborn:super_speed_upgrade'
]

ServerEvents.recipes(event => {
  APEX_EXU_REMOVED.forEach(out => event.remove({ output: out }))
  // the reverse recipes (compressed block -> nine of the lower one) and anything else that eats a removed item
  APEX_EXU_REMOVED.forEach(inp => event.remove({ input: inp }))

  // Stone Spikes were made from Compressed Cobblestone
  if (Item.exists('extrautilitiesreborn:stone_spikes')) {
    event.remove({ output: 'extrautilitiesreborn:stone_spikes' })
    event.recipes.gtceu.assembler('apex:exu/stone_spikes')
      .itemInputs('3x minecraft:stone_sword', '2x minecraft:smooth_stone')
      .itemOutputs('4x extrautilitiesreborn:stone_spikes')
      .circuit(3).duration(200).EUt(30)
  }
  console.info('[APEX-EXU] cleanup: compressed blocks, Ender Quarry line and FE blocks removed')
})

// Apex Ascension - hide what server_scripts/apex_exu_cleanup.js removes, plus the Extra Utilities Reborn items that
// have no recipe and no use here (creative-only blocks, Rainbow Generator parts, Ender Lilly growth stages).
JEIEvents.hideItems(event => {
  event.hide(/^extrautilitiesreborn:(double_|triple_|quadruple_|quintuple_|sextuple_|septuple_|octuple_)?compressed_/)
  event.hide(/^extrautilitiesreborn:ender_quarry/)
  event.hide(/^extrautilitiesreborn:rainbow_(generator_top|generator_bottom|stone)$/)
  event.hide(/^extrautilitiesreborn:ender_lilly_(stage_\d|end_stone)$/)
  ;['ender_marker', 'ender_thermic_pump', 'ender_core', 'ender_infused_obsidian', 'diamond_edged_computational_matrix',
    'wireless_fe_battery', 'electrical_furnace', 'resonator', 'stoneburnt', 'quartzburnt', 'chunk_loading_ward',
    'mechanical_miner', 'mechanical_user', 'upgrade_base', 'speed_upgrade', 'enchanted_speed_upgrade', 'super_speed_upgrade']
    .forEach(n => { if (Item.exists('extrautilitiesreborn:' + n)) event.hide('extrautilitiesreborn:' + n) })
})

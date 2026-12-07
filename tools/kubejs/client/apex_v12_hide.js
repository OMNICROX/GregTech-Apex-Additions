// Apex Ascension 1.2 - hide disabled multiblocks from JEI (list matches server_scripts/apex_v12_gating.js)
JEIEvents.hideItems(event => {
  [
    'gtna:blaze_blast_furnace',
    'gtna:steam_elevator_entity_crusher_module_i', 'gtna:steam_elevator_entity_crusher_module_ii',
    'gtna:steam_elevator_entity_crusher_module_iii',
    'gtna:steam_elevator_oil_drill_module_i', 'gtna:steam_elevator_oil_drill_module_ii',
    'gtna:steam_elevator_oil_drill_module_iii',
    'gtca:shd_turbine', 'gtca:mega_lcr',
    'extendedfeatures:advanced_conservatory'
  ].forEach(id => { if (Item.exists(id)) event.hide(id) })
  if (Platform.isLoaded('gtse')) event.hide(/^gtse:/)
})

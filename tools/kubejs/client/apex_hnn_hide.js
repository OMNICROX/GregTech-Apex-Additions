// Apex Ascension - HNN's own blank data model is replaced by the dimension blanks.
// The Horizon blank belonged to Echoes of Horizons (removed). Its id stays registered for old worlds, hidden.
JEIEvents.hideItems(event => { ['hostilenetworks:blank_data_model', 'kubejs:horizon_data_model'].forEach(id => { try { event.hide(id) } catch (e) {} }) })

ItemEvents.tooltip(event => {
  const tip = (id, text) => event.add(id, Text.gray(text))
  tip('kubejs:overworld_data_model', 'Right-click a mob in the Overworld to attune.')
  tip('kubejs:nether_data_model', 'Right-click a mob in the Nether to attune.')
  tip('kubejs:end_data_model', 'Right-click a mob in the End to attune.')
  tip('kubejs:twilight_data_model', 'Right-click a mob in the Twilight Forest to attune.')
  tip('kubejs:undergarden_data_model', 'Right-click a mob in the Undergarden to attune.')
  tip('kubejs:horizon_data_model', 'Unused: Echoes of Horizons is no longer in the pack.')
  tip('kubejs:boss_data_model', 'Right-click a boss to attune (any dimension). A boss model also lets the Extreme Entity Crusher farm that boss.')
  tip('kubejs:master_data_model', 'Right-click ANY mob to attune, bosses included.')
  ;['nether_star', 'dragon_egg', 'ancient_anima', 'void_thorn', 'blazing_eye', 'obsidian_heart'].forEach(k => {
    tip(`kubejs:${k}_shard`, '9 shards make a fragment.')
    tip(`kubejs:${k}_fragment`, '9 fragments make the full item.')
  })
})

// Apex Ascension - Hostile Neural Networks items: dimension blank data models and boss shards.
StartupEvents.registry('item', event => {
  const blanks = {
    overworld: ['Overworld Blank Data Model', 'common'], nether: ['Nether Blank Data Model', 'common'],
    end: ['End Blank Data Model', 'uncommon'], twilight: ['Twilight Blank Data Model', 'uncommon'],
    undergarden: ['Undergarden Blank Data Model', 'uncommon'], horizon: ['Horizon Blank Data Model (unused)', 'common'],
    boss: ['Boss Blank Data Model', 'rare'], master: ['Master Blank Data Model', 'epic']
  }
  Object.keys(blanks).forEach(k => {
    const b = event.create(`${k}_data_model`).displayName(blanks[k][0]).rarity(blanks[k][1]).maxStackSize(16)
    if (k === 'master') b.glow(true)
  })
  const shards = {
    nether_star: 'Nether Star', dragon_egg: 'Dragon Egg', ancient_anima: 'Ancient Anima',
    void_thorn: 'Void Thorn', blazing_eye: 'Blazing Eye', obsidian_heart: 'Obsidian Heart'
  }
  Object.keys(shards).forEach(k => {
    event.create(`${k}_shard`).displayName(`${shards[k]} Shard`).rarity('uncommon')
    event.create(`${k}_fragment`).displayName(`${shards[k]} Fragment`).rarity('rare').glow(true)
  })
})

// Apex Ascension - ore veins for materials that had ore blocks but no vein, so nothing in the world gave them
// (found with tools/recipes/check.py, 2026-11-29): GTCA's Endium, Vinteum and Strange Crystal, and GregTech's Trona.
// Uses the mods' own ore blocks for the GTCA metals (their GregTech material objects are not reachable by name here).
// Only applies to newly generated chunks.

GTCEuServerEvents.oreVeins(event => {
  let B = id => () => Block.getBlock(id)
  let add = (id, mods, fn) => {
    if (!mods.every(m => Platform.isLoaded(m))) { console.info(`[APEX-ORES] skipped ${id} (mod missing)`); return }
    try { event.add(`apex:${id}`, fn); console.info(`[APEX-ORES] added ${id}`) }
    catch (e) { console.error(`[APEX-ORES] failed ${id}: ${e}`) }
  }

  // ---------------- The End: endium and trona ----------------
  add('endium_trona_vein', ['gtca'], v => {
    v.weight(40).clusterSize(32).density(0.3).layer('endstone').heightRangeUniform(5, 80)
    v.layeredVeinGenerator(g => g.buildLayerPattern(p => p
      .layer(l => l.weight(3).block(B('gtca:endstone_endium_ore')).size(2, 4))
      .layer(l => l.weight(2).mat(GTMaterials.Trona).size(1, 3))
      .layer(l => l.weight(1).mat(GTMaterials.Lithium).size(1, 2))))
    v.surfaceIndicatorGenerator(i => i.surfaceRock(GTMaterials.Trona).placement('above'))
  })

  // ---------------- Overworld, deepslate: vinteum and strange crystal ----------------
  add('vinteum_strange_crystal_vein', ['gtca'], v => {
    v.weight(20).clusterSize(28).density(0.25).layer('deepslate').heightRangeUniform(-60, -10)
    v.layeredVeinGenerator(g => g.buildLayerPattern(p => p
      .layer(l => l.weight(3).block(B('gtca:deepslate_vinteum_ore')).size(2, 4))
      .layer(l => l.weight(1).block(B('gtca:deepslate_strange_crystal_ore')).size(1, 2))
      .layer(l => l.weight(1).mat(GTMaterials.Amethyst).size(1, 2))))
  })
})

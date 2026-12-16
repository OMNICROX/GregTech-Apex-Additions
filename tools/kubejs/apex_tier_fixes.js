// priority: 0
// Apex Ascension - recipes moved to the tier that uses them (2026-12-10).
//
// GTNA's Mutated Living Solder is a UIV mixer recipe, but 43 recipes at UHV and UEV voltage need it (the restraint
// device, the GT-Not-Leisure machines of the UEV page...). Its own inputs are UHV at most, so the mixer recipe runs at
// UHV now. Only the voltage changes; amperage, time and ingredients stay. Runs before apex_gt_duration_curve.js.

const APEX_TIER_FIXES = {
  'gtna:mixer/godforge_chain/mutated_living_solder': 'UHV'
}

ServerEvents.recipes(event => {
  Object.keys(APEX_TIER_FIXES).forEach(id => {
    let volt = GTValues.VA[GTValues[APEX_TIER_FIXES[id]]]
    let found = 0
    event.forEachRecipe({ id: id }, r => {
      try {
        let eu = r.json.get('tickInputs').getAsJsonObject().get('eu').getAsJsonArray()
        for (let i = 0; i < eu.size(); i++) {
          let entry = eu.get(i).getAsJsonObject()
          let c = entry.get('content')
          if (c.isJsonPrimitive()) entry.addProperty('content', volt)
          else c.getAsJsonObject().addProperty('voltage', volt)
        }
        r.changed = true
        found++
      } catch (e) {
        console.warn(`[APEX-TIERS] could not change ${id}: ${e}`)
      }
    })
    console.info(`[APEX-TIERS] ${id} -> ${APEX_TIER_FIXES[id]} (${found} recipe${found == 1 ? '' : 's'})`)
  })
})

// priority: -170
// Apex Ascension - Extra Utilities Reborn: recipes for the things the mod only hands out in the world
//
// The mod gives the Division Sigil when a Wither dies and Drops of Evil from its own mob-drop code, and it makes its
// three special ingots, magical wood and the like in the world, so JEI shows no recipe for any of them and nothing can
// be automated. These GregTech recipes sit beside the mod's own ways (which still work). They open the chain
//   Division Sigil -> Unstable Ingot -> Healing Axe (the pack's Assembler recipe, IV).
// Left alone on purpose: the generators and solar panels (free power, removed by apex_exu_generators.js) and the
// Chunk Loading Ward.

ServerEvents.recipes(event => {
  const X = 'extrautilitiesreborn:'
  const gt = event.recipes.gtceu
  const id = name => `apex:exu/${name}`

  // Division Sigil: the mod hands it out in loot chests, so it is not gated: a crafting-table recipe at any tier
  // (2026-11-30), and in bulk a nether star makes four (each Unstable Ingot uses one up)
  event.shaped(`${X}devision_sigil`, ['OGO', 'GEG', 'OGO'], {
    O: 'minecraft:obsidian', G: 'minecraft:gold_ingot', E: 'minecraft:ender_eye'
  }).id(id('devision_sigil_crafting'))
  gt.assembler(id('devision_sigil'))
    .itemInputs('minecraft:nether_star', '4x gtceu:gold_plate', '4x minecraft:obsidian')
    .inputFluids(Fluid.of('gtceu:redstone', 576))
    .itemOutputs(`4x ${X}devision_sigil`)
    .duration(400).EUt(1920)

  // Drop of Evil
  gt.mixer(id('drop_of_evil'))
    .itemInputs('4x minecraft:soul_sand', 'gtceu:coal_dust', 'minecraft:blaze_powder')
    .inputFluids(Fluid.of('minecraft:lava', 250))
    .itemOutputs(`${X}drop_of_evil`)
    .duration(200).EUt(480)

  // the three ingots
  gt.alloy_smelter(id('evil_infused_iron_ingot'))
    .itemInputs('minecraft:iron_ingot', `${X}drop_of_evil`)
    .itemOutputs(`${X}evil_infused_iron_ingot`)
    .duration(200).EUt(120)
  gt.chemical_bath(id('demon_ingot'))
    .itemInputs('minecraft:gold_ingot')
    .inputFluids(Fluid.of('minecraft:lava', 1000))
    .itemOutputs(`${X}demon_ingot`)
    .duration(400).EUt(480)
  gt.alloy_smelter(id('enchanted_ingot'))
    .itemInputs('minecraft:gold_ingot', '4x gtceu:lapis_dust')
    .itemOutputs(`${X}enchanted_ingot`)
    .duration(200).EUt(120)

  // magical wood and apple, lunar dust, red coal
  gt.assembler(id('magical_wood'))
    .itemInputs('minecraft:bookshelf', '4x gtceu:lapis_plate', 'gtceu:gold_plate')
    .itemOutputs(`${X}magical_wood`)
    .circuit(1).duration(200).EUt(120)
  gt.assembler(id('magical_apple'))
    .itemInputs('minecraft:apple', '4x gtceu:lapis_plate', 'gtceu:gold_plate')
    .itemOutputs(`${X}magical_apple`)
    .circuit(1).duration(200).EUt(120)
  gt.mixer(id('lunar_reactive_dust'))
    .itemInputs('minecraft:glowstone_dust', 'gtceu:lapis_dust')
    .itemOutputs(`2x ${X}lunar_reactive_dust`)
    .duration(100).EUt(30)
  gt.assembler(id('red_coal'))
    .itemInputs('minecraft:coal', '4x minecraft:redstone')
    .itemOutputs(`${X}red_coal`)
    .circuit(2).duration(100).EUt(30)

  // upgrade base (the speed upgrades are made from it) and the quarry upgrades that had no recipe
  gt.assembler(id('upgrade_base'))
    .itemInputs('4x gtceu:iron_plate', '2x minecraft:redstone', 'minecraft:stone')
    .itemOutputs(`4x ${X}upgrade_base`)
    .circuit(3).duration(200).EUt(120)
  gt.assembler(id('ender_quarry_speed_upgrade_ii'))
    .itemInputs(`${X}ender_quarry_speed_upgrade_i`, `${X}ender_quarry_upgrade_base`, '4x minecraft:redstone_block')
    .inputFluids(Fluid.of('gtceu:soldering_alloy', 1152))
    .itemOutputs(`${X}ender_quarry_speed_upgrade_ii`)
    .duration(400).EUt(7680)
  gt.assembler(id('ender_quarry_speed_upgrade_iii'))
    .itemInputs(`${X}ender_quarry_speed_upgrade_ii`, `${X}ender_quarry_upgrade_base`, '4x minecraft:diamond_block')
    .inputFluids(Fluid.of('gtceu:soldering_alloy', 2304))
    .itemOutputs(`${X}ender_quarry_speed_upgrade_iii`)
    .duration(400).EUt(30720)
  gt.assembler(id('ender_quarry_silk_touch_upgrade'))
    .itemInputs(`${X}ender_quarry_upgrade_base`, `4x ${X}enchanted_ingot`, '4x minecraft:string')
    .inputFluids(Fluid.of('gtceu:soldering_alloy', 1152))
    .itemOutputs(`${X}ender_quarry_silk_touch_upgrade`)
    .duration(400).EUt(7680)

  // cursed earth: dirt soaked in evil
  event.shapeless(`8x ${X}cursed_earth`, ['minecraft:dirt', 'minecraft:dirt', 'minecraft:dirt', 'minecraft:dirt', 'minecraft:dirt', 'minecraft:dirt', 'minecraft:dirt', 'minecraft:dirt', `${X}drop_of_evil`]).id(id('cursed_earth'))
})

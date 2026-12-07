"""Tier 0 - Stone Age: from punching a tree to the first bronze boiler."""
from fw import Chapter

C = Chapter('stone', '&7Tier 0 - Stone Age', 'gtceu:flint_mortar', '', 0,
            'Flint, ore veins, fire and bronze', 'stone', 'pick_stone', xp_base=5)
C.derive = False   # hand-written links only: the grid layout reads best with one clear path per quest
q = C.q

# ---------------------------------------------------------------- the start
q('begin', '&6&lAnd So It Begins', ['check'], [
    'Welcome to &6Apex Ascension&r: a GregTech pack that goes from a flint mortar all the way to charging a Stargate with more energy than GregTech can count.',
    'This book is your guide. Each &eTier&r chapter covers one stage of the climb. &eBig quests&r are the spine of the tier: follow them and you will never be stuck. &eSmall quests&r around them teach a trick, show a better way to do something, or point at something worth having. &eRound quests&r are optional.',
    'Read the descriptions. They are written to save you hours: where an ore spawns, what a machine is really for, which shortcut is a trap.',
    '> Most quests let you pick a reward from a short list. Big quests also give a loot bag of the tier.',
], at=(0, 0), kind='hub', xp=10)

q('wood', 'Punch a Tree', ['check'], [
    'Every journey starts with a log. Get a few, make planks, a crafting table and some sticks.',
    'GregTech is gentle here: wooden and stone tools work as usual. It starts asking more of you once you have iron.',
    '> Check this off once you have a crafting table.',
], ['begin'], at=(-3, -3), kind='tip')
q('flint', 'Flint', ['minecraft:flint*4'], [
    'Dig gravel. Flint is the first thing GregTech really wants: the &eFlint Mortar&r is your first GregTech tool and it needs two.',
    'Keep a stack. Flint dust goes into glass, and flint tools are a fine stopgap.',
], ['wood'], at=(-4.5, -3))
q('backpack', 'Somewhere to Put It All', ['sophisticatedbackpacks:backpack'], [
    'GregTech has a lot of items. A lot. Four leather, a chest and string make a &eBackpack&r.',
    'Upgrade it with iron, gold, diamond and netherite as you go. The &ePickup&r, &eMagnet&r, &eFilter&r and &eCrafting&r upgrades are all worth their cost.',
], ['wood'], at=(-3, -1.5))
q('food', 'Something Better Than Bread', ['farmersdelight:cooking_pot'], [
    'Farmer\'s Delight\'s &eCooking Pot&r (on a campfire or a &eStove&r) turns a few crops into meals that heal a lot and give buffs.',
    'You will be underground a lot. Good food keeps you there longer. Varied food is better food.',
], ['wood'], at=(-4.5, -1.5), kind='opt')
q('claim', 'Claim Your Land', ['check'], [
    'Open the map (&eM&r by default) and drag over chunks to claim them. Claimed chunks are safe from other players and from explosions.',
    'Later you can &eforce-load&r claimed chunks so your machines keep running while you are away. GregTech machines only work in loaded chunks.',
], ['begin'], at=(-3, 0), kind='tip')
q('map', 'Never Get Lost', ['check'], [
    'Xaero\'s Minimap and World Map are in the pack. Press &eB&r to add a waypoint where you stand. Put one on every ore vein you find: you will want to come back.',
    'Your death point gets a waypoint automatically.',
], ['claim'], at=(-4.5, 0), kind='tip')
q('grave', 'Death Is Not the End', ['check'], [
    'When you die your items go into a &egrave&r where you fell. Walk back and open it to get everything back, armor and all.',
    'Die in lava and the grave still appears on solid ground nearby.',
], ['begin'], at=(-3, 1.5), kind='tip')
q('compass', 'Point Me There', ['naturescompass:naturescompass'], [
    'The &eNature\'s Compass&r finds any biome. Its partner, the &eExplorer\'s Compass&r (cobwebs and cracked stone bricks), finds any structure: dungeons, villages, towers.',
    'Rubber trees grow in forests, swamps and jungles. A compass to a swamp is a good first use.',
], ['grave'], at=(-4.5, 1.5), kind='opt')
q('night', 'Not All Monsters Are Equal', ['check'], [
    'Some monsters spawn as &eElite&r, &6Ultra&r or &4Infernal&r. Their name tells you. They have far more health and nasty extra abilities, but they also drop far better loot.',
    'Early on, run. Later you will build a machine that farms them on purpose.',
], ['begin'], at=(-3, 3), kind='tip')

# ---------------------------------------------------------------- GregTech tools
q('tools', '&eGregTech Tools', ['gtceu:iron_hammer'], [
    'GregTech tools are &ecrafting tools&r. You put them in the crafting grid with your materials and they lose a little durability instead of being used up.',
    'The &eHammer&r is the first one you need: one hammer and two ingots make a &eplate&r, and almost every GregTech recipe starts with plates.',
    'Tools can be made from any metal: iron, bronze, steel, later much better ones. Better metal, more durability. Iron is fine for now.',
    '> A hammer also mines like a pickaxe, slowly. Do not use it as one.',
], ['begin'], at=(4, 0), kind='hub')
q('mortar', 'Flint Mortar', ['gtceu:flint_mortar'], [
    'Two flint and stone. The mortar grinds one ingot, gem or brick into one &edust&r in the crafting grid.',
    'That matters because GregTech mixes alloys from dusts: three copper dust and one tin dust make four &ebronze dust&r right in the grid. No machine needed.',
    'It also turns bricks into brick dust and clay into clay dust, which you will want for fireclay soon.',
], ['tools'], at=(2.5, -2.5))
q('file', 'File', ['gtceu:iron_file'], [
    'Files shape metal into &erods&r, and turn bolts into &escrews&r. Rods and screws are in half the recipes after plates.',
], ['tools'], at=(4, -2.5))
q('wrench', 'Wrench', ['gtceu:iron_wrench'], [
    'The wrench is the right tool for mining GregTech machines. Right-click a side to rotate a machine or set the side it outputs to.',
    'Pipes and cables: right-click with a wrench to connect or disconnect a side.',
], ['tools'], at=(5.5, -2.5))
q('saw', 'Saw', ['gtceu:iron_saw'], [
    'A saw cuts logs into more planks than your hands can, cuts long rods in half, and makes the &eEmpty Wooden Form&r from planks.',
], ['tools'], at=(6.5, -1))
q('screwdriver', 'Screwdriver', ['gtceu:iron_screwdriver'], [
    'Needed in rotor, primitive pump and many machine recipes. On a machine, the screwdriver toggles settings like auto-output; on covers it opens their options.',
], ['tools'], at=(6.5, 1))
q('knife', 'Knife', ['gtceu:iron_knife'], [
    'Mostly for one thing right now: carving an &eEmpty Wooden Form&r into a &eBrick Wooden Form&r. Any GregTech knife works.',
], ['tools'], at=(5.5, 2.5))
q('cutter', 'Wire Cutter', ['gtceu:iron_wire_cutter'], [
    'A plate and a wire cutter make a &e1x wire&r. Copper wire goes into resistors, vacuum tubes and your first motors; tin wire becomes cable.',
    'Wire is lossy and shocks you. Add a rubber sheet in the grid to make insulated &ecable&r.',
], ['tools'], at=(4, 2.5))
q('plates', '&ePlates, Rods, Screws', ['gtceu:iron_plate*8', 'gtceu:iron_rod*4', 'gtceu:iron_screw*2'], [
    'The basic shapes of GregTech. By hand, two ingots make one plate: that is expensive, and on purpose. Machines later make one plate per ingot.',
    'Check any recipe with &eR&r: if it wants a shape you do not know how to make, look that shape up too. The recipe viewer is your best friend.',
], ['file', 'wrench', 'saw', 'screwdriver'], at=(8.5, 0), kind='main')
q('tinkers', 'The Smeltery', ['tconstruct:smeltery_controller'], [
    'Tinkers\' Construct is in the pack and its smeltery works early: seared bricks from &eGrout&r (clay, sand, gravel), a controller, a drain, a faucet and casting tables.',
    'Casting tables can pour plates, rods and gears, though here they cost at least as much metal as GregTech does. Where the smeltery shines is &etools&r: Tinkers\' tools are the only modular tools in the pack and they get very good.',
], ['plates'], at=(8.5, 2.5), kind='opt')

# ---------------------------------------------------------------- ore veins
q('veins', '&eHow Ores Work Here', ['check'], [
    'There are no scattered ores. GregTech ore comes in &eveins&r: big mixed clusters a few chunks apart, each with a fixed set of related ores at a fixed depth.',
    'Look for &esurface rocks&r: small stones on the ground with an ore\'s colour. They sit right above a vein. Dig straight down and you will hit it.',
    'Mine every block of a vein. A vein is hundreds of ores, and every ore type in it is useful sooner or later.',
    'Mined ore drops &eraw ore&r. Smelting it gives one ingot. Later, crushing and washing it gives two or more, plus byproducts. Early on, just smelt what you need.',
], ['tools'], at=(12, -4), kind='hub')
q('copper_tin', 'Copper and Tin', ['gtceu:raw_chalcopyrite*16', 'gtceu:raw_cassiterite*16'], [
    'The &eCopper-Tin vein&r: Chalcopyrite (copper), Zeolite, Cassiterite (tin) and a little Realgar. It spawns in stone anywhere from Y -10 to 160, so you often find it on the surface or in a cave wall.',
    'You need lots of both: bronze is three parts copper to one part tin.',
    '> Vanilla copper ore also generates in the deep copper vein (Chalcopyrite, Iron, Pyrite, Copper) between Y -40 and 10.',
], ['veins'], at=(10, -6.5))
q('iron', 'Iron', ['gtceu:raw_goethite*16'], [
    'The &eIron vein&r: Goethite, Limonite, Hematite and Malachite, Y -10 to 60. All four smelt into iron (Malachite into copper).',
    'This is the most common vein. You will need a frankly ridiculous amount of iron.',
    '> The Magnetite vein (Magnetite, Vanadium Magnetite, Gold, Y 10 to 60) is the other iron source, and gold comes with it.',
], ['veins'], at=(12, -7))
q('coal', 'Coal', ['gtceu:raw_coal*32'], [
    'The &eCoal vein&r, Y 10 to 140. Coal fuels your furnaces now, bakes into coke soon, and steel needs it as the carbon.',
    'Charcoal works almost everywhere coal does if you have trees and no vein yet.',
], ['veins'], at=(14, -6.5))
q('galena', 'Lead and Silver', ['gtceu:raw_galena*16'], [
    'The &eGalena vein&r: Galena, Silver and Lead, Y -15 to 45. Galena smelts to lead, and gives silver when processed properly.',
    'Lead goes into &ePotin&r (for the Steam Grinder) and later batteries; &esilver plates&r make the solar boiler.',
], ['veins'], at=(15.5, -4))
q('nickel', 'Nickel', ['gtceu:raw_garnierite*8'], [
    'The &eNickel vein&r: Garnierite, Nickel, Cobaltite and Pentlandite, Y -10 to 60. Rarer than the others.',
    'One nickel and two iron make &eInvar&r. You need invar gears for the Steam Oven and many machines after.',
], ['veins'], at=(14, -2))
q('deep', 'Diamonds Before Machines', ['gtceu:raw_diamond*4'], [
    'The &eDiamond vein&r is deep: Graphite, Diamond and Coal in deepslate, Y -55 to -30.',
    'You need diamonds early: the steam &eMacerator&r and &eRock Crusher&r each take two. Bring a pickaxe that can mine deepslate and plenty of torches.',
    '> The Redstone vein (Redstone, Ruby, Cinnabar) is down there too, Y -65 to -10.',
], ['veins'], at=(12, -1.5))
q('salts', 'Salt and Sand Veins', ['check'], [
    'Two veins you will come back for: the &eSalts vein&r (Rock Salt, Salt, Lepidolite, Spodumene; Y 30 to 70) for sodium, lithium and chlorine later, and the &eGarnet Tin vein&r (Cassiterite Sand, Garnet Sand, Asbestos, Diatomite; Y 30 to 60), an easy extra source of tin.',
    'Mark them on your map when you see them. You do not need them yet.',
], ['veins'], at=(10, -2), kind='tip')

# ---------------------------------------------------------------- fire and clay
q('fire', '&eFire and Clay', ['minecraft:bricks*16'], [
    'Clay balls smelt into bricks, and four bricks make a brick block. You need brick blocks for every steam machine and the boiler.',
    'Find clay in rivers, swamps and lush caves. Take more than you think: the coke oven and fireclay eat it too.',
], ['tools'], at=(12, 4), kind='hub')
q('form', 'A Wooden Form', ['gtceu:brick_wooden_form'], [
    'Saw some planks into an &eEmpty Wooden Form&r, then carve it with a knife into a &eBrick Wooden Form&r. The form is a crafting tool: it is not used up.',
    'Clay balls, sand and the form make &eCompressed Coke Clay&r.',
], ['fire', 'knife'], at=(10, 2.5))
q('coke_brick', 'Coke Oven Bricks', ['gtceu:coke_oven_bricks*29'], [
    'Smelt Compressed Coke Clay into Coke Oven Bricks (the item), and craft four into a block. A Coke Oven is a hollow 3x3x3 cube: &e25 brick blocks&r for the walls, and the controller in the middle of one side takes 4 more.',
], ['form'], at=(10, 4.5))
q('coke_oven', '&eCoke Oven', ['gtceu:coke_oven'], [
    'Your first multiblock. It bakes &ecoal into coke&r and &elogs into charcoal&r, slowly, with no fuel at all, and fills itself with &eCreosote&r while it works.',
    'Coke burns twice as long as coal and makes steel faster. Build two or three ovens: they are cheap and they never stop.',
    'Right-click the controller to see the preview. Every GregTech multiblock shows its shape there, layer by layer.',
], ['coke_brick'], at=(12, 6.5), kind='main')
q('hatch', 'Coke Oven Hatch', ['gtceu:coke_oven_hatch'], [
    'Swap one wall block for a &eCoke Oven Hatch&r and hoppers and pipes can feed coal in and pull coke and creosote out. Automation, Stone Age style.',
    'You also need one for the &eBrick Kiln&r.',
], ['coke_oven'], at=(14, 8))
q('creosote', 'Creosote', ['gtceu:creosote_bucket'], [
    'Pull it out of the coke oven with a bucket. Creosote soaks planks into &eTreated Wood&r and is a fine fuel for liquid boilers.',
], ['coke_oven'], at=(14, 5))
q('treated', 'Treated Wood', ['gtceu:treated_wood_planks*8'], [
    'Eight planks around a creosote bucket. Treated wood makes the &ePrimitive Pump&r, wooden fluid pipes and rubber-free item holders.',
], ['creosote'], at=(15.5, 5), kind='opt')
q('coke', 'Coke', ['gtceu:coke_gem*32'], [
    'Coke: better fuel, and the best carbon for steel in the Primitive Blast Furnace. Keep your coke ovens running from now until the end of LV.',
], ['coke_oven'], at=(15.5, 6.5))
q('wrought', 'Wrought Iron', ['gtceu:wrought_iron_ingot*8'], [
    'Smelt &eiron nuggets&r and you get &ewrought iron nuggets&r. Nine make an ingot. It is purer iron: GregTech wants it for the Brick Kiln, steam machine hulls, the LV machine hull and wrought iron pipes.',
    'Annoying to make by hand. The Primitive Blast Furnace also turns wrought iron into steel faster than plain iron.',
], ['fire'], at=(13.5, 2.5))
q('kiln', 'Brick Kiln', ['gtna:brick_kiln'], [
    'A primitive multiblock that fires &ebricks, coke oven bricks and firebricks&r from their compressed clays and coal, many at once, and makes &eClay Compound&r from clay, stone and flint dust.',
    'Clay compound becomes the plates and gears of the &eHydraulic&r parts in the Steam Age. You will want this soon.',
], ['hatch'], at=(16, 8))
q('stone_furnace', 'Primitive Stone Furnace', ['gtna:primitive_stone_furnace'], [
    'Eight stone around a furnace makes the controller of a small multiblock that smelts like a furnace, with no fuel at all. Free smelting for the hundreds of raw ores a vein gives.',
], ['fire'], at=(10, 6.5), kind='opt')
q('iron_furnace', 'Faster Furnaces', ['ironfurnaces:iron_furnace'], [
    'Iron Furnaces: copper, iron, gold, diamond and up. Each tier smelts faster and uses less fuel. Craft the copper or iron one now and upgrade it in place later.',
], ['stone_furnace'], at=(10, 8), kind='opt')
q('chests', 'Bigger Chests', ['ironchest:iron_chest'], [
    'Iron Chests: copper, iron, gold, diamond... Upgrade a chest in place without emptying it using the upgrade items. Sophisticated Storage barrels and chests are the other option, with upgrades like compacting and voiding.',
], ['iron_furnace'], at=(11.5, 8), kind='opt')

# ---------------------------------------------------------------- bronze and the way out
q('resin', 'Sticky Resin', ['gtceu:sticky_resin*8'], [
    'Rubber trees grow in forests, swamps and jungles. Breaking naturally grown rubber logs sometimes drops &eSticky Resin&r. Plant the saplings: you will want a farm.',
    'Resin makes the &eResin Circuit Board&r and your first resistors, and it is the start of rubber. Slimeballs also smelt into resin.',
], ['veins'], at=(17, -6.5))
q('bronze', '&6Bronze', ['gtceu:bronze_ingot*16'], [
    'Grind copper and tin with the mortar, mix &e3 copper dust + 1 tin dust&r into 4 bronze dust in the grid, and smelt.',
    'Bronze is the metal of the whole Steam Age: plates, pipes, casings, gears. You need a lot, so mine a lot of copper.',
    '> Once you have a steam Alloy Smelter it makes bronze straight from ingots, no grinding needed.',
], ['copper_tin'], at=(18, -2.5), kind='main')
q('bronze_tools', 'Bronze Tools', ['gtceu:bronze_hammer', 'gtceu:bronze_wrench'], [
    'Bronze tools last longer than iron ones. If your iron hammer is about to break, make the next one bronze.',
], ['bronze'], at=(18, -4.5), kind='opt')
q('casing', 'Bronze Casings', ['gtceu:bronze_brick_casing', 'gtceu:bronze_machine_casing'], [
    'Steam machines are built around two casings: the &eBricked Bronze Casing&r (bronze plates and bricks) for heat machines like the alloy smelter and furnace, and the &eBronze Machine Casing&r (eight plates) for the rest.',
], ['bronze'], at=(18, 0.5))
q('pipe', 'Bronze Fluid Pipes', ['gtceu:bronze_small_fluid_pipe*8'], [
    'A bronze plate, a wrench and a hammer make a Small Bronze Fluid Pipe. Steam machines need them in their recipes, and they carry steam from your boiler to your machines.',
], ['bronze'], at=(19.5, -1))
q('to_steam', '&6&lSteam Power', ['gtceu:lp_steam_solid_boiler'], [
    'Bronze plates, bricks and a furnace: the &eLow Pressure Steam Solid Boiler&r. Burn coal, coke, charcoal or wood in it, give it water, and it makes steam for every steam machine.',
    'This is the end of the Stone Age. Open &6Tier 0.5 - Steam Age&r.',
    '> Read the Steam Age\'s first quest before you place this. Boilers explode.',
], ['casing', 'pipe'], at=(21.5, 0.5), kind='hub', bag='steam')

# ---------------------------------------------------------------- layout: a compact tree, side quests tight around it
from fw import place
place(C, cells={
    'begin': (0, 1), 'tools': (1, 0), 'plates': (2, 0),
    'veins': (1, 1), 'copper_tin': (2, 1), 'bronze': (3, 1), 'casing': (4, 1), 'to_steam': (5, 1),
    'fire': (1, 2), 'coke_brick': (2, 2), 'coke_oven': (3, 2), 'coke': (4, 2),
}, deps={
    'tools': ['begin'], 'plates': ['tools'], 'veins': ['begin'], 'copper_tin': ['veins'], 'bronze': ['copper_tin'],
    'casing': ['bronze', 'plates'], 'to_steam': ['casing', 'coke'], 'fire': ['begin'], 'coke_brick': ['fire'],
    'coke_oven': ['coke_brick'], 'coke': ['coke_oven'],
}, hubs={'begin', 'to_steam'}, sats={
    'begin': ['wood', 'flint', 'claim', 'map', 'grave', 'night', 'backpack', 'food', 'compass'],
    'tools': ['mortar', 'file', 'wrench', 'saw', 'screwdriver', 'knife', 'cutter'],
    'plates': ['tinkers'],
    'veins': ['coal', 'iron', 'galena', 'nickel', 'deep', 'salts'],
    'copper_tin': ['resin'],
    'bronze': ['bronze_tools'],
    'fire': ['form', 'wrought', 'stone_furnace', 'iron_furnace', 'chests'],
    'coke_oven': ['hatch', 'creosote', 'treated', 'kiln'],
    'casing': ['pipe'],
})


# ================================================================ more to do in the Stone Age (2026-11-28)
def also(key, *deps):
    """an extra requirement for a quest written further up"""
    x = next(x for x in C.quests if x.key == 'stone/' + key)
    x.deps += ['stone/' + d for d in deps if 'stone/' + d not in x.deps]


# ---------------------------------------------------------------- settling in
q('torch', 'Let There Be Light', ['minecraft:torch*16'], [
    'Coal or charcoal on a stick. Light your base and every cave you plan to come back to: monsters only spawn in the dark.',
], ['wood'])
q('bed', 'A Place to Sleep', ['check'], [
    'Three wool and three planks. Sleeping sets your spawn point and skips the night.',
    '> Check this off once you have slept in a bed.',
], ['wood'], kind='tip')
q('sleeping_mat', 'Sleeping Outside', ['cyclic:sleeping_mat'], [
    'A &eSleeping Mat&r lets you skip the night without moving your spawn point. Good for long trips to a far vein.',
], ['bed'], kind='opt')
q('furnace', 'Fire in a Box', ['minecraft:furnace'], [
    'Eight cobblestone. You will smelt a lot of ore dust in these before the first machine does it for you.',
    'A furnace smelts one item at a time, slowly. Build three or four.',
], ['wood'])
q('glass', 'Glass', ['minecraft:glass*8'], [
    'Smelt sand. Glass goes into tanks, tubes and lenses for the rest of the pack, so remember where the nearest desert or beach is.',
], ['furnace'])
q('chest', '&eSomewhere to Put Things', ['minecraft:chest*2'], [
    'GregTech fills chests faster than any other mod. Start with a few plain ones and label them: ores, dusts, ingots, parts, tools.',
    'The small quests around this one are the ways to store more in less room.',
], ['wood'], kind='main')
q('barrel', 'Better Than Barrels', ['sophisticatedstorage:barrel'], [
    'A &eSophisticated Storage&r barrel is a chest you can upgrade in place: copper, iron, gold, diamond, each tier bigger.',
    'It takes the same upgrades as the backpack: stack upgrades multiply how much every slot holds.',
], ['chest'])
q('crate', 'Wooden Crate', ['gtceu:wood_crate'], [
    'GregTech\'s own chest. The bronze, steel and aluminium crates that follow hold more and more in one block.',
], ['chest'], kind='opt')
q('copper_chest', 'Copper Chest', ['ironchest:copper_chest'], [
    'Iron Chests start at copper. A copper chest holds more than a chest in one block.',
], ['chest', 'copper_tin'], kind='opt')
q('pickup', 'Pick It All Up', ['sophisticatedbackpacks:pickup_upgrade'], [
    'A &ePickup Upgrade&r sends what you pick up straight into the backpack. Set its filter to ores and your inventory stays clean while you mine.',
], ['backpack'], kind='opt')
q('stack_up', 'Deeper Pockets', ['sophisticatedbackpacks:stack_upgrade_tier_1'], [
    'A &eStack Upgrade&r multiplies how many items fit in every slot of the backpack.',
], ['backpack'], kind='opt')
q('carry', 'Carry It', ['check'], [
    'With empty hands, &esneak and right-click&r a chest, a furnace or a barrel to pick it up with everything inside. Works on animals too.',
    'Rearranging a base stops being a chore.',
], ['chest'], kind='tip')
q('shield', 'Hold the Line', ['minecraft:shield'], [
    'One iron ingot and six planks. Not every monster in this pack is a vanilla one, and a shield blocks most of what they throw at you.',
], ['night'])
q('bow', 'From a Distance', ['minecraft:bow'], [
    'Three sticks, three string. Some things are better dealt with from far away.',
], ['night'], kind='opt')

# ---------------------------------------------------------------- knowing things
q('jei', 'Every Recipe, One Key', ['check'], [
    'Hover an item and press &eR&r to see how it is made, &eU&r to see what it is used for. Click through an ingredient to see how that is made.',
    'GregTech recipes show the machine, the power and the time. If a recipe needs a machine you do not have yet, that is the pack telling you what to build next.',
], ['begin'], kind='tip')
q('jei2', 'Bookmarks', ['check'], [
    'Hover an item in the list and press &eA&r to bookmark it; bookmarks stay on the left of your inventory.',
    'Bookmark the parts of whatever you are working towards. It is the cheapest to-do list there is.',
], ['jei'], kind='tip')
q('jade', 'What Am I Looking At?', ['check'], [
    'The box at the top of the screen names the block you are looking at and the mod it comes from.',
    'On a machine it also shows progress, stored energy and fluids, so you rarely need to open one to see if it is working.',
], ['begin'], kind='tip')
q('ultimine', 'Mine the Whole Vein', ['check'], [
    'Hold the &eUltimine&r key (the key left of 1 by default) while you break a block and every connected block of the same kind breaks with it.',
    'It costs hunger and tool durability for each block. On an ore vein or a tree it saves a lot of clicking.',
], ['wood'], kind='tip')
q('lootr', 'Loot Is Personal', ['check'], [
    'Loot chests in dungeons and structures give every player their own loot. Nothing is taken from anyone by opening one first.',
    'Structures are worth the detour: this pack adds many, and some hold things you cannot craft yet.',
], ['map'], kind='tip')
q('waystone', 'A Quicker Way Around', ['waystones:waystone'], [
    'Activate a &eWaystone&r and you can travel to it from any other one. Villages often have one; you can also craft your own.',
    'Put one at your base before you go looking for far veins.',
], ['map'])
q('warp', 'Warp Stone', ['waystones:warp_stone'], [
    'A reusable stone that takes you to any waystone you have activated, from anywhere. It has a cooldown.',
], ['waystone'], kind='opt')
q('wand', 'Build Faster', ['constructionwand:stone_wand'], [
    'A &eConstruction Wand&r places a whole row or face of blocks at once, taking them from your inventory. Walls and floors go up in seconds.',
], ['wood'], kind='opt')

# ---------------------------------------------------------------- flint and food
q('flint_tools', 'Flint Tools', ['gtceu:flint_pickaxe', 'gtceu:flint_axe'], [
    'GregTech\'s flint tools are made in the crafting grid from flint and sticks, and cost nothing but gravel.',
    'They carry you to iron.',
], ['flint'])
q('flint_knife', 'A Knife for the Kitchen', ['farmersdelight:flint_knife'], [
    'Break tall grass with a knife for &eStraw&r, and use it on a cutting board to slice food and strip wood.',
], ['flint'])
q('cutting', 'Cutting Board', ['farmersdelight:cutting_board'], [
    'Put an item on the board and use a knife (or an axe, or a pickaxe, depending on the item). Meat becomes cuts, vegetables become slices, logs give bark.',
], ['flint_knife'], kind='opt')
q('rope', 'Rope', ['farmersdelight:rope*8'], [
    'Straw makes rope. It hangs down from where you place it and you can climb it: a cheap way into and out of a ravine.',
], ['flint_knife'], kind='opt')
q('stove', 'A Proper Stove', ['farmersdelight:stove'], [
    'A &eStove&r heats a cooking pot or a skillet without a campfire, and cooks up to six items laid on top of it.',
], ['food'], kind='opt')
q('compost', 'Rich Soil', ['farmersdelight:organic_compost'], [
    '&eOrganic Compost&r slowly turns into &eRich Soil&r, faster next to mushrooms and in the dark. Crops on rich soil grow faster.',
], ['food'], kind='opt')
also('food', 'flint_knife')

# ---------------------------------------------------------------- Tinkers' Construct
q('crafting_station', '&eA Better Crafting Table', ['tconstruct:crafting_station'], [
    'A &eCrafting Station&r keeps its items when you close it and shows the chest next to it. Craft one and stop using the crafting table.',
    'It is also the first step into &eTinkers\' Construct&r: tools made of parts that you repair and improve instead of replacing.',
], ['wood'], kind='main')
q('part_builder', 'Part Builder', ['tconstruct:part_builder', 'tconstruct:pattern*4'], [
    'Put a &ePattern&r and a material in the &ePart Builder&r and pick a part. Wood, stone, flint and bone work here; metals need casting.',
], ['crafting_station'])
q('tinker_station', '&eTinker Station', ['tconstruct:tinker_station'], [
    'The &eTinker Station&r puts parts together into a tool and repairs it later with more of the head\'s material.',
    'A tool\'s head decides how hard a block it can mine and how fast; the other parts add durability and traits.',
], ['part_builder'], kind='main')
q('tic_pick', 'Making Better Tools', ['tconstruct:pickaxe'], [
    'A pickaxe head, a handle and a binding. A flint head is a fine start, and the tool never needs replacing: repair it at the station.',
], ['tinker_station', 'flint'])
q('hand_axe', 'Hand Axe', ['tconstruct:hand_axe'], [
    'A Tinkers\' axe fells and strips. Same rules as the pickaxe: head, handle, binding.',
], ['tinker_station'], kind='opt')
q('grout', 'Grout', ['tconstruct:grout*8'], [
    'Clay, sand and gravel. Smelt &eGrout&r into &eSeared Bricks&r: everything Tinkers\' builds for molten metal is made of them.',
], ['fire'])
q('melter', 'Seared Melter', ['tconstruct:seared_melter'], [
    'A small tank that melts ore and metal over a heater with fuel in it. Slow, but it works long before the Smeltery does.',
], ['grout'])
q('casting', 'Casting', ['tconstruct:seared_table', 'tconstruct:seared_faucet'], [
    'A &eFaucet&r on the melter pours into a &eCasting Table&r below it. Cast an ingot, or pour gold over a part to make a reusable cast of it.',
], ['melter'])
also('tinkers', 'casting')

# ---------------------------------------------------------------- more ore
q('indicator', 'Read the Ground', ['check'], [
    'Small ore rocks lying on the surface mark the vein underneath them. Different rocks, different vein.',
    'Walk before you dig: one lap around your base usually finds copper, tin, coal and iron.',
    '> Check this off once you have found an indicator and dug down to its vein.',
], ['veins'], kind='tip')
q('tetra', 'Copper, the Other Way', ['gtceu:raw_tetrahedrite*16'], [
    '&eTetrahedrite&r is the second copper ore. It smelts to copper just the same, and later gives antimony as a byproduct.',
], ['veins'], kind='opt')
q('magnetite', 'Magnetite and Gold', ['gtceu:raw_magnetite*16'], [
    'Magnetite veins are iron with &egold&r mixed in. This is where your first gold comes from.',
], ['veins'])
q('redstone', 'Redstone', ['gtceu:raw_redstone*16'], [
    'Redstone veins sit deep. You need a little now and a great deal from the first circuit on, so mark the vein when you find one.',
], ['veins'])
q('lapis', 'Lapis', ['gtceu:raw_lazurite*8'], [
    'Lapis veins come with lazurite and sodalite. Lapis for enchanting now; the others matter much later.',
], ['veins'], kind='opt')
q('clay', 'Clay: The Gathering', ['minecraft:clay_ball*64'], [
    'Rivers, swamps and lush caves. Bricks, coke oven bricks and fire clay all start here, and they add up to several stacks.',
], ['veins'])
also('fire', 'clay')

# ---------------------------------------------------------------- working ore by hand
q('crush', 'Hammer the Ore', ['gtceu:crushed_cassiterite_ore*8'], [
    'A raw ore and a &eHammer&r in the crafting grid give &eCrushed Ore&r. Smelting crushed ore instead of raw ore is the first step of ore processing.',
], ['tools', 'copper_tin'])
q('wash', 'Wash It', ['gtceu:purified_cassiterite_ore*8'], [
    'Throw crushed ore into a &ecauldron of water&r and it comes out &ePurified&r. Each batch uses some of the water.',
    'Purified ore hammered into dust and smelted gives more metal than the raw ore did, long before you own a machine.',
], ['crush'])
q('dust', '&eGrind It', ['gtceu:copper_dust*6', 'gtceu:tin_dust*2'], [
    'The &eMortar&r turns an ingot into dust; the hammer turns purified ore into dust. Dust is how GregTech mixes metals.',
], ['mortar', 'copper_tin'], kind='main')
q('bronze_dust', 'Bronze by Hand', ['gtceu:bronze_dust*4'], [
    'Three copper dust and one tin dust in the crafting grid make &eBronze Dust&r. Smelt it for bronze.',
    'Hand mixing loses a little. A mixer later does it without loss.',
], ['dust'])
also('bronze', 'bronze_dust')
q('bucket', 'Something to Carry Liquids', ['minecraft:bucket'], [
    'Iron plates and a hammer: buckets are made of plates here.',
], ['plates'])
q('shears', 'Shears', ['minecraft:shears'], [
    'Also plates and a hammer. Wool for beds, leaves for decoration.',
], ['plates'], kind='opt')
q('armor', 'Iron Armour', ['minecraft:iron_chestplate'], [
    'Armour is made of plates too. A full iron set is worth the iron before you go deep.',
], ['plates'], kind='opt')

# ---------------------------------------------------------------- fuel and water
q('charcoal', 'Charcoal Pile', ['gtceu:charcoal_pile_igniter', 'minecraft:charcoal*32'], [
    'The &eCharcoal Pile Igniter&r burns a buried pile of logs into charcoal, a lot at a time. Its tooltip and the multiblock preview show the pit.',
    'No coal vein nearby? This is the answer.',
], ['fire'])
q('wood_tank', 'A Tank Made of Wood', ['gtceu:wooden_multiblock_tank'], [
    'A 3x3x3 of &eWood Walls&r with the controller on one face holds a lot of water or creosote for very little.',
    'Add a &eWooden Tank Valve&r to pipe fluid in and out.',
], ['plates'])
q('sapling', 'Rubber Trees', ['gtceu:rubber_sapling*4'], [
    'Rubber trees drop saplings. Plant a row near your base: resin is needed in every tier.',
], ['resin'], kind='opt')


# ================================================================ the owner's in-game edits (2026-11-30)
def _owner(key, icon=None, tasks=None, desc_swap=None):
    x = next(x for x in C.quests if x.key == 'stone/' + key)
    if icon: x.icon = icon
    if tasks: x.tasks = list(tasks)
    if desc_swap: x.desc = [desc_swap[1] if d == desc_swap[0] else d for d in x.desc]


_owner('jade', icon='botania:cosmetic_questgiver_mark')
_owner('claim', icon='minecraft:grass_block')
_owner('bed', icon='minecraft:white_bed', tasks=['minecraft:white_bed'],
       desc_swap=('> Check this off once you have slept in a bed.', '> Done once you have a bed.'))
_owner('night', icon='extrautilitiesreborn:drop_of_evil')
_owner('jei', icon='cyclic:ender_book')
_owner('wood', tasks=['minecraft:oak_log*4'],
       desc_swap=('> Check this off once you have a crafting table.', '> Done once you have four oak logs.'))
_owner('map', icon='twilightforest:magic_map')
_owner('lootr', icon='avaritia:infinity_chest')
_owner('grave', icon='inventorypets:pet_grave')

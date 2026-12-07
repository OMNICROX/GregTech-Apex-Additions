"""A full reference section on every multiblock page: what the machine's own tooltip says, its size and shapes, what
it runs (with recipe counts) and every block it is built from, with counts.

The data comes from a dev server (GTAA_MULTIDUMP=1 ./gradlew runServer -Pdevmods writes run/gtaa_multis.json; copy it
to tools/guide/multis.json). Multiblocks no page covered yet get one here. Imported last by build_guide.py.
"""
import glob
import json
import os
import re

from pages_core import P, page
from guides_deep import DEEP

HERE = os.path.dirname(os.path.abspath(__file__))
DUMP = os.path.join(HERE, 'multis.json')
LANG_DIRS = ['/home/claude/gtnh/apexlang']
GEN_LANG = os.path.join(HERE, '../../src/generated/resources/assets/gtapexadditions/lang/en_us.json')
# in GTNA's registry in the dev run but not in the pack
NOT_IN_PACK = {'gtna:duration_tester', 'gtna:void_miner_steam_gate_aged'}
HATCHY = ('hatch', '_bus', 'maintenance', 'muffler', 'dynamo', 'energy_input', 'laser_target', 'laser_source')

lang = {}
for d in LANG_DIRS:
    for f in glob.glob(os.path.join(d, '*.json')):
        lang.update(json.load(open(f)))
if os.path.exists(GEN_LANG):
    lang.update(json.load(open(GEN_LANG)))


def clean(t):
    return re.sub(r'§.', '', t).replace('%%', '%').strip()


def block_name(mid):
    ns, path = mid.split(':')
    return clean(lang.get(f'block.{ns}.{path}', path.replace('_', ' ').title()))


def type_name(tid):
    ns, path = tid.split(':')
    for k in (f'{ns}.{path}', f'{ns}.recipe.{path}', f'gtceu.{path}'):
        if k in lang:
            return clean(lang[k])
    return path.replace('_', ' ').title()


# ------------------------------------------------------------------ pages for the multis nothing covered yet
EXTRA_ITEMS = {
    'multiblocks/purification_plant.md': ['gtapexadditions:purification_unit_clarifier', 'gtapexadditions:purification_unit_ozonation',
                                          'gtapexadditions:purification_unit_flocculation', 'gtapexadditions:purification_unit_ph_adjustment',
                                          'gtapexadditions:purification_unit_plasma_heater', 'gtapexadditions:purification_unit_uv_treatment',
                                          'gtapexadditions:purification_unit_degasser', 'gtapexadditions:purification_unit_baryonic_perfection'],
    'multiblocks/space_elevator.md': ['gtapexadditions:space_assembler_module_mk1', 'gtapexadditions:space_assembler_module_mk2',
                                      'gtapexadditions:space_assembler_module_mk3', 'gtapexadditions:space_mining_module_mk1',
                                      'gtapexadditions:space_mining_module_mk2', 'gtapexadditions:space_mining_module_mk3',
                                      'gtapexadditions:space_pumping_module_mk1', 'gtapexadditions:space_pumping_module_mk2',
                                      'gtapexadditions:space_pumping_module_mk3', 'gtapexadditions:space_drill_mk123',
                                      'gtapexadditions:resource_collection_module'],
    'gtmultis/drilling.md': ['gtceu:iv_large_miner', 'gtceu:luv_large_miner'],
    'gtmultis/fusion_reactor.md': ['gtapexadditions:uhv_fusion_reactor', 'gtapexadditions:uev_fusion_reactor'],
}

NEW = [
    ('multiblocks/compact_fusion.md', 'Compact Fusion Computers', 'multiblocks/multiblocks-index.md', 'LuV-UEV',
     ['gtapexadditions:compact_fusion_mk1', 'gtapexadditions:compact_fusion_mk2', 'gtapexadditions:compact_fusion_mk3',
      'gtapexadditions:compact_fusion_mk4', 'gtapexadditions:compact_fusion_mk5'],
     'GoodGenerator\'s Compact Fusion Computers MK-I to MK-V (GT New Horizons): fusion in a much smaller, much faster '
     'package. Each runs fusion recipes up to its own tier with 64 parallels plus 64 for every tier above the recipe, '
     'and perfect overclocks (2/2 up to MK-III, 4/4 from MK-IV). Like a normal fusion reactor it needs a start-up '
     'charge: every energy hatch adds to the buffer, and the total must beat the recipe\'s start cost. MK-I is LuV, '
     'each mark one tier higher.'),
    ('multiblocks/hyper_naquadah_reactor.md', 'Hyper Naquadah Reactors', 'multiblocks/multiblocks-index.md', 'UHV',
     ['gtapexadditions:hyper_naquadah_reactor', 'gtapexadditions:advanced_hyper_naquadah_reactor'],
     'GT-Not-Leisure\'s reactors for the naquadah fuels: each Hyper reaction burns naquadah fuel with a catalyst for a '
     'fixed EU/t per parallel. The Hyper reactor runs the MkI-MkIV reactions; the Advanced one runs all of them, MkV '
     'and MkVI included. A boost fluid raises the parallels, power and speed (see the tooltip numbers below). Power the '
     'dynamo hatches cannot take is lost, so give it enough dynamos.'),
    ('multiblocks/maxwell_maker.md', 'Maxwell Maker', 'multiblocks/multiblocks-index.md', 'UHV',
     ['gtapexadditions:maxwell_maker'],
     'An Apex original and a joke with a real ending: a machine that makes Maxwell, the cat. Its recipes are in JEI.'),
    ('gtmultis/bedrock_ore_miner.md', 'Bedrock Ore Miners', 'gtmultis/gtmultis-index.md', 'MV-EV',
     ['gtceu:mv_bedrock_ore_miner', 'gtceu:hv_bedrock_ore_miner', 'gtceu:ev_bedrock_ore_miner'],
     'GregTech\'s Advanced Bedrock Ore Miners drill raw ore from the bedrock ore vein under them, forever but slowly '
     'depleting. Use a prospector to find a bedrock vein first; the controller shows the vein, the depletion rate and '
     'the production multiplier. Higher tiers mine more per cycle and deplete slower.'),
    ('gtmultis/multiblock_tank.md', 'Multiblock Tanks', 'gtmultis/gtmultis-index.md', 'Steam',
     ['gtceu:wooden_multiblock_tank', 'gtceu:bronze_multiblock_tank', 'gtceu:steel_multiblock_tank'],
     'Big fluid tanks made of tank valves and casings: wooden, bronze and steel, each holding more. Pipe in and out '
     'through the tank valves.'),
    ('gtmultis/central_monitor.md', 'Central Monitor', 'gtmultis/gtmultis-index.md', 'HV',
     ['gtceu:central_monitor'],
     'A wall of screens that shows the fluids, items, energy and state of machines. Split the screens into groups (left '
     'click to select, then Create group), put a module in each group in its settings page, and right-click a component '
     'to set the group\'s target. For a target outside the structure, put a wireless transmitter cover on it, right-click '
     'the cover with a data stick and put the stick in a data access hatch in the monitor. It costs a little EU per '
     'screen; the screen can be 3x2 up to a large wall (set its height in the GUI before forming).'),
    ('gtmultis/network_switch.md', 'Network Switch', 'gtmultis/gtmultis-index.md', 'ZPM',
     ['gtceu:network_switch'],
     'Routes computation (CWU) from any number of computation reception hatches to any number of transmission hatches: '
     'one research station or assembly line can draw from several data banks and HPCAs, or one HPCA can feed many '
     'machines. It uses a little EU per data hatch.'),
]


# machines whose job is not a recipe list: their own run steps (regex on the id)
SPECIAL = [
    (r'multiblock_tank|storage_tank', ['**Use it.** It is a big tank: pipe fluid in and out through its **tank valves**. '
                                        'It needs no power.']),
    (r'item_vault', ['**Use it.** It is bulk item storage: put items in and take them out through its input and output '
                     'buses. It needs no power.']),
    (r'large_miner', ['**Power and fluid.** Energy Hatches for EU and an Input Hatch of **Drilling Fluid**; without '
                      'fluid it stops.', '**Set the area** in its GUI (radius in chunks) and start it: it mines every '
                      'ore below it, layer by layer, and crushes them into the output bus. Leave room in the output bus '
                      'or it pauses ("Inventory Full").']),
    (r'fluid_drilling_rig', ['**Find a fluid vein first.** Bedrock fluid veins (oil, natural gas, lava, salt water...) '
                             'are found with a prospector; the rig pumps the vein in the chunk it stands in.',
                             '**Power it** with Energy Hatches and give it an **Output Hatch**; veins slowly deplete '
                             'and higher-tier rigs pump more and deplete slower.']),
    (r'bedrock_ore_miner', ['**Find a bedrock ore vein** with a prospector and build it over it.', '**Power it** with '
                            'Energy Hatches; ores come out of its output bus. The controller shows the vein, the '
                            'depletion rate and the production multiplier.']),
    (r'large_boiler|steam_boiler|solar_boiler', ['**Water in, steam out.** Feed water (distilled water is best) through '
                                                 'an Input Hatch and burn fuel (solid fuel in an Input Bus, liquid fuel '
                                                 'in an Input Hatch; a solar boiler needs sun). Steam comes out of the '
                                                 'Output Hatch.', '**Keep the water coming.** Letting a hot boiler run '
                                                 'dry is dangerous: put water first, then fuel. The GUI throttle lowers '
                                                 'output and fuel use.']),
    (r'_turbine$|large_turbine', ['**Rotor first.** Put a **turbine rotor** in the Rotor Holder: the rotor material '
                                  'sets power, efficiency and how long it lasts; a better Rotor Holder adds efficiency.',
                                  '**Fuel in, power out.** Pipe the fuel (steam, gas, plasma...) into the Input Hatch and '
                                  'take EU out of the **Dynamo Hatch**; the turbine spins up over time and runs best '
                                  'at full speed.']),
    (r'steam_elevator_.*module', ['**Part of the Steam Elevator.** Build it in one of the Steam Elevator\'s module '
                                  'slots; it works on the elevator\'s steam and only while the elevator is formed and '
                                  'running.']),
    (r'^gtna:steam_elevator$', ['**Steam in.** It runs on steam and powers the modules built into its slots; each '
                                'module adds its own job (flight, mob repellent, crusher, greenhouse, oil drill...).']),
    (r'central_monitor', ['**Group the screens** (left-click to select, then Create group), put a **module** in each '
                          'group from its settings page, and right-click a component to set what the group watches. It '
                          'uses a little EU per screen.']),
    (r'network_switch', ['**Route computation:** add Computation Data Reception Hatches (in) and Transmission Hatches (out) '
                         'and connect them with optical cables; it passes CWU from all inputs to all outputs. A little '
                         'EU per hatch.']),
    (r'data_bank', ['**Store research:** data sticks / orbs in its Data Access Hatches, and an Optical Data Hatch '
                    'linking it to assembly lines; it shares the research with all of them. EU per hatch.']),
    (r'high_performance_computation_array', ['**Make computation (CWU):** fill its grid with HPCA components '
                                             '(computation, cooling, bridge), give it coolant and power, and send the '
                                             'CWU out through a Computation Transmission Hatch.']),
    (r'power_substation', ['**Store energy:** fill it with capacitor blocks (the tiers add up); EU goes in through '
                           'energy / laser input hatches and out through dynamo / laser output hatches. It loses a '
                           'little per day.']),
    (r'active_transformer', ['**Transform energy:** any energy or laser input hatches in, any dynamo or laser output '
                             'hatches out; it passes all power through. Empty it before you break it: in Apex a '
                             'charged transformer explodes if its structure breaks.']),
    (r'cleanroom', ['**Make a clean area:** filter casings in the ceiling, a door, and power. Once it reaches 100% '
                    'cleanliness every machine inside it can run cleanroom recipes. Pipes and cables come in through '
                    'its walls (hatches or passthrough).']),
    (r'charcoal_pile_igniter', ['**Burn wood into charcoal:** fill the pit with logs, cover it with dirt or grass, and '
                                'light it with a flint and steel on the igniter. Wait, then dig out the charcoal.']),
    (r'primitive_pump', ['**Pump water** from the biome it stands in (more in oceans and rivers) into its output hatch; '
                         'it needs no power.']),
]

VN = ['ULV', 'LV', 'MV', 'HV', 'EV', 'IV', 'LuV', 'ZPM', 'UV', 'UHV', 'UEV', 'UIV', 'UXV', 'OpV', 'MAX']


def _blocks(entry):
    out = {}
    for sh in ('first', 'last'):
        if entry.get(sh):
            out.update(entry[sh]['blocks'])
    return out


def _running(entry, up, sub=None, body=''):
    """a step-by-step 'how to run it' built from the machine's real data: recipes, structure, tooltip"""
    blocks = _blocks(entry)
    ids = ' '.join(blocks)
    tip = ' '.join(clean(t) for t in entry.get('tooltip', [])).lower()
    name = block_name(entry['id'])
    types = [t for t in entry.get('types', []) if t['id'] != 'gtceu:dummy']
    item_in = max([t.get('itemIn', 0) for t in types] or [0])
    fluid_in = max([t.get('fluidIn', 0) for t in types] or [0])
    item_out = max([t.get('itemOut', 0) for t in types] or [0])
    fluid_out = max([t.get('fluidOut', 0) for t in types] or [0])
    gen = any(t.get('generator', 0) for t in types) or 'dynamo' in ids or 'energy_output_hatch' in ids
    tiers = [(t['minTier'], t['maxTier']) for t in types if 'maxTier' in t]
    lo = min([a for a, b in tiers] or [99]); hi = max([b for a, b in tiers] or [-1])
    circuits = sum(t.get('circuit', 0) for t in types); recipes = sum(t.get('recipes', 0) for t in types)
    heat = max([t.get('maxHeat', 0) for t in types] or [0])
    steam = 'steam' in entry['id'] or 'steam_input' in ids or ('steam' in tip and 'consum' in tip and 'supercritical' not in tip)
    wireless = bool(re.search(r'wireless (eu )?network|from the (gtna )?wireless|wireless energy network|no energy hatch', tip))
    steps = []
    special = None
    for rx, text in SPECIAL:
        if re.search(rx, entry['id']):
            special = text
            break

    # 1. build
    b = '**Build it.** Follow the 3D view above layer by layer (the layer slider) or let the ' \
        f'[Multiblock Configurator]({up}items/structure-upgrader.md) place it from your inventory or ME network.'
    if entry.get('shapes', 0) > 1:
        b += f' It has {entry["shapes"]} shapes (sizes or variants): the shape button flips through them.'
    steps.append(b)

    # 2. power
    if special:
        steps += [t.replace('{up}', up) for t in special]
    elif not types:
        steps.append('**How it works:** it has no normal recipe list; it does its job directly, through its controller '
                     'GUI and the rules in the description and tooltip on this page.')
    elif gen:
        steps.append('**Take the power out.** This multiblock makes EU: put **Dynamo Hatches** (or laser source hatches) '
                     'on it and cable them to your network. A dynamo of a higher tier carries more per amp; if power '
                     'has nowhere to go, the machine stops or wastes it.')
    elif steam:
        steps.append('**Feed it steam.** It runs on steam, not EU: pipe steam into its steam input hatch (boilers, '
                     'or the wireless steam network where it has a wireless steam hatch).')
    elif wireless:
        steps.append(f'**Power comes wirelessly.** It draws EU from your wireless network instead of energy hatches; '
                     f'see [Wireless energy]({up}gregtech/wireless-energy.md). Bind it to your network as its tooltip says.')
    elif hi >= 0:
        rng = VN[max(lo, 1)] if hi <= max(lo, 1) else f'{VN[max(lo, 1)]} to {VN[hi]}'
        steps.append(f'**Power it.** Its recipes run from **{rng}**. Put an **Energy Hatch** of at least the tier of the '
                     'recipe you want: one hatch gives 1 amp, two hatches 2 amps, and a hatch above the recipe\'s tier '
                     f'overclocks it (each tier: twice as fast for four times the power; see '
                     f'[Overclocking]({up}gregtech/oc/overclocking-rules.md)).')
    else:
        steps.append('**Power it** with Energy Hatches (its tooltip and JEI show what it needs).')

    # 3. inputs and outputs
    io = []
    if special or not types:
        item_in = fluid_in = item_out = fluid_out = 0
    if item_in: io.append('items in through **Input Buses**' + (f' (a recipe uses up to {item_in} different items)' if item_in > 1 else ''))
    if fluid_in: io.append(f'fluids in through **Input Hatches** (up to {fluid_in} fluid{"s" if fluid_in > 1 else ""} per recipe)')
    if item_out: io.append('products out through **Output Buses**')
    if fluid_out: io.append(f'fluid products out through **Output Hatches**' + (f' (up to {fluid_out})' if fluid_out > 1 else ''))
    if io:
        t = '**Connect inputs and outputs:** ' + '; '.join(io) + '.'
        if item_in > 9 or fluid_in > 3:
            t += ' With this many ingredients an ME Input Bus / Hatch or an ME Pattern Buffer saves a lot of piping.'
        steps.append(t)

    # 4. circuits
    if circuits and recipes and not special:
        share = circuits / recipes
        if share > 0.3:
            steps.append(f'**Set the programmed circuit.** Most of its recipes ({circuits} of {recipes}) are picked by a '
                         f'[programmed circuit]({up}gregtech/programmed-circuits.md): set it in the input bus\'s circuit '
                         'slot; JEI shows the number for each recipe.')
        else:
            steps.append(f'Some recipes ({circuits}) need a [programmed circuit]({up}gregtech/programmed-circuits.md): '
                         'JEI shows the number.')

    # 5. heat, glass, parts
    if heat:
        t = '**Coils set the heat.**'
        if heat: t += f' Its hottest recipe needs **{heat:,} K**.'
        t += f' Better coils unlock hotter recipes and run cooler ones faster; see [EBF and coils]({up}gregtech/ebf-and-coils.md).'
        steps.append(t)
    if 'borosilicate_glass' in ids:
        steps.append(f'**Glass sets the energy tier.** Its glass caps the energy hatch tier; see [Glass tiers]({up}gregtech/glass-tiers.md).')
    if 'parallel hatch gives 16x' in tip:
        bonus = []
        if 'heating coil tier' in tip: bonus.append('better **heating coils** (each tier: less time)')
        if 'glass tier' in tip: bonus.append('better **glass** (each tier: less time and EU)')
        if 'component assembly line casing' in tip: bonus.append('better **Component Assembly Line Casings**')
        if 'voltage tier of the energy hatches' in tip: bonus.append('a higher **energy hatch tier** (less time and EU)')
        steps.append('**Make it fast.** Out of the box it has 8 parallels, 500% speed and 60% EU. A **Parallel Hatch** '
                     'gives 16x its parallels, and every voltage tier of that hatch cuts time by 25% more. '
                     + ('It also gets faster with ' + ', '.join(bonus) + '. ' if bonus else '')
                     + 'Multi-amp, laser and wireless energy hatches all work.')
    elif 'parallel_hatch' in ids:
        steps.append(f'**Optional: a Parallel Hatch** runs several recipes at once; see [Parallels]({up}gregtech/oc/parallels.md).')
    if 'maintenance' in ids:
        steps.append('**Maintenance:** it needs a maintenance hatch. A configurable or auto-maintenance hatch saves you '
                     'fixing it by hand.')
    if 'muffler' in ids:
        steps.append('**Muffler:** its muffler hatch must face open air (nothing in front of it), or the machine stops.')
    if 'data_access' in ids or 'computation' in ids:
        steps.append('**Data:** it reads research data (data sticks / orbs in a data access hatch) or computation '
                     '(CWU from an HPCA or data bank network), as its recipes say.')
    if 'beam_' in ids:
        steps.append(f'**Beams:** it takes or sends a particle beam through beam hatches; see [Particle beams]({up}lines/beamline.md).')

    # 6. check it
    steps.append('**Check it.** Right-click the controller: it says what is missing if it will not form, and while it runs '
                 'it shows progress, parallels and power. The Multiblock Configurator\'s advisor tells you which part '
                 'is holding it back.')

    h = '####' if sub else '##'
    out = [f'{h} Running it\n' if not sub else f'{h} Running the {name}\n']
    out += [f'{i}. {s}' for i, s in enumerate(steps, 1)]
    return '\n'.join(out) + '\n'


def _section(entry, sub=None, up='../', body=''):
    tips = []
    for t in entry.get('tooltip', []):
        c = clean(t)
        if c and not c.startswith('!') and c not in tips and not c.lower().startswith('hold '):
            tips.append(c)
    lines = []
    h = '###' if sub else '##'
    lines.append(f'{h} {sub or "Reference"}\n')
    # pages that already quote the tooltip (the add-on pages' "What it does") don't repeat it
    flat = re.sub(r'\s+', ' ', body)
    if tips and sum(1 for t in tips if t[:40] in flat) >= max(1, len(tips) // 2):
        tips = []
    if tips:
        lines.append('From the controller\'s tooltip:\n')
        lines += [f'* {t}' for t in tips[:14]]
        lines.append('')
    rows = []
    first, last = entry.get('first'), entry.get('last')
    if first:
        size = first['size'] if not last or last['size'] == first['size'] else f"{first['size']} up to {last['size']}"
        rows.append(f'| Size (W x H x D) | {size} |')
    if entry.get('shapes', 0) > 1:
        rows.append(f'| Shapes | {entry["shapes"]} (sizes or variants: the shape button in the 3D view switches) |')
    types = [t for t in entry.get('types', []) if t['id'] != 'gtceu:dummy']
    if types:
        rows.append('| Runs | ' + ', '.join(f'{type_name(t["id"])} ({t["recipes"]} recipes)' if t['recipes']
                                          else type_name(t['id']) for t in types) + ' |')
    if rows:
        lines.append('| | |\n|---|---|')
        lines += rows
        lines.append('')
    for label, shape in (('smallest shape' if last else None, first), ('largest shape', last)):
        if not shape:
            continue
        blocks = [(i, n) for i, n in shape['blocks'].items() if i != entry['id']]
        parts = [(i, n) for i, n in blocks if not any(k in i for k in HATCHY)]
        hatches = [(i, n) for i, n in blocks if any(k in i for k in HATCHY)]
        if not parts and not hatches:
            continue
        title = 'Blocks' + (f' ({label})' if label else '')
        lines.append(f'**{title}**\n')
        lines.append('| Block | Count |\n|---|---|')
        lines += [f'| <ItemLink id="{i}" /> | {n} |' for i, n in parts[:24]]
        if len(parts) > 24:
            lines.append(f'| ...and {len(parts) - 24} more | |')
        lines.append('')
        if hatches:
            lines.append('Hatches in the preview (examples: any tier that fits the spot works; the hatch button in the 3D '
                         'view shows where they can go): ' + ', '.join(f'<ItemLink id="{i}" /> x{n}' for i, n in hatches) + '\n')
    lines.append(f'New to multiblocks? See [Multiblock basics]({up}gregtech/multiblock-basics.md).\n')
    return '\n'.join(lines)


def _insert(body, text):
    for marker in ('\n## Controller recipe', '\n## Quests'):
        i = body.find(marker)
        if i >= 0:
            return body[:i] + '\n' + text + body[i:]
    return body.rstrip('\n') + '\n\n' + text


if os.path.exists(DUMP):
    dump = {e['id']: e for e in json.load(open(DUMP)) if e['id'] not in NOT_IN_PACK and not e['id'].startswith('gtse:')}

    for path, extra in EXTRA_ITEMS.items():
        if path in P:
            P[path]['items'] += [i for i in extra if i not in P[path]['items']]

    for path, title, parent, tier, ids, desc in NEW:
        if path in P or parent not in P:
            continue
        ids = [i for i in ids if i in dump]
        if not ids:
            continue
        scenes = '\n'.join(f'<Multiblock id="{i}" />' for i in ids[:1])
        recipes = '\n'.join(f'<GTRecipesFor id="{i}" limit="1" fallbackText="See JEI for the controller recipe." />' for i in ids)
        page(path, title, f'''
# {title}

{scenes}

**Tier:** {tier}

{desc}

## Controller recipe

{recipes}
''', parent=parent, pos=200, icon=ids[0], items=ids)

    for path, text in DEEP.items():
        if path in P:
            body = P[path]['body']
            # an older short "how it works" list is replaced by the walkthrough
            P[path]['body'] = _insert(body, text.strip('\n') + '\n')

    done = set()
    for path, p in P.items():
        multis = [i for i in p['items'] if i in dump and i not in done]
        if not multis:
            continue
        up = '../' * path.count('/')
        if path in DEEP:
            run = ''
        elif len(multis) == 1:
            run = _running(dump[multis[0]], up) + '\n'
        else:
            run = '## Running them\n\n' + '\n'.join(_running(dump[i], up, sub=True) for i in multis) + '\n'
        if len(multis) == 1:
            text = run + _section(dump[multis[0]], up=up, body=p['body'])
        else:
            text = run + '## Reference\n\n' + '\n'.join(_section(dump[i], sub=block_name(i), up=up, body=p['body']) for i in multis)
        done.update(multis)
        p['body'] = _insert(p['body'], text)

    missing = [i for i in dump if i not in done]
    if missing:
        print('multiblocks without a page:', ', '.join(sorted(missing)))

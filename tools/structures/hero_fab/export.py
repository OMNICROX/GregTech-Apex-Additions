import sys, json; sys.path.insert(0,'/tmp/claude-0/hf/scripts')
import designs2
from designs2 import spire
IDS = {
 1: dict(main='gtceu:solid_machine_casing', sec='gtceu:assembly_line_casing', trim='gtceu:nonconducting_casing', glass='gtceu:tempered_glass', core='gtceu:heat_vent', energy='gtceu:cupronickel_coil_block'),
 2: dict(main='gtceu:clean_machine_casing', sec='gtceu:assembly_line_unit', trim='gtceu:stress_proof_casing', glass='gtceu:laminated_glass', core='gtceu:large_scale_assembler_casing', energy='gtceu:rtm_alloy_coil_block'),
 3: dict(main='gtceu:robust_machine_casing', sec='gtceu:high_power_casing', trim='gtceu:fusion_casing', glass='gtceu:fusion_glass', core='gtceu:fusion_coil', energy='gtceu:trinium_coil_block'),
 4: dict(main='gtapexadditions:advanced_iridium_plated_casing', sec='gtceu:fusion_casing_mk3', trim='gtna:three_proof_computer_casing', glass='gtna:plasma_field_glass', core='gtapexadditions:hyper_core', energy='gtceu:tritanium_coil_block'),
 5: dict(main='gtna:neutronium_stable_casing', sec='gtapexadditions:magtech_casing', trim='gtna:dimensionally_transcendent_casing', glass='gtapexadditions:force_field_glass', core='gtna:spacetime_assembly_line_unit', energy='gtapexadditions:infinity_cooled_casing'),
}
CH = dict(main='A', sec='B', trim='C', glass='G', core='K', energy='E')
out = {}
for t in range(1, 6):
    b = spire(t)
    # drop the old controller marker in front of the plinth, put the controller in the plinth's front edge
    b = {p: k for p, k in b.items() if not (p[0] == 0 and p[2] > 0 and p[1] == 2 and k == 'sec' and (0, 1, p[2]) not in b)}
    zmax = max(z for (x, y, z) in b if y == 0 and x == 0)
    ctrl = (0, 0, zmax)
    xs = [p[0] for p in b]; ys = [p[1] for p in b]; zs = [p[2] for p in b]
    layers = []
    for z in range(max(zs), min(zs) - 1, -1):          # front (controller side) first
        rows = []
        for y in range(max(ys), min(ys) - 1, -1):          # GregTech reads layers top to bottom
            row = ''
            for x in range(min(xs), max(xs) + 1):
                if (x, y, z) == ctrl:
                    row += '~'; continue
                k = b.get((x, y, z))
                row += ' ' if k is None or k.startswith('suit') else CH[k]
            rows.append(row)
        layers.append(rows)
    out[f'hero_tower_{t}'] = layers
    n = sum(1 for k in b.values() if not k.startswith('suit'))
    print(t, 'size', max(xs)-min(xs)+1, max(ys)-min(ys)+1, max(zs)-min(zs)+1, 'blocks', n, {c: sum(r.count(c) for l in layers for r in l) for c in 'ABCGKE~'})
json.dump(out, open('/home/claude/gtaa/src/main/resources/gtapexadditions/structures/hero_fabricator.json', 'w'))
json.dump(IDS, open('/tmp/claude-0/hf/ids.json', 'w'), indent=1)

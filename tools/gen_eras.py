#!/usr/bin/env python3
# builds the 1.21.1 and 1.20.1 eras from the 26.1 era
import json, os, re, shutil
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent
SRC = ROOT / 'src/eras/26.1'
RES = ROOT / 'src/main/resources/assets/morelighting'
MODELS = RES / 'models/block'
FINISH_JAVA = ROOT / 'src/main/java/com/workshopcraft/morelighting/block/Finish.java'
FINISHES = re.findall(r'[A-Z_]+\("([a-z_]+)"\)', FINISH_JAVA.read_text())
SHADED = {'pendant_light', 'table_lamp', 'floor_lamp', 'floor_light'}

def load(p): return json.loads(Path(p).read_text())

def dump(p, d):
    p = Path(p); p.parent.mkdir(parents=True, exist_ok=True)
    p.write_text(json.dumps(d, indent=2) + '\n')

def ingredient(v):
    if isinstance(v, list): return [ingredient(x) for x in v]
    if isinstance(v, dict): return v
    return {'tag': v[1:]} if v.startswith('#') else {'item': v}

def recipe(d, old):
    d = json.loads(json.dumps(d))
    if 'key' in d: d['key'] = {k: ingredient(v) for k, v in d['key'].items()}
    if 'ingredients' in d: d['ingredients'] = [ingredient(v) for v in d['ingredients']]
    if old:
        if 'neoforge:conditions' in d:
            d.pop('neoforge:conditions')
            d = {'conditions': [{'type': 'forge:mod_loaded', 'modid': 'simplebooks'}], **d}
        r = d.get('result')
        if isinstance(r, dict) and 'id' in r:
            nr = {'item': r['id'], 'count': r.get('count', 1)}
            state = r.get('components', {}).get('minecraft:block_state')
            if state:
                nr['nbt'] = {'BlockStateTag': state}
                d['type'] = 'morelighting:shaped_nbt'
            d['result'] = nr
    return d

def advancement(d, old):
    d = json.loads(json.dumps(d))
    if old:
        if 'neoforge:conditions' in d:
            d.pop('neoforge:conditions')
            d = {'conditions': [{'type': 'forge:mod_loaded', 'modid': 'simplebooks'}], **d}
        for c in d.get('criteria', {}).values():
            for it in c.get('conditions', {}).get('items', []) or []:
                if isinstance(it.get('items'), str): it['items'] = [it['items']]
    return d

def resolve(name):
    # follows parents and returns textures and the first elements and display found
    tex, elements, display = {}, None, None
    cur = 'morelighting:block/' + name
    while cur:
        if not cur.startswith('morelighting:'):
            break
        d = load(MODELS / (cur.split('/', 1)[1] + '.json'))
        for k, v in d.get('textures', {}).items(): tex.setdefault(k, v)
        if elements is None and 'elements' in d: elements = d['elements']
        if display is None and 'display' in d: display = d['display']
        cur = d.get('parent')
    def deref(v, seen=0):
        while v.startswith('#') and seen < 10: v = tex.get(v[1:], v); seen += 1
        return v
    return {k: deref(v) for k, v in tex.items()}, elements or [], display

def merged(parts):
    tex, elems, display = {}, [], None
    for i, name in enumerate(parts):
        t, el, disp = resolve(name)
        if display is None: display = disp
        for k, v in t.items(): tex[f'p{i}_{k}'] = v
        for e in el:
            e = json.loads(json.dumps(e))
            e.pop('light_emission', None)
            for f in e['faces'].values():
                f['texture'] = '#p%d_%s' % (i, f['texture'].lstrip('#'))
            elems.append(e)
    tex['particle'] = tex.get('p0_particle') or next(iter(tex.values()))
    m = {'parent': 'minecraft:block/block', 'textures': tex, 'elements': elems}
    if display: m['display'] = display
    return m

def item_models(out):
    base = out / 'assets/morelighting/models/item'
    shutil.copy(SRC / 'assets/morelighting/models/item/bulb.json', base / 'bulb.json') if base.exists() else None
    base.mkdir(parents=True, exist_ok=True)
    shutil.copy(SRC / 'assets/morelighting/models/item/bulb.json', base / 'bulb.json')
    for f in sorted((SRC / 'assets/morelighting/items').glob('*.json')):
        name = f.stem
        if name == 'bulb': continue
        if name == 'floor_light':
            dump(base / 'floor_light.json', {'parent': 'morelighting:block/floor_light_on'})
            continue
        housing = 'floor_lamp_item' if name == 'floor_lamp' else name
        light = housing + '_on'
        m = merged([housing + '_plain', light])
        overrides = []
        for i, fin in enumerate(FINISHES):
            if fin == 'plain': continue
            dump(base / f'{name}_{fin}.json', merged([f'{housing}_{fin}', light]))
            overrides.append({'predicate': {'morelighting:finish': i / 64}, 'model': f'morelighting:item/{name}_{fin}'})
        m['overrides'] = overrides
        dump(base / f'{name}.json', m)

def build(era, old):
    out = ROOT / 'src/eras' / era
    for sub in ['data', 'assets/morelighting/models/item']:
        shutil.rmtree(out / sub, ignore_errors=True)
    rename = {'recipe': 'recipes', 'loot_table': 'loot_tables', 'advancement': 'advancements', 'tags/item': 'tags/items', 'tags/block': 'tags/blocks'} if old else {}
    for f in sorted((SRC / 'data').rglob('*.json')):
        rel = f.relative_to(SRC / 'data').as_posix()
        ns, rest = rel.split('/', 1)
        kind = next((k for k in ['recipe', 'loot_table', 'advancement', 'tags/item', 'tags/block'] if rest.startswith(k + '/')), None)
        d = load(f)
        if kind == 'recipe': d = recipe(d, old)
        elif kind == 'advancement': d = advancement(d, old)
        if kind and kind in rename: rest = rename[kind] + rest[len(kind):]
        dump(out / 'data' / ns / rest, d)
    item_models(out)

if __name__ == '__main__':
    build('1.21.1', False)
    build('1.20.1', True)

#!/usr/bin/env python3
# writes models, blockstates, item models, loot tables, recipes and lang, run from repo root
import json, os, shutil

RES = "src/main/resources"
ERA = "src/eras/26.1"
ASSETS = f"{RES}/assets/morelighting"
ERA_ASSETS = f"{ERA}/assets/morelighting"
DATA = f"{ERA}/data/morelighting"
NS = "morelighting"

# keep in sync with Finish.java, same ids as More Storage
WOODS = ["oak", "spruce", "birch", "jungle", "acacia", "dark_oak", "mangrove", "cherry", "pale_oak", "bamboo", "crimson", "warped"]
COLOURS = ["white", "orange", "magenta", "light_blue", "yellow", "lime", "pink", "gray", "light_gray", "cyan", "purple", "blue",
           "brown", "green", "red", "black"]
DYE_RGB = {"white": 0xF9FFFE, "orange": 0xF9801D, "magenta": 0xC74EBD, "light_blue": 0x3AB3DA, "yellow": 0xFED83D,
           "lime": 0x80C71F, "pink": 0xF38BAA, "gray": 0x474F52, "light_gray": 0x9D9D97, "cyan": 0x169C9C,
           "purple": 0x8932B8, "blue": 0x3C44AA, "brown": 0x835432, "green": 0x5E7C16, "red": 0xB02E26, "black": 0x1D1D21}
FINISHES = ["plain"] + WOODS + [c + "_concrete" for c in COLOURS]

def finish_texture(f):
    if f == "plain":
        return f"{NS}:block/fitting"
    return f"minecraft:block/{f}_planks" if f in WOODS else f"minecraft:block/{f}"

def write(path, obj):
    os.makedirs(os.path.dirname(path), exist_ok=True)
    with open(path, "w") as fh:
        json.dump(obj, fh, indent=2)
        fh.write("\n")

def title(s):
    return " ".join(w.capitalize() for w in s.split("_"))

# element boxes in pixels: (from, to, texture, flags)
# flags: t = tinted shade, g = glows when lit, n = no down face
def box(a, b, tex, flags=""):
    return (a, b, tex, flags)

GLOW = "#light"
LIGHTS = {
    "ceiling_light": {
        "housing": [box([2, 15, 2], [14, 16, 14], "#finish")],
        "light": [box([3, 13, 3], [13, 15, 13], GLOW, "g")],
        "level": 14, "shaded": False, "facing": False,
    },
    "pendant_light": {
        "housing": [box([6, 15, 6], [10, 16, 10], "#finish")],
        "light": [box([7.5, 7, 7.5], [8.5, 15, 8.5], "#cord"),
                  box([5.5, 6, 5.5], [10.5, 7, 10.5], "#shade", "t"),
                  box([4, 2, 4], [12, 6, 12], "#shade", "tn"),
                  box([4, 2, 4], [12, 2, 12], GLOW, "gd"),
                  box([6.5, 1, 6.5], [9.5, 2, 9.5], GLOW, "g")],
        "level": 13, "shaded": True, "facing": False,
    },
    "downlight": {
        "housing": [box([4, 15.5, 4], [12, 16, 12], "#finish")],
        "light": [box([5, 15, 5], [11, 15.5, 11], GLOW, "g")],
        "level": 11, "shaded": False, "facing": False,
    },
    "strip_light": {
        "housing": [box([1, 15, 1], [15, 16, 4], "#finish")],
        "light": [box([1.5, 14.5, 1.5], [14.5, 15, 3.5], GLOW, "g")],
        "level": 8, "shaded": False, "facing": True,
    },
    "wall_light": {
        "housing": [box([5.5, 4, 15], [10.5, 12, 16], "#finish"),
                    box([7, 7, 11.5], [9, 9, 15], "#finish"),
                    box([5, 4, 6], [11, 5, 12], "#finish"),
                    box([5, 11, 6], [11, 12, 12], "#finish")],
        "light": [box([5.5, 5, 6.5], [10.5, 11, 11.5], GLOW, "g")],
        "level": 10, "shaded": False, "facing": True,
    },
    "table_lamp": {
        "housing": [box([5, 0, 5], [11, 1.5, 11], "#finish"),
                    box([7, 1.5, 7], [9, 7, 9], "#finish")],
        "light": [box([4, 7, 4], [12, 13, 12], "#shade", "tn"),
                  box([4, 7, 4], [12, 7, 12], GLOW, "gd"),
                  box([5, 13, 5], [11, 14, 11], "#shade", "t")],
        "level": 10, "shaded": True, "facing": False,
    },
}
FLOOR_LOWER = [box([4, 0, 4], [12, 1, 12], "#finish"), box([7.25, 1, 7.25], [8.75, 16, 8.75], "#finish")]
FLOOR_UPPER = [box([7.25, 0, 7.25], [8.75, 7, 8.75], "#finish")]
FLOOR_LIGHT = [box([4, 7, 4], [12, 14, 12], "#shade", "tn"),
               box([4, 7, 4], [12, 7, 12], GLOW, "gd"),
               box([5, 14, 5], [11, 15, 11], "#shade", "t")]

def lift(boxes, dy):
    return [box([a[0], a[1] + dy, a[2]], [b[0], b[1] + dy, b[2]], t, f) for a, b, t, f in boxes]

FACES = ["down", "up", "north", "south", "west", "east"]

def element(b, lit):
    a, c, tex, flags = b
    only_down = "d" in flags
    e = {"from": a, "to": c, "faces": {}}
    for face in FACES:
        if only_down and face != "down":
            continue
        if "n" in flags and face == "down":
            continue
        f = {"texture": tex}
        if "t" in flags:
            f["tintindex"] = 0
        cull = {"down": a[1] == 0, "up": c[1] == 16, "north": a[2] == 0, "south": c[2] == 16, "west": a[0] == 0, "east": c[0] == 16}[face]
        if cull:
            f["cullface"] = face
        e["faces"][face] = f
    if "g" in flags and lit:
        e["light_emission"] = 15
        e["shade"] = False
    return e

def display(name):
    gui = {"rotation": [30, 225, 0], "translation": [0, 0, 0], "scale": [0.625, 0.625, 0.625]}
    if name in ("ceiling_light", "downlight", "strip_light"):
        gui = {"rotation": [-30, 225, 0], "translation": [0, -3.5, 0], "scale": [0.8, 0.8, 0.8]}
    if name == "pendant_light":
        gui["translation"] = [0, -1, 0]
    if name == "floor_lamp":
        gui = {"rotation": [30, 225, 0], "translation": [0, -2.5, 0], "scale": [0.36, 0.36, 0.36]}
    d = {"gui": gui}
    if name == "floor_lamp":
        d["ground"] = {"rotation": [0, 0, 0], "translation": [0, 3, 0], "scale": [0.18, 0.18, 0.18]}
        d["fixed"] = {"rotation": [0, 0, 0], "translation": [0, -2, 0], "scale": [0.3, 0.3, 0.3]}
        d["thirdperson_righthand"] = {"rotation": [75, 45, 0], "translation": [0, 1, 0], "scale": [0.2, 0.2, 0.2]}
        d["firstperson_righthand"] = {"rotation": [0, 45, 0], "translation": [0, 0, 0], "scale": [0.25, 0.25, 0.25]}
        d["firstperson_lefthand"] = {"rotation": [0, 225, 0], "translation": [0, 0, 0], "scale": [0.25, 0.25, 0.25]}
    return d

def model(boxes, textures, disp, lit=False):
    return {"parent": "minecraft:block/block", "textures": textures, "display": disp, "elements": [element(b, lit) for b in boxes]}

def light_textures(lit):
    return {"light": f"{NS}:block/diffuser_{'on' if lit else 'off'}", "shade": f"{NS}:block/shade", "cord": f"{NS}:block/cord",
            "particle": f"{NS}:block/fitting"}

def gen_models():
    models = f"{ASSETS}/models/block"
    shutil.rmtree(models, ignore_errors=True)
    parts = {}
    for name, d in LIGHTS.items():
        parts[name] = (d["housing"], d["light"], display(name))
    parts["floor_lamp_lower"] = (FLOOR_LOWER, None, display("floor_lamp"))
    parts["floor_lamp_upper"] = (FLOOR_UPPER, FLOOR_LIGHT, display("floor_lamp"))
    parts["floor_lamp_item"] = (FLOOR_LOWER + lift(FLOOR_UPPER, 16), lift(FLOOR_LIGHT, 16), display("floor_lamp"))
    for name, (housing, light, disp) in parts.items():
        write(f"{models}/template_{name}_housing.json", model(housing, {"particle": "#finish"}, disp))
        for f in FINISHES:
            write(f"{models}/{name}_{f}.json", {"parent": f"{NS}:block/template_{name}_housing", "textures": {"finish": finish_texture(f)}})
        if light:
            for lit in (True, False):
                write(f"{models}/{name}_{'on' if lit else 'off'}.json", model(light, light_textures(lit), disp, lit))

# full block with the same face on all six sides: twelve 2px edge bars make the iron frame,
# a 1px tinted glowing panel fills the middle of each face
def floor_light_model(lit):
    els = []
    lo, hi = (0, 2), (14, 16)
    for axis in range(3):
        for u in (lo, hi):
            for v in (lo, hi):
                a, b = [0, 0, 0], [0, 0, 0]
                o = [i for i in range(3) if i != axis]
                a[axis], b[axis] = (0, 16) if axis == 0 else (2, 14)
                a[o[0]], b[o[0]] = u
                a[o[1]], b[o[1]] = v
                faces = {}
                for f, (i, end) in {"west": (0, 0), "east": (0, 16), "down": (1, 0), "up": (1, 16), "north": (2, 0), "south": (2, 16)}.items():
                    if (a[i] if end == 0 else b[i]) == end:
                        faces[f] = {"texture": "#frame", "cullface": f}
                els.append({"from": a, "to": b, "faces": faces})
    plates = {"up": ([2, 15, 2], [14, 16, 14]), "down": ([2, 0, 2], [14, 1, 14]), "north": ([2, 2, 0], [14, 14, 1]),
              "south": ([2, 2, 15], [14, 14, 16]), "west": ([0, 2, 2], [1, 14, 14]), "east": ([15, 2, 2], [16, 14, 14])}
    for f, (a, b) in plates.items():
        glow = {"from": a, "to": b, "faces": {f: {"texture": "#glow", "tintindex": 0, "cullface": f}}}
        if lit:
            glow["light_emission"] = 15
            glow["shade"] = False
        els.append(glow)
    tex = {"frame": f"{NS}:block/floor_light_frame", "glow": f"{NS}:block/floor_light_glow_{'on' if lit else 'off'}",
           "particle": f"{NS}:block/floor_light_frame"}
    return {"parent": "minecraft:block/block", "textures": tex, "elements": els}

def gen_floor_light():
    for lit in (True, False):
        write(f"{ASSETS}/models/block/floor_light_{'on' if lit else 'off'}.json", floor_light_model(lit))
    write(f"{ASSETS}/blockstates/floor_light.json", {"variants": {
        "lit=true": {"model": f"{NS}:block/floor_light_on"}, "lit=false": {"model": f"{NS}:block/floor_light_off"}}})
    on = {"type": "minecraft:model", "model": f"{NS}:block/floor_light_on"}
    write(f"{ERA_ASSETS}/items/floor_light.json", {"model": {"type": "minecraft:select", "property": "minecraft:block_state",
          "block_state_property": "shade",
          "cases": [{"when": c, "model": dict(on, tints=[{"type": "minecraft:constant", "value": DYE_RGB[c]}])} for c in COLOURS if c != "white"],
          "fallback": on}})
    block = f"{NS}:floor_light"
    write(f"{DATA}/loot_table/blocks/floor_light.json", {"type": "minecraft:block", "pools": [{"rolls": 1, "bonus_rolls": 0,
          "entries": [{"type": "minecraft:item", "name": block, "functions": [{"function": "minecraft:copy_state", "block": block,
              "properties": ["shade"], "conditions": [{"condition": "minecraft:inverted", "term": {"condition": "minecraft:block_state_property",
              "block": block, "properties": {"shade": "none"}}}]}]}],
          "conditions": [{"condition": "minecraft:survives_explosion"}]}], "random_sequence": f"{NS}:blocks/floor_light"})
    write(f"{ERA}/data/minecraft/tags/block/mineable/pickaxe.json", {"values": [block]})

def gen_blockstates():
    out = f"{ASSETS}/blockstates"
    shutil.rmtree(out, ignore_errors=True)
    rot = {"north": 0, "east": 90, "south": 180, "west": 270}
    for name, d in list(LIGHTS.items()) + [("floor_lamp", None)]:
        parts = []
        halves = [("lower", "floor_lamp_lower"), ("upper", "floor_lamp_upper")] if name == "floor_lamp" else [(None, name)]
        for half, base in halves:
            facings = rot.items() if d and d["facing"] else [(None, 0)]
            has_light = not (half == "lower")
            for facing, y in facings:
                when = {}
                if half:
                    when["half"] = half
                if facing:
                    when["facing"] = facing
                for f in FINISHES:
                    apply = {"model": f"{NS}:block/{base}_{f}"}
                    if y:
                        apply["y"] = y
                    parts.append({"when": dict(when, finish=f), "apply": apply})
                if has_light:
                    for lit in ("true", "false"):
                        apply = {"model": f"{NS}:block/{base}_{'on' if lit == 'true' else 'off'}"}
                        if y:
                            apply["y"] = y
                        parts.append({"when": dict(when, lit=lit), "apply": apply})
        write(f"{out}/{name}.json", {"multipart": parts})

def gen_items():
    out = f"{ERA_ASSETS}/items"
    shutil.rmtree(out, ignore_errors=True)
    for name in list(LIGHTS) + ["floor_lamp"]:
        base = "floor_lamp_item" if name == "floor_lamp" else name
        shaded = name == "floor_lamp" or LIGHTS[name]["shaded"]
        housing = {"type": "minecraft:select", "property": "minecraft:block_state", "block_state_property": "finish",
                   "cases": [{"when": f, "model": {"type": "minecraft:model", "model": f"{NS}:block/{base}_{f}"}} for f in FINISHES[1:]],
                   "fallback": {"type": "minecraft:model", "model": f"{NS}:block/{base}_plain"}}
        light = {"type": "minecraft:model", "model": f"{NS}:block/{base}_on"}
        if shaded:
            light = {"type": "minecraft:select", "property": "minecraft:block_state", "block_state_property": "shade",
                     "cases": [{"when": c, "model": dict(light, tints=[{"type": "minecraft:constant", "value": DYE_RGB[c]}])} for c in COLOURS],
                     "fallback": light}
        write(f"{out}/{name}.json", {"model": {"type": "minecraft:composite", "models": [housing, light]}})
    write(f"{out}/bulb.json", {"model": {"type": "minecraft:model", "model": f"{NS}:item/bulb"}})
    write(f"{ERA_ASSETS}/models/item/bulb.json", {"parent": "minecraft:item/generated", "textures": {"layer0": f"{NS}:item/bulb"}})

def gen_loot():
    out = f"{DATA}/loot_table/blocks"
    shutil.rmtree(out, ignore_errors=True)
    for name in list(LIGHTS) + ["floor_lamp"]:
        block = f"{NS}:{name}"
        shaded = name == "floor_lamp" or LIGHTS[name]["shaded"]
        def unless(prop, value):
            return [{"condition": "minecraft:inverted", "term": {"condition": "minecraft:block_state_property", "block": block,
                                                                  "properties": {prop: value}}}]
        funcs = [{"function": "minecraft:copy_state", "block": block, "properties": ["finish"], "conditions": unless("finish", "plain")}]
        if shaded:
            funcs.append({"function": "minecraft:copy_state", "block": block, "properties": ["shade"], "conditions": unless("shade", "none")})
        conds = [{"condition": "minecraft:survives_explosion"}]
        if name == "floor_lamp":
            conds.append({"condition": "minecraft:block_state_property", "block": block, "properties": {"half": "lower"}})
        write(f"{out}/{name}.json", {"type": "minecraft:block", "pools": [{"rolls": 1, "bonus_rolls": 0,
              "entries": [{"type": "minecraft:item", "name": block, "functions": funcs}], "conditions": conds}],
              "random_sequence": f"{NS}:blocks/{name}"})

RECIPES = {
    "bulb": (["P", "G", "N"], {"P": "minecraft:glass_pane", "G": "minecraft:glowstone_dust", "N": "minecraft:iron_nugget"}, 2, "minecraft:glowstone_dust"),
    "ceiling_light": (["NNN", "PBP"], {"N": "minecraft:iron_nugget", "P": "minecraft:glass_pane", "B": "morelighting:bulb"}, 1, None),
    "pendant_light": (["S", "B", "W"], {"S": "minecraft:string", "B": "morelighting:bulb", "W": "#minecraft:wool"}, 1, None),
    "downlight": [[" N ", "NBN", " N "], {"N": "minecraft:iron_nugget", "B": "morelighting:bulb"}, 2, None],
    "strip_light": (["NNN", "RBR"], {"N": "minecraft:iron_nugget", "R": "minecraft:redstone", "B": "morelighting:bulb"}, 4, None),
    "wall_light": (["N ", "NB", "N "], {"N": "minecraft:iron_nugget", "B": "morelighting:bulb"}, 1, None),
    "table_lamp": ([" W ", " B ", "NSN"], {"W": "#minecraft:wool", "B": "morelighting:bulb", "S": "minecraft:stick", "N": "minecraft:iron_nugget"}, 1, None),
    "floor_lamp": (["WBW", " S ", "NSN"], {"W": "#minecraft:wool", "B": "morelighting:bulb", "S": "minecraft:stick", "N": "minecraft:iron_nugget"}, 1, None),
    "floor_light": (["NNN", "NBN", "NNN"], {"N": "minecraft:iron_nugget", "B": "morelighting:bulb"}, 4, None),
}
# eight floor lights of any colour round a dye, white dye gives the plain panel back
for c in COLOURS:
    RECIPES[f"{c}_floor_light"] = (["FFF", "FDF", "FFF"], {"F": "morelighting:floor_light", "D": f"minecraft:{c}_dye"}, 8,
                                   "morelighting:floor_light", "floor_light", None if c == "white" else c)

def gen_recipes():
    out = f"{DATA}/recipe"
    adv = f"{DATA}/advancement/recipes"
    shutil.rmtree(out, ignore_errors=True)
    shutil.rmtree(adv, ignore_errors=True)
    for name, (pattern, key, count, unlock, *dyed) in RECIPES.items():
        result_id, shade = dyed if dyed else (name, None)
        category = "misc" if name == "bulb" else "building"
        group = "misc" if name == "bulb" else "building_blocks"
        recipe = {}
        recipe.update({"type": "minecraft:crafting_shaped", "category": category, "pattern": pattern, "key": key,
                       "result": {"id": f"{NS}:{result_id}", "count": count}})
        if dyed:
            recipe["group"] = f"{NS}:dyed_floor_light"
        if shade:
            recipe["result"]["components"] = {"minecraft:block_state": {"shade": shade}}
        write(f"{out}/{name}.json", recipe)
        item = unlock or f"{NS}:bulb"
        a = {}
        a.update({"parent": "minecraft:recipes/root",
                  "criteria": {"has_the_recipe": {"trigger": "minecraft:recipe_unlocked", "conditions": {"recipe": f"{NS}:{name}"}},
                               "has_item": {"trigger": "minecraft:inventory_changed", "conditions": {"items": [{"items": item}]}}},
                  "requirements": [["has_the_recipe", "has_item"]], "rewards": {"recipes": [f"{NS}:{name}"]}})
        write(f"{adv}/{group}/{name}.json", a)

GUIDE_CONDITIONS = {
    "neoforge:conditions": [{"type": "neoforge:mod_loaded", "modid": "simplebooks"}],
    "fabric:load_conditions": [{"condition": "fabric:all_mods_loaded", "values": ["simplebooks"]}],
}

def gen_guide_recipe():
    recipe = dict(GUIDE_CONDITIONS)
    recipe.update({"type": "simplebooks:guide", "category": "misc", "book": f"{NS}:guide",
                   "ingredients": ["minecraft:book", f"{NS}:bulb"]})
    write(f"{DATA}/recipe/guide.json", recipe)
    adv = dict(GUIDE_CONDITIONS)
    adv.update({"parent": "minecraft:recipes/root",
                "criteria": {"has_the_recipe": {"trigger": "minecraft:recipe_unlocked", "conditions": {"recipe": f"{NS}:guide"}},
                             "has_item": {"trigger": "minecraft:inventory_changed", "conditions": {"items": [{"items": f"{NS}:bulb"}]}}},
                "requirements": [["has_the_recipe", "has_item"]], "rewards": {"recipes": [f"{NS}:guide"]}})
    write(f"{DATA}/advancement/recipes/misc/guide.json", adv)

def gen_tags():
    old = [{"id": "muchmorestorage:screwdriver", "required": False}, {"id": "morelighting:screwdriver", "required": False}]
    write(f"{ERA}/data/c/tags/item/tools/screwdriver.json", {"values": old})
    write(f"{ERA}/data/workshopcore/tags/item/screwdrivers.json", {"values": [{"id": "morelighting:screwdriver", "required": False}]})

def gen_lang():
    names = {"ceiling_light": "Ceiling Light", "pendant_light": "Pendant Light", "downlight": "Recessed Downlight",
             "strip_light": "Under-Cupboard Light", "wall_light": "Wall Light", "table_lamp": "Table Lamp", "floor_lamp": "Floor Lamp", "floor_light": "Floor Light"}
    lang = {"itemGroup.morelighting": "More Lighting"}
    for k, v in names.items():
        lang[f"block.{NS}.{k}"] = v
    lang.update({
        f"item.{NS}.bulb": "Light Bulb",
        f"book.{NS}.guide.title": "More Lighting Guide",
        f"book.{NS}.guide.section.lights": "Lights",
        f"book.{NS}.guide.section.using": "Using Lights",
        f"book.{NS}.guide.section.recipes": "Recipes",
        "tooltip.morelighting.finish": "Finish: %s",
        "tooltip.morelighting.shade": "Shade: %s",
        "tooltip.morelighting.colour": "Colour: %s",
        "finish.morelighting.plain": "Plain",
        "message.morelighting.mode.both": "Switch and redstone",
        "message.morelighting.mode.switch": "Switch only",
        "message.morelighting.mode.redstone": "Redstone only",
        "message.morelighting.redstone_only": "Redstone only, change it with a screwdriver",
    })
    write(f"{ASSETS}/lang/en_us.json", lang)

gen_models()
gen_blockstates()
gen_items()
gen_loot()
gen_recipes()
gen_guide_recipe()
gen_tags()
gen_lang()
gen_floor_light()

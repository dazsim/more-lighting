import json
import os

NS = "morelighting"
ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
RES = f"{ROOT}/src/main/resources"
PAGES = f"{RES}/assets/{NS}/simplebooks/books/guide/pages"
RECIPES = f"{ROOT}/src/eras/26.1/data/{NS}/recipe"

NAMES = {
    "minecraft:glass_pane": "Glass Pane", "minecraft:glowstone_dust": "Glowstone Dust", "minecraft:iron_nugget": "Iron Nugget",
    "minecraft:string": "String", "minecraft:redstone": "Redstone", "minecraft:stick": "Stick", "minecraft:white_dye": "White Dye",
    "minecraft:red_dye": "Red Dye", "minecraft:book": "Book", "#minecraft:wool": "Wool", "#c:ingots/iron": "Iron Ingot",
    "morelighting:bulb": "Light Bulb", "morelighting:floor_light": "Floor Light",
}


def write(path, data):
    os.makedirs(os.path.dirname(path), exist_ok=True)
    with open(path, "w") as f:
        json.dump(data, f, indent=2)
        f.write("\n")


def recipe(name):
    with open(f"{RECIPES}/{name}.json") as f:
        return json.load(f)


def ingredient_note(pattern, key, count):
    tally = {}
    for row in pattern:
        for ch in row:
            if ch != " ":
                tally[ch] = tally.get(ch, 0) + 1
    parts = [f"{n}x {NAMES[key[ch]]}" for ch, n in tally.items()]
    note = ", ".join(parts) + "."
    if count > 1:
        note += f" Makes {count}."
    return note


def shaped(name, title, extra=""):
    r = recipe(name)
    result = r["result"]
    out = result["id"]
    note = ingredient_note(r["pattern"], r["key"], result["count"])
    return {"kind": "craft_shaped", "title": title, "pattern": r["pattern"], "key": r["key"], "output": out,
            "note": (note + " " + extra).strip()}


def dyed_floor_lights():
    step = shaped("red_floor_light", "Coloured Floor Lights")
    step["key"] = dict(step["key"], D="#c:dyes")
    step["note"] = "8x Floor Light, 1x Dye. Makes 8. The dye sets the colour, white gives plain panels."
    return step


def text(body, title=None):
    step = {"kind": "text", "number": False, "text": body}
    if title:
        step["title"] = title
    return step


def page(file, section, sort, title, subtitle=None, icon=None, body=None, right_title=None, right_icon=None, steps=None, links=None, template=None):
    p = {"section": section, "sort": sort, "title": title}
    if template:
        p["template"] = template
    if subtitle:
        p["subtitle"] = subtitle
    if icon:
        p["icon"] = icon
    if body:
        p["text"] = body
    if right_title:
        p["right_title"] = right_title
    if right_icon:
        p["right_icon"] = right_icon
    if steps:
        p["steps"] = steps
    if links:
        p["links"] = links
    write(f"{PAGES}/{file}.json", p)


def link(item, label, target):
    return {"item": item, "label": label, "page": target}


def main():
    import shutil
    shutil.rmtree(PAGES, ignore_errors=True)

    page("intro", "lights", 0, "More Lighting", "A short guide", f"{NS}:pendant_light",
         "Lights for houses, kitchens and workshops. There are seven fittings and the Floor Light, and every one is made from a Light Bulb.\n\n"
         "A light switches on and off with a click and can follow redstone. After you place a plain light you can give it a wood or concrete finish, and dye the shade on the ones that have one.\n\n"
         "Craft this book from a book and a Light Bulb.",
         "In this guide", f"{NS}:bulb",
         [text("Lights: ceiling, pendant, downlight, under-cupboard, wall, table and floor lamps, plus the Floor Light."),
          text("Finishes and dye: planks and concrete for the body, dye for the shade."),
          text("Switching: click, redstone and the three modes."),
          text("Screwdriver: the shared screwdriver changes the mode and takes lights down."),
          text("Recipes: every recipe, with the ingredients written out.")],
         [link(f"{NS}:bulb", "Light Bulb", "bulb"), link("workshopcore:screwdriver", "Screwdriver", "screwdriver"),
          link("minecraft:crafting_table", "Recipes", "recipes_1")])

    page("ceiling_pendant", "lights", 1, "Ceiling Light", "Under a block", f"{NS}:ceiling_light",
         "A flat panel that sticks to the underside of a block above it. Light level 14, the brightest of the seven fittings.\n\n"
         "It needs a block with a solid underside to hold it.",
         "Pendant Light", f"{NS}:pendant_light",
         [text("Hangs from the underside of a block on a cord, with a shade at the bottom. Light level 13."),
          text("The shade takes dye. Use a dye on a placed pendant to colour it. Only the shade changes, the light stays white.")],
         [link(f"{NS}:bulb", "Light Bulb", "bulb"), link("minecraft:crafting_table", "Recipes", "recipes_1")])

    page("downlight_strip", "lights", 2, "Recessed Downlight", "Flush with the ceiling", f"{NS}:downlight",
         "A small flat disc fitted flush under a block. Light level 11.\n\nThe recipe makes two.",
         "Under-Cupboard Light", f"{NS}:strip_light",
         [text("A thin bar that goes under any solid block, along its front edge. It faces you when you place it. Light level 8, the dimmest of the lights."),
          text("The recipe makes four.")],
         [link("minecraft:crafting_table", "Recipes", "recipes_1")])

    page("wall_table", "lights", 3, "Wall Light", "Wall and table", f"{NS}:wall_light",
         "Screws to the side of a block and points out from the wall. It needs a solid face to sit against. Light level 10.",
         "Table Lamp", f"{NS}:table_lamp",
         [text("Stands on top of a block. Light level 10."),
          text("The shade takes dye, the same as the pendant light.")],
         [link("minecraft:crafting_table", "Recipes", "recipes_1")])

    page("floor_lamp_light", "lights", 4, "Floor Lamp", "Two blocks tall", f"{NS}:floor_lamp",
         "Stands on the floor and is two blocks tall, so it needs free space above it. Light level 12.\n\n"
         "The shade takes dye. Breaking either half drops one lamp with its finish and shade.",
         "Floor Light", f"{NS}:floor_light",
         [text("A full block with an iron frame and a glowing panel on every side, so it works as a floor, a wall or a ceiling. Light level 15, the brightest light in the mod."),
          text("You can walk on it and put blocks, torches, rails and chests on top. Mine it with a pickaxe."),
          text("It has no finish. It switches with an empty hand only, so anything else you hold is placed or used as normal.")],
         [link(f"{NS}:floor_light", "Colouring floor lights", "floor_colours")])

    page("bulb", "lights", 5, "Light Bulb", "What every light needs", f"{NS}:bulb",
         "The Light Bulb is the part inside every light. One craft makes two.\n\n"
         "Each light recipe uses one bulb.",
         "Recipe", f"{NS}:bulb",
         [shaped("bulb", "Light Bulb")],
         [link("minecraft:crafting_table", "All recipes", "recipes_1")])

    page("finishes", "using", 0, "Finishes", "Wood, concrete and dye", "minecraft:oak_planks",
         "Lights are crafted plain. Place one, then use planks or concrete on it to give it that finish. One item is used up each time, and nothing happens if the light already has that finish.\n\n"
         "Any planks work (oak, spruce, birch, jungle, acacia, dark oak, mangrove, cherry, pale oak, bamboo, crimson and warped) and so does concrete in any of the sixteen colours.\n\n"
         "Breaking a light drops it with its finish and shade, so it places back the same. The Floor Light has no finish.",
         "Shades", "minecraft:red_dye",
         [text("Pendant lights, table lamps and floor lamps have a shade. Use a dye on a placed light to colour it. One dye is used each time."),
          text("Only the shade takes the colour. The light itself stays white."),
          text("The ceiling light, downlight, under-cupboard light and wall light have no shade, so dye does nothing to them. The Floor Light takes dye too, see the next page.")],
         [link(f"{NS}:floor_light", "Colouring floor lights", "floor_colours")])

    page("floor_colours", "using", 1, "Floor Light colours", "Dye the panels", f"{NS}:floor_light",
         "There are two ways to colour a Floor Light.\n\n"
         "Use a dye on a placed one. It takes the colour of that dye, and white dye gives the plain panel back.\n\n"
         "Or craft eight Floor Lights around a dye to get eight of that colour. Any of the sixteen dyes works, and white gives plain panels.\n\n"
         "Only the glowing panels take the colour. The light stays white.",
         "Recipes", "minecraft:red_dye",
         [shaped("red_floor_light", "Red Floor Lights", "Any dye works the same way."),
          shaped("white_floor_light", "Plain Floor Lights", "Takes a coloured one back to plain.")])

    page("switching", "using", 2, "Switching", "Click and redstone", "minecraft:lever",
         "Click a light with an empty hand to switch it on or off. Lights start on when you place them. An unlit light gives off no light.\n\n"
         "Redstone works too. Each light has a mode that says how it treats a redstone signal. New lights start in the first mode below.\n\n"
         "A floor lamp switches both halves together.",
         "The three modes", "minecraft:redstone",
         [text("Switch and redstone: the light can be clicked on and off, and it also follows redstone. When the signal turns on or off, the light does the same."),
          text("Switch only: redstone is ignored. Only a click switches the light."),
          text("Redstone only: the light is on when it has a signal and off when it does not. Clicking it does nothing except show a message, so change the mode first if you want to use it by hand."),
          text("Change the mode with the screwdriver. It goes through the three in this order and then starts again.")],
         [link("workshopcore:screwdriver", "Screwdriver", "screwdriver")])

    page("screwdriver", "using", 3, "Screwdriver", "One tool for all the Workshop mods", "workshopcore:screwdriver",
         "More Lighting uses the shared screwdriver from Workshop Core, which comes inside the mod. You only need one screwdriver for every mod that uses it. Screwdrivers from older versions of More Lighting turn into it.\n\n"
         "Use it on a light to go to the next mode. The new mode shows above the hotbar.\n\n"
         "Sneak and use it to take the light down. It drops with its finish and shade.\n\n"
         "It works from either hand.",
         "Recipe", "workshopcore:screwdriver",
         [{"kind": "craft_shaped", "title": "Screwdriver", "pattern": ["I", "S"],
           "key": {"I": "#c:ingots/iron", "S": "minecraft:stick"}, "output": "workshopcore:screwdriver",
           "note": "1x Iron Ingot, 1x Stick."}],
         [link("minecraft:lever", "Switching", "switching")])

    lights = ["ceiling_light", "pendant_light", "downlight", "strip_light", "wall_light", "table_lamp", "floor_lamp", "floor_light"]
    titles = {"ceiling_light": "Ceiling Light", "pendant_light": "Pendant Light", "downlight": "Recessed Downlight",
              "strip_light": "Under-Cupboard Light", "wall_light": "Wall Light", "table_lamp": "Table Lamp",
              "floor_lamp": "Floor Lamp", "floor_light": "Floor Light"}
    def group(names, file, sort, extra_steps=None, intro=""):
        steps = [shaped(n, titles[n]) for n in names]
        if extra_steps:
            steps += extra_steps
        return steps

    page("recipes_1", "recipes", 0, "Recipes", "Every light and the screwdriver", "minecraft:crafting_table",
         template="simplebooks:steps",
         steps=[shaped("bulb", "Light Bulb")] + [shaped(n, titles[n]) for n in lights]
         + [dyed_floor_lights(),
            {"kind": "craft_shaped", "title": "Screwdriver", "pattern": ["I", "S"],
             "key": {"I": "#c:ingots/iron", "S": "minecraft:stick"}, "output": "workshopcore:screwdriver",
             "note": "1x Iron Ingot, 1x Stick."},
            {"kind": "craft_shapeless", "title": "This book", "inputs": ["minecraft:book", f"{NS}:bulb"],
             "output": "simplebooks:guide", "note": "1x Book, 1x Light Bulb."}])


main()

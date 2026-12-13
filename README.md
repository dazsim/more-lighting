# More Lighting

Lights for kitchens and houses, made to sit next to Much More Storage cupboards.

## Lights

| Light | Goes | Light level |
|---|---|---|
| Ceiling Light | under a block | 14 |
| Pendant Light | hangs under a block | 13 |
| Floor Lamp | on the floor, two blocks tall | 12 |
| Recessed Downlight | flush under a block | 11 |
| Wall Light | on the side of a block | 10 |
| Table Lamp | on top of a block | 10 |
| Under-Cupboard Light | under any solid block, along the front edge | 8 |
| Floor Light | a full block, use it as flooring, walls or ceiling | 15 |

All of them need a Light Bulb (glass pane, glowstone dust and an iron nugget, makes two).

## Floor Light

A framed glowing panel for factories and workshops. Every side has the same iron frame and glowing panel, so it works as a floor, a wall or a ceiling. It is a full solid block, so you can walk on it and put blocks, torches, rails, chests and so on on top of it. Mine it with a pickaxe.

- Eight iron nuggets around a Light Bulb makes four.
- Eight floor lights of any colour around a dye makes eight of that colour. White dye takes them back to the plain panel.
- Dye also works on a placed floor light.
- Only the glowing panels take the colour, the light itself stays white.
- It switches with an empty hand. Holding anything else places or uses that item as normal, so building on a floor stays easy. Redstone and the screwdriver work the same as on the other lights.

## Finishes

Lights are crafted plain. The floor light has no finish, see above. Use planks or concrete on a placed light to give it that finish (every vanilla wood and all sixteen concrete colours, the same set as Much More Storage). Pendants, table lamps and floor lamps also take dye on the shade. Dye only colours the shade, the light itself stays white.

Breaking a light drops it with its finish and shade, so it places back the same.

## Switching

- Use a light with an empty hand (or most items) to switch it on or off.
- Redstone works too. By default a light follows a redstone signal when it changes and can still be switched by hand.
- Use a screwdriver on a light to cycle the mode: switch and redstone, switch only, redstone only.
- Sneak and use a screwdriver to take a light down.

## Guide book

With Simple Books installed there is a More Lighting guide. Craft it from a book and a Light Bulb. It covers each light, finishes and dye, the switching modes, the screwdriver and every recipe. Simple Books is optional, nothing changes without it. The pages are made by `python3 tools/gen_book.py`.

## Screwdriver

The screwdriver is the shared Workshop Core one (iron ingot over a stick), the same item Much More Storage and Simple Machines use. Workshop Core is bundled inside More Lighting, so there is nothing extra to install. Screwdrivers from older versions of More Lighting turn into it.

Minecraft 1.20.1 (Fabric and Forge), 1.21.1, 26.1.2, 26.2, 26.3 and 26.4 (Fabric and NeoForge). Workshop Core 1.0.x is bundled. Much More Storage and Simple Books are optional.

One Stonecutter project builds every version, the same setup as Simple Barrels. Build one target at a time, for example `./gradlew :26.1.2-neoforge:build`. The targets are `1.20.1-fabric`, `1.20.1-forge`, `1.21.1-fabric`, `1.21.1-neoforge`, `26.1.2-fabric`, `26.1.2-neoforge`, `26.2-fabric`, `26.2-neoforge`, `26.3-fabric`, `26.3-neoforge`, `26.4-fabric` and `26.4-neoforge`. Textures are drawn by `python3 tools/gen_textures.py` and the json files are made by `python3 tools/gen_resources.py`, then `python3 tools/gen_eras.py` makes the 1.21.1 and 1.20.1 data and item models from them.

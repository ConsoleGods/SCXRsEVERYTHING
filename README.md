# SCXRs Everything (Forge 1.20.1)

Requires Minecraft 1.20.1 and Forge 47.x. Drop `scxrs_everything-1.2.1.jar` into your `mods` folder.

## Progression
1. Mine **Scxrite Ore** (Overworld y -48..48, and common in the Scxr Realm) and smelt Raw Scxrite into Scxrite Ingots.
2. Craft **Scxrite Frames** (2 ingots + 2 obsidian, diagonal, makes 4). Build a frame at least 2 wide x 3 tall inside (like a Nether portal; corners not needed).
3. Craft a **Scxr Spark** (ingot + shockite crystal + flint) and right-click inside the frame.
4. Stand in the portal for 3 seconds. You arrive in the **Scxr Realm** (permanent dusk) with a return portal. Coordinates are 1:1.
5. Mine **Shockite Ore** for Shockite Crystals. The rare **Scxrity Oreity** needs a Scxrite pickaxe or better and drops a **Scxrity Gem**.

## Items
- Scxrite tools and armor.
- **Shock Collar** (headwear): zaps melee attackers, makes you immune to lightning (and gives Strength II + Speed II when struck), constant Speed I.
- **Scxrity Blade**: chain lightning on hit, right-click Static Dash.
- **Voltcrusher Hammer**: stuns on hit, right-click Shockwave Slam.
- **Static Staff**: right-click piercing lightning beam, sneak + right-click calls a real lightning strike.

## Boss: Lord Scxr, the 37th sin
Sleeps on the altar of the **Sin Cathedral**, a structure that spawns randomly in the Scxr Realm (`/locate structure scxrs_everything:sin_cathedral`). 1000 health. Rune circles, the Execution Dash and the Event Horizon kill in one hit, but all of them show a warning first. A Totem of Undying works. He keeps his damage if you die and come back. The fight only resets after nobody has been near him for 5 minutes.

Drops:
- **Uselessness Essence** (uses `kubejs:uselessness_essence` when that item exists, otherwise the mod's own).
- **37 Sins Sword**: infinite damage, flight while carried, right-click cuts down up to 37 hostile mobs.
- **Reverse Bunny Outfit** (4 pieces): full set gives Speed III, Jump Boost III and no fall damage.
- **Maid Dress**: Haste II, Regeneration, pulls in nearby items (sneak to stop).
- **Star Fighter Body Pillow**: right-click to heal and power up, hits send enemies flying.

## Biomes in the Scxr Realm
Neon Plains, Storm Forest, Volt Desert.

## Admin
`/scxr ignite <pos>` lights a portal in a valid frame (op level 2).

## Building from source
JDK 17 required. `./gradlew build` produces `build/libs/scxrs_everything-1.2.1.jar`; `./gradlew runClient` launches a dev client.

## 1.1.0
- The sun is replaced by an animated black hole (event horizon, photon ring, spinning accretion disk). Client-side, works in the Overworld and the Scxr Realm.
- Fixed trees in the Scxr Realm spawning on top of each other.


## 1.2.0
- New boss, structure, sword, outfits and pillow (see above).
- Includes the void retexture and the pipe slop detector.

## 1.2.1
- Fixed Lord Scxr healing and going back to sleep during a fight (in creative mode, or after dying and coming back).

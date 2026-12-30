# SCXRs Everything (Forge 1.20.1)

Requires Minecraft 1.20.1 and Forge 47.x. Drop `scxrs_everything-1.4.0.jar` into your `mods` folder.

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

## Captain 47 and the Pipe Deckhands
Hostile mobs in all three realm biomes. Captain 47 (94 health) arrives with 2-3 deckhands and vents steam: a ring of blue flames shows the reach, then everyone inside is blasted away and his crew speeds up. He can drop the Artifact of the 37th Pipe (15%, more with Looting).

## Pipe stuff
- **Artifact of the 37th Pipe**: saves you from death once, from any inventory slot. Full heal, steam blast, 3.7 seconds of safety. Also craftable: 7 copper blocks around a Totem of Undying, with a Scxrity Gem on top.
- **Cobble Gen Sword**: 2 obsidian, 1 stone, 1 water bucket, 1 lava bucket (you get the empty buckets back). Makes cobblestone while held (up to 256), hits burn and slow, right-click fires cobblestone, sneak + right-click turns the generator on or off.

```
      obsidian
water obsidian lava
      stone
```

## Biomes in the Scxr Realm
Neon Plains, Storm Forest, Volt Desert.

## Admin
`/scxr ignite <pos>` lights a portal in a valid frame (op level 2).

## Building from source
JDK 17 required. `./gradlew build` produces `build/libs/scxrs_everything-1.4.0.jar`; `./gradlew runClient` launches a dev client.

## 1.1.0
- The sun is replaced by an animated black hole (event horizon, photon ring, spinning accretion disk). Client-side, works in the Overworld and the Scxr Realm.
- Fixed trees in the Scxr Realm spawning on top of each other.


## 1.2.0
- New boss, structure, sword, outfits and pillow (see above).
- Includes the void retexture and the pipe slop detector.

## 1.2.1
- Fixed Lord Scxr healing and going back to sleep during a fight (in creative mode, or after dying and coming back).

## 1.3.0
- New: Captain 47, Pipe Deckhands, Artifact of the 37th Pipe, Cobble Gen Sword.

## 1.3.1
- Ores in the Scxr Realm now match the rock around them: coal, iron, copper, gold, redstone, lapis and diamond have Scxr Stone versions, and Shockite Ore and Scxrity Oreity have deepslate versions. Realm chunks from older versions switch over when they load.

## 1.4.0
- New: **Void Bubbler**, a glass water pipe (4 glass, 1 water bucket, 1 iron ingot). Hold right-click to puff. More than 3 puffs a minute makes you cough. Fuel in your other hand is used first.
  - Shockite Crystal: high jumps, slow falling, night vision and healing, and the smoke slows and weakens hostile mobs in front of you.
  - Uselessness Essence (also the KubeJS one): for 20 seconds nothing normal hurts you, you hurt nothing, and nearby mobs forget you.

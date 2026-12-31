# SCXRs Everything (Forge 1.20.1)

Requires Minecraft 1.20.1 and Forge 47.x. Drop `scxrs_everything-1.6.1.jar` into your `mods` folder.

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
Sleeps under the dome of the **Scxr Cathedral**, a giant deepslate cathedral (89 x 121 blocks, towers about 95 high) that is very rare in the Scxr Realm: expect a few thousand blocks between them. Doe sells a compass that points to one. Find one with `/locate structure scxrs_everything:scxr_cathedral`. It has pews, choir stalls, side chapels, stained glass, a glass dome, climbable bell towers, an organ with 37 pipes and loot chests.

1000 health. Rune circles, the Execution Dash and the Event Horizon kill in one hit, but all of them show where they land first. The fight goes:
1. **Calm**.
2. **Enraged**, below 50% health.
3. **Healing**, at 25%: he flies back to the altar and smokes the Blood Bubbler with two wolves on guard. Leave him alone and he heals to full. Deal about 110 damage and the bubbler breaks, which stuns him.
4. **GG FREAKING SCXR**: he powers up. Red aura, afterimages, flash-step combos, and shadow wolves that hunt you.
5. **Scxrity angrity**, at 35% of that stage: white hair, black hole behind him, twelve orbiting blades, lightning storms, more wolves, double damage and the 37 cuts across the whole floor. He can only die here.

The 37 Sins Sword ends his current stage per hit until the last one. "Distortion Effects" and "Hide Lightning Flashes" in Minecraft's accessibility settings turn down the screen shake and flashes.

Drops:
- **Uselessness Essence** (uses `kubejs:uselessness_essence` when that item exists, otherwise the mod's own).
- **37 Sins Sword**: infinite damage, flight while carried, right-click cuts down up to 37 hostile mobs.
- **Reverse Bunny Outfit** (4 pieces): full set gives Speed III, Jump Boost III and no fall damage.
- **Blood Bubbler**: no fuel needed. Full heal, Strength III and Speed II, 60 second cooldown.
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

`/scxrity x2026 x12 x30 GodMode 1` makes you immortal, also in survival. `0` turns it off. It stays on after you log out. Works in your own single-player world even with cheats off; on a server it needs op.

## Building from source
JDK 17 required. `./gradlew build` produces `build/libs/scxrs_everything-<version>.jar`; `./gradlew runClient` launches a dev client.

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

## 1.5.0
- Lord Scxr has new stages: healing with the Blood Bubbler, GG FREAKING SCXR and Scxrity angrity, with shadow wolves, lightning, new sounds and his own battle music.
- New giant Scxr Cathedral. Old arenas you already found stay as they are; new ones appear in unexplored chunks.
- New item: Blood Bubbler. New command: GodMode.

## 1.6.0
- **Doe**: one of him turns up in every overworld village, also in villages you already explored. Right-click him to talk. He has four deals a day: some things for sale, one thing he wants to buy, and always a compass that points to the nearest Scxr Cathedral. You can haggle up to three times per deal, but it can go wrong. If a deal fails (you say no, push too hard or can't pay) he yells "what's your deal though!" and won't trade for 20 seconds. Nothing in survival can kill him.
- **High On Life** (by ConsoleGods): smoking a bubbler gives a one minute rainbow trip. The "Distortion Effects" slider turns down the wobble. Both bubblers also have new sounds and a proper smoking pose.
- Cathedrals are now very rare, only stand on flat ground, and have a paved entrance.
- Fixed in the cathedral: holes in the walls and around the slanted windows, broken windows behind the altar, floating lamps and blocks, banners and crystals that fell off, side doors that led outside, strange trenches in the ground next to it. The angel statues look like angels now. Cathedrals you already explored keep their old look.

## 1.6.1
- Doe has a new voice for his yell.

"""Builds the Sin Cathedral (Lord Scxr's arena) as a structure template plus its worldgen JSON and chest loot."""
import json, math, os
import numpy as np, nbtlib
from nbtlib import Compound, List, Int, Double, String, Byte
D = os.path.join(os.path.dirname(os.path.abspath(__file__)), "..", "src/main/resources/data/scxrs_everything")
M = "scxrs_everything"; N = 51; C = 25; F = 10; H = 46
rng = np.random.default_rng(3737); B = {}
def put(x, y, z, name, **p):
    x, y, z = int(round(x)), int(round(y)), int(round(z))
    if 0 <= x < N and 0 <= z < N and 0 <= y < H: B[(x, y, z)] = (name if ":" in name else "minecraft:"+name, tuple(sorted((k, str(v)) for k, v in p.items())))
def pick(*opts):
    names, w = zip(*opts); return names[rng.choice(len(names), p=np.array(w)/sum(w))]
WALL = lambda: pick(("polished_blackstone_bricks", 8), ("cracked_polished_blackstone_bricks", 3), ("blackstone", 2), ("deepslate_tiles", 2))
STONE = M+":scxr_stone"
R = lambda x, z: math.hypot(x-C, z-C); A = lambda x, z: math.atan2(z-C, x-C)

# foundation (tapering plug) and cleared interior
for x in range(N):
    for z in range(N):
        r = R(x, z)
        for y in range(F):
            if r <= 24.4-(F-1-y)*.9+rng.uniform(-.5, .5): put(x, y, z, STONE if y < F-1 else WALL())
        if r <= 23.5:
            for y in range(F+1, H-2):
                if r <= 23.5-max(0, y-F-20)*.6: put(x, y, z, "air")
# floor: rings and a seven-pointed star of crying obsidian
for x in range(N):
    for z in range(N):
        r = R(x, z)
        if r <= 24.2:
            put(x, F, z, "polished_blackstone" if int(r) in (6, 12, 18) else "purple_concrete" if int(r) == 13 else "deepslate_tiles" if (x+z) % 2 else WALL())
pts = [(C+math.cos(-math.pi/2+k*3*2*math.pi/7)*17.4, C+math.sin(-math.pi/2+k*3*2*math.pi/7)*17.4) for k in range(8)]
for (a, b) in zip(pts, pts[1:]):
    for t in np.linspace(0, 1, 90): put(a[0]+(b[0]-a[0])*t, F, a[1]+(b[1]-a[1])*t, "crying_obsidian" if rng.random() < .8 else "obsidian")
# altar in the middle
for x in range(N):
    for z in range(N):
        r = R(x, z)
        if r <= 4.6: put(x, F+1, z, "polished_blackstone_bricks" if r < 3.8 else "polished_blackstone_brick_slab", **({} if r < 3.8 else dict(type="bottom", waterlogged="false")))
        if r <= 2.9: put(x, F+2, z, "crying_obsidian" if r < 1.2 else "polished_blackstone" if r < 2.2 else "polished_blackstone_brick_slab", **({} if r < 2.2 else dict(type="bottom", waterlogged="false")))
for k in range(8):
    a = k*math.pi/4+math.pi/8; put(C+math.cos(a)*4.2, F+2, C+math.sin(a)*4.2, "candle" if False else "purple_candle", candles=int(rng.integers(2, 5)), lit="true", waterlogged="false")
# fourteen pillars, a rib rising from each to the broken oculus
P = 14; TOP = F+15
for k in range(P):
    a = -math.pi/2+math.pi/P+k*2*math.pi/P; px, pz = C+math.cos(a)*20.2, C+math.sin(a)*20.2; bx, bz = round(px), round(pz)
    for y in range(F+1, TOP+1):
        wide = y <= F+2 or y >= TOP-1
        for dx in range(-1, 2):
            for dz in range(-1, 2):
                if abs(dx)+abs(dz) <= (2 if wide else 1): put(bx+dx, y, bz+dz, "polished_blackstone" if wide else "polished_basalt" if dx or dz else WALL(), **(dict(axis="y") if not wide and (dx or dz) else {}))
    # inlaid crystal bands
    for dx, dz in ((1, 0), (-1, 0), (0, 1), (0, -1)): put(bx+dx, F+8, bz+dz, "amethyst_block")
    # rib
    broken = k in (3, 9)
    for t in np.linspace(0, 1, 60):
        if broken and t > .45: break
        r = 20.2-14.4*(1-math.cos(t*math.pi/2)); y = TOP+1+17*math.sin(t*math.pi/2)
        for q in (0, 1): put(C+math.cos(a)*r, y+q, C+math.sin(a)*r, "polished_blackstone_bricks" if q == 0 else "blackstone")
    # hanging soul lantern on the inside
    lx, lz = round(C+math.cos(a)*17.6), round(C+math.sin(a)*17.6); L = int(rng.integers(3, 7))
    top = TOP+3
    for y in range(top-L, top+1): put(lx, y, lz, "chain", axis="y", waterlogged="false")
    put(lx, top+1, lz, "polished_blackstone_bricks"); put(round(C+math.cos(a)*18.6), top+1, round(C+math.sin(a)*18.6), "polished_blackstone_bricks"); put(lx, top-L-1, lz, "soul_lantern", hanging="true", waterlogged="false")
    # buttress spire outside
    sx, sz = round(C+math.cos(a)*23.6), round(C+math.sin(a)*23.6)
    for y in range(F-2, F+12): put(sx, y, sz, WALL())
    for y in range(F+12, F+15): put(sx, y, sz, "polished_blackstone_brick_wall", up="true", north="none", south="none", east="none", west="none", waterlogged="false")
    put(sx, F+15, sz, "amethyst_cluster" if k % 2 else "soul_lantern", **(dict(facing="up", waterlogged="false") if k % 2 else dict(hanging="false", waterlogged="false")))
# oculus ring
for t in np.linspace(0, 2*math.pi, 120):
    if .4 < (t % (2*math.pi)) < .9: continue
    put(C+math.cos(t)*5.8, TOP+18, C+math.sin(t)*5.8, "crying_obsidian" if int(t*9) % 4 == 0 else "polished_blackstone")
# walls between pillars: tall stained-glass lancets under pointed arches; front bay is the gate, back bay holds the rose window
for i in range(2200):
    t = i/2200*2*math.pi; seg = (t+math.pi/2-math.pi/P) % (2*math.pi/P)/(2*math.pi/P); bay = int(((t+math.pi/2-math.pi/P) % (2*math.pi))/(2*math.pi/P))
    x, z = C+math.cos(t)*21.0, C+math.sin(t)*21.0; mid = abs(seg-.5)*2; arch = TOP-2-8*mid**2.2; gate = abs(t-math.pi/2) < math.pi/P; rose = abs(t-1.5*math.pi) < math.pi/P*1.0
    ruin = 6+4*math.sin(t*5+1)+2.5*math.sin(t*13)
    for y in range(F+1, TOP+1):
        key = (int(round(x)), y, int(round(z)))
        if key in B and B[key][0] != "minecraft:air": continue
        if gate and y < arch-1: continue
        if mid > .72 or y >= arch: put(x, y, z, WALL())
        elif y <= F+2: put(x, y, z, WALL())
        elif bay % 4 == 2 and y > F+ruin: continue
        elif rng.random() < .94: put(x, y, z, ("purple_stained_glass", "magenta_stained_glass", "black_stained_glass")[(y//3+int(seg*5)) % 3])
# rose window: a black hole in glass on the north wall
for dx in range(-6, 7):
    for dy in range(-6, 7):
        r = math.hypot(dx, dy)
        if r <= 6.3:
            z = C-math.sqrt(max(0, 21.0**2-dx*dx)); y = F+9+dy
            put(C+dx, y, z, "obsidian" if r < 2.6 else "orange_stained_glass" if r < 3.7 else "magenta_stained_glass" if r < 4.8 else "purple_stained_glass" if r < 5.6 else "polished_blackstone")
            put(C+dx, y, z-1, "obsidian" if r < 2.6 else "shroomlight" if r < 4.6 and rng.random() < .6 else "polished_blackstone_bricks")
# gate stairs down to the ground
for dx in range(-3, 4):
    for k in range(5):
        z = C+22+k
        for y in range(0, F-k+1): put(C+dx, y, z, "polished_blackstone_bricks")
        put(C+dx, F-k, z, "polished_blackstone_brick_stairs", facing="north", half="bottom", shape="straight", waterlogged="false")
        for y in range(F-k+1, F+9): put(C+dx, y, z, "air")
# rubble, cobwebs, chests with supplies
for _ in range(26):
    a, r = rng.uniform(0, 2*math.pi), rng.uniform(16, 19.3); x, z = round(C+math.cos(a)*r), round(C+math.sin(a)*r)
    if B.get((x, F+1, z), ("minecraft:air",))[0] == "minecraft:air" and abs(a-math.pi/2) > .35: put(x, F+1, z, pick(("blackstone_slab", 2), ("cracked_polished_blackstone_bricks", 2), ("cobweb", 1)), **{})
CH = {}
for s in (-1, 1):
    x, z = C+s*8, C-17; put(x, F+1, z, "chest", facing="south", type="single", waterlogged="false"); CH[(x, F+1, z)] = 1

def fix(name, p):
    if name.endswith("_slab") and not p: return (("type", "bottom"), ("waterlogged", "false"))
    if name.endswith("leaves"): return p
    return p
pal, idx, blocks = [], {}, []
for pos, (name, p) in sorted(B.items(), key=lambda kv: (kv[0][1], kv[0][2], kv[0][0])):
    p = fix(name, p); k = (name, p)
    if k not in idx:
        idx[k] = len(pal); e = {"Name": String(name)}
        if p: e["Properties"] = Compound({a: String(b) for a, b in p})
        pal.append(Compound(e))
    b = {"pos": List[Int]([Int(v) for v in pos]), "state": Int(idx[k])}
    if pos in CH: b["nbt"] = Compound({"id": String("minecraft:chest"), "LootTable": String(M+":chests/sin_cathedral")})
    blocks.append(Compound(b))
ent = Compound({"pos": List[Double]([Double(C+.5), Double(F+3), Double(C+.5)]), "blockPos": List[Int]([Int(C), Int(F+3), Int(C)]),
                "nbt": Compound({"id": String(M+":lord_scxr"), "PersistenceRequired": Byte(1), "Rotation": List[nbtlib.Float]([nbtlib.Float(0), nbtlib.Float(0)])})})
os.makedirs(D+"/structures", exist_ok=True)
nbtlib.File({"DataVersion": Int(3465), "size": List[Int]([Int(N), Int(H), Int(N)]), "palette": List[Compound](pal), "blocks": List[Compound](blocks), "entities": List[Compound]([ent])}).save(D+"/structures/sin_cathedral.nbt", gzipped=True)

def wj(p, o): p = D+"/"+p; os.makedirs(os.path.dirname(p), exist_ok=True); json.dump(o, open(p, "w"), indent=2)
wj("worldgen/template_pool/sin_cathedral.json", {"fallback": "minecraft:empty", "elements": [{"weight": 1, "element": {"element_type": "minecraft:single_pool_element", "location": M+":sin_cathedral", "processors": "minecraft:empty", "projection": "rigid"}}]})
wj("worldgen/structure/sin_cathedral.json", {"type": "minecraft:jigsaw", "biomes": [M+":"+b for b in ("neon_plains", "storm_forest", "volt_desert")], "step": "surface_structures",
    "spawn_overrides": {"monster": {"bounding_box": "full", "spawns": []}}, "terrain_adaptation": "none", "start_pool": M+":sin_cathedral", "size": 1, "start_height": {"absolute": -(F-1)},
    "project_start_to_heightmap": "WORLD_SURFACE_WG", "max_distance_from_center": 80, "use_expansion_hack": False})
wj("worldgen/structure_set/sin_cathedral.json", {"structures": [{"structure": M+":sin_cathedral", "weight": 1}], "placement": {"type": "minecraft:random_spread", "spacing": 20, "separation": 8, "salt": 373737037}})
it = lambda n, w, a=1, b=1: {"type": "minecraft:item", "name": n, "weight": w, "functions": [{"function": "minecraft:set_count", "count": {"type": "minecraft:uniform", "min": a, "max": b}}]}
wj("loot_tables/chests/sin_cathedral.json", {"type": "minecraft:chest", "pools": [
    {"rolls": 1, "entries": [it("minecraft:totem_of_undying", 1)]},
    {"rolls": {"type": "minecraft:uniform", "min": 4, "max": 7}, "entries": [it("minecraft:golden_apple", 10, 2, 5), it("minecraft:enchanted_golden_apple", 2), it("minecraft:ender_pearl", 8, 3, 8), it(M+":scxrite_ingot", 10, 3, 8), it(M+":shockite_crystal", 8, 3, 8), it(M+":scxrity_gem", 3, 1, 2), it("minecraft:experience_bottle", 6, 6, 16)]}]})
print(len(blocks), "blocks", len(pal), "states")

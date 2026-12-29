"""Realm ores: gem overlays drawn on top of the real surrounding block (Scxr Stone or deepslate), plus all their data.
Vanilla worldgen numbers were read from the 1.20.1 data pack so the realm keeps the same amount of ore."""
import json, math, os
import numpy as np
from PIL import Image
from gen_boss_textures import ROOT, T, hexc
from gen_boss_models import wj, DATA
M = "scxrs_everything"; D = f"{DATA}/{M}"; N, F = 32, 16; INK = hexc("07040d")
BLOB = ["..xxxx..", ".xxxxxx.", "xxxxxxxx", "xxxxxxxx", ".xxxxxxx", "..xxxx.."]; BLOB2 = [".xxx..", "xxxxx.", "xxxxxx", ".xxxxx", "..xxx."]; SMALL = [".xx.", "xxxx", "xxxx", ".xx."]
LUMP = ["...xxx..", ".xxxxxx.", "xxxxxxxx", ".xxxxxxx", ".xxxxxx.", "..xxx..."]; FLECK = ["xx..", "xxxx", ".xxx", "..x."]; DUST = ["xxx", "xxx", "xxx"]; DOT = ["xx", "xx"]
GEM = ["..xxxx..", ".xxxxxx.", "xxxxxxxx", "xxxxxxxx", ".xxxxxx.", "..xxxx..", "...xx..."]; GEM2 = [".xxxx.", "xxxxxx", "xxxxxx", ".xxxx.", "..xx.."]
SETS = {  # stamps (shape, x, y), then dark / mid / light / shine
 "coal": ([(LUMP, 3, 3), (BLOB2, 20, 2), (LUMP, 18, 13), (BLOB2, 4, 17), (SMALL, 13, 24), (BLOB2, 24, 24), (SMALL, 13, 10)], ("121219", "2c2c38", "5d5d70", "a9a9c0")),
 "iron": ([(BLOB, 3, 4), (BLOB2, 21, 3), (BLOB, 17, 14), (SMALL, 5, 17), (BLOB2, 7, 24), (SMALL, 25, 25)], ("7d553f", "c08f72", "e6bfa4", "fff1e4")),
 "copper": ([(BLOB2, 4, 3), (BLOB, 18, 4), (SMALL, 11, 13), (BLOB, 2, 18), (BLOB2, 20, 17), (SMALL, 15, 26)], ("7a3418", "d0693a", "f59d6b", "ffdcc0")),
 "gold": ([(BLOB2, 3, 5), (SMALL, 14, 2), (BLOB, 20, 8), (BLOB, 6, 15), (SMALL, 21, 20), (BLOB2, 12, 25)], ("9a5a08", "e8a818", "ffe04a", "fffbc8")),
 "redstone": ([(DUST, 4, 4), (DOT, 10, 7), (DUST, 21, 3), (DOT, 27, 8), (DUST, 14, 13), (DOT, 5, 14), (DUST, 24, 17), (DOT, 19, 20), (DUST, 6, 23), (DOT, 13, 25), (DUST, 23, 26), (DOT, 11, 2)], ("6d0208", "d80e18", "ff4a4a", "ffc8c0")),
 "lapis": ([(FLECK, 4, 3), (FLECK, 14, 6), (DOT, 10, 11), (FLECK, 24, 4), (FLECK, 5, 17), (FLECK, 18, 16), (DOT, 27, 14), (FLECK, 11, 24), (FLECK, 24, 23), (DOT, 4, 27)], ("132a73", "2653c9", "5d8bf2", "d3e2ff")),
 "diamond": ([(GEM2, 4, 3), (GEM, 18, 4), (GEM, 5, 15), (GEM2, 22, 17), (GEM2, 14, 25)], ("0f7f86", "45d6d2", "a4fbf2", "ffffff"))}

def overlay(kind):
    stamps, pal = SETS[kind]; c = [np.array(hexc(p), float) for p in pal]; img = np.zeros((N, N, 4)); rng = np.random.default_rng(len(kind))
    for shape, X, Y in stamps:
        h, w = len(shape), max(map(len, shape))
        for j, row in enumerate(shape):
            for i, ch in enumerate(row):
                if ch != "x": continue
                k = (i/(w-1)+j/(h-1))/2; col = c[2] if k < .36 else c[1] if k < .68 else c[0]
                if kind == "diamond": col = c[3] if (i-j) in (1, 2) and j < h-2 else c[2] if i < w/2 else c[1] if j < h/2 else c[0]      # cut facets
                if kind == "copper" and rng.random() < .16: col = np.array(hexc("4fb39a"), float)                                            # a little patina
                if kind == "coal" and (i*3+j*5) % 7 == 0: col = c[2]
                img[(Y+j) % N, (X+i) % N] = (*np.clip(col+rng.normal(0, 5), 0, 255), 255)
        img[(Y+1) % N, (X+1+(w > 4)) % N] = (*c[3], 255)
    return outline(img), c[3]
def outline(img):
    a = img[..., 3] > 0; o = np.zeros_like(a)
    for dy, dx in ((0, 1), (1, 0), (0, -1), (-1, 0)): o |= np.roll(a, (dy, dx), (0, 1))
    r = img.copy(); r[o & ~a] = (*INK, 255); return r
def write(frames, name):
    Image.fromarray(np.concatenate(frames).clip(0, 255).astype(np.uint8), "RGBA").save(f"{T}block/{name}.png"); wj(f"{T}block/{name}.png.mcmeta", {"animation": {"frametime": 4, "interpolate": True}})
def textures():
    Y, X = np.mgrid[0:N, 0:N]
    for kind in SETS:
        img, shine = overlay(kind); solid = (img[..., 3] > 0) & (img[..., :3].sum(-1) > 60); fr = []
        for f in range(F):
            a = img.copy(); band = np.exp(-(((X+Y-f*6) % 96-10)/3.0)**2)*.6*solid
            if kind == "redstone": band = solid*(.10+.22*(.5+.5*math.sin(f/F*2*math.pi)))
            a[..., :3] = a[..., :3]*(1-band[..., None])+shine*band[..., None]; fr.append(a)
        write(fr, "ore_overlay_"+kind)
    # the mod's own three ores: lift the crystals off their old background, frame by frame
    for ore, test in (("scxrite", lambda r, g, b: g > r+14), ("shockite", lambda r, g, b: (r > b+8)), ("scxrity", lambda r, g, b: r > b*.98+4)):
        src = f"{T}block/"+{"scxrite": "scxrite_ore", "shockite": "shockite_ore", "scxrity": "scxrity_oreity"}[ore]+".png"
        if not os.path.exists(src): continue        # already converted
        s = np.asarray(Image.open(src).convert("RGBA")).astype(float); fr = []
        for f in range(F):
            p = s[f*N:(f+1)*N]; r, g, b = p[..., 0], p[..., 1], p[..., 2]; m = (test(r, g, b) & (r+g+b > 90)) | (r+g+b > 520)
            if ore == "scxrity": m |= (r > 120) & (r > g+50) & (r+g+b > 260)
            n = sum(np.roll(m, d, (0, 1)).astype(int) for d in ((0, 1), (1, 0), (0, -1), (-1, 0))); m = (m & (n > 0)) | (n >= 3)
            a = np.zeros((N, N, 4)); a[m] = np.dstack([p[..., :3], np.full((N, N), 255.)])[m]; fr.append(outline(a))
        write(fr, "ore_overlay_"+ore); os.remove(src); os.remove(src+".mcmeta")
    for ext in ("", ".mcmeta"):
        p = f"{T}block/deepslate_scxrite_ore.png{ext}"; os.path.exists(p) and os.remove(p)

def cube(tex, cull=True): return {"from": [0, 0, 0], "to": [16, 16, 16], "faces": {f: {"uv": [0, 0, 16, 16], "texture": tex(f), "cullface": f} for f in ("down", "up", "north", "south", "west", "east")}}
STONE_ORES = {**{f"scxr_{k}_ore": k for k in SETS}, "scxrite_ore": "scxrite", "shockite_ore": "shockite", "scxrity_oreity": "scxrity"}
DEEP_ORES = {"deepslate_scxrite_ore": "scxrite", "deepslate_shockite_ore": "shockite", "deepslate_scxrity_oreity": "scxrity"}
def models():
    el = [cube(lambda f: "#end" if f in ("up", "down") else "#side"), cube(lambda f: "#overlay")]
    wj(f"{ROOT}/models/block/layered_ore.json", {"parent": "minecraft:block/block", "render_type": "minecraft:cutout", "textures": {"particle": "#side"}, "elements": el})
    for ores, side, end in ((STONE_ORES, M+":block/scxr_stone", M+":block/scxr_stone"), (DEEP_ORES, "minecraft:block/deepslate", "minecraft:block/deepslate_top")):
        for n, k in ores.items():
            wj(f"{ROOT}/models/block/{n}.json", {"parent": M+":block/layered_ore", "textures": {"side": side, "end": end, "overlay": f"{M}:block/ore_overlay_{k}"}})
            wj(f"{ROOT}/models/item/{n}.json", {"parent": f"{M}:block/{n}"}); wj(f"{ROOT}/blockstates/{n}.json", {"variants": {"": {"model": f"{M}:block/{n}"}}})
    p = ROOT+"/lang/en_us.json"; L = json.load(open(p, encoding="utf8"))
    L.update({f"block.{M}.scxr_{k}_ore": f"Scxr {'Lapis Lazuli' if k == 'lapis' else k.title()} Ore" for k in SETS}); L[f"block.{M}.deepslate_shockite_ore"] = "Deepslate Shockite Ore"; L[f"block.{M}.deepslate_scxrity_oreity"] = "Deepslate "+L[f"block.{M}.scxrity_oreity"]
    json.dump(L, open(p, "w", encoding="utf8"), indent=2, ensure_ascii=False)

def data(van):
    vj = lambda p: json.load(open(f"{van}/data/minecraft/{p}.json"))
    # drops, smelting: vanilla's own files with the block swapped
    for k in SETS:
        s = json.dumps(vj(f"loot_tables/blocks/{k}_ore")).replace(f'"minecraft:{k}_ore"', f'"{M}:scxr_{k}_ore"'); j = json.loads(s); j.pop("random_sequence", None); wj(f"{D}/loot_tables/blocks/scxr_{k}_ore.json", j)
        out = {"coal": "coal", "iron": "iron_ingot", "copper": "copper_ingot", "gold": "gold_ingot", "redstone": "redstone", "lapis": "lapis_lazuli", "diamond": "diamond"}[k]
        for way in ("smelting", "blasting"):
            j = vj(f"recipes/{out}_from_{way}_{k}_ore"); j["ingredient"] = {"item": f"{M}:scxr_{k}_ore"}; wj(f"{D}/recipes/{out}_from_{way}_scxr_{k}_ore.json", j)
    for n in ("shockite_ore", "scxrity_oreity"):
        s = open(f"{D}/loot_tables/blocks/{n}.json").read().replace(f'"{M}:{n}"', f'"{M}:deepslate_{n}"'); open(f"{D}/loot_tables/blocks/deepslate_{n}.json", "w").write(s)
    def tag(path, vals):
        p = f"{DATA}/{path}.json"; j = json.load(open(p)) if os.path.exists(p) else {"replace": False, "values": []}
        j["values"] += [v for v in vals if v not in j["values"]]; wj(p, j)
    new = [f"{M}:scxr_{k}_ore" for k in SETS]; deep = [f"{M}:deepslate_shockite_ore", f"{M}:deepslate_scxrity_oreity"]; allores = [f"{M}:{n}" for n in (*STONE_ORES, *DEEP_ORES)]
    tag("minecraft/tags/blocks/mineable/pickaxe", new+deep); tag("minecraft/tags/blocks/needs_stone_tool", [f"{M}:scxr_{k}_ore" for k in ("iron", "copper", "lapis")])
    tag("minecraft/tags/blocks/needs_iron_tool", [f"{M}:scxr_{k}_ore" for k in ("gold", "redstone", "diamond")]+deep[:1]); tag(f"{M}/tags/blocks/needs_scxrite_tool", deep[1:])
    for kind in ("blocks", "items"):
        tag(f"forge/tags/{kind}/ores", allores)
        for k in SETS: tag(f"minecraft/tags/{kind}/{k}_ores", [f"{M}:scxr_{k}_ore"]); tag(f"forge/tags/{kind}/ores/{k}", [f"{M}:scxr_{k}_ore"])
    # worldgen: same sizes, counts and heights as vanilla
    stone = {"predicate_type": "minecraft:block_match", "block": M+":scxr_stone"}
    for placed in ("coal_upper", "iron_upper", "iron_middle", "gold", "redstone", "diamond", "lapis", "copper"):
        k = placed.split("_")[0]; pl = vj(f"worldgen/placed_feature/ore_{placed}"); cf = vj("worldgen/configured_feature/"+pl["feature"].split(":")[1])
        cf["config"]["targets"].insert(0, {"target": stone, "state": {"Name": f"{M}:scxr_{k}_ore", **({"Properties": {"lit": "false"}} if k == "redstone" else {})}})
        wj(f"{D}/worldgen/configured_feature/realm_ore_{k}.json", cf); pl["feature"] = f"{M}:realm_ore_{k}"; wj(f"{D}/worldgen/placed_feature/realm_ore_{placed}.json", pl)
        for b in ("neon_plains", "storm_forest", "volt_desert"):
            p = f"{D}/worldgen/biome/{b}.json"; j = json.load(open(p)); j["features"][6] = [f"{M}:realm_ore_{placed}" if x == f"minecraft:ore_{placed}" else x for x in j["features"][6]]; json.dump(j, open(p, "w"), indent=2)
    for f, n in (("ore_shockite", "shockite_ore"), ("ore_scxrity_oreity", "scxrity_oreity")):
        p = f"{D}/worldgen/configured_feature/{f}.json"; j = json.load(open(p)); j["config"]["targets"][1]["state"]["Name"] = f"{M}:deepslate_{n}"; wj(p, j)

if __name__ == "__main__":
    import sys
    textures(); models(); len(sys.argv) > 1 and data(sys.argv[1]); print("ores done")

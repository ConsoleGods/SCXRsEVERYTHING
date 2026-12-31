"""Void Bubbler: glass water pipe model (idle + lit), textures, recipe and text."""
import json, math
import numpy as np
from PIL import Image
from gen_boss_textures import ROOT, T, hexc
from gen_boss_models import wj, DATA
M = "scxrs_everything"; N, F = 32, 16; Y, X = np.mgrid[0:N, 0:N]; P = T+"item/bubbler/"
import os; os.makedirs(P, exist_ok=True)
def out(fr, name, ft=2):
    Image.fromarray(np.concatenate(fr).clip(0, 255).astype(np.uint8), "RGBA").save(P+name+".png")
    if len(fr) > 1: json.dump({"animation": {"frametime": ft}}, open(P+name+".png.mcmeta", "w"))
def tex():
    def glass(edge, vertical):
        a = np.zeros((N, N, 4)); a[...] = (205, 222, 235, 58)
        dx = np.minimum(X, N-1-X); dy = np.minimum(Y, N-1-Y); d = dx if vertical else np.minimum(dx, dy)
        a[d < edge] = (232, 242, 250, 190); a[d < max(1, edge//3)] = (255, 255, 255, 225)
        if not vertical: a[(abs(X+Y-22) < 2) & (d >= edge)] = (255, 255, 255, 130); a[(abs(X+Y-28) < 1) & (d >= edge)] = (255, 255, 255, 110)
        else: a[(abs(X-12) < 2)] = (255, 255, 255, 140)
        return a
    out([glass(3, False)], "glass"); out([glass(7, True)], "neck")
    rng = np.random.default_rng(9); bub = [(rng.integers(3, 29), rng.integers(0, N), rng.integers(1, 3), rng.integers(1, 3)) for _ in range(14)]
    def water(boil):
        fr = []
        for f in range(F):
            k = .5+.5*np.sin(X*.45+math.sin(f/F*2*math.pi)*1.2+np.sin(Y*.4+f/F*2*math.pi)); a = np.zeros((N, N, 4)); c0, c1 = np.array(hexc("2446b4")), np.array(hexc("5f8df5")); a[..., :3] = c0+(c1-c0)*k[..., None]; a[..., 3] = 205
            a[:2] = (190, 214, 255, 230)
            for bx, by, r, sp in bub if boil else bub[:3]:
                yy = (by-f*sp*2) % N; m = (np.abs(X-bx) <= r) & (np.abs(Y-yy) <= r); a[m] = (214, 232, 255, 235)
            fr.append(a)
        return fr
    out(water(False), "water", 4); out(water(True), "water_lit", 2)
    k = np.sin((X+.5)/N*math.pi); s = np.zeros((N, N, 4)); s[..., :3] = np.array(hexc("1c1e26"))+(np.array(hexc("6b7080"))-np.array(hexc("1c1e26")))*(k**1.5)[..., None]; s[..., 3] = 255; s[(Y % 11) == 0, :3] *= .6; out([s], "steel")
    def ember(lit):
        fr = []
        for f in range(F if lit else 1):
            n = .5+.5*np.sin(X*1.1+np.sin(Y*.9+f/F*2*math.pi)*2)*np.sin(Y*1.2-f/F*4*math.pi); a = np.zeros((N, N, 4)); a[..., 3] = 255
            c = [hexc(q) for q in (("7a1500", "ff7a18", "ffe27a") if lit else ("1d1408", "5c4210", "c08a2a"))]; c = [np.array(q, float) for q in c]
            v = n[..., None]; a[..., :3] = np.where(v < .55, c[0]+(c[1]-c[0])*(v/.55), c[1]+(c[2]-c[1])*((v-.55)/.45)); fr.append(a)
        return fr
    out(ember(False), "ember"); out(ember(True), "ember_lit", 2)
def el(a, b, tex, faces="nsewud", rot=None, glow=False):
    n = dict(n="north", s="south", e="east", w="west", u="up", d="down")
    e = {"from": a, "to": b, "shade": not glow, "faces": {n[c]: {"uv": [0, 0, 16, 16], "texture": "#"+tex} for c in faces}}
    if rot: e["rotation"] = rot
    if glow: e["forge_data"] = {"block_light": 15, "sky_light": 15}
    return e
def model():
    r = {"origin": [8, 5, 5], "axis": "x", "angle": -45}          # stem leans out over the front
    def elements(lit):
        # inside to outside, so the see-through layers blend in the right order
        E = [el([4.6, -3.4, 4.6], [11.4, 1.6, 11.4], "water", glow=lit),
             el([7.3, 1.5, 4.4], [8.7, 8.4, 5.8], "steel", rot=r), el([6.6, 8.2, 3.7], [9.4, 10.6, 6.5], "steel", rot=r), el([6.3, 10.2, 3.4], [9.7, 11.2, 6.8], "steel", rot=r), el([6.9, 11.0, 4.0], [9.1, 11.35, 6.2], "ember", rot=r, glow=lit),
             el([6.9, 1.0, 4.0], [9.1, 4.2, 6.2], "neck", "nsew", rot=r),
             el([4, -4, 4], [12, 4, 12], "glass"), el([6.3, 4, 7.9], [9.7, 20.4, 11.3], "neck", "nsew"), el([5.8, 20.2, 7.4], [10.2, 21.4, 11.8], "glass"), el([5.7, 4, 7.3], [10.3, 5, 11.9], "glass", "nsewu")]
        return E
    D = {"thirdperson_righthand": {"rotation": [0, 0, 0], "translation": [0, 1.5, 1], "scale": [.62]*3}, "thirdperson_lefthand": {"rotation": [0, 0, 0], "translation": [0, 1.5, 1], "scale": [.62]*3},
         "firstperson_righthand": {"rotation": [0, 25, 0], "translation": [-1.5, 5.2, -1], "scale": [.36]*3}, "firstperson_lefthand": {"rotation": [0, -25, 0], "translation": [-1.5, 5.2, -1], "scale": [.36]*3},
         "gui": {"rotation": [18, 150, 0], "translation": [0, -.4, 0], "scale": [.66]*3}, "ground": {"translation": [0, 3, 0], "scale": [.45]*3}, "fixed": {"rotation": [0, 0, 0], "translation": [0, -.5, 0], "scale": [.62]*3}}
    for lit in (False, True):
        s = "_lit" if lit else ""; B = M+":item/bubbler/"
        m = {"gui_light": "front", "render_type": "minecraft:translucent", "textures": {"glass": B+"glass", "neck": B+"neck", "steel": B+"steel", "water": B+"water"+s, "ember": B+"ember"+s, "particle": B+"glass"}, "elements": elements(lit), "display": dict(D)}
        # lit = being smoked: in third person the mouthpiece sits on the player's mouth
        if lit: m["display"].update({f"thirdperson_{h}hand": {"rotation": [46.61, -23.35, 19.39], "translation": [.05, -3.04, -1.95], "scale": [.62]*3} for h in ("right", "left")})
        if not lit: m["overrides"] = [{"predicate": {M+":lit": 1}, "model": M+":item/void_bubbler_lit"}]
        wj(f"{ROOT}/models/item/void_bubbler{s}.json", m)
def data():
    i = lambda n: {"item": n}
    wj(f"{DATA}/{M}/recipes/void_bubbler.json", {"type": "minecraft:crafting_shaped", "category": "equipment", "pattern": [" G ", "GWI", "GGG"], "key": {"G": i("minecraft:glass"), "W": i("minecraft:water_bucket"), "I": i("minecraft:iron_ingot")}, "result": {"item": M+":void_bubbler", "count": 1}})
    p = ROOT+"/lang/en_us.json"; L = json.load(open(p, encoding="utf8")); t = f"tooltip.{M}.void_bubbler."
    L.update({f"item.{M}.void_bubbler": "Void Bubbler", t+"1": "Hold right-click to puff. Put the fuel in your other hand to pick it", t+"2": "Shockite Crystal: high jumps, slow falling, night vision, healing", t+"3": "and the smoke slows and weakens mobs in front of you", t+"4": "Uselessness Essence: nothing hurts you, you hurt nothing, mobs forget you", t+"5": "More than 3 puffs a minute makes you cough",
        f"message.{M}.void_bubbler.empty": "You need a Shockite Crystal or Uselessness Essence to burn", f"message.{M}.void_bubbler.useless": "You feel completely useless.", f"message.{M}.void_bubbler.cough": "*cough cough* Too much void smoke"})
    json.dump(L, open(p, "w", encoding="utf8"), indent=2, ensure_ascii=False)
if __name__ == "__main__": tex(); model(); data(); print("bubbler done")

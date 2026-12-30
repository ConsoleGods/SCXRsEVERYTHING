"""1.5.0: Lord Scxr's last two stages. Awakened skin, flame aura, energy, shadow wolf, Blood Bubbler, text."""
import json, math, os
import numpy as np
from PIL import Image
from gen_boss_textures import Tex, faces, lerp, hexc, save, ROOT, T, S
from gen_boss_models import wj
from gen_bubbler import el
M = "scxrs_everything"; rng = np.random.default_rng(1337)
def load(p): return np.asarray(Image.open(T+p+".png").convert("RGBA")).astype(float).copy()
def crack(a, g, box, n, length, col=(255, 40, 70)):
    X0, Y0, W, H = [int(k*S) for k in box]
    for _ in range(n):
        x, y, d = rng.uniform(0, W), rng.uniform(0, H), rng.uniform(0, 6.28)
        for k in range(length):
            d += rng.normal(0, .55); x += math.cos(d); y += math.sin(d); X, Y = int(x), int(y)
            if not (0 <= X < W and 0 <= Y < H) or a[Y0+Y, X0+X, 3] < 10: continue
            f = 1-.6*k/length; a[Y0+Y, X0+X, :3] = (90, 6, 16); g[Y0+Y, X0+X, :3] = np.maximum(g[Y0+Y, X0+X, :3], [c*f for c in col])
def awakened():
    a, g = load("entity/lord_scxr"), load("entity/lord_scxr_glow")
    for (x, y, w, h) in ((32, 0, 32, 16), (64, 0, 12, 6), (78, 0, 4, 4)):          # hair burns out to white
        p = a[y*S:(y+h)*S, x*S:(x+w)*S]; l = np.clip(p[..., :3].mean(-1)/62, 0, 1)[..., None]; c0, c1 = np.array(hexc("6a5f70")), np.array(hexc("fffafc")); p[..., :3] = c0+(c1-c0)*l**.8
        q = g[y*S:(y+h)*S, x*S:(x+w)*S]; q[..., :3] = np.where(p[..., 3:] > 0, l*np.array([70, 22, 30]), 0)
    X, Y = 32, 32
    for (x0, y0, w) in ((5, 15, 8), (18, 14, 9)):                                   # eyes: only light left
        for j in (1, 2):
            for i in range(1, w-1): a[Y+y0+j, X+x0+i, :3] = (255, 235, 238); g[Y+y0+j, X+x0+i, :3] = (255, 90, 110) if i in (1, w-2) else (255, 235, 238)
        for k in range(1, 9): g[Y+y0+2+k, X+x0+w//2+(k//3), :3] = (230*(1-k/10), 20, 40); a[Y+y0+2+k, X+x0+w//2+(k//3), :3] = (110, 6, 18)     # burning tear
    crack(a, g, (8, 8, 8, 8), 5, 26); crack(a, g, (0, 8, 8, 8), 3, 22); crack(a, g, (16, 8, 8, 8), 3, 22)
    for b in ((24, 16, 24, 16), (24, 16, 24, 16), (80, 16, 16, 16), (64, 16, 16, 16), (96, 16, 16, 16), (52, 34, 21, 15), (36, 34, 9, 11), (0, 40, 22, 7)): crack(a, g, b, 9, 34)
    for b in ((0, 76, 32, 20), (40, 76, 40, 24)): crack(a, g, b, 26, 40)
    r = g[..., :3]; m = (r[..., 2] > r[..., 0]*.9) & (r.sum(-1) > 60); r[m] = r[m][:, [2, 1, 0]]*[1.1, .5, .5]                                 # violet lights turn red
    g[..., 3] = 255; save(Image.fromarray(a.clip(0, 255).astype(np.uint8), "RGBA"), "entity/lord_scxr_awakened"); save(Image.fromarray(g.clip(0, 255).astype(np.uint8), "RGBA"), "entity/lord_scxr_awakened_glow")
def noise(w, h, cx, cy, seed):            # smooth value noise that tiles
    r = np.random.default_rng(seed).random((cy, cx)); y, x = np.mgrid[0:h, 0:w]; u, v = x/w*cx, y/h*cy; i, j = u.astype(int), v.astype(int); fu, fv = u-i, v-j; fu = fu*fu*(3-2*fu); fv = fv*fv*(3-2*fv)
    q = lambda a, b: r[b % cy, a % cx]; return (q(i, j)*(1-fu)+q(i+1, j)*fu)*(1-fv)+(q(i, j+1)*(1-fu)+q(i+1, j+1)*fu)*fv
def energy():
    n = sum(noise(64, 64, 4*2**k, 4*2**k, k)/2**k for k in range(3)); v = np.clip(1-np.abs(n/1.75-.5)*9, 0, 1)**1.5
    save(Image.fromarray(np.dstack([v*255]*3+[np.full((64, 64), 255.)]).astype(np.uint8), "RGBA"), "entity/sin_energy")
def aura():
    W, H, F = 48, 80, 16; big = [noise(W, H, 5, 5, 1), noise(W, H, 9, 10, 2), noise(W, H, 16, 20, 3)]; out = []
    Y, X = np.mgrid[0:H, 0:W]; x = (X+.5)/W*2-1; up = 1-(Y+.5)/H
    for f in range(F):
        n = sum(np.roll(b, -int(round(f*H/F*m)) % H, 0)*w for b, m, w in ((big[0], 1, .5), (big[1], 1, .32), (big[2], 2, .18)))
        sway = .10*np.sin(up*6-f/F*2*math.pi)*up; width = .80*(1-up**1.35)+.10; edge = 1-np.abs(x-sway)/width; v = edge*1.15+(n-.5)*(1.1+1.5*up)-up*.28; tongues = np.clip(v*2.3, 0, 1); hot = np.clip(v*2.3-1.0, 0, 1.4)/1.4
        rgb = np.dstack([tongues*(170+85*hot), tongues*(10+95*hot**2), tongues*(24+70*hot**2)]); rgb = np.floor(rgb/18)*18; rgb *= np.clip((1-np.abs(x))*9, 0, 1)[..., None]*np.clip((1-up)*6, 0, 1)[..., None]*np.clip(up*7, .15, 1)[..., None]
        out.append(rgb)
    s = np.concatenate(out); save(Image.fromarray(np.dstack([s, np.full(s.shape[:2], 255.)]).clip(0, 255).astype(np.uint8), "RGBA").resize((W*2, H*F*2), 0), "entity/sin_aura")
def wolf():
    t = Tex(64, 64); fur = lambda u, v: lerp(hexc("050308"), hexc("2b2233"), max(0, math.sin(u*47+math.sin(v*13)*2)*math.sin(v*23+u*5))**2)
    t.fill(0, 0, 64, 64, fur, 4)
    f = faces(22, 16, 6, 5.4, 5)["front"]; X, Y = int(f[0]*S), int(f[1]*S)
    for ex, d in ((3, 1), (15, -1)):                    # slanted burning eyes
        for i in range(6):
            for j in range(3):
                yy = Y+8+j+(i//2 if d > 0 else (5-i)//2)-1; c = (255, 230, 220) if j == 1 and 1 < i < 4 else (255, 36, 60); t.px(X+ex+i, yy, c); t.gl(X+ex+i, yy, c)
    t.fill(44, 24, 6, 2, lambda u, v: None, 0); t.a[24*S:26*S, 44*S:52*S] = 0          # teeth: transparent card with fangs
    for i in range(0, 26):
        h = 5 if i % 6 in (0, 1) else 3 if i % 3 == 0 else 0
        for j in range(h): t.px(44*S+i, 24*S+j, hexc("f1e6e2"))
    t.fill(44, 28, 15, 6, lambda u, v: lerp(hexc("0a0408"), hexc("3a0a14"), v), 3); t.fill(8, 28, 7, 8, lambda u, v: lerp(hexc("6d0c22"), hexc("08040a"), min(1, v*1.4)), 5)
    for y in range(28*S, 36*S):
        for x in range(8*S, 15*S): k = max(0, 1-(y-28*S)/9); t.gl(x, y, (170*k, 14*k, 34*k))
    t.fill(0, 50, 14, 6, lambda u, v: lerp(hexc("0a0709"), hexc("d8cfd2"), .8*(int(u*28) % 4 == 0 and v > .6)), 3)
    g = np.dstack([t.g, np.full(t.g.shape[:2], 255.)]); crack(t.a, g, (0, 0, 30, 16), 10, 26); crack(t.a, g, (30, 0, 26, 14), 7, 24); crack(t.a, g, (0, 16, 22, 12), 5, 18); crack(t.a, g, (18, 28, 20, 20), 6, 20)
    save(t.image(), "entity/shadow_wolf"); save(Image.fromarray(g.clip(0, 255).astype(np.uint8), "RGBA"), "entity/shadow_wolf_glow")
def bubbler():
    N, F = 32, 16; Y, X = np.mgrid[0:N, 0:N]; P = T+"item/bubbler/"
    def out(fr, name, ft=2):
        Image.fromarray(np.concatenate(fr).clip(0, 255).astype(np.uint8), "RGBA").save(P+name+".png"); len(fr) > 1 and json.dump({"animation": {"frametime": ft}}, open(P+name+".png.mcmeta", "w"))
    d = np.minimum(np.minimum(X, N-1-X), np.minimum(Y, N-1-Y)); g = np.zeros((N, N, 4)); g[...] = (70, 8, 18, 70); g[d < 4] = (28, 14, 30, 245); g[d < 1] = (110, 88, 128, 255); g[(abs(X+Y-22) < 2) & (d >= 4)] = (255, 150, 165, 120)
    for c in ((2, 2), (29, 2), (2, 29), (29, 29)): g[(abs(X-c[0]) < 2) & (abs(Y-c[1]) < 2)] = (224, 27, 60, 255)
    out([g], "blood_glass")
    n = np.zeros((N, N, 4)); dx = np.minimum(X, N-1-X); n[...] = (90, 10, 22, 84); n[dx < 7] = (30, 15, 33, 240); n[dx < 2] = (112, 90, 130, 255); n[(abs(X-13) < 2)] = (255, 150, 165, 130); n[(Y % 11) < 2] = (60, 44, 72, 255); out([n], "blood_neck")
    r = np.random.default_rng(4); bub = [(r.integers(3, 29), r.integers(0, N), r.integers(1, 3), r.integers(1, 3)) for _ in range(15)]
    for lit in (False, True):
        fr = []
        for f in range(F):
            k = .5+.5*np.sin(X*.4+math.sin(f/F*6.283)*1.4+np.sin(Y*.42-f/F*6.283)*1.3); a = np.zeros((N, N, 4)); c0, c1 = np.array(hexc("4a000c")), np.array(hexc("e0112e" if lit else "a80a22")); a[..., :3] = c0+(c1-c0)*k[..., None]; a[..., 3] = 235; a[:2] = (255, 70, 90, 245)
            for bx, by, q, sp in bub if lit else bub[:3]:
                yy = (by-f*sp*2) % N; a[(abs(X-bx) <= q) & (abs(Y-yy) <= q)] = (255, 130, 140, 245)
            fr.append(a)
        out(fr, "blood"+("_lit" if lit else ""), 2 if lit else 4)
    s = lambda n: M+":item/sins/"+n; B = M+":item/bubbler/"; rot = {"origin": [8, 5, 5], "axis": "x", "angle": -45}; z = lambda o, a: {"origin": o, "axis": "z", "angle": a}
    def E(lit):
        L = [el([4.2, -3.6, 4.2], [11.8, 2.4, 11.8], "blood", glow=lit), el([6.9, 4, 8.5], [9.1, 13 if lit else 6, 10.7], "blood", "nsewu", glow=lit),
             el([7.3, 1.5, 4.0], [8.7, 8.6, 5.4], "bone", rot=rot), el([6.4, 8.4, 3.1], [9.6, 10.4, 6.3], "bone", rot=rot), el([6.8, 10.3, 3.5], [9.2, 10.75, 5.9], "ember", rot=rot, glow=True)]
        for dx, dz in ((6.0, 2.7), (9.4, 2.7), (6.0, 6.1), (9.4, 6.1)): L.append(el([dx, 9.6, dz], [dx+.6, 12.6, dz+.6], "edge", rot=rot, glow=True))      # claw around the bowl
        L += [el([3.4, -4.4, 3.4], [12.6, 4.4, 12.6], "glass"), el([6.2, 4.4, 7.8], [9.8, 21, 11.4], "neck", "nsew")]
        for y in (4.2, 9.6, 15, 20.4): L.append(el([5.6, y, 7.2], [10.4, y+1.1, 12], "bone"))
        L += [el([6.2, 21.4, 7.8], [9.8, 21.9, 11.4], "edge", "nsew", glow=True), el([5.6, -2.0, 2.9], [10.4, 2.4, 3.3], "eye", "n", glow=True), el([5.2, -2.6, 3.2], [10.8, 3.0, 3.6], "bone", "nsewud")]
        for x in (2.9, 11.9):                                                                                                           # legs like talons
            for zz in (2.9, 11.9): L.append(el([x, -6.4, zz], [x+1.2, -1.4, zz+1.2], "bone")); L.append(el([x+.25, -7.6, zz+.25], [x+.95, -6.2, zz+.95], "edge", glow=True))
        w = el([-6.6, 3.4, 9.6], [5.8, 15.8, 9.6], "wing", "ns", rot=z([5.8, 7, 9.6], -22.5)); w["faces"]["south"]["uv"] = [16, 0, 0, 16]; v = el([10.2, 3.4, 9.6], [22.6, 15.8, 9.6], "wing", "ns", rot=z([10.2, 7, 9.6], 22.5)); v["faces"]["north"]["uv"] = [16, 0, 0, 16]
        return L+[w, v]
    disp = json.load(open(ROOT+"/models/item/void_bubbler.json"))["display"]; disp["gui"]["scale"] = [.56]*3
    for lit in (False, True):
        q = "_lit" if lit else ""
        m = {"gui_light": "front", "render_type": "minecraft:translucent", "textures": {"glass": B+"blood_glass", "neck": B+"blood_neck", "blood": B+"blood"+q, "ember": B+"ember_lit", "bone": s("bone"), "edge": s("edge"), "eye": s("eye"), "wing": s("wing"), "particle": B+"blood_glass"}, "elements": E(lit), "display": disp}
        if not lit: m["overrides"] = [{"predicate": {M+":lit": 1}, "model": M+":item/blood_bubbler_lit"}]
        # lit = being smoked: in third person the mouthpiece sits on the player's mouth
        else: m["display"] = {**disp, **{f"thirdperson_{h}hand": {"rotation": [46.61, -23.35, 19.39], "translation": [.14, -3.27, -2.13], "scale": [.62]*3} for h in ("right", "left")}}
        wj(f"{ROOT}/models/item/blood_bubbler{q}.json", m)
    wj(ROOT+"/models/item/shadow_wolf_spawn_egg.json", {"parent": "minecraft:item/template_spawn_egg"})
def text():
    p = ROOT+"/lang/en_us.json"; L = json.load(open(p, encoding="utf8")); a = f"title.{M}."; b = f"message.{M}.lord_scxr."
    L.update({f"item.{M}.blood_bubbler": "Blood Bubbler", f"item.{M}.shadow_wolf_spawn_egg": "Shadow Wolf Spawn Egg", f"entity.{M}.shadow_wolf": "Shadow Wolf", f"entity.{M}.sin_cuts": "Thirty-Seven Cuts",
        f"tooltip.{M}.blood_bubbler.1": "Hold right-click: heals you fully, no fuel needed", f"tooltip.{M}.blood_bubbler.2": "Strength III, Speed II, and the smoke burns what's in front of you", f"tooltip.{M}.blood_bubbler.3": "Takes a minute to refill",
        f"boss.{M}.lord_scxr.healing": " - HEALING", f"boss.{M}.lord_scxr.red_smoke": " - GG FREAKING SCXR", f"boss.{M}.lord_scxr.black_storm": " - Scxrity angrity",
        a+"red_smoke": "GG FREAKING SCXR", a+"red_smoke.subtitle": "He was only playing with you", a+"black_storm": "Scxrity angrity", a+"black_storm.subtitle": "All thirty-seven sins, at once",
        b+"healing": "He's healing! Hit him until the bubbler breaks!", b+"broken": "The bubbler shatters!", b+"unleash": "...",
        f"subtitles.{M}.scxr_theme": "Battle theme", f"subtitles.{M}.sin_boom": "The sky breaks", f"subtitles.{M}.sin_charge": "Power gathers", f"subtitles.{M}.sin_cut": "Thirty-seven cuts"})
    json.dump(L, open(p, "w", encoding="utf8"), indent=2, ensure_ascii=False)
    p = ROOT+"/sounds.json"; j = json.load(open(p))
    for n in ("scxr_theme", "sin_boom", "sin_charge", "sin_cut"): j[n] = {"subtitle": f"subtitles.{M}.{n}", "sounds": [{"name": f"{M}:{n}", "stream": True} if n == "scxr_theme" else f"{M}:{n}"]}
    j["scxr_theme"].pop("subtitle", None); json.dump(j, open(p, "w"), indent=2)
if __name__ == "__main__": awakened(); energy(); aura(); wolf(); bubbler(); text(); print("storm art done")

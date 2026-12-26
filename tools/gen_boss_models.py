"""3D item models: the 37 Sins Sword and the Star Fighter Body Pillow. Also boss lang + damage types."""
import json, math, os
import numpy as np
from PIL import Image
from cairocffi import ImageSurface, Context, FORMAT_ARGB32, ANTIALIAS_NONE
from gen_boss_textures import ROOT, T, save, hexc, lerp, grid, smooth
DATA = os.path.join(ROOT, "..", "..", "data")
def wj(p, o): os.makedirs(os.path.dirname(p), exist_ok=True); json.dump(o, open(p, "w"), indent=1, ensure_ascii=False)
def sheet(frames, name, ft=3, interp=False):
    save(Image.fromarray(np.concatenate(frames).clip(0, 255).astype(np.uint8), "RGBA"), "item/sins/"+name)
    json.dump({"animation": {"frametime": ft, "interpolate": interp}}, open(T+"item/sins/"+name+".png.mcmeta", "w"))
def rgba(rgb, a=None): n = rgb.shape[0]; return np.dstack([rgb, np.full((n, rgb.shape[1]), 255.) if a is None else a])

def sword_textures():
    n, F = 32, 16; x, y, r, th = grid(n); rng = np.random.default_rng(1)
    pts = rng.uniform(0, n, (15, 2)); Y, X = np.mgrid[0:n, 0:n]
    d = np.sort(np.stack([np.minimum(abs(X-p[0]), n-abs(X-p[0]))**2+np.minimum(abs(Y-p[1]), n-abs(Y-p[1]))**2 for p in pts])**.5, axis=0)
    crack = np.clip(1-(d[1]-d[0])/1.5, 0, 1); plate = np.clip(d[0]/9, 0, 1)
    fr = []
    for f in range(F):
        ph = f/F*2*math.pi; pulse = .55+.45*np.sin(Y/n*2*math.pi*1-ph)
        base = np.array(hexc("0b0811"))+(np.array(hexc("31243f"))-np.array(hexc("0b0811")))*(1-plate)[..., None]
        c = base+(np.array(hexc("ff2348"))-base)*(crack*pulse)[..., None]; hot = np.clip(crack*pulse-.75, 0, 1)*3; c = c+(255-c)*hot[..., None]*.7
        fr.append(rgba(c))
    sheet(fr, "blade")
    fr = []
    for f in range(F):
        k = .5+.5*np.sin((X+Y*1)/n*2*math.pi*1-f/F*2*math.pi); c = np.array(hexc("c3123a"))+(np.array(hexc("9a3bff"))-np.array(hexc("c3123a")))*k[..., None]
        s = np.exp(-(((X-Y+f*2) % 32-16)/1.6)**2); fr.append(rgba(c+(255-c)*s[..., None]*.85))
    sheet(fr, "edge", 2)
    # an eye that looks around and blinks
    fr = []; look = [0, 0, 0, .3, .3, .3, .3, 0, -.3, -.3, -.3, 0, 0, 0, 0, 0]; lid = [1]*13+[.55, .05, .55]
    for f in range(F):
        half = .62*np.clip(1-np.abs(x)**2.0/.92, 0, 1)*lid[f]; inside = np.abs(y) < half
        c = np.zeros((n, n, 3))+np.array(hexc("14090f")); c[inside] = hexc("f2d9d0"); rr = np.hypot(x-look[f], y)
        c[inside & (rr < .42)] = hexc("d3142f"); c[inside & (rr < .42) & (rr > .33)] = hexc("5a0614"); c[inside & (np.abs(x-look[f]) < .10) & (rr < .38)] = (5, 2, 6)
        c[inside & (np.hypot(x-look[f]+.18, y+.18) < .09)] = 255; rim = (np.abs(np.abs(y)-half) < .09) & (np.abs(x) < .96); c[rim] = hexc("ff2348")
        fr.append(rgba(c))
    sheet(fr, "eye", 5)
    wrap = ((X+Y) % 8 < 5); c = np.where(wrap[..., None], np.array(hexc("1a1023"))+(Y % 8 < 4)[..., None]*10, np.array(hexc("a11233"))).astype(float); save(Image.fromarray(rgba(c).astype(np.uint8), "RGBA"), "item/sins/grip")
    k = .5+.5*np.sin(X*.5+np.sin(Y*.4)*1.5); c = np.array(hexc("2c2438"))+(np.array(hexc("a79dbc"))-np.array(hexc("2c2438")))*(k**2)[..., None]; c[(Y % 16) < 1] = hexc("ff2348"); save(Image.fromarray(rgba(c).astype(np.uint8), "RGBA"), "item/sins/bone")
    # bat-wing guard
    W = np.zeros((n, n, 4)); a = 1-X/(n-1)
    top = 2+7*(1-a)**1.5*0+10*np.abs(a-.45)**1.6; bot = 28-14*a**1.4-np.abs(np.sin(a*math.pi*3))*5; m = (Y >= top) & (Y <= bot)
    W[m] = (*hexc("1d0f2b"), 255); g = (.4+.6*a)[..., None]; W[..., :3] = np.where(m[..., None], W[..., :3]*(1-g*.5)+np.array(hexc("6a1f86"))*g*.5, 0)
    W[m & (bot-Y < 1.3)] = (*hexc("ff2348"), 255); W[m & (Y-top < 2)] = (*hexc("8d80a4"), 255)
    for q in (.33, .66): W[m & (np.abs(a-q-(.5-Y/n)*.18) < .025)] = (*hexc("8d80a4"), 255)
    save(Image.fromarray(W.astype(np.uint8), "RGBA"), "item/sins/wing")
    # aura wisps around the blade
    fr = []; r2 = np.random.default_rng(5); ps = [(r2.integers(0, n), r2.integers(0, n), r2.integers(0, F), r2.integers(2, 5)) for _ in range(20)]
    for f in range(F):
        c = np.zeros((n, n, 4))
        for i, (px, py, ph, L) in enumerate(ps):
            q = (f+ph) % F
            if q > 12: continue
            for l in range(L):
                yy = int(py-q*1.3-l) % n; c[yy, int(px+math.sin(q*.6+i)*1.2) % n] = (*hexc(("ff2348", "a03bff", "ffd0dc")[i % 3]), 255)
        fr.append(c)
    sheet(fr, "aura", 2)

def box(a, b, tex, rot=None, glow=False, faces="nsewud", uv=None):
    n = dict(n="north", s="south", e="east", w="west", u="up", d="down"); w = abs(b[0]-a[0]); h = abs(b[1]-a[1])
    e = {"from": [round(k, 3) for k in a], "to": [round(k, 3) for k in b], "faces": {}}
    for c in faces:
        ww = {"n": w, "s": w, "e": abs(b[2]-a[2]), "w": abs(b[2]-a[2]), "u": w, "d": w}[c]; hh = h if c in "nsew" else abs(b[2]-a[2])
        v0 = (32-b[1]) % 16 if c in "nsew" else 0
        if v0+min(16, hh) > 16: v0 = 16-min(16, hh)
        e["faces"][n[c]] = {"uv": uv or [round(8-min(16, ww)/2, 3), round(v0, 3), round(8+min(16, ww)/2, 3), round(v0+min(16, hh), 3)], "texture": "#"+tex}
        if uv and c == "s": e["faces"][n[c]]["uv"] = [uv[2], uv[1], uv[0], uv[3]]
    if rot: e["rotation"] = {"origin": rot[0], "axis": rot[1], "angle": rot[2]}
    if glow: e["forge_data"] = {"block_light": 15, "sky_light": 15, "ambient_occlusion": False}
    e["shade"] = not glow
    return e

def sword_model():
    E = []; C = 8
    # blade: tapering black core split by a burning edge on both sides
    for (y0, y1, w) in ((6, 17, 2.3), (17, 24, 2.0), (24, 28, 1.5), (28, 30.2, .95), (30.2, 32, .45)):
        E.append(box([C-w, y0, 7.35], [C+w, y1, 8.65], "blade")); 
        E.append(box([C-w-.55, y0, 7.7], [C-w, y1-.2, 8.3], "edge", glow=True)); E.append(box([C+w, y0, 7.7], [C+w+.55, y1-.2, 8.3], "edge", glow=True))
    # barbs sweeping up both sides
    for i, y in enumerate((9, 13.5, 18.5, 23)):
        L = 2.9-.4*i; off = 2.4-.25*i
        for s in (-1, 1):
            xs = sorted((C+s*off, C+s*(off+1.0))); E.append(box([xs[0], y, 7.6], [xs[1], y+L, 8.4], "bone", ([C+s*off, y, 8], "z", -s*22.5)))
            xs = sorted((C+s*(off+.2), C+s*(off+.8))); E.append(box([xs[0], y+L-.4, 7.72], [xs[1], y+L+1.0, 8.28], "edge", ([C+s*off, y, 8], "z", -s*22.5), True))
    # eyes set into the blade, seen from both sides
    for (y, h) in ((8.6, 1.5), (14.4, 1.25), (20.2, 1.05), (25.6, .75)): E.append(box([C-h, y-h, 7.15], [C+h, y+h, 8.85], "eye", glow=True, faces="ns", uv=[0, 0, 16, 16]))
    # guard: diamond with the big eye, bat wings and claws
    E.append(box([C-2.4, 1.9, 6.7], [C+2.4, 6.7, 9.3], "bone", ([C, 4.3, 8], "z", 45))); E.append(box([C-1.9, 2.4, 6.4], [C+1.9, 6.2, 9.6], "eye", glow=True, faces="ns", uv=[0, 0, 16, 16]))
    E.append(box([C-11, .8, 8], [C-1.6, 10.2, 8], "wing", ([C-1.6, 4.3, 8], "z", -22.5), faces="ns", uv=[0, 0, 16, 16])); E.append(box([C+1.6, .8, 8], [C+11, 10.2, 8], "wing", ([C+1.6, 4.3, 8], "z", 22.5), faces="ns", uv=[16, 0, 0, 16]))
    for s in (-1, 1):
        xs = sorted((C+s*2, C+s*6.6)); E.append(box([xs[0], 3.6, 7.4], [xs[1], 4.9, 8.6], "bone", ([C+s*2, 4.3, 8], "z", s*22.5)))
        xs = sorted((C+s*5.6, C+s*6.6)); E.append(box([xs[0], 4.4, 7.5], [xs[1], 8.2, 8.5], "edge", ([C+s*2, 4.3, 8], "z", s*22.5), True))
    # grip, rings, pommel with a floating shard
    E.append(box([7.1, -6.5, 7.1], [8.9, 1.8, 8.9], "grip"))
    for y in (-6.6, -2.6, .9): E.append(box([6.8, y, 6.8], [9.2, y+.8, 9.2], "bone"))
    E.append(box([6.7, -9.4, 6.7], [9.3, -6.8, 9.3], "bone", ([8, -8.1, 8], "z", 45))); E.append(box([7.0, -9.1, 6.5], [9.0, -7.1, 9.5], "eye", glow=True, faces="ns", uv=[0, 0, 16, 16]))
    E.append(box([7.5, -13, 7.5], [8.5, -10.6, 8.5], "edge", glow=True))
    E.append(box([-3, 6, 7.0], [19, 32, 7.0], "aura", glow=True, faces="ns", uv=[0, 0, 16, 16])); E.append(box([-3, 6, 9.0], [19, 32, 9.0], "aura", glow=True, faces="ns", uv=[16, 0, 0, 16]))
    disp = {"thirdperson_righthand": {"rotation": [0, -90, 10], "translation": [0, 6.5, .5], "scale": [1.05]*3}, "thirdperson_lefthand": {"rotation": [0, 90, -10], "translation": [0, 6.5, .5], "scale": [1.05]*3},
            "firstperson_righthand": {"rotation": [0, -90, -20], "translation": [1.6, 2.2, 0.2], "scale": [.44]*3}, "firstperson_lefthand": {"rotation": [0, 90, 20], "translation": [1.6, 2.2, 0.2], "scale": [.44]*3},
            "gui": {"rotation": [0, 0, -45], "translation": [-.9, -.9, 0], "scale": [.50]*3}, "ground": {"rotation": [0, 0, -45], "translation": [0, 4, 0], "scale": [.6]*3}, "fixed": {"rotation": [0, 180, -45], "translation": [.9, -.9, 0], "scale": [.5]*3}}
    tex = {k: "scxrs_everything:item/sins/"+k for k in ("blade", "edge", "eye", "grip", "bone", "wing", "aura")}; tex["particle"] = tex["blade"]
    wj(ROOT+"/models/item/thirty_seven_sins_sword.json", {"gui_light": "front", "textures": tex, "elements": E, "display": disp})

# ------------------------------------------------------------------ pillow: an original star fighter
def pillow():
    W, H = 56, 128
    def canvas(): s = ImageSurface(FORMAT_ARGB32, W, H); c = Context(s); c.set_antialias(ANTIALIAS_NONE); return s, c
    def arr(s): b = np.frombuffer(bytes(s.get_data()), np.uint8).reshape(H, s.get_stride()//4, 4)[:, :W]; return b[..., [2, 1, 0, 3]].copy()
    def P(c, pts, col, close=True):
        c.set_source_rgb(*[k/255 for k in hexc(col)]); c.move_to(*pts[0])
        for p in pts[1:]: c.curve_to(*p) if len(p) == 6 else c.line_to(*p)
        c.close_path(); c.fill()
    def O(c, x, y, rx, ry, col): c.save(); c.translate(x, y); c.scale(rx, ry); c.arc(0, 0, 1, 0, 7); c.restore(); c.set_source_rgb(*[k/255 for k in hexc(col)]); c.fill()
    def L(c, pts, col, w=1): c.set_source_rgb(*[k/255 for k in hexc(col)]); c.set_line_width(w); c.move_to(*pts[0]); [c.line_to(*p) for p in pts[1:]]; c.stroke()
    def night(seed):
        y, x = np.mgrid[0:H, 0:W]; r = np.random.default_rng(seed); t = y/H; n = .5+.5*np.sin(x*.12+np.sin(y*.06)*2.4)*np.sin(y*.05+np.sin(x*.1)*1.6)
        c = np.array(hexc("150c2e"))*(1-t[..., None])+np.array(hexc("5b2a86"))*t[..., None]; c = c+(np.array(hexc("2fb6c9"))-c)*(n**4*.55)[..., None]
        for _ in range(60): c[r.integers(0, H), r.integers(0, W)] = [(255, 255, 255), (255, 220, 150), (150, 230, 255)][r.integers(0, 3)]
        return c
    SK, SK2, HA, HA2, HA3 = "e9b48f", "c4835f", "dfe8f7", "a9b8dc", "6d7bb0"; R, R2, R3 = "1e2a5e", "2f45a0", "0f1636"; G = "ffcf5a"
    def front():
        s, c = canvas()
        # long braid flying behind him
        P(c, [(30, 12), (50, 14, 54, 40, 46, 58), (44, 70, 50, 78, 44, 88), (40, 82, 42, 72, 40, 62), (42, 44, 40, 30, 30, 26)], HA2)
        for k in range(6): L(c, [(41+(k % 2)*2, 40+k*8), (49-(k % 2)*3, 44+k*8)], HA3, 1.2)
        O(c, 45, 86, 3.4, 2, G)
        # legs: wide dark trousers with wrapped shins
        P(c, [(16, 70), (40, 70), (46, 98), (42, 112), (32, 112), (28, 88), (24, 112), (13, 112), (10, 98)], R3); P(c, [(16, 70), (26, 70), (23, 110), (14, 110), (11, 98)], R)
        for x in (13, 32): P(c, [(x, 108), (x+11, 108), (x+10, 119), (x+1, 119)], "d9d2c4"); [L(c, [(x+1, 110+k*3), (x+10, 111.5+k*3)], "9c927f") for k in range(3)]
        P(c, [(10, 119), (24, 119), (24, 124), (8, 124)], "3b2140"); P(c, [(32, 119), (45, 119), (47, 124), (32, 124)], "3b2140")
        # bare arms, hands cupping a small black hole
        for m in (0, 1):
            q = lambda pts: [(56-x, y) for x, y in pts] if m else pts
            P(c, q([(14, 40), (7, 46), (5, 58), (14, 68), (22, 66), (21, 62), (13, 57), (17, 46)]), SK2 if m else SK); P(c, q([(5, 56), (10, 53), (15, 59), (12, 65)]), "3b2140"); L(c, q([(6, 59), (12, 56)]), G)
        # sleeveless star coat
        P(c, [(15, 38), (24, 34), (33, 34), (42, 38), (40, 56), (42, 74), (14, 74), (16, 56)], R2); P(c, [(15, 38), (21, 36), (24, 74), (14, 74), (16, 56)], R)
        P(c, [(23, 34), (34, 34), (29, 52)], SK); L(c, [(24, 38), (28, 44)], SK2); L(c, [(33, 38), (29, 44)], SK2); L(c, [(23, 34), (29, 53)], G, 1.6); L(c, [(34, 34), (29, 53)], G, 1.6)
        P(c, [(14, 68), (42, 68), (42, 74), (14, 74)], "8a2be2"); P(c, [(17, 73), (23, 73), (21, 94), (15, 90)], "8a2be2"); L(c, [(14, 68.5), (42, 68.5)], "c79bff")
        O(c, 28, 62, 7, 7, "ff9d3c"); O(c, 28, 62, 5.6, 5.6, "ffe7b0"); O(c, 28, 62, 4.4, 4.4, "050308"); L(c, [(17, 64), (39, 59)], "ffd27a", 1.2)
        # head: parted silver hair, grin, scar, crescent earring
        P(c, [(24, 28), (33, 28), (33, 37), (24, 37)], SK2); O(c, 28.5, 21, 10, 11, SK); P(c, [(20, 25), (37, 25), (33, 33), (28.5, 35), (24, 33)], SK)
        P(c, [(17, 24), (14, 10, 22, 4, 31, 5), (42, 6, 42, 18, 40, 27), (38, 24, 38, 18, 35, 14), (30, 17, 24, 17, 21, 14), (20, 18, 20, 22, 19, 28)], HA); P(c, [(31, 5), (42, 6, 42, 18, 40, 27), (38, 24, 38, 18, 35, 14), (34, 11, 33, 8, 31, 5)], HA2)
        for a in ([(23, 7), (22, 14)], [(28, 6), (28, 15)], [(33, 8), (35, 14)]): L(c, a, HA3)
        L(c, [(21, 19.5), (26, 20.5)], HA3, 1.6); L(c, [(31, 20.5), (36, 19)], HA3, 1.6)
        for x in (22, 31): P(c, [(x, 22), (x+4.5, 22), (x+4, 25), (x+.6, 25)], "ffffff"); P(c, [(x+1.4, 22), (x+3.6, 22), (x+3.6, 25), (x+1.4, 25)], "18a7b8"); L(c, [(x, 22), (x+4.6, 22)], "1b1430")
        P(c, [(25, 29), (33, 28), (32, 31), (27, 31.4)], "ffffff"); L(c, [(25, 29), (33, 28)], "6b2f2a"); L(c, [(34, 24), (36, 29)], SK2); O(c, 19, 29, 1.4, 1.8, G)
        return arr(s)
    def back():
        s, c = canvas()
        # reverse side: comet emblem over a big black hole
        O(c, 28, 60, 23, 23, "7a2bd0"); O(c, 28, 60, 19.5, 19.5, "ff8f45"); O(c, 28, 60, 17, 17, "ffe7b0"); O(c, 28, 60, 14.5, 14.5, "050308")
        P(c, [(1, 68), (18, 56, 40, 52, 55, 50), (42, 60, 20, 68, 1, 72)], "ffb35c"); L(c, [(3, 70), (54, 51)], "fff3d0", 1.4)
        pts = [(28+math.cos(-math.pi/2+k*math.pi/5)*(9 if k % 2 == 0 else 4), 24+math.sin(-math.pi/2+k*math.pi/5)*(9 if k % 2 == 0 else 4)) for k in range(10)]; P(c, pts, G)
        pts = [(28+math.cos(-math.pi/2+k*math.pi/5)*(9 if k % 2 == 0 else 4), 98+math.sin(-math.pi/2+k*math.pi/5)*(9 if k % 2 == 0 else 4)) for k in range(10)]; P(c, pts, "7fe3f0")
        return arr(s)
    tex = np.zeros((128, 128, 4), np.uint8)
    for k, (fg, seed) in enumerate(((front(), 3), (back(), 9))):
        bg = night(seed); a = fg[..., 3] > 0; o = np.zeros_like(a)
        for dy, dx in ((0, 1), (1, 0), (0, -1), (-1, 0)): o |= np.roll(a, (dy, dx), (0, 1))
        bg[o & ~a] = hexc("0b0716"); bg[a] = fg[a][:, :3]
        bg[:2] = bg[-2:] = hexc("f4f0fb"); bg[:, :2] = bg[:, -2:] = hexc("f4f0fb")
        tex[:, k*64:k*64+W, :3] = bg; tex[:, k*64:k*64+W, 3] = 255; tex[:, k*64+W:k*64+64] = (*hexc("e6def5"), 255); tex[::4, k*64+W:k*64+64] = (*hexc("cbbfe6"), 255)
    save(Image.fromarray(tex, "RGBA"), "item/star_fighter_pillow")
    def el(a, b, main=False):
        x0, x1 = 2.5, 13.5; y0, y1 = -6, 20; u = lambda x: (x1-x)/(x1-x0)*7; v = lambda y: (y1-y)/(y1-y0)*16
        side = {"uv": [7.1, 0, 7.9, 16], "texture": "#all"}; cap = {"uv": [7.1, 0, 7.9, 1], "texture": "#all"}
        return {"from": a, "to": b, "faces": {"north": {"uv": [round(u(b[0]), 3), round(v(b[1]), 3), round(u(a[0]), 3), round(v(a[1]), 3)], "texture": "#all"},
                "south": {"uv": [round(8+7-u(a[0]), 3), round(v(b[1]), 3), round(8+7-u(b[0]), 3), round(v(a[1]), 3)], "texture": "#all"}, "east": side, "west": side, "up": cap, "down": cap}}
    E = [el([2.5, -6, 7.1], [13.5, 20, 8.9]), el([3.1, -5.4, 6.4], [12.9, 19.4, 9.6]), el([4, -4.5, 5.8], [12, 18.5, 10.2])]
    disp = {"thirdperson_righthand": {"rotation": [75, 0, 0], "translation": [0, 3, 3], "scale": [1.05]*3}, "thirdperson_lefthand": {"rotation": [75, 0, 0], "translation": [0, 3, 3], "scale": [1.05]*3},
            "firstperson_righthand": {"rotation": [0, 160, 8], "translation": [1, 2.5, 0], "scale": [.62]*3}, "firstperson_lefthand": {"rotation": [0, 200, -8], "translation": [1, 2.5, 0], "scale": [.62]*3},
            "gui": {"rotation": [12, 160, 14], "translation": [0, .3, 0], "scale": [.57]*3}, "ground": {"translation": [0, 4, 0], "scale": [.6]*3}, "fixed": {"translation": [0, .6, 0], "scale": [.6]*3}}
    wj(ROOT+"/models/item/star_fighter_pillow.json", {"gui_light": "front", "textures": {"all": "scxrs_everything:item/star_fighter_pillow", "particle": "scxrs_everything:item/star_fighter_pillow"}, "elements": E, "display": disp})

def text():
    p = ROOT+"/lang/en_us.json"; L = json.load(open(p, encoding="utf8")); m = "scxrs_everything"
    L.update({f"entity.{m}.lord_scxr": "Lord Scxr, the 37th sin", f"entity.{m}.void_bat": "Void Bat", f"entity.{m}.sin_sigil": "Sin Sigil",
        f"item.{m}.lord_scxr_spawn_egg": "Lord Scxr Spawn Egg", f"item.{m}.uselessness_essence": "Uselessness Essence", f"item.{m}.uselessness_essence.lore": "Does absolutely nothing. Perfectly.",
        f"item.{m}.thirty_seven_sins_sword": "37 Sins Sword", f"item.{m}.star_fighter_pillow": "Star Fighter Body Pillow", f"item.{m}.maid_dress": "Maid Dress",
        f"item.{m}.reverse_bunny_ears": "Reverse Bunny Ears", f"item.{m}.reverse_bunny_top": "Reverse Bunny Top", f"item.{m}.reverse_bunny_tights": "Reverse Bunny Tights", f"item.{m}.reverse_bunny_boots": "Reverse Bunny Boots",
        f"title.{m}.lord_scxr": "LORD SCXR", f"title.{m}.lord_scxr.subtitle": "the 37th sin", f"message.{m}.lord_scxr.enrage": "Lord Scxr opens the Event Horizon. RUN.",
        f"tooltip.{m}.sins_sword.1": "Deals infinite damage", f"tooltip.{m}.sins_sword.2": "Lets you fly while you carry it", f"tooltip.{m}.sins_sword.3": "Right-click: cut down up to 37 hostile mobs around you",
        f"tooltip.{m}.star_fighter_pillow.1": "Right-click: hug it to heal and power up", f"tooltip.{m}.star_fighter_pillow.2": "Hits send enemies flying",
        f"tooltip.{m}.bunny.1": "Full set: Speed III and Jump Boost III", f"tooltip.{m}.bunny.2": "Full set: no fall damage",
        f"tooltip.{m}.maid_dress.1": "Haste II and Regeneration", f"tooltip.{m}.maid_dress.2": "Tidies up: nearby items fly to you (sneak to stop)",
        f"death.attack.{m}.execution": "%1$s was executed by the 37th sin", f"death.attack.{m}.execution.player": "%1$s was executed by %2$s",
        f"death.attack.{m}.sin": "%1$s was judged for 37 sins", f"death.attack.{m}.sin.player": "%1$s was judged for 37 sins by %2$s"})
    json.dump(L, open(p, "w", encoding="utf8"), indent=2, ensure_ascii=False)
    for n in ("execution", "sin"): wj(f"{DATA}/{m}/damage_type/{n}.json", {"message_id": f"{m}.{n}", "scaling": "never", "exhaustion": 0.0})
    both = ("bypasses_armor", "bypasses_shield", "bypasses_enchantments", "bypasses_resistance", "bypasses_effects", "bypasses_cooldown")
    for tag in both: wj(f"{DATA}/minecraft/tags/damage_type/{tag}.json", {"replace": False, "values": [f"{m}:execution", f"{m}:sin"]})
    wj(f"{DATA}/minecraft/tags/damage_type/bypasses_invulnerability.json", {"replace": False, "values": [f"{m}:sin"]})

if __name__ == "__main__": sword_textures(); sword_model(); pillow(); text(); print("models done")

"""1.3.0: Captain 47 and his deckhands, the Artifact of the 37th Pipe and the Cobble Gen Sword."""
import json, math, os
import numpy as np
from PIL import Image
from gen_boss_textures import Tex, faces, lerp, hexc, save, ROOT, T, S
from gen_boss_models import box, wj, DATA
M = "scxrs_everything"; rng = np.random.default_rng(47)
NAVY, NAVY2, TEAL, TEAL2 = map(hexc, ("0f1a30", "213458", "14606a", "2a9aa0"))
BR0, BR1, BR2 = map(hexc, ("5b3a14", "c08a33", "ffe39a")); CU0, CU1, CU2 = map(hexc, ("4c2213", "b35f36", "f2a878")); CY = hexc("5ff6e8"); INK = hexc("0a0d14")
def tube(c0, c1, c2):   # round metal shading across u
    def f(u, v):
        k = math.sin(max(0, min(1, u))*math.pi); hi = max(0, 1-abs(u-.33)/.10)
        return lerp(lerp(c0, c1, k), c2, hi*.8)
    return f
def allf(t, u, v, w, h, d, c, n=4):
    f = faces(u, v, w, h, d)
    for s in f: t.fill(*f[s], c, n)
    return f
def rivets(t, box_, step, c):
    x, y, w, h = [int(round(k*S)) for k in box_]
    for i in range(2, w-1, step):
        for yy in (y+1, y+h-2): t.px(x+i, yy, c); t.px(x+i, yy+1, tuple(k*.45 for k in c))
def digits(t, X, Y, txt, c, glow=True):
    F = {"4": ("1.1", "1.1", "111", "..1", "..1"), "7": ("111", "..1", ".1.", ".1.", ".1.")}
    for ch in txt:
        for j, r in enumerate(F[ch]):
            for i, q in enumerate(r):
                if q == "1":
                    for a in range(2):
                        for b in range(2):
                            t.px(X+i*2+a, Y+j*2+b, c)
                            if glow: t.gl(X+i*2+a, Y+j*2+b, tuple(k*.8 for k in c))
        X += 8
cloth = lambda a, b, k=9: (lambda u, v: lerp(a, b, .5+.35*math.sin(u*k+v*3)*math.sin(v*6+u*2)))
SKIN = [hexc(c) for c in ("2b3f3d", "4d6b63", "7d9a86", "a9bd9f")]
def sk(x): x = max(0, min(.999, x))*3; i = int(x); return lerp(SKIN[i], SKIN[i+1], x-i)

def captain():
    t = Tex(128, 128); f = faces(0, 0, 8, 8, 8)
    for s in f: t.fill(*f[s], lambda u, v: sk(.42-.25*v), 4)
    t.fill(*f["front"], lambda u, v: sk(.95-1.1*abs(u-.52)-.25*(v > .75)), 4)
    X, Y = f["front"][0]*S, f["front"][1]*S
    # left: glowing eye under a heavy brow; right: riveted porthole patch with straps
    for i in range(9): 
        for k in range(3): t.px(X+4+i, Y+9+k+(i > 5), INK)
    for j in range(5):
        for i in range(7): t.px(X+5+i, Y+13+j, INK if j in (0, 4) or i in (0, 6) else hexc("0c5a58"))
    for j in range(3):
        for i in range(2, 5): t.px(X+5+i, Y+14+j, CY); t.gl(X+5+i, Y+14+j, CY)
    for y in range(-6, 7):
        for x in range(-6, 7):
            r = math.hypot(x, y)
            if r < 6.2: 
                c = lerp(BR0, BR2, .5-.07*(x+y)) if r > 3.6 else lerp(hexc("06222a"), hexc("1c7f86"), max(0, -(x+y)/8))
                t.px(X+22+x, Y+15+y, c)
                if r <= 3.6 and -(x+y) > 3: t.gl(X+22+x, Y+15+y, hexc("0f5a58"))
    for a in range(6): t.px(X+22+round(math.cos(a*1.047)*5), Y+15+round(math.sin(a*1.047)*5), INK)
    for i in range(32): t.px(X+i, Y+6+max(0, (i-16)//3) if i > 15 else Y+6, INK)
    for i in range(9, 24): t.px(X+i, Y+27, hexc("142220"))
    for (x0, y0, L) in ((3, 19, 6), (26, 22, 5)):
        for k in range(L): t.px(X+x0+k, Y+y0+k//2, hexc("c9d6b8"))
    # hat
    b = allf(t, 64, 0, 12, 1, 12, cloth(NAVY, NAVY2), 3); 
    for s in ("front", "right", "left", "back"): t.fill(*b[s], BR1, 6)
    b = allf(t, 64, 14, 9, 4, 9, cloth(NAVY, NAVY2, 12), 3)
    for s in ("front", "right", "left", "back"):
        x, y, w, h = b[s]; t.fill(x, y+2.6, w, 1, tube(BR0, BR1, BR2), 5)
    b = allf(t, 0, 66, 1, 4, 12, cloth(NAVY, NAVY2), 3)
    for s in ("front", "right", "left", "back"): x, y, w, h = b[s]; t.fill(x, y, w, .7, BR1, 8)
    b = allf(t, 64, 28, 5, 4.4, 1, lambda u, v: lerp(BR0, BR2, .75-.5*v), 5); x, y, w, h = b["front"]; X1, Y1 = int(x*S), int(y*S)
    for j in range(12):
        for i in range(17): t.px(X1+1+i, Y1+3+j, hexc("0a2428"))
    digits(t, X1+3, Y1+4, "47", CY)
    # beard hoses
    for j in range(8*S):
        for i in range(5*S):
            r = (j//3) % 2; t.px(80*S+i, 28*S+j, lerp(hexc("123a42"), hexc("2f98a0"), .35+.5*r*(i % 5 < 3)))
    t.fill(90, 28, 6, 3.6, lambda u, v: sk(.75-.4*v), 4)
    # shirt + coat
    b = allf(t, 16, 16, 8, 12, 4, cloth(hexc("d9d3c0"), hexc("a79f8a"), 14), 4); x, y, w, h = b["front"]; X1, Y1 = x*S, y*S
    for j in range(h*S):
        if j % 6 < 3:
            for i in range(w*S): t.px(X1+i, Y1+j, TEAL)
    b = allf(t, 16, 32, 8, 12, 4, cloth(NAVY, NAVY2), 3); x, y, w, h = b["front"]; X1, Y1 = x*S, y*S
    for j in range(h*S):
        gap = 5+2.4*j/48
        for i in range(w*S):
            d = abs(i-15.5)
            if j < 36 and d < gap: t.a[Y1+j, X1+i, 3] = 0
            elif j < 36 and d < gap+2: t.px(X1+i, Y1+j, BR1)
    for k in range(5):
        for s in (-1, 1):
            for a in range(3):
                for c in range(3): t.px(X1+15+s*12+a, Y1+4+k*7+c, BR2 if a+c < 3 else BR0)
    for s in ("front", "right", "left", "back"):
        x, y, w, h = b[s]; t.fill(x, y+9, w, 1.7, hexc("3a2413"), 4)
    for j in range(9):
        for i in range(10): t.px(X1+11+i, Y1+35+j, BR2 if (j in (0, 1) or i in (0, 1)) else BR1 if (j in (7, 8) or i in (8, 9)) else hexc("0a2428"))
    x, y, w, h = b["back"]; cx, cy = int((x+4)*S), int((y+4.4)*S)          # gear emblem on the back
    for j in range(-9, 10):
        for i in range(-9, 10):
            r, a = math.hypot(i, j), math.atan2(j, i)
            if 3 < r < 6.6+1.9*(math.sin(a*8) > 0): t.px(cx+i, cy+j, lerp(BR0, BR2, .55-.05*(i+j))); 
            elif r <= 3 and r > 1: t.gl(cx+i, cy+j, hexc("2aa79e")); t.px(cx+i, cy+j, CY)
    b = allf(t, 64, 52, 9.6, 9, 1, cloth(NAVY, NAVY2), 3)
    for s in ("front", "back"):
        x, y, w, h = b[s]; X1, Y1, W, H = int(x*S), int(y*S), int(w*S), int(h*S)
        for i in range(W):
            cut = 2+int(5*max(0, 1-abs(i-W/2)/5)) 
            for j in range(cut): t.a[Y1+H-1-j, X1+i, 3] = 0
            for j in range(2): t.px(X1+i, Y1+H-1-cut-j, BR1)
    # sleeve arm, epaulette
    b = allf(t, 40, 16, 4, 12, 4, cloth(NAVY, NAVY2), 3)
    for s in ("front", "right", "left", "back"):
        x, y, w, h = b[s]; t.fill(x, y+7.6, w, 1.9, cloth(TEAL, TEAL2), 3); t.fill(x, y+7.4, w, .5, BR1, 5); t.fill(x, y+9.6, w, 2.4, hexc("3a2413"), 5)
    t.fill(96, 14, 20.4, 6.8, lambda u, v: BR2 if int(u*80) % 4 < 2 else BR1, 8)
    # pipes: arm, flanges, muzzle, valve, club, smokestacks
    allf(t, 64, 36, 4.6, 9, 4.6, tube(CU0, CU1, CU2), 5); b = allf(t, 84, 36, 6, 2, 6, tube(BR0, BR1, BR2), 5)
    for s in ("front", "right", "left", "back"): rivets(t, b[s], 5, BR2)
    b = allf(t, 84, 45, 5, 3, 5, tube(CU0, CU1, CU2), 5); x, y, w, h = b["bottom"]
    for j in range(2, 18):
        for i in range(2, 18): t.px(int(x*S)+i, int(y*S)+j, INK if math.hypot(i-9.5, j-9.5) > 5 else CY); t.gl(int(x*S)+i, int(y*S)+j, (0, 0, 0) if math.hypot(i-9.5, j-9.5) > 5 else hexc("35b9ae"))
    b = allf(t, 106, 45, 1, 4, 4, hexc("8a1f1f"), 6); x, y, w, h = b["left"]
    for j in range(16):
        for i in range(16):
            r, a = math.hypot(i-7.5, j-7.5), math.atan2(j-7.5, i-7.5)
            t.px(int(x*S)+i, int(y*S)+j, hexc("d8443a") if r > 5.4 or abs(math.sin(a*2)) < .3 else INK)
    allf(t, 64, 66, 2, 2, 20, tube(CU0, CU1, CU2), 6)
    for (u, v, w, h, d) in ((108, 66, 3.6, 5.4, 3.8),): allf(t, u, v, w, h, d, tube(CU0, CU1, CU2), 6)
    b = allf(t, 108, 78, 4.6, 1.5, 4.8, tube(BR0, BR1, BR2), 5)
    b = allf(t, 108, 28, 2, 11, 2, tube(CU0, CU1, CU2), 5)
    for s in ("front", "right", "left", "back"):
        x, y, w, h = b[s]; t.fill(x, y, w, .8, INK, 2); t.fill(x, y+1, w, .7, BR1, 4)
        for i in range(int(w*S)): t.gl(int(x*S)+i, int(y*S)+1, hexc("1f8d85"))
    # trousers and big boots
    allf(t, 0, 16, 4, 12, 4, cloth(hexc("1a1f2b"), hexc("343c4e")), 3); b = allf(t, 0, 34, 4, 6, 4, cloth(hexc("23160d"), hexc("4b3018")), 4)
    for s in ("front", "right", "left", "back"): x, y, w, h = b[s]; t.fill(x, y, w, .9, BR1, 6); t.fill(x, y+5.3, w, .7, INK, 2)
    save(t.image(), "entity/captain_47"); save(t.image(True), "entity/captain_47_glow")

def deckhand():
    t = Tex(128, 128); brass = lambda u, v: lerp(lerp(BR0, BR1, math.sin(u*math.pi)*.9+.1), BR2, max(0, 1-math.hypot(u-.3, v-.25)/.25)*.8)
    b = allf(t, 64, 0, 10, 10, 10, brass, 5)
    for s in ("front", "right", "left", "back"): rivets(t, b[s], 6, BR2)
    # porthole with two glowing eyes behind the glass
    b = allf(t, 104, 0, 7, 7, 1, tube(BR0, BR1, BR2), 5); x, y, w, h = b["front"]; X, Y = int(x*S), int(y*S)
    for j in range(28):
        for i in range(28):
            r = math.hypot(i-13.5, j-13.5)
            if r > 14.2: t.a[Y+j, X+i, 3] = 0
            elif r > 10.5: t.px(X+i, Y+j, lerp(BR0, BR2, .55-.02*(i+j-27)))
            else:
                c = lerp(hexc("04161c"), hexc("0f4650"), max(0, .8-(i+j)/40)); t.px(X+i, Y+j, c)
                if 11 < i+j-1 < 14 and r < 9: t.px(X+i, Y+j, hexc("8fe0e0"))
    for k in range(8): t.px(X+13+round(math.cos(k*.785)*12.3), Y+13+round(math.sin(k*.785)*12.3), INK)
    for ex in (8, 17):
        for j in range(4):
            for i in range(3):
                if not (j == 0 and i == (0 if ex > 13 else 2)): t.px(X+ex+i, Y+12+j, CY); t.gl(X+ex+i, Y+12+j, CY)
    t.fill(104, 10, 12, 5, tube(CU0, CU1, CU2), 5); allf(t, 84, 36, 11.2, 1.8, 11.2, tube(BR0, BR1, BR2), 5)
    b = allf(t, 0, 40, 1, 5, 5, BR1, 5)
    for s in ("right", "left"):
        x, y, w, h = b[s]
        for j in range(20):
            for i in range(20):
                r = math.hypot(i-9.5, j-9.5); t.px(int(x*S)+i, int(y*S)+j, lerp(BR0, BR2, .6-.02*(i+j-19)) if r > 6.5 else hexc("0b2c34"))
    # canvas diving suit: striped, patched, belt with weights
    suit = cloth(hexc("16505a"), hexc("2b8088"), 11)
    b = allf(t, 16, 16, 8, 12, 4, suit, 5)
    for s in ("front", "right", "left", "back"):
        x, y, w, h = b[s]; X, Y, W, H = int(x*S), int(y*S), int(w*S), int(h*S)
        for j in range(4, 34):
            if j % 7 < 2:
                for i in range(W): t.px(X+i, Y+j, hexc("c9c2a4"))
        t.fill(x, y+8.6, w, 1.6, hexc("2f1d10"), 4)
        for i in range(2, W-4, 8): t.fill((X+i)/S, y+8.4, 1.2, 2, hexc("6c7480"), 6)
    x, y, w, h = b["front"]
    for j in range(8):
        for i in range(8): t.px(int(x*S)+20+i, int(y*S)+22+j, hexc("a8632f") if 0 < i < 7 and 0 < j < 7 else hexc("5a3014"))
    b = allf(t, 40, 16, 4, 12, 4, suit, 5)
    for s in ("front", "right", "left", "back"): x, y, w, h = b[s]; t.fill(x, y+8, w, .8, BR1, 5); t.fill(x, y+8.8, w, 3.2, cloth(hexc("4a2c14"), hexc("7a4a22")), 4)
    b = allf(t, 0, 16, 4, 12, 4, suit, 5)
    for s in ("front", "right", "left", "back"): x, y, w, h = b[s]; t.fill(x, y+7.8, w, .8, BR1, 5); t.fill(x, y+8.6, w, 3.4, cloth(hexc("2b2f38"), hexc("5a616e")), 5)
    x, y, w, h = b["front"]; t.fill(x+.6, y+3.6, 2.8, 2.4, lambda u, v: lerp(hexc("7a4a22"), hexc("a8632f"), u), 5)
    b = allf(t, 64, 22, 6, 9, 4, tube(CU0, CU1, CU2), 5); x, y, w, h = b["back"]; X, Y = int(x*S), int(y*S)
    for k in (1, 7): t.fill(x, y+k, w, .8, BR1, 5)
    for j in range(-6, 7):                                   # pressure gauge
        for i in range(-6, 7):
            r = math.hypot(i, j)
            if r < 6.3: t.px(X+12+i, Y+17+j, BR2 if r > 4.8 else hexc("eafffb"))
            if r < 4.6: t.gl(X+12+i, Y+17+j, hexc("1f6f69"))
    for k in range(4): t.px(X+12+k, Y+17-k, hexc("c8202a"))
    t.fill(104, 16, 8, 4, hexc("9b2626"), 8); t.fill(86, 22, 6, 9, lambda u, v: INK if int(v*24) % 2 else hexc("3a424d"), 3)
    steel = tube(hexc("3b424d"), hexc("8c96a4"), hexc("eef4fb")); allf(t, 64, 66, 1.4, 1.4, 13, steel, 5); allf(t, 96, 66, 1.6, 4.8, 2.6, steel, 5); allf(t, 96, 76, 1.6, 1.6, 3, steel, 5); t.fill(64+7, 66+3, 5, 1.4, hexc("a82a22"), 6)
    save(t.image(), "entity/pipe_deckhand"); save(t.image(True), "entity/pipe_deckhand_glow")

# ------------------------------------------------------------------ items
def strip(fr, name, ft=3): 
    save(Image.fromarray(np.concatenate(fr).clip(0, 255).astype(np.uint8), "RGBA"), "item/pipe/"+name); json.dump({"animation": {"frametime": ft}}, open(T+"item/pipe/"+name+".png.mcmeta", "w"))
def still(a, name): save(Image.fromarray(a.clip(0, 255).astype(np.uint8), "RGBA"), "item/pipe/"+name)
def rgba(c): return np.dstack([c, np.full(c.shape[:2], 255.)])
def item_textures():
    n, F = 32, 16; Y, X = np.mgrid[0:n, 0:n]; A = lambda h: np.array(hexc(h), float)
    def mix(a, b, k): return a+(b-a)*np.clip(k, 0, 1)[..., None]
    for name, c in (("copper", ("4c2213", "b35f36", "ffc79a")), ("brass", ("5b3a14", "c08a33", "fff0b8"))):   # metal with a travelling glint
        fr = []; u = (X+.5)/n; base = mix(A(c[0]), A(c[1]), np.sin(u*math.pi)**.8); base = mix(base, A(c[2]), np.clip(1-abs(u-.32)/.09, 0, 1)*.7); base[(Y % 16) == 0] *= .55; base += np.random.default_rng(3).normal(0, 5, (n, n))[..., None]
        for f in range(F): fr.append(rgba(mix(base, np.full(3, 255.), np.exp(-(((X+Y-f*8) % 128-20)/3.0)**2)*.7)))
        strip(fr, name, 3)
    fr = []                                              # soul-steam portal inside the pipe ends
    x = (X+.5)/n*2-1; y = (Y+.5)/n*2-1; r = np.hypot(x, y); th = np.arctan2(y, x)
    for f in range(F):
        k = .5+.5*np.sin(th*3+r*9-f/F*2*math.pi); c = mix(A("06363c"), A("5ff6e8"), k*(1.15-r*.6)); fr.append(rgba(mix(c, np.full(3, 255.), np.exp(-(r/.22)**2))))
    strip(fr, "glow", 2)
    fr = []                                              # the idol's face: two eyes and a grille, eyes flare
    for f in range(F):
        a = np.zeros((n, n, 3))+A("1c0e08"); p = .65+.35*math.sin(f/F*2*math.pi)
        for ex in (9, 22):
            d = np.hypot((X-ex)/4.6, (Y-11)/4.0); a[d < 1] = A("06363c"); a = np.where((d < .75)[..., None], A("5ff6e8")*p+60*(1-p), a); a[np.hypot(X-ex, Y-11) < 1.3] = 255
        m = (abs(X-15.5) < 9) & (Y > 19) & (Y < 28); a[m] = A("c08a33"); a[m & (X % 4 < 2)] = A("0a0504"); a[(abs(X-15.5) < 9) & ((Y == 19) | (Y == 28))] = A("ffe39a"); fr.append(rgba(a))
    strip(fr, "face", 3)
    fr = []; ps = [(np.random.default_rng(i).integers(0, n), np.random.default_rng(i+50).integers(0, F), i % 3) for i in range(16)]   # steam wisps
    for f in range(F):
        a = np.zeros((n, n, 4))
        for px, ph, k in ps:
            q = (f+ph) % F
            if q < 12:
                for l in range(3): a[int(n-3-q*2.2-l) % n, int(px+math.sin(q*.5+k)*1.6) % n] = (*hexc(("5ff6e8", "d6fffb", "ffd27a")[k]), 255)
        fr.append(a)
    strip(fr, "steam", 2)
    fr = []                                              # falling water
    for f in range(F):
        yy = (Y-f*2) % n; k = .5+.5*np.sin(X*.8+np.sin(yy*2*math.pi/n)*1.5)*np.sin(yy*2*math.pi/n*2+X*.3); c = mix(A("123fa8"), A("3f8cf4"), k); c = mix(c, A("d8f3ff"), (np.sin(X*1.9+np.floor(yy/8)*2.1) > .82)*(yy % 8 < 6)*.8); fr.append(rgba(c))
    strip(fr, "water", 2)

def models():
    P = {k: M+":item/pipe/"+k for k in ("copper", "brass", "glow", "face", "steam", "water")}; E = []
    # ---- the artifact: a little idol made of pipes, arms raised
    E += [box([5.2, 2, 5.2], [10.8, 12.4, 10.8], "copper"), box([4.4, .4, 4.4], [11.6, 2.4, 11.6], "brass"), box([5, -.4, 5], [11, .4, 11], "copper"), box([4.4, 11.8, 4.4], [11.6, 13.8, 11.6], "brass"),
          box([5.4, 13.4, 5.4], [10.6, 13.95, 10.6], "glow", glow=True), box([4.8, 5.2, 4.7], [11.2, 11.4, 11.3], "face", glow=True, faces="ns", uv=[0, 0, 16, 16])]
    for y in (4.2,): E.append(box([4.8, y, 4.8], [11.2, y+.7, 11.2], "brass"))
    for s in (-1, 1):
        R = lambda a, b: sorted((8+s*a, 8+s*b))
        def B(a, b, y0, y1, h, tex, **k): q = R(a, b); E.append(box([q[0], y0, 8-h], [q[1], y1, 8+h], tex, **k))
        B(2.8, 5.4, 5.0, 7.8, 1.4, "copper"); B(5.2, 6.2, 4.5, 8.3, 1.9, "brass"); B(5.6, 8.4, 4.9, 11.2, 1.4, "copper"); B(5.1, 8.9, 10.8, 12.2, 1.9, "brass"); B(5.7, 8.3, 12.0, 12.35, 1.3, "glow", glow=True)
    # halo: a cog behind the head
    for k in range(4): E.append(box([4.2, 14.2, 7.7], [11.8, 15.0, 8.3], "brass", ([8, 17.6, 8], "z", (0, 45, -45, 22.5)[k]))); E.append(box([4.2, 20.2, 7.7], [11.8, 21.0, 8.3], "brass", ([8, 17.6, 8], "z", (0, 45, -45, 22.5)[k])))
    for k in (0, 45): E.append(box([4.4, 14.0, 7.75], [5.2, 21.2, 8.25], "brass", ([8, 17.6, 8], "z", k))); E.append(box([10.8, 14.0, 7.75], [11.6, 21.2, 8.25], "brass", ([8, 17.6, 8], "z", k)))
    E.append(box([6.4, 16, 7.6], [9.6, 19.2, 8.4], "glow", ([8, 17.6, 8], "z", 45), True)); E.append(box([-1, 8, 6.4], [17, 24, 6.4], "steam", glow=True, faces="ns", uv=[0, 0, 16, 16]))
    for e in E: e["from"][1] = round(e["from"][1]-2.6, 3); e["to"][1] = round(e["to"][1]-2.6, 3); ro = e.get("rotation"); ro and ro.update(origin=[ro["origin"][0], round(ro["origin"][1]-2.6, 3), ro["origin"][2]])
    d = {"thirdperson_righthand": {"rotation": [0, 0, 0], "translation": [0, 3.5, .5], "scale": [.5]*3}, "thirdperson_lefthand": {"rotation": [0, 0, 0], "translation": [0, 3.5, .5], "scale": [.5]*3}, "firstperson_righthand": {"rotation": [0, 170, 0], "translation": [1.6, 2.6, 0], "scale": [.36]*3}, "firstperson_lefthand": {"rotation": [0, 190, 0], "translation": [1.6, 2.6, 0], "scale": [.36]*3},
         "gui": {"rotation": [14, 200, 0], "translation": [0, 0, 0], "scale": [.72]*3}, "ground": {"translation": [0, 3, 0], "scale": [.5]*3}, "fixed": {"rotation": [0, 0, 0], "translation": [0, 0, 0], "scale": [.75]*3}}
    wj(ROOT+"/models/item/artifact_of_the_37th_pipe.json", {"gui_light": "front", "textures": {**{k: P[k] for k in ("copper", "brass", "glow", "face", "steam")}, "particle": P["copper"]}, "elements": E, "display": d})
    # ---- cobble gen sword: water on one side, lava on the other, cobblestone forming where they meet
    E = []; C = 8
    for (y0, y1, w) in ((5, 21, 2.6), (21, 25, 2.0), (25, 28, 1.3)):
        E.append(box([C-w, y0, 7.3], [C, y1, 8.7], "water")); E.append(box([C, y0, 7.3], [C+w, y1, 8.7], "lava", glow=True))
        E.append(box([C-w-.5, y0-.2, 7.55], [C-w, y1+.2, 8.45], "obsidian")); E.append(box([C+w, y0-.2, 7.55], [C+w+.5, y1+.2, 8.45], "obsidian"))
    for i, y in enumerate((6.2, 9.4, 12.6, 15.8, 19.0, 22.2)):              # cubes popping out of the seam, tilted
        h = 1.25-.09*i; E.append(box([C-h, y-h, 8-h], [C+h, y+h, 8+h], "cobble", ([C, y, 8], "z", (22.5, -22.5, 45)[i % 3])))
    E.append(box([C-.45, 5, 7.1], [C+.45, 27.5, 8.9], "stone")); E.append(box([C-1.5, 26.6, 7.2], [C+1.5, 29.6, 8.8], "obsidian", ([C, 28.1, 8], "z", 45))); E.append(box([C-.8, 27.3, 7.0], [C+.8, 28.9, 9.0], "cobble", ([C, 28.1, 8], "z", 45)))
    # guard: an obsidian trough with a water basin and a lava basin
    E.append(box([1.4, 2.2, 6.4], [14.6, 3.6, 9.6], "obsidian"))
    for s, fl in ((-1, "water"), (1, "lava")):
        q = lambda a, b: sorted((8+s*a, 8+s*b)); a = q(2.6, 6.9)
        E.append(box([a[0], 3.6, 6.2], [a[1], 4.4, 9.8], "stone")); E.append(box([a[0], 4.4, 6.2], [a[1], 6.6, 6.8], "stone")); E.append(box([a[0], 4.4, 9.2], [a[1], 6.6, 9.8], "stone")); w = q(6.3, 6.9); E.append(box([w[0], 4.4, 6.8], [w[1], 6.6, 9.2], "stone"))
        a = q(2.6, 6.3); E.append(box([a[0], 4.4, 6.8], [a[1], 6.1, 9.2], fl, glow=fl == "lava"))
        a = q(6.5, 7.4); E.append(box([a[0], 1.0, 7.3], [a[1], 3.2, 8.7], fl, glow=fl == "lava"))        # drips over the side
    E.append(box([5.9, 1.2, 5.9], [10.1, 5.2, 10.1], "obsidian", ([8, 3.2, 8], "z", 45))); E.append(box([6.9, 2.1, 5.6], [9.1, 4.3, 10.4], "cobble"))
    E.append(box([7.1, -7, 7.1], [8.9, 1.4, 8.9], "stone")); 
    for y in (-6, -3.6, -1.2): E.append(box([6.85, y, 6.85], [9.15, y+1.1, 9.15], "obsidian"))
    E.append(box([6.4, -10, 6.4], [9.6, -6.8, 9.6], "cobble")); E.append(box([6.2, -9, 6.2], [9.8, -7.8, 9.8], "obsidian"))
    sw = json.load(open(ROOT+"/models/item/thirty_seven_sins_sword.json"))["display"]
    for k in ("gui", "fixed"): sw[k]["scale"] = [.56]*3
    wj(ROOT+"/models/item/cobble_gen_sword.json", {"gui_light": "front", "textures": {"water": P["water"], "lava": "minecraft:block/lava_still", "cobble": "minecraft:block/cobblestone", "stone": "minecraft:block/stone", "obsidian": "minecraft:block/obsidian", "particle": "minecraft:block/cobblestone"}, "elements": E, "display": sw})
    for e in ("captain_47", "pipe_deckhand"): wj(f"{ROOT}/models/item/{e}_spawn_egg.json", {"parent": "minecraft:item/template_spawn_egg"})

def data():
    it = lambda i: {"item": i}; R = f"{DATA}/{M}/recipes/"
    wj(R+"cobble_gen_sword.json", {"type": "minecraft:crafting_shaped", "category": "equipment", "pattern": [" O ", "WOL", " S "], "key": {"O": it("minecraft:obsidian"), "W": it("minecraft:water_bucket"), "L": it("minecraft:lava_bucket"), "S": it("minecraft:stone")}, "result": {"item": M+":cobble_gen_sword", "count": 1}})
    wj(R+"artifact_of_the_37th_pipe.json", {"type": "minecraft:crafting_shaped", "category": "equipment", "pattern": ["CGC", "CTC", "CCC"], "key": {"C": it("minecraft:copper_block"), "G": it(M+":scxrity_gem"), "T": it("minecraft:totem_of_undying")}, "result": {"item": M+":artifact_of_the_37th_pipe", "count": 1}})
    def e(n, a, b, loot=1): return {"type": "minecraft:item", "name": n, "functions": [{"function": "minecraft:set_count", "count": {"type": "minecraft:uniform", "min": a, "max": b}}]+([{"function": "minecraft:looting_enchant", "count": {"type": "minecraft:uniform", "min": 0, "max": 1}}] if loot else [])}
    def rare(n, c, l): return {"rolls": 1, "entries": [it2(n)], "conditions": [{"condition": "minecraft:killed_by_player"}, {"condition": "minecraft:random_chance_with_looting", "chance": c, "looting_multiplier": l}]}
    it2 = lambda n: {"type": "minecraft:item", "name": n}
    L = f"{DATA}/{M}/loot_tables/entities/"
    wj(L+"captain_47.json", {"type": "minecraft:entity", "pools": [{"rolls": 1, "entries": [e("minecraft:copper_ingot", 4, 9)]}, {"rolls": 1, "entries": [e(M+":scxrite_ingot", 1, 3)]}, rare(M+":artifact_of_the_37th_pipe", .15, .05), rare(M+":scxrity_gem", .10, .03)]})
    wj(L+"pipe_deckhand.json", {"type": "minecraft:entity", "pools": [{"rolls": 1, "entries": [e("minecraft:copper_ingot", 0, 2)]}, rare(M+":scxrite_ingot", .15, .05)]})
    for b in ("neon_plains", "storm_forest", "volt_desert"):
        p = f"{DATA}/{M}/worldgen/biome/{b}.json"; j = json.load(open(p)); m = [s for s in j["spawners"]["monster"] if not s["type"].startswith(M)]
        m += [{"type": M+":pipe_deckhand", "weight": 70, "minCount": 2, "maxCount": 3}, {"type": M+":captain_47", "weight": 45, "minCount": 1, "maxCount": 1}]; j["spawners"]["monster"] = m; json.dump(j, open(p, "w"), indent=2)
    p = ROOT+"/lang/en_us.json"; j = json.load(open(p, encoding="utf8"))
    j.update({f"item.{M}.artifact_of_the_37th_pipe": "Artifact of the 37th Pipe", f"item.{M}.cobble_gen_sword": "Cobble Gen Sword", f"item.{M}.captain_47_spawn_egg": "Captain 47 Spawn Egg", f"item.{M}.pipe_deckhand_spawn_egg": "Pipe Deckhand Spawn Egg",
        f"entity.{M}.captain_47": "Captain 47", f"entity.{M}.pipe_deckhand": "Pipe Deckhand", f"entity.{M}.cobble_shot": "Cobblestone",
        f"tooltip.{M}.pipe_artifact.1": "Saves you from death once", f"tooltip.{M}.pipe_artifact.2": "Works from anywhere in your inventory", f"tooltip.{M}.pipe_artifact.3": "Full heal, steam blast, 3.7 seconds of safety",
        f"tooltip.{M}.cobble_gen_sword.1": "Makes cobblestone while you hold it", f"tooltip.{M}.cobble_gen_sword.2": "Hits burn and slow", f"tooltip.{M}.cobble_gen_sword.3": "Right-click: fire a spread of cobblestone", f"tooltip.{M}.cobble_gen_sword.4": "Sneak + right-click: generator on/off",
        f"message.{M}.cobble_gen.on": "Cobble generator: ON", f"message.{M}.cobble_gen.off": "Cobble generator: OFF"})
    json.dump(j, open(p, "w", encoding="utf8"), indent=2, ensure_ascii=False)

if __name__ == "__main__": captain(); deckhand(); item_textures(); models(); data(); print("pipe update done")

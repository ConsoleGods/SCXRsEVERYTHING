"""Generates every texture of Lord Scxr, his attacks, the outfits, the pillow and the 37 Sins Sword."""
import json, math, os, sys
import numpy as np
from PIL import Image, ImageDraw

ROOT = os.path.join(os.path.dirname(os.path.abspath(__file__)), "..", "src/main/resources/assets/scxrs_everything")
T = ROOT + "/textures/"
rng = np.random.default_rng(37)
S = 4  # texture pixels per model pixel

def save(im, path):
    p = T + path + ".png"; os.makedirs(os.path.dirname(p), exist_ok=True); im.save(p)
def hexc(h): h = h.lstrip("#"); return tuple(int(h[i:i+2], 16) for i in (0, 2, 4))
def lerp(a, b, t): return tuple(a[i] + (b[i]-a[i])*t for i in range(3))

class Tex:
    def __init__(s, w, h):
        s.w, s.h = w*S, h*S
        s.a = np.zeros((s.h, s.w, 4), np.float32)     # colour
        s.g = np.zeros((s.h, s.w, 3), np.float32)     # glow
    def px(s, x, y, c, a=255):
        if 0 <= x < s.w and 0 <= y < s.h: s.a[y, x] = (*c, a)
    def gl(s, x, y, c):
        if 0 <= x < s.w and 0 <= y < s.h: s.g[y, x] = c
    def fill(s, x, y, w, h, c, noise=5, a=255):
        """x,y,w,h in model units; c = colour or function(u,v)->colour"""
        X, Y, W, H = [int(round(k*S)) for k in (x, y, w, h)]
        for j in range(H):
            for i in range(W):
                col = c((i+.5)/W, (j+.5)/H) if callable(c) else c
                if col is None: continue
                n = rng.normal(0, noise)
                s.px(X+i, Y+j, tuple(min(255, max(0, k+n)) for k in col), a)
    def image(s, glow=False):
        if glow: return Image.fromarray(s.g.clip(0, 255).astype(np.uint8), "RGB").convert("RGBA")
        return Image.fromarray(s.a.clip(0, 255).astype(np.uint8), "RGBA")

def faces(u, v, w, h, d):
    return dict(top=(u+d, v, w, d), bottom=(u+d+w, v, w, d), right=(u, v+d, d, h), front=(u+d, v+d, w, h), left=(u+d+w, v+d, d, h), back=(u+d+w+d, v+d, w, h))

VOID = hexc("0c0912"); COAT = hexc("17121f"); COAT2 = hexc("251a33"); TRIM = hexc("3b2852")
CRIM = hexc("e01b3c"); VIO = hexc("8f3bff"); SILVER = hexc("b9b4c6")
SK = [hexc(c) for c in ("241e22", "4b4144", "75686a", "9d8f8f", "c4b6b3", "ddd0cb")]
def skin(t):
    t = max(0, min(.999, t))*(len(SK)-1); i = int(t); return lerp(SK[i], SK[i+1], t-i)

# =========================================================== Lord Scxr
def lord_scxr():
    t = Tex(128, 128)
    # ---- head: light falls from one side and the rest sinks into black
    f = faces(0, 0, 8, 8, 8)
    def face(u, v):
        light = .80 - 1.05*abs(u-.62)**1.35 - .22*max(0, .28-v)/.28
        light -= max(0, (abs(u-.5)-(.52-.30*max(0, v-.62)/.38)))*4.5   # jaw line
        if u < .3: light -= (.3-u)*1.1
        return skin(light)
    t.fill(*f["front"], face, 4)
    t.fill(*f["right"], lambda u, v: skin(.02+.16*u - .1*(v < .3)), 3)
    t.fill(*f["left"], lambda u, v: skin(.42-.42*u - .12*(v < .3)), 3)
    t.fill(*f["back"], VOID, 3); t.fill(*f["top"], VOID, 3); t.fill(*f["bottom"], lambda u, v: skin(.22), 3)
    X, Y = 32, 32  # face origin
    def P(x, y, c): t.px(X+x, Y+y, c)
    def D(x, y, k):
        c = t.a[Y+y, X+x, :3]; t.a[Y+y, X+x, :3] = c*k
    ink = hexc("0d090c")
    # eye sockets
    for (cx, cy) in ((9, 15), (22, 14)):
        for y in range(-4, 5):
            for x in range(-6, 7):
                r = (x/6.2)**2+(y/3.8)**2
                if r < 1: D(cx+x, cy+y, .55+.45*r)
    # thick brows, low and heavy
    for i in range(10):
        yb = 11 + round(i*.22)
        for k in range(3 if 2 < i < 9 else 2): P(4+i, yb+k, lerp(ink, SK[1], .12*k))
    for i in range(11):
        yb = 12 - round(i*.30)
        for k in range(3 if 1 < i < 8 else 2): P(18+i, yb+k, lerp(ink, SK[1], .12*k))
    # eyes: half closed, black iris, wet highlight
    def eye(x0, y0, w):
        for i in range(w): P(x0+i, y0, ink)
        for i in range(1, w-1):
            P(x0+i, y0+1, hexc("b9aeb0")); P(x0+i, y0+2, hexc("8d8286") if 1 < i < w-2 else SK[1])
        for i in range(2, 6):
            P(x0+i, y0+1, ink); P(x0+i, y0+2, ink)
        P(x0+4, y0+1, (255, 255, 255)); P(x0+3, y0+2, hexc("5c1020"))
        for i in range(1, w-1): D(x0+i, y0+3, .55)
        for i in range(2, w-2): D(x0+i, y0+5, .72)
        t.gl(X+x0+4, Y+y0+1, (255, 235, 235)); t.gl(X+x0+3, Y+y0+1, (200, 18, 44)); t.gl(X+x0+3, Y+y0+2, (200, 18, 44)); t.gl(X+x0+4, Y+y0+2, (120, 8, 26))
    eye(5, 15, 8); eye(18, 14, 9)
    # nose: bridge light, side shadow, nostrils
    for y in range(13, 22):
        P(16, y, skin(.86)); P(17, y, skin(.80)); D(13, y, .62); D(14, y, .78)
    for x in range(12, 20): D(x, 22, .55)
    for x in (13, 14, 17, 18): P(x, 22, ink)
    # moustache painted under the 3D one
    for x in range(5, 27):
        d = abs(x-15.6); y0 = 23+round((d/10.5)**1.6*3)
        for k in range(4 if d < 7 else 3 if d < 9.5 else 2): P(x, y0+k, lerp(ink, SK[1], .10+.10*((x*7+k*3) % 3)))
    P(15, 23, skin(.45)); P(16, 23, skin(.5))
    # lips and chin
    for x in range(11, 22): P(x, 27, hexc("2c1c20"))
    for x in range(12, 21): P(x, 28, hexc("8a6a6b") if x > 13 else hexc("5f484b"))
    for x in range(13, 20): P(x, 29, hexc("6d5254"))
    for x in range(13, 20): D(x, 30, .62)
    # stray curls drawn over the forehead
    for pts in ([(17,0),(18,1),(19,2),(20,3),(21,4),(21,5),(20,6),(19,7),(18,7)], [(10,0),(9,1),(8,2),(8,3),(9,4),(10,5)], [(24,0),(25,1),(26,2),(26,3),(25,4)], [(14,0),(13,1),(13,2),(14,3)]):
        for (x, y) in pts: P(x, y, ink); D(min(31, x+1), y, .6)

    # ---- curly hair shell (transparent over the face)
    h = faces(32, 0, 8, 8, 8)
    def curl(u, v):
        k = math.sin(u*31+math.sin(v*23)*2.2)*math.sin(v*29+math.sin(u*19)*2.0)
        return lerp(hexc("07050a"), hexc("3a313d"), max(0, k)**1.4*.9)
    for side in ("top", "back"): t.fill(*h[side], curl, 3)
    def sidehair(u, v): return curl(u, v)
    for side, flip in (("right", False), ("left", True)):
        x, y, w, hh = h[side]
        for j in range(hh*S):
            for i in range(w*S):
                u, v = (i+.5)/(w*S), (j+.5)/(hh*S); uu = 1-u if flip else u     # uu: 0 back, 1 front
                edge = .98-.75*max(0, uu-.35)/.65 + .05*math.sin(i*1.3)
                if v < edge: t.px(x*S+i, y*S+j, curl(u, v))
    x, y, w, hh = h["front"]
    for i in range(w*S):
        depth = 4+2.2*math.sin(i*.9)+1.6*math.sin(i*2.1+1)+(3.5 if i < 4 or i > 27 else 0)+(5 if i < 2 or i > 29 else 0)
        for j in range(int(depth)): t.px(x*S+i, y*S+j, curl(i/32, j/32))
    t.fill(64, 0, 12, 6, curl, 3); t.fill(78, 0, 4, 4, lambda u, v: lerp(hexc("08060a"), hexc("3a313d"), .4*(u > .5)), 2)
    t.fill(84, 0, 5, 3, lambda u, v: skin(.55+.3*u-.25*(v > .7)), 4)                                       # nose
    t.fill(64, 8, 7.2, 2, lambda u, v: lerp(hexc("0a0709"), hexc("3b3034"), .5*(math.sin(u*60) > .4)), 3)   # moustache
    t.fill(76, 8, 2, 1.5, hexc("e8e6f2"), 4)                                                               # nose ring
    for j in range(6):
        for i in range(8): t.gl(76*S+i, 8*S+j, (70, 70, 90))

    # ---- shirt under the coat
    b = faces(0, 16, 8, 12, 4)
    for k in b: t.fill(*b[k], hexc("0f0c14"), 3)
    bx, by, bw, bh = b["front"]
    def shirt(u, v):
        if v < .28 and abs(u-.5) < .24*(1-v/.28): return skin(.62-.35*abs(u-.5)*4)     # open neck
        return lerp(hexc("0d0b12"), hexc("1f1a28"), .5+.5*math.sin(v*40))
    t.fill(bx, by, bw, bh, shirt, 3)
    # silver chains and the pendant: a tiny black hole
    for q, off in ((9, 13), (6, 9)):
        for i in range(-q, q+1):
            yy = int(by*S+3+off*(1-(i/q)**2)); t.px(bx*S+16+i, yy, SILVER if i % 2 else hexc("777286"))
    for j in range(-3, 4):
        for i in range(-3, 4):
            r = math.hypot(i, j)
            if r < 3.6:
                t.px(bx*S+16+i, by*S+18+j, hexc("050308") if r < 2.2 else hexc("ffb060"))
                if r >= 2.2: t.gl(bx*S+16+i, by*S+18+j, (255, 120, 60))
    # ---- coat shell, open at the front
    c = faces(24, 16, 8, 12, 4)
    def cloth(u, v): return lerp(COAT, COAT2, .35+.35*math.sin(u*9+v*2)*math.sin(v*5+u*3))
    for side in ("right", "left", "back", "top", "bottom"): t.fill(*c[side], cloth, 3)
    cx, cy, cw, ch = c["front"]
    for j in range(ch*S):
        v = j/(ch*S); gap = 6.5-2.5*v+1.2*math.sin(v*3)
        for i in range(cw*S):
            d = abs(i-15.5)
            if d > gap:
                col = cloth(i/32, v)
                if d < gap+4 and v < .62: col = lerp(TRIM, CRIM, .18) if d > gap+1 else hexc("5a3d78")
                t.px(cx*S+i, cy*S+j, tuple(k+rng.normal(0, 3) for k in col))
                if d < gap+1: t.gl(cx*S+i, cy*S+j, (110, 12, 40))
    for k in range(4):
        for s in (-1, 1):
            X0, Y0 = cx*S+16+s*12-(s > 0), cy*S+20+k*7
            for i in range(2):
                for j in range(2): t.px(X0+i, Y0+j, SILVER if i+j < 2 else hexc("6a6478"))
    bat(t, c["back"][0]*S+16, c["back"][1]*S+15, 13, CRIM)      # big bat on the back
    # ---- collar with crimson lining
    k = faces(0, 40, 10, 6, 1)
    t.fill(*k["back"], cloth, 3); t.fill(*k["top"], hexc("5a3d78"), 3); t.fill(*k["right"], cloth, 2); t.fill(*k["left"], cloth, 2); t.fill(*k["bottom"], cloth, 2)
    t.fill(*k["front"], lambda u, v: lerp(hexc("6d0f26"), hexc("2a0712"), v), 5)
    k = faces(24, 40, .6, 5, 5); t.fill(24, 40, 12, 10, lambda u, v: lerp(hexc("4a0c1c"), hexc("1b1424"), u), 4)
    # ---- arms: right in a coat sleeve, left bare and tattooed
    for (u, v) in ((48, 16),):
        a = faces(u, v, 4, 12, 4)
        for side in a: t.fill(*a[side], lambda uu, vv: skin(.62-.5*abs(uu-.5)) if vv > .84 or side == "bottom" else hexc("120e18"), 4)
    a = faces(80, 16, 4, 12, 4)
    for side in ("right", "front", "left", "back"):
        x, y, w, hh = a[side]; t.fill(x, y, w, hh*.80, cloth, 3)
        for i in range(int(w*S)):
            for j in range(3):
                yy = int((y+hh*.80)*S)-1-j; t.px(int(x*S)+i, yy, hexc("5a3d78") if j != 1 else CRIM)
                if j == 1: t.gl(int(x*S)+i, yy, (150, 16, 50))
    t.fill(*a["top"], cloth, 3)
    a = faces(64, 16, 4, 12, 4)
    for n, side in enumerate(("right", "front", "left", "back")):
        x, y, w, hh = a[side]; base = (.30, .66, .72, .38)[n]
        t.fill(x, y, w, hh, lambda u, v: skin(base-.35*abs(u-.5)-.12*v), 4)
        X0, Y0 = x*S, y*S
        # script-like tattoo lines, a few of them burning
        for row in range(6, 40, 5):
            burn = (row//5+n) % 3 == 0; px = 1
            while px < 15:
                L = int(rng.integers(2, 5)); yy = row
                for i in range(L):
                    yy += int(rng.integers(-1, 2)); yy = max(row-2, min(row+2, yy))
                    if px+i < 15:
                        t.px(X0+px+i, Y0+yy, hexc("14080e"))
                        if burn: t.gl(X0+px+i, Y0+yy, (215, 24, 56))
                px += L+1
    t.fill(*a["top"], skin(.5), 4); t.fill(*a["bottom"], skin(.45), 4)
    # ---- pauldrons + spikes
    p = (0, 50, 24, 10)
    t.fill(*p, lambda u, v: lerp(hexc("1c1526"), hexc("4a3a5e"), .5+.5*math.sin(u*37)*math.sin(v*11)), 4)
    for i in range(0, 24*S):
        yy = 57*S+2; t.px(i, yy, SILVER); 
        if i % 9 < 3: t.gl(i, yy+2, (170, 20, 60)); t.px(i, yy+2, CRIM)
    t.fill(24, 52, 4, 5, lambda u, v: lerp(hexc("d9d4e6"), hexc("3a3048"), v), 5)
    # ---- coat tails
    for (u, v, w, hh, d, lower) in ((52, 34, 9.6, 7, 1, False), (52, 43, 10.8, 6, 1, True), (36, 34, 3.4, 10, .8, True)):
        q = faces(u, v, w, hh, d)
        t.fill(u, v, 2*(w+d), hh+d, cloth, 3)
        for side in ("front", "back"):
            x, y, ww, h2 = q[side]; W, H = int(ww*S), int(h2*S); X0, Y0 = int(x*S), int(y*S)
            if side == "front" and w > 5: t.fill(x, y, ww, h2, lambda a, b_: lerp(hexc("5a0d20"), hexc("20060d"), b_), 4)  # lining
            if lower:   # ragged hem with a glowing edge
                for i in range(W):
                    cut = int(3+2.6*math.sin(i*.55)+2*math.sin(i*1.7+u))
                    for j in range(max(0, cut)): t.a[Y0+H-1-j, X0+i, 3] = 0
                    yy = Y0+H-1-max(0, cut); t.px(X0+i, yy, CRIM); t.gl(X0+i, yy, (150, 14, 44))
    # ---- legs
    a = faces(96, 16, 4, 12, 4)
    for side in ("right", "front", "left", "back"):
        x, y, w, hh = a[side]
        t.fill(x, y, w, hh, lambda u, v: lerp(hexc("0d0b12"), hexc("1d1825"), .5+.5*math.sin(u*8)) if v < .5 else lerp(hexc("08060b"), hexc("2a2333"), .35+.5*(u < .4)), 3)
        for k in (.50, .62, .74):
            for i in range(int(w*S)): t.px(int(x*S)+i, int((y+hh*k)*S), hexc("4a3f58"))
            t.px(int(x*S)+8, int((y+hh*k)*S), SILVER); t.px(int(x*S)+9, int((y+hh*k)*S), SILVER)
        for i in range(int(w*S)): t.px(int(x*S)+i, int((y+hh)*S)-1, hexc("5a3d78"))
    t.fill(*a["bottom"], VOID, 2); t.fill(*a["top"], VOID, 2)
    # ---- wings
    bone = lambda u, v: lerp(hexc("0e0a14"), hexc("4b3d5c"), .5+.5*math.sin(u*70)*(v > .3))
    t.fill(0, 62, 36, 3.2, bone, 4); t.fill(0, 68, 44, 2.6, bone, 4); t.fill(64, 12, 5, 4, lambda u, v: lerp(hexc("d9d4e6"), hexc("3a3048"), v), 4)
    wing(t, 0, 76, 16, 20, False); wing(t, 40, 76, 20, 24, True)
    return t

def bat(t, cx, cy, r, glow):
    """bat silhouette, r = half span in pixels"""
    n = max(3, r)
    for x in range(-n, n+1):
        a = abs(x)/n
        top = -r*.42*math.sin(min(1, a*1.15)*math.pi*.5)**.5*(1-.55*a) - (r*.28 if .06 < a < .20 else 0)
        bot = r*(.42-.30*a) - abs(math.sin(a*math.pi*3))*r*.16 if a > .12 else r*.55
        for y in range(int(round(top)), int(round(bot))+1):
            edge = y in (int(round(top)), int(round(bot))) or abs(x) == n
            t.px(cx+x, cy+y, lerp(VOID, glow, .55 if edge else .16))
            if edge: t.gl(cx+x, cy+y, tuple(k*.8 for k in glow))
            else: t.gl(cx+x, cy+y, tuple(k*.10 for k in glow))

def wing(t, u, v, w, h, outer):
    W, H = w*S, h*S
    mask = Image.new("L", (W, H), 0); d = ImageDraw.Draw(mask)
    # tip side is x=0, body side is x=W
    if outer: tips = [(0, 10), (6, int(H*.55)), (int(W*.42), H-3), (W-1, int(20*S))]; origin = (W-1, 0)
    else: tips = [(0, 20*S-1), (int(W*.52), int(H*.94)), (W-1, int(H*.66))]; origin = (0, 0)
    poly = [origin] if outer else [(W-1, 0), (0, 0)]
    pts = list(reversed(tips)) if outer else tips
    out = [pts[0]]
    for a, b in zip(pts, pts[1:]):       # scalloped edge
        mx, my = (a[0]+b[0])/2, (a[1]+b[1])/2; mx += (origin[0]-mx)*.26; my += (origin[1]-my)*.26
        for k in range(1, 13):
            q = k/12; out.append(((1-q)**2*a[0]+2*q*(1-q)*mx+q*q*b[0], (1-q)**2*a[1]+2*q*(1-q)*my+q*q*b[1]))
    d.polygon(poly+out, fill=255)
    if outer: d.polygon([(W-1, 0), (0, 0), (0, 10), (W-1, 30)], fill=255)
    m = np.asarray(mask) > 0
    fingers = Image.new("L", (W, H), 0); fd = ImageDraw.Draw(fingers)
    for p in tips: fd.line([origin, p], fill=255, width=3)
    fm = np.asarray(fingers) > 0
    img = np.zeros((H, W, 4), np.float32); gl = np.zeros((H, W, 3), np.float32)
    for y in range(H):
        for x in range(W):
            if not m[y, x]: continue
            dist = math.hypot(x-origin[0], y-origin[1])/math.hypot(W, H)
            n = .5+.5*math.sin(x*.16+math.sin(y*.11)*2)*math.sin(y*.13+math.sin(x*.09)*2)
            c = lerp(hexc("120a1c"), hexc("3d1650"), dist*.75+.25*n)
            edge = not (0 < x < W-1 and 0 < y < H-1) or not (m[max(0, y-1):y+2, max(0, x-1):x+2].all())
            if edge and y > 2 and (outer or 0 < x < W-1): c = CRIM; gl[y, x] = (170, 18, 52)
            if fm[y, x]: c = lerp(hexc("0c0812"), hexc("54436a"), .5+.5*math.sin(dist*60)); 
            img[y, x] = (*[k+rng.normal(0, 3) for k in c], 255)
    # veins and stars in the membrane
    for _ in range(9 if outer else 6):
        x, y = rng.integers(8, W-8), rng.integers(8, H-8); a = math.atan2(y-origin[1], x-origin[0])
        for k in range(int(rng.integers(10, 26))):
            a += rng.normal(0, .35); x += math.cos(a)*1.3; y += math.sin(a)*1.3; X, Y = int(x), int(y)
            if 0 <= X < W and 0 <= Y < H and m[Y, X] and not fm[Y, X]: img[Y, X, :3] = (110, 20, 60); gl[Y, X] = (95, 10, 40)
    for _ in range(70 if outer else 45):
        X, Y = int(rng.integers(0, W)), int(rng.integers(0, H))
        if m[Y, X] and not fm[Y, X]:
            c = [(255, 230, 255), (190, 130, 255), (255, 120, 150)][int(rng.integers(0, 3))]; k = rng.uniform(.35, 1); img[Y, X, :3] = c; gl[Y, X] = tuple(q*k for q in c)
    for (ox, im, gg) in ((u, img, gl), (u+w, img[:, ::-1], gl[:, ::-1])):
        t.a[v*S:v*S+H, ox*S:ox*S+W] = im; t.g[v*S:v*S+H, ox*S:ox*S+W] = gg

# =========================================================== effects
def smooth(a, b, x): x = np.clip((x-a)/(b-a), 0, 1); return x*x*(3-2*x)
def grid(n): y, x = np.mgrid[0:n, 0:n]; x = (x+.5)/n*2-1; y = (y+.5)/n*2-1; return x, y, np.hypot(x, y), np.arctan2(y, x)

def effects():
    env = T+"environment/black_hole_"
    for src, dst in (("halo", "void_halo"), ("disk", "void_disk")):     # additive entity shader ignores alpha: premultiply
        a = np.asarray(Image.open(env+src+".png").convert("RGBA").resize((256, 256), Image.LANCZOS)).astype(np.float32)
        rgb = a[..., :3]*(a[..., 3:]/255)*(1.0 if src == "disk" else .55)
        if src == "disk": rgb *= np.array([1.05, .72, .95])
        save(Image.fromarray(rgb.clip(0, 255).astype(np.uint8), "RGB").convert("RGBA"), "entity/"+dst)
    save(Image.open(env+"core.png").convert("RGBA").resize((256, 256), Image.LANCZOS), "entity/void_core")
    # rune circle
    n = 256; x, y, r, th = grid(n); v = np.zeros((n, n))
    ring = lambda c, w: np.exp(-((r-c)/w)**2)
    v += 1.1*ring(.965, .012)+.8*ring(.90, .007)+.7*ring(.70, .008)+.5*ring(.30, .008)
    im = Image.new("L", (n*2, n*2), 0); d = ImageDraw.Draw(im); C = n; q = lambda a, R: (C+math.cos(a)*R*C, C+math.sin(a)*R*C)
    for off in (0, 1):                                  # seven-pointed star, one point per deadly sin
        pts = [q(-math.pi/2+k*3*2*math.pi/7, .69) for k in range(8)]
        d.line(pts, fill=210, width=5)
    for k in range(37):                                 # 37 runes
        a = k*2*math.pi/37; r0, r1 = .735, .865; pr = np.random.default_rng(k)
        p = [q(a+pr.uniform(-.05, .05), pr.uniform(r0, r1)) for _ in range(4)]
        d.line([q(a, r0)]+p[:2]+[q(a+pr.uniform(-.04, .04), r1)], fill=230, width=4); d.line(p[2:], fill=230, width=4)
    v += np.asarray(im.resize((n, n), Image.LANCZOS))/255
    v += .10*np.clip(1-r, 0, 1); v[r > .995] = 0
    save(Image.fromarray((np.dstack([v*255, v*200, v*255])).clip(0, 255).astype(np.uint8), "RGB").convert("RGBA"), "entity/sin_sigil")
    f = (.25+.75*smooth(.5, 1, r))*(r < .99)*(.75+.25*np.sin(th*7+r*14))
    save(Image.fromarray((np.dstack([f*200, f*110, f*200])).clip(0, 255).astype(np.uint8), "RGB").convert("RGBA"), "entity/sin_sigil_fill")
    yy, xx = np.mgrid[0:128, 0:64]; xx = (xx+.5)/64*2-1; yy = (yy+.5)/128
    b = np.exp(-(xx/.22)**2)+.5*np.exp(-(xx/.55)**2)*(.6+.4*np.sin(xx*22+yy*9)); b *= yy**.55*smooth(1, .75, np.abs(xx))
    save(Image.fromarray((np.dstack([b*255, b*b*120, b*190])).clip(0, 255).astype(np.uint8), "RGB").convert("RGBA"), "entity/sin_pillar")

def void_bat():
    t = Tex(32, 32)
    t.fill(0, 0, 16, 8, lambda u, v: lerp(hexc("0b0810"), hexc("352742"), .5+.5*math.sin(u*40)*math.sin(v*18)), 4)
    f = faces(0, 0, 3, 3, 5)["front"]
    for s in (2, 8):
        for i in range(2):
            for j in range(2): t.px(f[0]*S+s+i, f[1]*S+4+j, (255, 60, 80)); t.gl(f[0]*S+s+i, f[1]*S+4+j, (255, 60, 80))
    t.fill(16, 0, 4, 3, hexc("2a1c34"), 4)
    # wing membrane lies in the box's top (u 0..10) and bottom (u 10..20) faces
    W, H = 40, 32
    for y in range(H):
        for x in range(W):
            a = 1-x/W                                    # 0 body, 1 tip
            top = 3+10*a**2; bot = 29-13*a**1.5-abs(math.sin(a*math.pi*3))*5
            if top <= y <= bot:
                e = y-top < 1.2 or bot-y < 1.2
                c = lerp(hexc("150c1e"), hexc("461a58"), a); c = CRIM if e and bot-y < 1.2 else hexc("5b4870") if e else c
                for X in (x, 40+(W-1-x)) if False else (x, 40+x):
                    t.px(X, 8*S+y, c)
                    if e: t.gl(X, 8*S+y, (160, 20, 60))
    save(t.image(), "entity/void_bat"); save(t.image(True), "entity/void_bat_glow")

# =========================================================== outfits
def heart(t, cx, cy, s, c):
    for y in range(-s, s+1):
        for x in range(-s, s+1):
            X, Y = x/s*1.25, -y/s*1.25+.1
            if (X*X+Y*Y-1)**3-X*X*Y**3 < 0: t.px(cx+x, cy+y, c)
W0 = hexc("f4f0fb"); W1 = hexc("cfc6e2"); K0 = hexc("120d1a"); K1 = hexc("2c2140"); PINK = hexc("ff4fa8"); PINK2 = hexc("ff9ccf")

def sheen(a, b, k=9): return lambda u, v: lerp(a, b, .5+.5*math.sin(u*k+v*3))
def bunny():
    t = Tex(64, 64)
    # everything is swapped: white satin top, black sleeves and tights, neon edges
    t.fill(0, 0, 22, 6, sheen(K0, K1), 4)
    for u, h, w in ((0, 7, 3), (10, 4, 3)):
        f = faces(u, 6, w, h, 1); t.fill(u, 6, 2*(w+1), h+1, sheen(W1, W0), 3)
        x, y, ww, hh = f["front"]
        t.fill(x+.75, y+(.75 if u == 10 else 0), ww-1.5, hh-(.75 if u == 10 else 0), lambda a, b: lerp(PINK, PINK2, b), 4)
    t.fill(20, 0, 7.2, 3, sheen(hexc("b01468"), PINK, 14), 4); t.fill(30, 0, 5, 3, PINK2, 4)
    t.fill(36, 0, 15, 8, lambda u, v: lerp(W1, W0, rng.random()), 5)
    f = faces(16, 16, 8, 12, 4)
    for s in f: t.fill(*f[s], sheen(W1, W0, 12), 3)
    x, y, w, h = f["front"]; X, Y = x*S, y*S
    for j in range(h*S):                                              # black side panels and corset seams
        for i in list(range(0, 5-int(3*math.sin(j/47*math.pi)))): 
            t.px(X+i, Y+j, K1); t.px(X+31-i, Y+j, K1)
        for i in (10, 21): t.px(X+i, Y+j, hexc("b3a8cb"))
    for k in range(5):                                                # lacing
        for i in range(7): t.px(X+12+i, Y+18+k*5+abs(i-3), PINK); 
    for i in range(32): t.px(X+i, Y, K0); t.px(X+i, Y+1, PINK); t.px(X+i, Y+46, PINK); t.px(X+i, Y+47, K0)
    heart(t, X+25, Y+9, 3, PINK)
    x, y, w, h = f["back"]
    for i in range(w*S): t.px(x*S+i, y*S, K0); t.px(x*S+i, y*S+1, PINK)
    for k in range(7):
        for i in range(9): t.px(x*S+11+i, y*S+6+k*5+abs(i-4), PINK if k % 2 else K1)
    f = faces(40, 16, 4, 12, 4)
    for s in f: t.fill(*f[s], sheen(K0, K1, 10), 3)
    for s in ("right", "front", "left", "back"):
        x, y, w, h = f[s]
        for i in range(w*S):
            for j, c in ((0, PINK), (1, K0), (40, W0), (41, W0), (42, W1), (43, PINK), (44, W0), (45, W0), (46, W1), (47, W1)): t.px(x*S+i, y*S+j, c)
    f = faces(0, 16, 4, 12, 4)
    for s in ("right", "front", "left", "back"):
        x, y, w, h = f[s]
        t.fill(x, y, w, h, sheen(K0, K1, 10), 2)
        for j in range(h*S):
            for i in range(w*S):
                if (i+j) % 6 == 0 or (i-j) % 6 == 0: t.px(x*S+i, y*S+j, hexc("46355f"))
        for i in range(w*S): t.px(x*S+i, y*S+9, PINK); t.px(x*S+i, y*S+10, W0)
    t.fill(*f["top"], K0, 2)
    f = faces(16, 32, 8, 4, 4); 
    for s in f: t.fill(*f[s], sheen(K0, K1, 14), 3)
    f = faces(0, 34, 4, 5, 4)
    for s in f: t.fill(*f[s], sheen(W1, W0, 9), 3)
    x, y, w, h = f["front"]
    for k in range(3):
        for i in range(7): t.px(x*S+4+i, y*S+4+k*5+abs(i-3), PINK)
    for s in ("right", "front", "left", "back"):
        x, y, w, h = f[s]
        for i in range(w*S): 
            for j in range(3): t.px(x*S+i, (y+h)*S-1-j, K0)
    t.fill(0, 48, 11, 4, sheen(W1, W0), 3); t.fill(16, 44, 20, 6.5, lambda u, v: lerp(W1, W0, rng.random()), 5)
    save(t.image(), "models/armor/bunny_outfit")

def maid():
    t = Tex(128, 128)
    f = faces(0, 0, 8, 12, 4)
    for s in f: t.fill(*f[s], sheen(K0, hexc("241a36"), 10), 3)
    x, y, w, h = f["front"]; X, Y = x*S, y*S
    for j in range(h*S):                       # white bib with frills
        half = 8+3*(j/48)
        for i in range(32):
            d = abs(i-15.5)
            if 9 < j and d < half: t.px(X+i, Y+j, lerp(W1, W0, .6+.4*math.sin(i*.8)))
            if 6 < j < 40 and half <= d < half+2+(j % 4 < 2): t.px(X+i, Y+j, W0)
    for i in range(32):
        for j in range(5):
            if j < 3+(i % 4 < 2): t.px(X+i, Y+j, W0 if j else W1)     # collar
    for k in range(4):
        for a in range(2):
            for b in range(2): t.px(X+15+a, Y+17+k*7+b, VIO)
    for s in ("right", "left", "back"):
        x, y, w, h = f[s]
        for i in range(w*S):
            for j in range(4):
                if j < 2+(i % 4 < 2): t.px(x*S+i, y*S+j, W0)
    for s in ("right", "front", "left", "back"):
        x, y, w, h = f[s]
        for i in range(w*S):
            for j in range(35, 40): t.px(x*S+i, y*S+j, hexc("7b2ff0") if j in (36, 37, 38) else hexc("4a1b96"))    # sash
    def star(X0, Y0, W, H, n):
        for _ in range(n):
            x, y = X0+int(rng.integers(0, W)), Y0+int(rng.integers(0, H)); t.px(x, y, [(255, 255, 255), (200, 150, 255), (150, 110, 255)][int(rng.integers(0, 3))])
    for (u, v, w, h, d, k) in ((0, 18, 10, 3, 6, 0), (0, 28, 12, 3, 8, 1), (0, 40, 14, 3, 10, 2)):
        f = faces(u, v, w, h, d); lo, hi = lerp(K0, hexc("2a1048"), k/2), lerp(hexc("1d1430"), hexc("4a1b86"), k/2)
        for s in f: t.fill(*f[s], lambda a, b: lerp(lo, hi, (.5+.5*math.sin(a*w*2.4))*.7+.3*b), 3)
        for s in ("right", "front", "left", "back"):
            x, y, ww, hh = f[s]; star(int(x*S), int(y*S), int(ww*S), int(hh*S), 6+6*k)
    f = faces(0, 54, 15.2, 1.4, 11.2)
    t.fill(0, 54, 53, 13, W1, 3)
    x, y, w, h = 0, 54+11.2, 52.8, 1.4
    for i in range(int(w*S)):
        for j in range(6):
            Yp = int(y*S)+j
            if j > 2+2*abs(math.sin(i*.45))+1: t.px(i, Yp, W0, 0)
            else: t.px(i, Yp, W0 if j else hexc("b48cff"))
    f = faces(56, 0, 7, 8.6, .7)
    t.fill(56, 0, 15.4, 9.3, lambda a, b: lerp(W1, W0, .6+.4*math.sin(a*70)), 3)
    for s in ("front", "back"):
        x, y, w, h = f[s]; X, Y, W, H = int(x*S), int(y*S), int(w*S), int(h*S)
        for j in range(H):
            for i in range(W):
                d = abs(i-(W-1)/2)/(W/2); lim = 1-.10*(j % 6 < 3)
                if (j/H > .68 and d**2+((j/H-.68)/.32)**2 > lim): t.a[Y+j, X+i, 3] = 0
                elif d > lim-.10: t.px(X+i, Y+j, W0)
        heart(t, X+W//2, Y+H-13, 5, VIO); bat(t, X+W//2, Y+9, 7, hexc("5b2bb0"))
    t.fill(56, 14, 9, 3, sheen(hexc("5a1fd0"), hexc("b48cff"), 14), 3); t.fill(66, 14, 8, 4, hexc("e6d8ff"), 4)
    t.fill(56, 20, 14, 5.4, lambda a, b: lerp(W1, W0, .5+.5*math.sin(a*40+b*4)), 3); t.fill(72, 20, 6, 9.2, lambda a, b: lerp(W1, W0, .5+.5*math.sin(a*30)), 3)
    for (u, v, h, c0, c1) in ((56, 32, 4, K0, hexc("2f2248")), (56, 42, 1, W1, W0), (76, 32, 2, W1, W0)):
        f = faces(u, v, 4, h, 4)
        for s in f: t.fill(*f[s], sheen(c0, c1, 16), 3)
    save(t.image(), "models/armor/maid_dress")

# =========================================================== item icons (32x32, animated like the void set)
def art(rows, pal): 
    im = np.zeros((32, 32, 4), np.uint8); oy = (32-len(rows))//2
    for y, r in enumerate(rows):
        ox = (32-len(r))//2
        for x, c in enumerate(r):
            if c in pal: im[y+oy, x+ox] = (*hexc(pal[c]), 255)
    return im
def outline(im, c=(8, 5, 14)):
    a = im[..., 3] > 0; o = np.zeros_like(a)
    for dy, dx in ((0, 1), (1, 0), (0, -1), (-1, 0)): o |= np.roll(a, (dy, dx), (0, 1))
    r = im.copy(); r[o & ~a] = (*c, 255); return r
def animate(im, name, tint, frames=16, dust=9, ft=3):
    sheet = np.zeros((32*frames, 32, 4), np.uint8); r = np.random.default_rng(len(name)*7)
    solid = im[..., 3] > 0; dark = im[..., :3].astype(int).sum(-1) < 60; y, x = np.mgrid[0:32, 0:32]
    ps = [(r.integers(1, 31), r.integers(0, 32), r.integers(0, frames)) for _ in range(dust)]
    for f in range(frames):
        fr = im.copy().astype(np.float32); pos = -10+f*84/frames; band = np.exp(-((x+y-pos)/2.4)**2)*.75
        k = (band*(solid & ~dark))[..., None]; fr[..., :3] = fr[..., :3]*(1-k)+255*k
        for (px, py, ph) in ps:
            q = (f+ph) % frames; yy = int(py-q*.8) % 32
            if not solid[yy, px] and q < frames*.7: fr[yy, px] = (*tint, 255)
        sheet[f*32:(f+1)*32] = fr.clip(0, 255).astype(np.uint8)
    save(Image.fromarray(sheet, "RGBA"), "item/"+name)
    json.dump({"animation": {"frametime": ft}}, open(T+"item/"+name+".png.mcmeta", "w"))
    json.dump({"parent": "minecraft:item/generated", "textures": {"layer0": "scxrs_everything:item/"+name}}, open(ROOT+"/models/item/"+name+".json", "w"), indent=1)

def icons():
    from cairocffi import ImageSurface, Context, FORMAT_ARGB32, ANTIALIAS_NONE
    def canvas():
        s = ImageSurface(FORMAT_ARGB32, 32, 32); c = Context(s); c.set_antialias(ANTIALIAS_NONE); return s, c
    def arr(s): a = np.frombuffer(bytes(s.get_data()), np.uint8).reshape(32, 32, 4); return a[..., [2, 1, 0, 3]].copy()
    def poly(c, pts, col):
        c.set_source_rgb(*[k/255 for k in hexc(col)]); c.move_to(*pts[0]); [c.line_to(*p) for p in pts[1:]]; c.close_path(); c.fill()
    m = lambda pts: [(32-x, y) for x, y in pts]
    def both(c, pts, col): poly(c, pts, col); poly(c, m(pts), col)
    # ears
    s, c = canvas()
    poly(c, [(6, 2), (11, 1), (14, 9), (14, 22), (9, 22), (6, 12)], "f4f0fb"); poly(c, [(8, 5), (11, 5), (12, 11), (12, 20), (10, 20), (8, 12)], "ff4fa8")
    poly(c, [(18, 22), (18, 8), (21, 3), (28, 5), (30, 13), (25, 14), (23, 22)], "f4f0fb"); poly(c, [(20, 20), (20, 9), (22, 6), (26, 7), (27, 11), (22, 11), (21, 20)], "ff4fa8")
    poly(c, [(28, 5), (30, 13), (25, 14), (27, 10)], "cfc6e2")
    poly(c, [(3, 30), (4, 24), (9, 21), (23, 21), (28, 24), (29, 30), (26, 30), (25, 26), (22, 24), (10, 24), (7, 26), (6, 30)], "2c2140")
    animate(outline(arr(s)), "reverse_bunny_ears", (255, 110, 190))
    # top
    s, c = canvas()
    both(c, [(9, 6), (4, 8), (2, 24), (6, 25), (9, 14)], "2c2140"); both(c, [(2, 22), (2, 25), (6, 26), (6, 23)], "f4f0fb")
    poly(c, [(9, 6), (23, 6), (24, 14), (22, 19), (24, 28), (8, 28), (10, 19), (8, 14)], "f4f0fb")
    both(c, [(9, 6), (11, 6), (11, 14), (12, 19), (11, 28), (8, 28), (10, 19), (8, 14)], "cfc6e2")
    for k in range(4): both(c, [(13, 14+k*3), (16, 16+k*3), (16, 17+k*3), (13, 15+k*3)], "ff4fa8")
    both(c, [(16, 7), (11, 4), (11, 10)], "ff4fa8"); poly(c, [(15, 6), (17, 6), (17, 9), (15, 9)], "ff9ccf"); poly(c, [(8, 27), (24, 27), (24, 28), (8, 28)], "ff4fa8")
    animate(outline(arr(s)), "reverse_bunny_top", (255, 110, 190))
    # tights
    s, c = canvas()
    poly(c, [(8, 3), (24, 3), (26, 29), (18, 29), (16, 11), (14, 29), (6, 29)], "2c2140"); both(c, [(8, 3), (10, 3), (9, 29), (6, 29)], "1b1428")
    a = arr(s); yy, xx = np.mgrid[0:32, 0:32]; net = (a[..., 3] > 0) & (((xx+yy) % 5 == 0) | ((xx-yy) % 5 == 0)) & (yy > 9); a[net, :3] = hexc("5b4580")
    a[8][a[8][:, 3] > 0, :3] = hexc("ff4fa8"); a[9][a[9][:, 3] > 0, :3] = hexc("f4f0fb")
    for (dx, dy) in [(i, j) for i in range(-3, 4) for j in range(-3, 4) if i*i+j*j < 11]: a[7+dy, 26+dx] = (*hexc("f4f0fb" if dx+dy < 2 else "cfc6e2"), 255)
    animate(outline(a), "reverse_bunny_tights", (255, 110, 190))
    # boots
    s, c = canvas()
    for ox in (0, 15):
        poly(c, [(4+ox, 7), (12+ox, 7), (12+ox, 21), (14+ox, 24), (14+ox, 28), (3+ox, 28), (4+ox, 20)], "f4f0fb"); poly(c, [(4+ox, 7), (6+ox, 7), (6+ox, 28), (3+ox, 28), (4+ox, 20)], "cfc6e2")
        poly(c, [(3+ox, 27), (14+ox, 27), (14+ox, 29), (3+ox, 29)], "2c2140"); poly(c, [(3+ox, 4), (13+ox, 4), (13+ox, 8), (3+ox, 8)], "ff9ccf")
        for k in range(3): poly(c, [(8+ox, 11+k*4), (12+ox, 11+k*4), (12+ox, 12+k*4), (8+ox, 12+k*4)], "ff4fa8")
    animate(outline(arr(s)), "reverse_bunny_boots", (255, 110, 190))
    # maid dress
    s, c = canvas()
    both(c, [(11, 5), (5, 6), (4, 12), (9, 13), (12, 9)], "3a2a5a"); both(c, [(4, 11), (4, 13), (9, 14), (9, 12)], "f4f0fb")
    poly(c, [(11, 4), (21, 4), (21, 14), (29, 28), (3, 28), (11, 14)], "241a36"); both(c, [(11, 14), (3, 28), (7, 28), (12, 16)], "4a1b86")
    poly(c, [(2, 27), (30, 27), (31, 30), (1, 30)], "f4f0fb")
    poly(c, [(13, 5), (19, 5), (20, 14), (23, 24), (16, 27), (9, 24), (12, 14)], "f4f0fb"); both(c, [(13, 5), (12, 14), (9, 24), (11, 25), (13, 14)], "cfc6e2")
    poly(c, [(11, 13), (21, 13), (21, 15), (11, 15)], "7b2ff0"); both(c, [(16, 6), (12, 4), (12, 8)], "8f3bff"); both(c, [(11, 14), (6, 11), (6, 17)], "f4f0fb")
    a = arr(s)
    for i in range(1, 31, 4): a[29, i:i+2, 3] = 0
    for (dx, dy) in ((0, 0), (-1, -1), (1, -1), (-2, -1), (2, -1), (-1, 0), (1, 0), (0, 1), (-1, -2), (1, -2)): a[21+dy, 16+dx] = (*hexc("8f3bff"), 255)
    animate(outline(a), "maid_dress", (180, 120, 255))
    # uselessness essence: a grey swirl that slowly goes nowhere
    frames = 32; sheet = np.zeros((32*frames, 32, 4), np.uint8); y, x = np.mgrid[0:32, 0:32]; x = x-15.5; y = y-15.5; r = np.hypot(x, y); th = np.arctan2(y, x)
    for f in range(frames):
        ph = f/frames*2*math.pi; edge = 11.2+1.5*np.sin(th*5+ph)+.8*np.sin(th*3-ph*2); sw = .5+.5*np.sin(th*3+r*.75-ph*3)
        c0, c1 = np.array(hexc("2a2433")), np.array(hexc("a79fb8")); col = c0+(c1-c0)*(sw**2)[..., None]
        col = np.where((r < 3.1)[..., None], np.array([6, 4, 10]), col); col = np.where(((r >= 3.1) & (r < 4.3))[..., None], np.array(hexc("e6dcff")), col)
        fr = np.zeros((32, 32, 4), np.uint8); inn = r < edge; fr[..., :3] = col; fr[..., 3] = inn*255; fr[inn & (r > edge-1.2), :3] = hexc("14101b")
        for k in range(5):
            a = ph+k*2*math.pi/5; X, Y = int(15.5+math.cos(a)*14), int(15.5+math.sin(a)*14); fr[Y, X] = (*hexc("8a80a0"), 255)
        sheet[f*32:(f+1)*32] = fr
    save(Image.fromarray(sheet, "RGBA"), "item/uselessness_essence"); json.dump({"animation": {"frametime": 2}}, open(T+"item/uselessness_essence.png.mcmeta", "w"))
    json.dump({"parent": "minecraft:item/generated", "textures": {"layer0": "scxrs_everything:item/uselessness_essence"}}, open(ROOT+"/models/item/uselessness_essence.json", "w"), indent=1)
    json.dump({"parent": "minecraft:item/template_spawn_egg"}, open(ROOT+"/models/item/lord_scxr_spawn_egg.json", "w"))

if __name__ == "__main__":
    v = lord_scxr(); save(v.image(), "entity/lord_scxr"); save(v.image(True), "entity/lord_scxr_glow")
    effects(); void_bat(); bunny(); maid(); icons()
    print("textures done")

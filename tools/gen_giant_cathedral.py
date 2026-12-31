"""The Scxr Cathedral: a giant deepslate cathedral (89 x 121 blocks, towers about 90 high) where Lord Scxr sleeps.
Built as a voxel model, then cut into 32x32 tiles so world generation stays fast. North (z=0) is the apse, south the gate."""
import json, math, os, sys
import numpy as np, nbtlib
from nbtlib import Compound, List, Int, Double, String, Byte, Float
D = os.path.join(os.path.dirname(os.path.abspath(__file__)), "..", "src/main/resources/data/scxrs_everything"); M = "scxrs_everything"
W, L, H, CX, F = 89, 121, 100, 44, 2            # F = floor layer; you stand on F+1
CZ = 48; R8 = 17                                # crossing (the arena): octagon of inner radius 17
rng = np.random.default_rng(373737); PAL = ["", "minecraft:air"]; IDX = {"": 0, "minecraft:air": 1}
A = np.zeros((H, L, W), np.int32); NBT = {}
def bid(s):
    if ":" not in s.split("[")[0]: s = "minecraft:"+s
    if s not in IDX: IDX[s] = len(PAL); PAL.append(s)
    return IDX[s]
AIR = 1; inb = lambda x, y, z: 0 <= x < W and 0 <= y < H and 0 <= z < L
def put(x, y, z, s):
    x, y, z = int(round(x)), int(round(y)), int(round(z))
    if inb(x, y, z): A[y, z, x] = bid(s); NBT.pop((x, y, z), None)
def get(x, y, z): return A[int(y), int(z), int(x)] if inb(x, y, z) else 0
def soft(x, y, z, s):                            # only into empty space
    if get(x, y, z) <= 1: put(x, y, z, s)
STAIR = lambda m, face, half="bottom", shape="straight": f"{m}_stairs[facing={face},half={half},shape={shape},waterlogged=false]"
SLAB = lambda m, t="bottom": f"{m}_slab[type={t},waterlogged=false]"
WALL = lambda m: f"{m}_wall[up=true,north=none,south=none,east=none,west=none,waterlogged=false]"
B, T, P, C = "deepslate_brick", "deepslate_tile", "polished_deepslate", "cobbled_deepslate"
LANT = "soul_lantern[hanging=true,waterlogged=false]"; LANTS = "soul_lantern[hanging=false,waterlogged=false]"; CHAIN = "chain[axis=y,waterlogged=false]"
def candle(n=None, col="red"): return f"{col}_candle[candles={n or rng.integers(1, 5)},lit=true,waterlogged=false]"
Y, Z, X = np.mgrid[0:H, 0:L, 0:W]; DX = X-CX; AX = np.abs(DX); DZ = Z-CZ
def prof(u, c=.42): u = np.minimum(np.abs(u), 1); return np.sqrt(np.maximum((1+c)**2-(u+c)**2, 0))/math.sqrt((1+c)**2-c**2)

# ================================================================== 1. the space inside
S, RISE = F+20, 13; AS, ARISE = F+8, 5
BAYS = [(65, 74), (74, 83), (83, 92), (92, 101)]; CHOIR = [(20, 26), (26, 32)]; ARMS = [(18, 26), (26, 34), (34, 41)]   # along z / z / |dx|
def along(v, spans):                             # -1..1 inside each bay, 1 at the lines between them
    u = np.ones(v.shape)
    for a, b in spans: m = (v >= a) & (v <= b); u[m] = np.abs((v[m]-(a+b)/2)/((b-a)/2))
    return u
vault = lambda across, half, bay: S+RISE*np.maximum(prof(across/half), prof(bay)*.94)
up = Y > F; I = np.zeros(A.shape, bool)
I |= up & (AX <= 9) & (Z >= 60) & (Z <= 101) & (Y <= vault(DX, 9.6, along(Z, BAYS)))
I |= up & (AX <= 9) & (Z >= 20) & (Z <= 36) & (Y <= vault(DX, 9.6, along(Z, CHOIR)))
RA = np.hypot(DX, Z-20); I |= up & (Z <= 20) & (RA <= 9.4) & (Y <= S+RISE*prof(RA/9.6))
I |= up & (np.abs(DZ) <= 9) & (AX >= 12) & (AX <= 40) & (Y <= vault(DZ, 9.6, along(AX, ARMS)))
OCT = np.maximum(np.maximum(AX, np.abs(DZ)), (AX+np.abs(DZ))/1.4142)
DRUM = F+50; shrink = np.where(Y <= DRUM, R8, 6+(R8-6)*np.sqrt(np.maximum(0, 1-((Y-DRUM)/15.0)**2)))
I |= up & (OCT <= shrink) & (Y <= DRUM+15)
asp = lambda spans: up & (AX >= 11) & (AX <= 17) & (Y <= AS+ARISE*np.maximum(prof((AX-14)/3.6), prof(along(Z, spans))*.95))
I |= asp(BAYS[:3]) & (Z >= 65) & (Z <= 92); I |= asp(CHOIR) & (Z >= 20) & (Z <= 32)
TW = [(CX-16, 100), (CX+16, 100)]                # tower centres, 13x13 outside, 9x9 inside
for tx, tz in TW: I |= up & (np.abs(X-tx) <= 4) & (np.abs(Z-tz) <= 4) & (Y <= F+60)
# ================================================================== 2. walls: everything within two blocks of the space
def grow(m, n):
    for _ in range(n):
        q = m.copy(); q[1:] |= m[:-1]; q[:-1] |= m[1:]; q[:, 1:] |= m[:, :-1]; q[:, :-1] |= m[:, 1:]; q[:, :, 1:] |= m[:, :, :-1]; q[:, :, :-1] |= m[:, :, 1:]; m = q
    return m
SH = grow(I, 2) & ~I
oct2 = (OCT <= shrink+2) & (OCT > shrink) & (Y > F+30) & (Y <= DRUM+15); SH |= oct2 & ~I
for tx, tz in TW: SH |= (np.maximum(np.abs(X-tx), np.abs(Z-tz)) <= 6) & (Y <= F+62) & ~I
SH |= (AX <= 10) & (Z >= 102) & (Z <= 106) & (Y <= F+36)                                  # west front between the towers
band = (Y > F) & (Y <= F+33) & (OCT > R8)                                                  # full-height clerestory walls, also between the vault bays
SH |= band & (AX >= 10) & (AX <= 11) & (((Z >= 59) & (Z <= 101)) | ((Z >= 20) & (Z <= 37))) & ~I
SH |= band & (np.abs(DZ) >= 10) & (np.abs(DZ) <= 11) & (AX >= 12) & (AX <= 41) & ~I
SH &= ~((OCT <= 6.5) & (Y > DRUM+10))                                                      # open eye at the top of the dome
def masonry(mask, base="deepslate_bricks"):
    r = rng.random(A.shape); h = Y/60
    A[mask] = bid(base); A[mask & (r < .16)] = bid("cracked_deepslate_bricks"); A[mask & (r > .90-.25*np.clip(h, 0, 1))] = bid("deepslate_tiles"); A[mask & (r > .975)] = bid("cracked_deepslate_tiles")
    A[mask & (Y < F+5) & (r < .34)] = bid("cobbled_deepslate"); A[mask & (Y < F+3) & (r < .16)] = bid("polished_deepslate")
masonry(SH); A[I] = AIR
foot = grow(np.broadcast_to((SH | I).any(0), A.shape), 1); A[(Y <= F) & foot] = bid("deepslate_bricks"); A[(Y == 0) & foot] = bid("cobbled_deepslate")
outside = lambda x, y, z: get(x, y, z) == 0
# ================================================================== 3. floors
def mosaic():
    for z in range(L):
        for x in range(W):
            if not I[F+1, z, x]: continue
            dx, dz = x-CX, z-CZ; r = math.hypot(dx, dz); oc = max(abs(dx), abs(dz), (abs(dx)+abs(dz))/1.4142)
            if oc <= R8:
                a = math.atan2(dz, dx); k = (a/(2*math.pi)*37) % 1
                s = "polished_deepslate"
                if 15.2 < r < 16.4: s = "chiseled_deepslate" if int(r*3+a*9) % 3 == 0 else "deepslate_tiles"
                elif 12.6 < r < 13.7 or 6.4 < r < 7.4: s = "crying_obsidian"
                elif 7.4 <= r <= 12.6: s = "red_nether_bricks" if k < .34 else "polished_blackstone" if (x+z) % 2 else "deepslate_tiles"      # 37 rays
                elif r <= 6.4: s = "deepslate_tiles" if (x+z) % 2 else "polished_deepslate"
                put(x, F, z, s)
            elif abs(dx) <= 1: put(x, F, z, "polished_blackstone" if dx else "chiseled_polished_blackstone")
            else: put(x, F, z, "polished_deepslate" if (x//2+z//2) % 2 else "deepslate_tiles" if (x+z) % 7 else "chiseled_deepslate")
mosaic()
pts = [(CX+math.cos(-math.pi/2+k*3*2*math.pi/7)*12.8, CZ+math.sin(-math.pi/2+k*3*2*math.pi/7)*12.8) for k in range(8)]
for a, b in zip(pts, pts[1:]):
    for t in np.linspace(0, 1, 70): put(a[0]+(b[0]-a[0])*t, F, a[1]+(b[1]-a[1])*t, "crying_obsidian" if rng.random() < .75 else "obsidian")
# ================================================================== 4. arcades, triforium, windows
GL = lambda c: c+"_stained_glass"
def lancet(cells, cu, half, y0, y1, colors, mull=True, depth=None):
    """pointed window. cells(u, y) -> list of block positions through the wall; u runs across the window"""
    for u in range(-half, half+1):
        top = y1-(1-prof(u/(half+.6)))*(half*1.9)
        for y in range(y0, int(y1)+1):
            if y > top: continue
            c = cells(u, y); edge = y+1 > top or abs(u) == half and False
            if mull and half >= 2 and u == 0 and y < y1-half*1.1: s = "polished_deepslate"
            elif (y-y0) % 5 == 4 and y < y1-half: s = "deepslate_tiles" if u % 2 else "polished_deepslate"
            else:
                k = (abs(u)+(y-y0)//2) % 3; s = GL(colors[k]) 
                if (y-y0) % 5 == 1 and abs(u) == max(1, half//2): s = GL("pink" if colors[0] != "red" else "orange")
            for i, (x, yy, z) in enumerate(c): put(x, yy, z, s if i == len(c)//2 else "light[level=13,waterlogged=false]" if i == len(c)-1 and u % 2 == 0 and y % 3 == 0 and i > 1 else "air")
        # sill and hood
        inner = cells(u, y0-1)[0]; put(*inner, SLAB(P, "top"))
def oblique(cx, cz, a, r0, off, half, y0, y1, colors):
    """pointed window in a wall facing any direction; the pane is thick enough to have no gaps on a slant"""
    n, t = (math.cos(a), math.sin(a)), (-math.sin(a), math.cos(a)); th = abs(n[0])+abs(n[1])
    for x in range(W):
        for z in range(L):
            d, u = (x-cx)*n[0]+(z-cz)*n[1]-r0, (x-cx)*t[0]+(z-cz)*t[1]-off
            if abs(u) > half+.5 or d <= -.01 or d > 3.2: continue
            if cz == CZ and y0 < F+35 and (abs(x-CX) <= 11 or abs(z-CZ) <= 11): continue      # these belong to the walls of the nave and transepts
            top = y1-(1-prof(u/(half+.9)))*(half*1.9)
            for y in range(y0, int(top)+1):
                if I[y, z, x]: continue
                if d < th:
                    q = y-y0; ui = int(round(u))
                    if q % 6 == 5 and y < y1-half: b = "polished_deepslate"
                    else: b = GL(("pink" if colors[0] != "red" else "orange") if q % 6 == 2 and abs(ui) == max(1, int(half)//2) else colors[(abs(ui)+q//2) % 3])
                    put(x, y, z, b)
                elif get(x, y, z) > 1: put(x, y, z, "light[level=13,waterlogged=false]" if (x+y+z) % 4 == 0 else "air")
def rose(cells, rad, cy):
    for u in range(-rad-1, rad+2):
        for v in range(-rad-1, rad+2):
            r = math.hypot(u, v); a = math.atan2(v, u)
            if r > rad+.9: continue
            c = cells(u, cy+v)
            if r > rad-.1: s = "polished_deepslate" if int(a*11) % 2 else "chiseled_deepslate"
            elif r < rad*.30: s = "obsidian"
            elif r < rad*.42: s = "shroomlight"
            elif r < rad*.52: s = GL("orange")
            elif abs(math.sin(a*6)) < .24/(r/rad): s = "polished_deepslate"
            elif r < rad*.70: s = GL("red") if math.sin(a*12) > 0 else GL("pink") if abs(r-rad*.62) < .35 else GL("magenta")
            elif r < rad*.86: s = GL("purple") if math.sin(a*12) > 0 else GL("magenta")
            else: s = GL("black") if int(a*20) % 3 == 0 else GL("purple")
            for i, (x, y, z) in enumerate(c): put(x, y, z, s if i == len(c)//2 or r > rad-.1 else "light[level=13,waterlogged=false]" if i == len(c)-1 and (u+v) % 3 == 0 else "air")
for spans in (BAYS, CHOIR):
    for bi, (a, b) in enumerate(spans):
        mid, half = (a+b)/2, (b-a)/2-1.6
        for s in (-1, 1):
            aisle = not (spans is BAYS and bi == 3)
            for z in range(a, b+1):
                u = (z-mid)/(half+.5); 
                if aisle and abs(u) < 1:                                  # arcade arch, two orders deep
                    top = AS+1+6.5*prof(u)
                    for y in range(F+1, int(top)+1): put(CX+s*10, y, z, "air")
                    put(CX+s*10, int(top)+1, z, "chiseled_deepslate" if abs(z-mid) < .6 else "polished_deepslate")
            for k in (-2, 0, 2):                                          # triforium: a dark gallery with little columns
                z = int(round(mid))+k
                for y in range(F+16, F+19): put(CX+s*10, y, z, "air"); put(CX+s*11, y, z, "polished_blackstone_bricks")
                put(CX+s*10, F+19, z, STAIR(P, "east" if s > 0 else "west", "top")); put(CX+s*10, F+16, z, candle(3) if rng.random() < .6 else SLAB(P))
                for q in (-1, 1): 
                    for y in range(F+16, F+19): put(CX+s*10, y, z+q, WALL(P) if y < F+18 else "chiseled_deepslate")
            lancet(lambda u, y, s=s, m=int(round(mid)): [(CX+s*(10+i), y, m+u) for i in range(2 if bi == 3 and spans is BAYS else 3)], 0, 3 if spans is BAYS else 2, F+22, F+30, ("purple", "magenta", "blue"))
            if aisle: lancet(lambda u, y, s=s, m=int(round(mid)): [(CX+s*(18+i), y, m+u) for i in range(3)], 0, 2, F+5, F+12, ("magenta", "purple", "red"))
for k in range(7):                                                        # apse: seven tall lancets
    a = -math.pi*(k+.5)/7
    if k == 3: continue
    oblique(CX, 20, a, 9.0, 0, 1.3, F+8, F+27, ("red", "purple", "magenta"))
rose(lambda u, y: [(CX+u, y, 10-i) for i in (0, 1, 2)], 4, F+24)
for s in (-1, 1):                                                         # transept ends: a great rose over five lancets
    rose(lambda u, y, s=s: [(CX+s*(41+i), y, CZ+u) for i in range(3)], 7, F+22)
    for q in (-6, -3, 0, 3, 6): lancet(lambda u, y, s=s, q=q: [(CX+s*(41+i), y, CZ+q+u) for i in range(3)], 0, 1, F+5, F+12, ("red", "magenta", "purple"), False)
    for (a, b) in ARMS[1:]:
        m = int(round((a+b)/2))
        for t in (-1, 1): lancet(lambda u, y, s=s, m=m, t=t: [(CX+s*m+u, y, CZ+t*(10+i)) for i in range(3)], 0, 2, F+7, F+29, ("purple", "blue", "magenta"))
for k in range(8):                                                        # drum of the dome
    a = k*math.pi/4; n, t = (math.cos(a), math.sin(a)), (-math.sin(a), math.cos(a))
    oblique(CX, CZ, a, R8+.01, 0, 3, F+38, F+49, ("red", "magenta", "purple"))
shell = SH & (OCT <= shrink+2) & (OCT > shrink) & (Y > DRUM+2) & (Y <= DRUM+13)
for y, z, x in np.argwhere(shell):
    a = math.atan2(z-CZ, x-CX); u = (a/(math.pi/4)+.5) % 1; ring = (y-DRUM) % 5 == 0
    if ring or min(u, 1-u) < .07: put(x, y, z, "polished_deepslate"); continue
    k = int(u*7); put(x, y, z, GL(("purple", "magenta", "red", "black", "red", "magenta", "purple")[k] if (y-DRUM)//5 % 2 else ("black", "purple", "magenta", "red", "magenta", "purple", "black")[k]))
for k in (1, 3, 5, 7):                                                    # slanted walls: a glowing arch behind each angel, twin lancets above
    a = k*math.pi/4; n, t = (math.cos(a), math.sin(a)), (-math.sin(a), math.cos(a))
    cells = lambda u, y, n=n, t=t: [(CX+n[0]*(R8+i)+t[0]*u*.72, y, CZ+n[1]*(R8+i)+t[1]*u*.72) for i in (.3, .9, 1.5, 2.1, 2.7)]
    oblique(CX, CZ, a, R8+.01, 0, 3.6, F+3, F+14, ("red", "orange", "magenta"))
    for off in (-2.6, 2.6): oblique(CX, CZ, a, R8+.01, off, 1.6, F+18, F+31, ("purple", "magenta", "blue"))
    for u in range(-9, 10):
        for y in (F+16, F+17): x_, _, z_ = cells(u, y)[0]; soft(x_-n[0]*.6, y, z_-n[1]*.6, "chiseled_deepslate" if y == F+16 and u % 3 == 0 else "polished_deepslate" if y == F+16 else SLAB(P))
rose(lambda u, y: [(CX+u, y, 102+i) for i in range(5)], 8, F+26)          # west front
# ================================================================== 5. piers, shafts, ribs
def pier(x, z, top, big=True, cap=AS+1):
    for y in range(F+1, top+1):
        base, capital = y <= F+2, y in (cap, cap+1)
        for dx in range(-1, 2):
            for dz in range(-1, 2):
                if dx and dz and not (base or capital): 
                    soft(x+dx, y, z+dz, WALL(B)); continue
                if get(x+dx, y, z+dz) == 0 and y > S: continue
                put(x+dx, y, z+dz, "gilded_blackstone" if capital and y == cap and (dx or dz) else "polished_deepslate" if base or capital else "chiseled_deepslate" if (y-F) % 9 == 0 else "polished_deepslate" if dx or dz else "deepslate_bricks")
        if base and y == F+1:
            for dx, dz, f in ((2, 0, "west"), (-2, 0, "east"), (0, 2, "north"), (0, -2, "south")): soft(x+dx, y, z+dz, STAIR(P, f))
        if y == cap:
            for dx, dz, f in ((2, 0, "west"), (-2, 0, "east"), (0, 2, "north"), (0, -2, "south")): soft(x+dx, y+1, z+dz, STAIR(P, f, "top"))
lines = [65, 74, 83, 92]
for s in (-1, 1):
    for z in lines+[20, 26, 32]:
        pier(CX+s*10, z, S)
        for y in range(F+1, S+2): soft(CX+s*8, y, z, WALL(P) if y > F+3 and y % 7 else "polished_deepslate")       # wall shaft up to the vault
        soft(CX+s*8, S+1, z, "chiseled_deepslate")
    for z in (101,):
        for y in range(F+1, S+2): soft(CX+s*9, y, z, "polished_deepslate")
    for x in (18, 26, 34, 40):
        for t in (-1, 1):
            for y in range(F+1, S+2):
                soft(CX+s*x, y, CZ+t*9, "polished_deepslate" if y % 8 else "chiseled_deepslate"); soft(CX+s*x, y, CZ+t*8, WALL(P) if y > F+3 else "polished_deepslate")
                for q in (-1, 1): soft(CX+s*x+q, y, CZ+t*9, WALL(B) if F+3 < y < S else "polished_deepslate")
def rib(inside, y): return inside
ribs = []
for spans, axis in ((BAYS, "z"), (CHOIR, "z"), (ARMS, "x")):              # transverse, diagonal and ridge ribs hang one block below the vault
    for (a, b) in spans:
        for i in np.linspace(a, b, int((b-a)*3)+1):
            v = (i-(a+b)/2)/((b-a)/2)
            for across in (v*9.3, -v*9.3): ribs.append((axis, across, i))
            ribs.append((axis, 0, i))
        for across in np.linspace(-9, 9, 55): ribs += [(axis, across, a), (axis, across, b)]
for axis, across, i in ribs:
    for s in ((1,) if axis == "z" else (-1, 1)):
        x, z = (CX+across, i) if axis == "z" else (CX+s*i, CZ+across); xi, zi = int(round(x)), int(round(z))
        if axis == "x" and i < 18: continue
        col = I[:, zi, xi] if 0 <= zi < L and 0 <= xi < W else None
        if col is None or not col.any(): continue
        top = np.nonzero(col)[0].max()
        if top < S+2 or top > S+RISE+1: continue
        put(xi, top, zi, "polished_deepslate"); 
        if abs(across) < .4 and rng.random() < .2: put(xi, top, zi, "chiseled_deepslate")
for (a, b) in BAYS+CHOIR:                                                 # carved bosses where the ribs cross
    m = int(round((a+b)/2)); t = np.nonzero(I[:, m, CX])[0].max(); put(CX, t-1, m, "amethyst_block"); put(CX, t-2, m, "amethyst_cluster[facing=down,waterlogged=false]")
for k in range(8):                                                        # crossing: great piers and dome ribs
    a = (k+.5)*math.pi/4; r0 = R8/math.cos(math.pi/8)-.6
    for y in range(F+1, DRUM+16):
        rr = r0 if y <= DRUM else (6+(R8-6)*math.sqrt(max(0, 1-((y-DRUM)/15.0)**2)))/math.cos(math.pi/8)-.6
        for q in (0, .9): 
            x, z = CX+math.cos(a)*(rr-q), CZ+math.sin(a)*(rr-q); put(x, y, z, "chiseled_deepslate" if (y-F) % 11 == 0 else "polished_deepslate")
        if y < DRUM and y > F+2:
            for e in (-.10, .10): x, z = CX+math.cos(a+e)*(rr-.3), CZ+math.sin(a+e)*(rr-.3); soft(x, y, z, WALL(B))
    for y in (F+33, F+34, F+35, F+51): 
        for e in np.linspace(-math.pi/8, math.pi/8, 60):
            rr = (R8+.3)/math.cos(((e+math.pi/8) % (math.pi/4))-math.pi/8) if False else R8/max(.924, math.cos(((k*math.pi/4+math.pi/8+e) % (math.pi/4))-(math.pi/4 if ((k*math.pi/4+math.pi/8+e) % (math.pi/4)) > math.pi/8 else 0)))
            x, z = CX+math.cos(a+e)*rr, CZ+math.sin(a+e)*rr; soft(x, y, z, "chiseled_deepslate" if y == F+34 and int(e*40) % 3 == 0 else "polished_deepslate" if y != F+35 else SLAB(P))
# ================================================================== 6. outside: roofs, buttresses, dome, towers, front
def roofcell(x, y, z, face):
    if not inb(x, y, z) or get(x, y, z) not in (0,): return
    put(x, y, z, STAIR(T, face) if face else "deepslate_tiles")
def gable(axis, lo, hi, sgn=1):
    for i in range(lo, hi+1):
        for d in range(-13, 14):
            y = F+36+int((13-abs(d))*1.45); x, z = (CX+d, i) if axis == "z" else (CX+sgn*i, CZ+d)
            face = None if d == 0 else (("west" if d > 0 else "east") if axis == "z" else ("north" if d > 0 else "south"))
            if (OCT[0, z, x] <= R8+2) and y <= DRUM+1: continue
            for q in range(y-1, F+34, -1):
                if get(x, q, z) == 0: put(x, q, z, "air" if q < y-2 else "deepslate_tiles")
            roofcell(x, y, z, face); 
            if d and abs(d) % 4 == 0 and i % 6 == 0 and not I[y+1, z, x]: put(x, y+1, z, SLAB(T))
            if d == 0: soft(x, y+1, z, "chiseled_deepslate" if i % 4 == 0 else WALL(T)); i % 4 == 0 and soft(x, y+2, z, "amethyst_cluster[facing=up,waterlogged=false]" if i % 8 == 0 else WALL(T))
gable("z", 60, 106); gable("z", 20, 36); [gable("x", 14, 43, s) for s in (-1, 1)]
for z in range(5, 21):                                                    # apse: cone roof
    for x in range(CX-14, CX+15):
        r = math.hypot(x-CX, z-20)
        if r <= 13.5 and z < 20:
            y = F+36+int((13-r)*1.45)
            for q in range(F+35, y+1): get(x, q, z) == 0 and put(x, q, z, "deepslate_tiles" if q > y-2 else "air")
for s in (-1, 1):                                                         # lean-to roofs over the aisles
    for z in list(range(64, 94))+list(range(18, 34)):
        for d in range(10, 21):
            y = F+15+int((20-d)*.5); x = CX+s*d
            for q in range(F+13, y): get(x, q, z) == 0 and put(x, q, z, "deepslate_bricks")
            if get(x, y, z) == 0: put(x, y, z, STAIR(T, "west" if s > 0 else "east") if d % 2 == 0 else "deepslate_tiles")
def pinnacle(x, y, z, h=7, w=1):
    for k in range(h):
        r = w if k < h*.35 else 0
        for dx in range(-r, r+1):
            for dz in range(-r, r+1):
                if abs(dx)+abs(dz) <= r or k == 0: put(x+dx, y+k, z+dz, "polished_deepslate" if k == 0 else "deepslate_bricks" if k < h*.6 else WALL(B))
        if k == int(h*.35):
            for dx, dz, f in ((1, 0, "west"), (-1, 0, "east"), (0, 1, "north"), (0, -1, "south")): soft(x+dx, y+k, z+dz, STAIR(P, f))
    put(x, y+h, z, "end_rod[facing=up]" if rng.random() < .3 else "amethyst_cluster[facing=up,waterlogged=false]")
def gargoyle(x, y, z, dx, dz):
    f = {(1, 0): "west", (-1, 0): "east", (0, 1): "north", (0, -1): "south"}[(dx, dz)]
    put(x, y, z, "polished_deepslate"); put(x+dx, y, z+dz, STAIR(P, f, "top")); put(x+2*dx, y, z+2*dz, f"wither_skeleton_wall_skull[facing={ {'west':'east','east':'west','north':'south','south':'north'}[f] }]"); put(x, y+1, z, WALL(P)); put(x+dx, y+1, z+dz, SLAB(P))
def buttress(x0, z0, sx, sz, top, reach=4):
    """stepped pier standing out from a wall, running away along (sx, sz)"""
    px, pz = (0, 1) if sx else (1, 0); face = {(1, 0): "west", (-1, 0): "east", (0, 1): "north", (0, -1): "south"}[(sx, sz)]
    for y in range(0, top+1):
        d = reach if y < top*.45 else reach-1 if y < top*.75 else reach-2
        for k in range(0, d+1):
            for q in (-1, 0, 1):
                x, z = x0+sx*k+px*q, z0+sz*k+pz*q
                if get(x, y, z) <= 1 and (q == 0 or k < d or y < F+4): put(x, y, z, "polished_deepslate" if (k == d or y % 9 == 0) else "deepslate_bricks" if rng.random() < .8 else "cracked_deepslate_bricks")
        for lim, dd in ((.45, reach), (.75, reach-1)):
            if y == int(top*lim)+1:
                for q in (-1, 0, 1): soft(x0+sx*dd+px*q, y, z0+sz*dd+pz*q, STAIR(T, face))
    return x0+sx*(reach-2), z0+sz*(reach-2)
for s in (-1, 1):
    for z in lines+[20, 26, 32]:                                          # flying buttresses, two tiers
        x, zz = buttress(CX+s*20, z, s, 0, F+24, 4); pinnacle(CX+s*22, F+25, z, 9); gargoyle(CX+s*23, F+19, z, s, 0)
        for (y0, y1) in ((F+17, F+24), (F+23, F+31)):
            for d in np.linspace(12, 21, 40):
                t = (21-d)/9; y = y0+(y1-y0)*math.sqrt(1-(1-t)**2) if True else 0; X0 = CX+s*int(round(d))
                put(X0, int(y)+1, z, STAIR(T, "west" if s > 0 else "east") if int(d) % 2 else "deepslate_tiles"); put(X0, int(y), z, "polished_deepslate")
                if get(X0, int(y)-1, z) == 0: put(X0, int(y)-1, z, STAIR(P, "east" if s > 0 else "west", "top") if t < .5 else SLAB(P, "top"))
    for x in (20, 28, 36):
        for t in (-1, 1): buttress(CX+s*x, CZ+t*12, 0, t, F+27, 3); pinnacle(CX+s*x, F+28, CZ+t*13, 8); gargoyle(CX+s*x, F+20, CZ+t*14, 0, t)
    for t in (-1, 1):                                                     # stair turrets on the transept corners
        for y in range(0, F+46):
            for dx in range(-2, 3):
                for dz in range(-2, 3):
                    if abs(dx)+abs(dz) <= 3 and get(CX+s*42+dx, y, CZ+t*11+dz) <= 1 and not (inb(CX+s*42+dx, y, CZ+t*11+dz) and I[y, CZ+t*11+dz, CX+s*42+dx]):
                        put(CX+s*42+dx, y, CZ+t*11+dz, "polished_deepslate" if abs(dx)+abs(dz) == 3 or y % 12 == 0 else "deepslate_bricks")
            if y % 12 == 6: put(CX+s*42+s*2, y, CZ+t*11, GL("purple"))
        for k in range(12):
            r = 2.6*(1-k/12)
            for dx in range(-2, 3):
                for dz in range(-2, 3):
                    if math.hypot(dx, dz) <= r: put(CX+s*42+dx, F+46+k, CZ+t*11+dz, "deepslate_tiles")
        put(CX+s*42, F+58, CZ+t*11, WALL(T)); put(CX+s*42, F+59, CZ+t*11, "end_rod[facing=up]")
for k in range(7):                                                        # buttresses around the apse
    a = -math.pi*k/6; 
    for y in range(0, F+30):
        for d in np.arange(11.5, 15.6 if y < F+14 else 14.4 if y < F+23 else 13.2, .5): x, z = CX+math.cos(a)*d, 20+math.sin(a)*d; get(round(x), y, round(z)) <= 1 and put(x, y, z, "polished_deepslate" if y % 9 == 0 else "deepslate_bricks")
    pinnacle(int(round(CX+math.cos(a)*13)), F+30, max(1, int(round(20+math.sin(a)*13))), 8)
# parapets with pierced walls + string courses that follow every outer wall
solid = lambda x, y, z: get(x, y, z) > 1
for y0, m in ((F+4, P), (F+14, P), (F+33, P), (F+35, B)):
    lay = A[y0] > 1; ins = (I[y0] | False)
    for z in range(1, L-1):
        for x in range(1, W-1):
            if A[y0, z, x] != 0: continue
            for dx, dz, f in ((1, 0, "east"), (-1, 0, "west"), (0, 1, "south"), (0, -1, "north")):
                if lay[z+dz, x+dx] and not ins[z+dz, x+dx]: put(x, y0, z, STAIR(m, f, "top")); break
for z in range(1, L-1):
    for x in range(1, W-1):
        if A[F+35, z, x] > 1 and A[F+36, z, x] == 0 and "stairs" in PAL[A[F+35, z, x]]: put(x, F+36, z, WALL(B) if (x+z) % 3 else "polished_deepslate"); (x+z) % 6 == 0 and put(x, F+37, z, WALL(P))
# dome: outer ribs, eight pinnacles, crown of the open eye
for k in range(8):
    a = (k+.5)*math.pi/4
    for y in range(F+36, DRUM+16):
        rr = R8 if y <= DRUM else 6+(R8-6)*math.sqrt(max(0, 1-((y-DRUM)/15.0)**2))
        for q in (2.6, 3.4): put(CX+math.cos(a)*(rr/math.cos(math.pi/8)+q-.6), y, CZ+math.sin(a)*(rr/math.cos(math.pi/8)+q-.6), "polished_deepslate" if y % 6 else "chiseled_deepslate")
    pinnacle(int(round(CX+math.cos(a)*22)), DRUM, int(round(CZ+math.sin(a)*22)), 12)
for t in np.linspace(0, 2*math.pi, 200):
    for y in (DRUM+14, DRUM+15, DRUM+16): put(CX+math.cos(t)*7.2, y, CZ+math.sin(t)*7.2, "crying_obsidian" if y == DRUM+15 and int(t*12) % 3 == 0 else "polished_deepslate")
for k in range(16):
    a = k*math.pi/8; h = 9 if k % 2 == 0 else 5
    for q in range(h): r = 7.2+min(q, h-2)*.12-(min(q, h-2)/h)**2*1.8; put(CX+math.cos(a)*r, DRUM+17+q, CZ+math.sin(a)*r, "polished_deepslate" if q < 2 else WALL(B) if q < h-1 else "amethyst_cluster[facing=up,waterlogged=false]")
# towers
for tx, tz in TW:
    s = 1 if tx > CX else -1
    for y in range(0, F+63):
        for cx in (-1, 1):
            for cz in (-1, 1):                                            # clasping buttresses on the corners
                r = 2 if y < F+28 else 1
                for a in range(0, r+1):
                    for b in range(0, r+1):
                        if a+b <= r: 
                            x, z = tx+cx*(6+a), tz+cz*(6+b)
                            if get(x, y, z) <= 1 and not (inb(x, y, z) and I[y, z, x]): put(x, y, z, "polished_deepslate" if (a+b == r or y % 10 == 0) else "deepslate_bricks")
        for d in range(-6, 7):                                            # flat pilasters and string courses
            for (x, z) in ((tx+d, tz+7), (tx+s*7, tz+d), (tx+d, tz-7), (tx-s*7, tz+d)):
                if get(x, y, z) != 0 or not inb(x, y, z): continue
                if y in (F+14, F+28, F+44, F+61): put(x, y, z, STAIR(P, "north" if z > tz+6 else "south" if z < tz-6 else ("west" if x > tx else "east"), "top"))
                elif y > F+14 and abs(d) in (3, 6) and y % 14: put(x, y, z, WALL(B))
    for (y0, y1, hw) in ((F+17, F+26, 1), (F+31, F+42, 1), (F+47, F+58, 2)):   # lancets on the outer faces; the belfry is open
        for face in range(4):
            for u in (-2, 2) if hw == 1 else (0,):
                for w in range(-hw+(hw == 1), hw+1-(hw == 1)):
                    for y in range(y0, y1+1):
                        if y > y1-(1-prof(w/(hw+.6)))*3: continue
                        for dep in (5, 6, 7):
                            x, z = [(tx+u+w, tz+dep), (tx+dep, tz+u+w), (tx+u+w, tz-dep), (tx-dep, tz+u+w)][face]
                            if hw == 2: put(x, y, z, "air" if dep != 5 or y % 3 else SLAB(T))
                            elif dep == 5: put(x, y, z, GL("purple") if (y-y0) % 4 else GL("red"))
                            elif dep >= 6: put(x, y, z, "air")
    # floors, spiral stair, bells
    path = [(4, z) for z in range(-4, 4)]+[(x, 4) for x in range(4, -4, -1)]+[(-4, z) for z in range(4, -4, -1)]+[(x, -4) for x in range(-4, 4)]
    for i in range(0, 58*2):
        dx, dz = path[i % 32]; y = F+1+i//2
        if y >= F+45: break
        put(tx+dx, y, tz+dz, SLAB(T, "bottom" if i % 2 == 0 else "top"))
        if i % 16 == 7: soft(tx+(dx*3)//4 if abs(dx) == 4 else tx+dx, y+3, tz+(dz*3)//4 if abs(dz) == 4 else tz+dz, "air")
    for dx in range(-4, 5):
        for dz in range(-4, 5):
            if not (max(abs(dx), abs(dz)) == 4 and (dx, dz) in path[(43*2) % 32-12:(43*2) % 32+4]) : put(tx+dx, F+45, tz+dz, "deepslate_tiles" if (dx+dz) % 2 else "polished_deepslate")
    for dx, dz in ((-2, -2), (2, 2), (0, 0), (-2, 2), (2, -2)): put(tx+dx, F+60, tz+dz, "polished_deepslate"); [put(tx+dx, y, tz+dz, CHAIN) for y in range(F+56, F+60)]; put(tx+dx, F+55, tz+dz, "bell[attachment=ceiling,facing=north,powered=false]" if dx or dz else LANT)
    for y in range(F+6, F+44, 9): put(tx, y+3, tz, LANT if y == F+6 else CHAIN); [put(tx, q, tz, CHAIN) for q in range(y+4, min(y+12, F+45))]; put(tx, y+3, tz+1, "light[level=12,waterlogged=false]")
    # spire: eight-sided, with crockets on the edges, lucarnes and a black star
    for k in range(29):
        r = 6.4*(1-k/29)
        for dx in range(-7, 8):
            for dz in range(-7, 8):
                o = max(abs(dx), abs(dz), (abs(dx)+abs(dz))/1.4142)
                if o <= r+.3: put(tx+dx, F+63+k, tz+dz, "air" if o < r-1.3 and k < 20 else "deepslate_tiles" if (k//3) % 2 else "deepslate_bricks")
        if k % 4 == 2 and k < 26:
            for q in range(8): a = (q+.5)*math.pi/4; soft(tx+math.cos(a)*(r+1), F+63+k, tz+math.sin(a)*(r+1), WALL(P))
    for q in range(4):
        dx, dz = ((0, 5), (5, 0), (0, -5), (-5, 0))[q]
        for y in range(F+65, F+70): put(tx+dx, y, tz+dz, GL("red") if y < F+69 else "polished_deepslate"); 
    for k, q in enumerate((WALL(T), WALL(T), "crying_obsidian", WALL(T), "end_rod[facing=up]")): put(tx, F+92+k-1, tz, q)
    for d in ((1, 0), (-1, 0), (0, 1), (0, -1)): put(tx+d[0], F+93, tz+d[1], WALL(T))
    for cx in (-1, 1):
        for cz in (-1, 1): pinnacle(tx+cx*6, F+63, tz+cz*6, 13)
    for d in range(-5, 6):
        for (x, z) in ((tx+d, tz+6), (tx+d, tz-6), (tx+6, tz+d), (tx-6, tz+d)): soft(x, F+63, z, WALL(P) if d % 2 else "polished_deepslate"); d % 2 == 0 and soft(x, F+64, z, SLAB(P))
# west front: portal in five receding arches, gallery of statues, gable
for depth, z in enumerate(range(107, 101, -1)):
    hw, ht = 6.4-depth*.75, 14-depth*1.0
    for u in range(-7, 8):
        for y in range(F+1, F+17):
            t = F+6+(ht-5)*prof(u/(hw+.4)) if abs(u) <= hw else 0
            if y <= t: put(CX+u, y, z, "air")
            elif z == 107 and abs(u) <= hw+1 and y <= F+6+(ht-4)*prof(u/(hw+1.6))+1: put(CX+u, y, z, "polished_deepslate" if (u+y) % 3 else "chiseled_deepslate")
    for u in (-1, 1):                                                     # little columns in every step of the portal
        x = CX+u*int(round(hw+.5))
        for y in range(F+1, F+7): soft(x, y, z, WALL(P)) if depth % 2 else put(x, y, z, "polished_deepslate")
        put(x, F+7, z, "chiseled_deepslate")
for u in range(-2, 3):
    for y in range(F+1, F+9):
        if y <= F+5+3*prof(u/2.6): [put(CX+u, y, z, "air") for z in range(99, 103)]
for u in range(-9, 10):                                                   # tympanum light + gallery
    put(CX+u, F+16, 107, STAIR(P, "north", "top"))
    if abs(u) % 3 == 0:
        for y, s in ((F+17, "chiseled_deepslate"), (F+18, "polished_deepslate"), (F+19, "wither_skeleton_skull[rotation=0]")): put(CX+u, y, 107, s) if y < F+19 else put(CX+u, y, 107, s)
    else: put(CX+u, F+17, 107, WALL(P) if abs(u) % 3 == 1 else SLAB(P))
for d in range(-12, 13):                                                  # gable over the rose
    y1 = F+36+int((13-abs(d))*1.6)
    for y in range(F+34, y1+1): put(CX+d, y, 106, "deepslate_bricks" if y < y1 else "polished_deepslate"); 
    soft(CX+d, y1+1, 106, WALL(P) if d % 2 else "polished_deepslate"); d % 4 == 0 and pinnacle(CX+d, y1+1, 106, 4, 0)
for (u, y) in [(u, y) for u in range(-3, 4) for y in range(F+40, F+47)]:
    if math.hypot(u, y-F-43) <= 3.2: put(CX+u, y, 106, "obsidian" if math.hypot(u, y-F-43) < 1.2 else "shroomlight" if math.hypot(u, y-F-43) < 2 else GL("red"))
for k in range(6):                                                        # steps and lamps in front
    for u in range(-9-k, 10+k):
        z = 107+k; [put(CX+u, y, z, "deepslate_bricks") for y in range(0, max(1, F-min(k//2, 1))) if get(CX+u, y, z) <= 1]
        if k < 3 and get(CX+u, F-(k+1)//2, z) <= 1: put(CX+u, F-(k+1)//2, z, SLAB(P, "bottom" if k == 0 else "top") if k < 2 else STAIR(P, "north"))
        elif k >= 3: put(CX+u, F-1, z, "deepslate_tiles" if (u+z) % 2 else "polished_deepslate")
        for y in range(F+1, F+7): get(CX+u, y, z) == 0 and put(CX+u, y, z, "air")
for z in range(113, 121):                                                 # paved forecourt, so nothing grows in front of the gate
    for u in range(-14, 15):
        put(CX+u, 0, z, "cobbled_deepslate"); edge_ = abs(u) == 14 or z == 120
        put(CX+u, 1, z, "polished_deepslate" if edge_ else "chiseled_deepslate" if abs(u) <= 1 and z % 3 == 0 else "deepslate_tiles" if (u+z) % 2 else "deepslate_bricks")
        for y in range(2, F+8): put(CX+u, y, z, "air")
for s in (-1, 1):
    for z in (114, 119):
        put(CX+s*12, 2, z, "chiseled_deepslate"); put(CX+s*12, 3, z, WALL(P)); put(CX+s*12, 4, z, LANTS)
for s in (-1, 1):
    for u in (6, 10):
        for y in range(F-1, F+4): put(CX+s*u, y, 111, WALL(P) if y > F else "polished_deepslate")
        put(CX+s*u, F+4, 111, "polished_deepslate"); put(CX+s*u, F+5, 111, LANTS)
# ================================================================== 7. furnishing
OAK = "dark_oak"
def pew(x0, x1, z, face):                                                 # sitters look the other way from `face` (the back rest)
    back = {"south": 1, "north": -1}[face]
    for x in range(x0, x1+1):
        if rng.random() < .025: continue                                  # some are broken
        put(x, F+1, z, STAIR(OAK, face)); 
        if get(x, F+1, z+back) == AIR: put(x, F+1, z+back, f"{OAK}_trapdoor[facing={face},half=bottom,open=true,powered=false,waterlogged=false]")
    for x in (x0-1, x1+1):
        if get(x, F+1, z) == AIR: put(x, F+1, z, f"{OAK}_trapdoor[facing={'west' if x < x0 else 'east'},half=bottom,open=true,powered=false,waterlogged=false]")
for i, z in enumerate(range(69, 97, 3)):
    for s in (-1, 1):
        a, b = sorted((CX+s*3, CX+s*7)); pew(a, b, z, "south")
        if i % 3 == 1: put(CX+s*2, F+1, z+1, WALL(P)); put(CX+s*2, F+2, z+1, candle(rng.integers(2, 5)))
        if z < 91 and z not in (72, 81): a, b = sorted((CX+s*12, CX+s*15)); pew(a, b, z, "south")
for s in (-1, 1):                                                         # transepts: rows of chairs turned to the crossing
    for r_ in range(5):
        x = CX+s*(23+r_*3)
        for dz in range(-6, 7):
            if abs(dz) < 2 or rng.random() < .04: continue
            put(x, F+1, CZ+dz, STAIR(OAK, "east" if s > 0 else "west"))
            if abs(dz) in (2, 6): put(x, F+1, CZ+dz+(1 if dz > 0 else -1)*(1 if abs(dz) == 6 else 0), STAIR(OAK, "east" if s > 0 else "west"))
    for z in range(21, 31):                                               # choir stalls: two tiers with canopies
        put(CX+s*7, F+1, z, STAIR(OAK, "east" if s > 0 else "west")); put(CX+s*8, F+1, z, OAK+"_planks"); put(CX+s*8, F+2, z, STAIR(OAK, "east" if s > 0 else "west"))
        if get(CX+s*9, F+2, z) == AIR:
            for y in range(F+1, F+6): put(CX+s*9, y, z, "stripped_dark_oak_log[axis=y]" if z % 3 == 0 else OAK+"_planks" if y < F+5 else "bookshelf")
            put(CX+s*9, F+6, z, SLAB(OAK)); put(CX+s*8, F+6, z, STAIR(OAK, "east" if s > 0 else "west", "top")); z % 3 == 0 and put(CX+s*9, F+7, z, candle(3))
for z in range(66, 103):                                                  # carpet down the nave
    for u, c in ((-1, "black"), (0, "red"), (1, "black")): get(CX+u, F+1, z) == AIR and put(CX+u, F+1, z, c+"_carpet")
# sanctuary: raised steps, great altar, a screen of spikes and the winged throne of the sin
for z in range(8, 31):
    for u in range(-9, 10):
        if not I[F+1, z, CX+u] or abs(u) > 6: continue
        lift = 3 if z <= 19 else 2 if z <= 22 else 1 if z <= 25 else 0
        for y in range(F+1, F+1+lift): put(CX+u, y, z, "polished_deepslate" if (u+z) % 2 else "deepslate_tiles")
        if z in (20, 23, 26): put(CX+u, F+1+lift, z, STAIR(P, "north"))
        elif abs(u) <= 1 and z < 26 and lift: put(CX+u, F+1+lift, z, ("red" if u == 0 else "black")+"_carpet")
g = F+4
for u in range(-3, 4):                                                    # altar table
    put(CX+u, g, 16, "crying_obsidian" if abs(u) == 3 else "chiseled_deepslate" if u % 2 else "polished_deepslate"); put(CX+u, g+1, 16, SLAB(P) if abs(u) < 3 else "polished_deepslate"); abs(u) == 3 and put(CX+u, g+2, 16, candle(4)); u in (-1, 1) and put(CX+u, g+2-0, 16, "air")
put(CX, g+1, 16, "polished_deepslate"); put(CX, g+2, 16, "wither_skeleton_skull[rotation=0]")
for u in range(-7, 8):                                                    # reredos
    h = 11-abs(u) if u % 2 == 0 else 7-abs(u)//2
    for y in range(g, g+h+1): 
        if I[y, 12, CX+u] : put(CX+u, y, 12, "chiseled_deepslate" if (y-g) % 4 == 2 else "polished_deepslate" if u % 2 == 0 else "deepslate_tiles")
    if u % 2 == 0: soft(CX+u, g+h+1, 12, WALL(P)); soft(CX+u, g+h+2, 12, "amethyst_cluster[facing=up,waterlogged=false]"); 
    else: soft(CX+u, g+3, 13, candle(3)); soft(CX+u, g+2, 13, STAIR(P, "north", "top"))
for y in range(g+3, g+8): put(CX, y, 12, "obsidian" if y < g+7 else "shroomlight"); 
def statue(x, y, z, f):
    """hooded angel in a long robe, hands on a sword, wings raised behind it; about eleven high"""
    vx, vz = {"south": (0, 1), "north": (0, -1), "east": (1, 0), "west": (-1, 0)}[f]; px, pz = -vz, vx; opp = {"south": "north", "north": "south", "east": "west", "west": "east"}[f]
    side = lambda a: {(1, 0): "east", (-1, 0): "west", (0, 1): "south", (0, -1): "north"}[(px*a, pz*a)]
    q = lambda a, h, b, s: put(x+px*a+vx*b, y+h, z+pz*a+vz*b, s)
    for a in range(-2, 3):
        for b in (-1, 0, 1): q(a, 0, b, "chiseled_deepslate" if b == 1 and a % 2 == 0 else "polished_deepslate")
    for a in (-1, 0, 1): q(a, 1, 0, "polished_diorite"); q(a, 1, 1, STAIR("polished_diorite", opp)); q(a, 2, 0, "calcite" if a == 0 else "polished_diorite")
    for a in (-1, 1):                                                     # robe narrows to the waist, then shoulders and sleeves
        q(a, 3, 0, STAIR("polished_diorite", side(-a))); q(a, 4, 0, STAIR("polished_diorite", side(-a), "top")); q(a, 5, 0, STAIR("polished_diorite", side(-a))); q(a, 4, 1, STAIR("polished_diorite", side(-a), "top"))
    for h in (3, 4, 5): q(0, h, 0, "calcite" if h != 5 else "polished_diorite")
    q(0, 6, 0, "smooth_quartz"); q(0, 7, 0, STAIR("polished_deepslate", opp)); q(0, 6, -1, "polished_deepslate"); q(0, 5, -1, "polished_deepslate"); q(0, 4, -1, "polished_deepslate")
    q(0, 4, 1, SLAB("polished_diorite", "top")); q(0, 5, 1, "lightning_rod[facing=up,powered=false,waterlogged=false]")
    for h in (1, 2, 3): q(0, h, 1, "chain[axis=y,waterlogged=false]" if h > 1 else STAIR("polished_diorite", opp))
    for a in (-1, 1):                                                     # wings: long feathers, white at the tips
        for w, h0, h1 in ((1, 4, 7), (2, 4, 9), (3, 5, 10), (4, 6, 10), (5, 8, 9)):
            for h in range(h0, h1+1):
                b = "polished_andesite" if w < 3 and h < h1 else "polished_diorite" if h < h1 else STAIR("polished_diorite", side(-a))
                if h == h0 and w > 1: b = STAIR("polished_diorite", side(-a), "top")
                q(a*w, h, -1, b)
for sx, sz, f in ((-1, -1, "east"), (1, -1, "west"), (-1, 1, "east"), (1, 1, "west")): statue(CX+sx*12, F+1, CZ+sz*11, f)
for s in (-1, 1): statue(CX+s*38, F+1, CZ, "east" if s < 0 else "west")
# tombs in the transepts, chapels along the aisles
def tomb(x, z):
    for d in range(-1, 3): put(x, F+1, z+d, "chiseled_deepslate" if d in (-1, 2) else "polished_deepslate"); put(x, F+2, z+d, SLAB(P)); 
    put(x, F+3-1, z-1, "polished_deepslate"); put(x, F+3, z-1, "skeleton_skull[rotation=0]"); [soft(x+q, F+1, z+3, candle()) for q in (-1, 1)]
for s in (-1, 1):
    for x in (30, 35):
        for t in (-1, 1): tomb(CX+s*x, CZ+t*7-(1 if t > 0 else 0))
def chest(x, z, f):
    put(x, F+1, z, f"chest[facing={f},type=single,waterlogged=false]"); NBT[(x, F+1, z)] = Compound({"id": String("minecraft:chest"), "LootTable": String(M+":chests/sin_cathedral")})
for s in (-1, 1):
    for i, (a, b) in enumerate(BAYS[:3]+CHOIR):
        m = int(round((a+b)/2)); x = CX+s*17
        put(x, F+1, m, "polished_deepslate"); put(x, F+2, m, SLAB(P)); put(x, F+3, m, candle(4)); [put(x, F+1, m+q, STAIR(P, "east" if s > 0 else "west", "top")) for q in (-1, 1)]; [put(x, F+2, m+q, candle(2, "purple")) for q in (-1, 1)]
        for q in (-3, 3): get(x, F+4, m+q) == AIR and (put(x, F+4, m+q, WALL(P)), put(x, F+5, m+q, LANTS)) if b-a > 7 else None
        if i in (1, 3): chest(x, m+2, "west" if s > 0 else "east")
    # pulpit at the edge of the crossing
for k, (dx, dz) in enumerate(((0, 0), (0, 1), (1, 0), (1, 1))): [put(CX-8+dx, y, 33+dz, OAK+"_planks" if y < F+4 else "air") for y in range(F+1, F+5)]
for dx, dz in ((-1, 0), (-1, 1), (0, 2), (1, 2), (2, 1), (0, -1), (1, -1)): get(CX-8+dx, F+4, 33+dz) == AIR and put(CX-8+dx, F+4, 33+dz, OAK+"_fence[east=false,north=false,south=false,west=false,waterlogged=false]")
put(CX-7, F+4, 34, "lectern[facing=south,has_book=false,powered=false]"); [(put(CX-6+k, F+1+(2-k), 33, STAIR(OAK, "west")), [put(CX-6+k, y, 33, OAK+"_planks") for y in range(F+1, F+1+(2-k))]) for k in range(3)]
# organ loft over the gate: exactly 37 pipes
for u in range(-9, 10):
    for z in (97, 98, 99, 100, 101): I[F+13, z, CX+u] and put(CX+u, F+13, z, OAK+"_planks" if z > 97 else "polished_deepslate")
    put(CX+u, F+12, 97, STAIR(P, "south", "top")); put(CX+u, F+14, 97, WALL(P)) 
pipes = 0
for z, us in ((100, range(-9, 10)), (99, [u for u in range(-9, 10) if u != 0])):
    for u in us:
        if z == 99: h = 4+int(4*abs(math.sin(u*.9)))
        else: h = 8+int(6*(abs(u)/9))
        top = min(F+14+h, F+17 if abs(u) < 0 else 99)
        if z == 100 and math.hypot(u, F+14+h-(F+26)) < 9.5 and abs(u) < 9: h = max(3, int(F+26-math.sqrt(max(0, 9.4**2-u*u)))-F-14)
        for y in range(F+14, F+14+h): put(CX+u, y, z, "waxed_cut_copper" if y == F+15 else "polished_basalt[axis=y]")
        put(CX+u, F+14+h, z, "lightning_rod[facing=up,powered=false,waterlogged=false]"); pipes += 1
for u in (-1, 0, 1): put(CX+u, F+14, 98, STAIR(OAK, "north") if u == 0 else SLAB(OAK, "top"))
# chandeliers
def ring(cx, cz, r, y, b):                                                # unbroken circle: every piece touches the next
    for x in range(int(cx-r)-1, int(cx+r)+2):
        for z in range(int(cz-r)-1, int(cz+r)+2):
            if abs(math.hypot(x-cx, z-cz)-r) <= .62: soft(x, y, z, b)
def chandelier(x, z, y, r, n):
    top = np.nonzero(I[:, z, x])[0].max()
    for q in range(y+1, top+1): put(x, q, z, CHAIN)
    put(x, y, z, "polished_deepslate"); put(x, y-1, z, LANT); put(x, y+1, z, "polished_deepslate")
    ring(x, z, r, y, WALL(P))
    for k in range(n):
        a = k*2*math.pi/n; px, pz = int(round(x+math.cos(a)*r)), int(round(z+math.sin(a)*r)); put(px, y, pz, "gilded_blackstone"); put(px, y+1, pz, candle(4)); put(px, y-1, pz, LANT)
        for t in np.linspace(.2, .9, 8): k % (n//4) == 0 and soft(x+math.cos(a)*r*t, y, z+math.sin(a)*r*t, WALL(P))
for (a, b) in BAYS[:3]+CHOIR[1:]: chandelier(CX, int(round((a+b)/2)), F+21, 4, 8)
for s in (-1, 1): chandelier(CX+s*30, CZ, F+17, 4, 8)
ring(CX, CZ, 12, F+33, WALL(P))                                           # crown of light under the dome, hung from the drum
for k in range(16):
    a = k*math.pi/8; x, z = int(round(CX+math.cos(a)*12)), int(round(CZ+math.sin(a)*12)); put(x, F+33, z, "chiseled_deepslate"); put(x, F+34, z, candle(4)); put(x, F+32, z, LANT)
    if k % 2 == 0:
        for q in range(F+35, H):
            if not I[q, z, x]: break
            put(x, q, z, CHAIN) if q > F+34 else None
        put(x, F+34, z, "polished_deepslate")
def banner(x, y, z, f, base, pats):
    if get(x, y, z) != AIR: return
    put(x, y, z, f"{base}_wall_banner[facing={f}]"); NBT[(x, y, z)] = Compound({"id": String("minecraft:banner"), "Patterns": List[Compound]([Compound({"Pattern": String(p), "Color": Int(c)}) for p, c in pats])})
for s in (-1, 1):
    for z in lines+[26]: banner(CX+s*7, F+15, z, "west" if s > 0 else "east", "black", (("gru", 14), ("sku", 14), ("bo", 15), ("cbo", 14))) if get(CX+s*8, F+15, z) > 1 and False else None
    for z in lines: 
        for y in (F+9,): put(CX+s*8, y, z, "polished_deepslate"); banner(CX+s*7, y, z, "west" if s > 0 else "east", "red", (("gru", 15), ("sku", 15), ("cbo", 15), ("bts", 15)))
        put(CX+s*8, F+5, z, "polished_deepslate"); get(CX+s*7, F+5, z) == AIR and put(CX+s*7, F+5, z, STAIR(P, "east" if s > 0 else "west", "top")); put(CX+s*7, F+6, z, LANTS)
for k in range(8):                                                        # lanterns and banners around the arena
    a = (k+.5)*math.pi/4; r = 15.9
    for y, st in ((F+7, None),): x, z = int(round(CX+math.cos(a)*r)), int(round(CZ+math.sin(a)*r)); put(x, F+7, z, "polished_deepslate"); soft(x, F+8, z, LANTS)
# altar stone where he sleeps
for x in range(CX-6, CX+7):
    for z in range(CZ-6, CZ+7):
        r = math.hypot(x-CX, z-CZ)
        if r <= 4.6: put(x, F+1, z, SLAB(P) if r > 3.6 else "polished_deepslate" if (x+z) % 2 else "deepslate_tiles")
        if r <= 2.6: put(x, F+2, z, SLAB(P) if r > 1.6 else "crying_obsidian")
for k in range(8): a = k*math.pi/4+math.pi/8; put(CX+math.cos(a)*4, F+2, CZ+math.sin(a)*4, candle(4))
for s in (-1, 1):                                                         # wall beside the gate: blind arches with candles
    for u in range(3, 9):
        for y in range(F+1, F+12):
            z = 101
            if get(CX+s*u, y, z) != AIR: continue
            if u in (3, 8) or y in (F+1, F+11): put(CX+s*u, y, z, "polished_deepslate" if y % 5 else "chiseled_deepslate")
            elif y == F+10: put(CX+s*u, y, z, STAIR(P, "north" if u in (5, 6) else ("west" if u == 4 else "east") if s > 0 else ("east" if u == 4 else "west"), "top"))
            elif y in (F+2, F+6): put(CX+s*u, y, z, SLAB(P, "top") if y == F+6 else "bookshelf")
            elif y in (F+3, F+7): put(CX+s*u, y, z, candle())
    for y in (F+8,): banner(CX+s*3, y+3, 100, "north", "red", (("gru", 15), ("sku", 15), ("cbo", 15)))
def passage(x0, x1, z0, z1, y0=F+1, h=5):                                  # arched doorway cut through the walls
    ax = "z" if z1-z0 >= x1-x0 or h == 5 else "x"
    for x in range(x0, x1+1):
        for z in range(z0, z1+1):
            put(x, y0-1, z, "polished_deepslate" if (x+z) % 2 else "deepslate_tiles")
            for y in range(y0, y0+h): put(x, y, z, "air")
            if ax == "z" and x in (x0, x1): put(x, y0+h-1, z, STAIR(P, "west" if x == x0 else "east", "top"))
    for x in range(x0, x1+1):
        for z in range(z0, z1+1): get(x, y0+h, z) <= 1 and put(x, y0+h, z, "deepslate_bricks")
for s in (-1, 1):
    a, b = sorted((CX+s*13, CX+s*15)); passage(a, b, 93, 95)
    for m in (1, -1):                                                     # vestries joining the aisles to the transepts (mirrored north and south)
        zz = lambda z: z if m == 1 else 2*CZ-z+1                          # aisle ends at 32 | starts at 65; transept wall 37-38 | 58-59
        for ax_ in range(12, 26):
            for z in range(33, 39):
                for y in range(F, F+8):
                    x, zq = CX+s*ax_, zz(z)
                    if I[y, zq, x] or math.hypot(0, 0) or (ax_+abs(zq-CZ))/1.4142 <= R8+1.42: continue
                    room = 16 <= ax_ <= 23 and 34 <= z <= 36 and F < y < F+6
                    door = y < F+5 and y > F and ((16 <= ax_ <= 17 and z <= 34) or (20 <= ax_ <= 22 and z >= 36))
                    if room or door: put(x, y, zq, "air")
                    elif y == F: put(x, y, zq, "polished_deepslate" if (ax_+z) % 2 else "deepslate_tiles")
                    elif y == F+7: get(x, y, zq) == 0 and put(x, y, zq, SLAB(T))
                    elif get(x, y, zq) <= 1 or z <= 37: put(x, y, zq, "deepslate_bricks" if (ax_+z+y) % 5 else "cracked_deepslate_bricks")
        put(CX+s*20, F+5, zz(35), LANT); put(CX+s*23, F+1, zz(35), "bookshelf"); put(CX+s*23, F+2, zz(35), candle(3)); put(CX+s*23, F+1, zz(34), "barrel[facing=up,open=false]")
passage(CX+10, CX+11, 97, 98, F+14, 3)                                    # from the right tower's stairs to the organ
# unseen lights, so the stone can be read without killing the mood
for y in range(F+4, DRUM+12, 7):
    for z in range(6, 102, 6):
        for x in range(CX-42, CX+43, 6):
            if I[y, z, x] and get(x, y, z) == AIR: put(x, y, z, f"light[level={14 if y < F+24 else 13},waterlogged=false]")
for _ in range(150):                                                      # dust and cobwebs high in the corners
    z, x = rng.integers(4, 102), rng.integers(4, W-4); col = np.nonzero(I[:, z, x])[0]
    if len(col) and get(x, col.max(), z) == AIR and sum(get(x+a, col.max(), z+b) > 1 for a, b in ((1, 0), (-1, 0), (0, 1), (0, -1))) >= 2: put(x, col.max(), z, "cobweb")
# ================================================================== 7b. nothing loose, nothing open
for y, z, x in np.argwhere(A == bid("amethyst_cluster[facing=up,waterlogged=false]")):    # crystals fall off thin posts, so those get a light rod
    b_ = PAL[A[y-1, z, x]]
    if "wall" in b_ or "slab" in b_ or "stairs" in b_ or A[y-1, z, x] <= 1: put(x, y, z, "end_rod[facing=up]")
from collections import deque
D6 = ((1, 0, 0), (-1, 0, 0), (0, 1, 0), (0, -1, 0), (0, 0, 1), (0, 0, -1)); inside = lambda p: 0 <= p[0] < H and 0 <= p[1] < L and 0 <= p[2] < W
def open_ids(): return np.isin(A, [i for i, p in enumerate(PAL) if p in ("", "minecraft:air") or p.startswith("minecraft:light[")])
def flood(start, ok, stop=None):
    seen = np.zeros(A.shape, bool); q = deque(); hits = []
    for p in start: seen[p] = True; q.append(p)
    while q:
        c = q.popleft()
        for d in D6:
            n = (c[0]+d[0], c[1]+d[1], c[2]+d[2])
            if not inside(n) or seen[n] or not ok[n]: continue
            if stop is not None and stop[n]: hits.append((c, n)); continue
            seen[n] = True; q.append(n)
    return seen, hits
def loose():
    ok = ~open_ids(); seen, _ = flood([(0, z, x) for z, x in np.argwhere(ok[0])], ok); return np.argwhere(ok & ~seen)
planned = (Y >= DRUM+9) & (OCT <= 10) | (Z >= 94) & (Y >= F+45) & (np.abs(AX-16) <= 7) | (Z >= 99) & (AX <= 3) & (Y <= F+10)      # the open eye, the belfries, the gate
def gaps():
    ok = np.pad(open_ids(), 1, constant_values=True)
    global A_; q = [p for p in np.ndindex(1, L, W) if False]
    border = np.zeros(A.shape, bool); border[-1] = border[:, 0] = border[:, -1] = border[:, :, 0] = border[:, :, -1] = True
    o = open_ids(); start = [tuple(p) for p in np.argwhere(border & o & ~I)]; return [h for h in flood(start, o, I)[1] if not planned[h[1]]]
print("before the check: loose", len(loose()), "open", len(gaps()))
for _ in range(12):
    lo = loose()
    for y, z, x in lo: put(x, y, z, "air" if I[y, z, x] else ""); A[y, z, x] = AIR if I[y, z, x] else 0
    g_ = gaps()
    if "--gaps" in sys.argv and _ == 0: from collections import Counter as C_; print(C_((int(c[0]), int(c[1]), int(c[2])) for c, n in g_).most_common(200))
    if not g_ and not len(lo): break
    for c, n in g_:
        near = [PAL[A[c[0]+d[0], c[1]+d[1], c[2]+d[2]]] for d in D6 if inside((c[0]+d[0], c[1]+d[1], c[2]+d[2]))]; gl = [b for b in near if "glass" in b]
        put(c[2], c[0], c[1], gl[0] if gl else "deepslate_bricks")
bad = len(loose()), len(gaps()); print("after: loose %d open %d" % bad); assert bad == (0, 0)
# ================================================================== 8. write tiles
def nbt_state(s):
    n, _, p = s.partition("["); e = {"Name": String(n)}
    if p: e["Properties"] = Compound({k: String(v) for k, v in (kv.split("=") for kv in p[:-1].split(","))})
    return Compound(e)
out = D+"/structures/cathedral"; os.makedirs(out, exist_ok=True); [os.remove(out+"/"+f) for f in os.listdir(out)]
TS = 32; tiles = []; total = 0
for tz in range(0, L, TS):
    for tx in range(0, W, TS):
        sub = A[:, tz:tz+TS, tx:tx+TS]; ys = np.nonzero((sub > 0).any((1, 2)))[0]
        if not len(ys): continue
        h = ys.max()+1; used = sorted(set(np.unique(sub[:h]))-{0}); re = {u: i for i, u in enumerate(used)}; blocks = []
        for y, z, x in np.argwhere(sub[:h] > 0):
            b = {"pos": List[Int]([Int(x), Int(y), Int(z)]), "state": Int(re[sub[y, z, x]])}; nb = NBT.get((x+tx, y, z+tz))
            if nb is not None: b["nbt"] = nb
            blocks.append(Compound(b))
        ents = []
        if tx <= CX < tx+TS and tz <= CZ < tz+TS:
            p = (CX-tx, F+3, CZ-tz); ents = [Compound({"pos": List[Double]([Double(p[0]+.5), Double(p[1]), Double(p[2]+.5)]), "blockPos": List[Int]([Int(v) for v in p]), "nbt": Compound({"id": String(M+":lord_scxr"), "PersistenceRequired": Byte(1), "Rotation": List[Float]([Float(0), Float(0)])})})]
        name = f"{tx//TS}_{tz//TS}"; total += len(blocks); tiles.append((tx, tz, name))
        nbtlib.File({"DataVersion": Int(3465), "size": List[Int]([Int(sub.shape[2]), Int(int(h)), Int(sub.shape[1])]), "palette": List[Compound]([nbt_state(PAL[u]) for u in used]), "blocks": List[Compound](blocks), "entities": List[Compound](ents)}).save(f"{out}/{name}.nbt", gzipped=True)
from collections import Counter
cnt = Counter({PAL[i].split("[")[0].replace("minecraft:", ""): 0 for i in range(2, len(PAL))}); u, n = np.unique(A, return_counts=True)
for i, k in zip(u, n): i > 1 and cnt.update({PAL[i].split("[")[0].replace("minecraft:", ""): int(k)})
sol = sum(cnt.values()); deep = sum(v for k, v in cnt.items() if "deepslate" in k)
print("tiles", len(tiles), "blocks", sol, "air", int((A == 1).sum()), "deepslate %.0f%%" % (100*deep/sol), "kinds", len([k for k in cnt if cnt[k]]), "pipes", pipes, "height", int(np.nonzero((A > 1).any((1, 2)))[0].max())); print(tiles)
if "--npz" in sys.argv: np.savez_compressed("/tmp/cath.npz", A=A, I=I, pal=np.array(PAL))

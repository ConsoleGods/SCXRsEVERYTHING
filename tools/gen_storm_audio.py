"""Original battle theme and sound effects for Lord Scxr, synthesised from scratch (no samples)."""
import os, subprocess, wave
import numpy as np
from gen_boss_textures import ROOT
SR = 44100; OUT = ROOT+"/sounds/"; rng = np.random.default_rng(37)
def lp(x, fc, order=1):          # FFT filters: fast and phase-free
    X = np.fft.rfft(x); f = np.fft.rfftfreq(len(x), 1/SR); return np.fft.irfft(X/(1+(f/fc)**(2*order+2))**.5, len(x))
def hp(x, fc, order=1):
    X = np.fft.rfft(x); f = np.fft.rfftfreq(len(x), 1/SR)+1e-9; return np.fft.irfft(X/(1+(fc/f)**(2*order+2))**.5, len(x))
def T(d): return np.arange(int(d*SR))/SR
def saw(f, t, det=0, n=1):
    o = 0
    for k in range(n): q = f*2**((k-(n-1)/2)*det/1200); o = o+2*((q*t+rng.random()) % 1)-1
    return o/n
def adsr(t, a, r, d): return np.clip(t/a, 0, 1)*np.clip((d-t)/r, 0, 1)
def write(x, name, q=5):
    x = np.atleast_2d(x); x = x/np.abs(x).max()*.94; d = (x.T*32767).astype("<i2"); w = wave.open("/tmp/_s.wav", "wb"); w.setnchannels(d.shape[1]); w.setsampwidth(2); w.setframerate(SR); w.writeframes(d.tobytes()); w.close()
    subprocess.run(["ffmpeg", "-y", "-loglevel", "error", "-i", "/tmp/_s.wav", "-c:a", "libvorbis", "-q:a", str(q), OUT+name+".ogg"], check=True); return x
def kick(): t = T(.32); return np.tanh(2.4*np.sin(2*np.pi*(48*t+ 115*(1-np.exp(-t*34))/34))*np.exp(-t*11))+.35*np.exp(-t*380)*rng.normal(size=len(t))
def snare(): t = T(.30); return .9*hp(rng.normal(size=len(t)), 1300)*np.exp(-t*17)+.9*np.sin(2*np.pi*(185*t+30*(1-np.exp(-t*40))/40))*np.exp(-t*21)
def hat(o=False): t = T(.22 if o else .06); return hp(rng.normal(size=len(t)), 7500, 2)*np.exp(-t*(15 if o else 70))
def crash(): t = T(2.6); return hp(rng.normal(size=len(t)), 4200)*np.exp(-t*2.1)+.3*hp(np.sin(2*np.pi*5230*t+6*np.sin(2*np.pi*3170*t)), 3000)*np.exp(-t*3)
def taiko(f=62): t = T(.9); return np.tanh(2*np.sin(2*np.pi*(f*t+60*(1-np.exp(-t*22))/22))*np.exp(-t*5))+.25*lp(rng.normal(size=len(t)), 700)*np.exp(-t*28)
def theme():
    BPM = 156; b = 60/BPM; s16 = b/4; bars = 16; L = int(round(bars*4*b*SR)); mix = np.zeros((2, L)); duck = np.zeros(L)
    def put(x, at, g=1, pan=0):      # tails wrap round, so the loop has no seam
        i = (int(round(at*SR))+np.arange(len(x))) % L; np.add.at(mix[0], i, x*g*min(1, 1-pan)); np.add.at(mix[1], i, x*g*min(1, 1+pan))
    K, SN, H, HO, CR = kick(), snare(), hat(), hat(True), crash(); hz = lambda n: 440*2**((n-69)/12)
    # D minor, phrygian colour. root per bar (midi), chord tones above
    roots = [38, 38, 46, 45, 38, 38, 39, 41, 38, 46, 41, 48, 38, 46, 39, 45]; minor = {38: (0, 3, 7), 46: (0, 4, 7), 45: (0, 4, 7), 39: (0, 4, 7), 41: (0, 4, 7), 48: (0, 4, 7)}
    gallop = [1, 0, 1, 1, 1, 0, 1, 1, 1, 0, 1, 1, 1, 1, 1, 1]
    for bar in range(bars):
        t0 = bar*4*b; big = bar >= 8; r = roots[bar] if roots[bar] < 45 else roots[bar]-12; ch = minor[roots[bar]]
        kp = (0, 3, 4, 6, 8, 11, 12, 14) if big else (0, 3, 6, 8, 10, 14)
        for s in kp: put(K, t0+s*s16, .50)
        if bar % 8 != 7:
            for s in (4, 12): put(SN, t0+s*s16, .72)
        else:
            for s in range(8, 16): put(taiko(120-8*(s-8)), t0+s*s16, .42, (s % 2-.5)*.8)
            put(SN, t0+4*s16, .72)
        for s in range(0, 16, 2): put(HO if s % 4 == 2 else H, t0+s*s16, .30 if s % 4 == 2 else .42, .25)
        if bar % 4 == 0: put(CR, t0, .42 if bar % 8 == 0 else .26, -.3)
        for s in (0, 6, 12): put(taiko(), t0+s*s16, .20, -.2)
        # rhythm guitar: palm-muted gallop, root + fifth + octave, double tracked
        for side in (-1, 1):
            g = np.zeros(int(4*b*SR)+2000)
            for s in range(16):
                if not gallop[s]: continue
                ring = s in (0, 8); d = s16*(1.9 if ring else .92); t = T(d); n = r+(1 if (s in (6, 7) and bar % 4 == 3) else 0)
                x = sum(saw(hz(n+k)*(1+side*.0016), t, 9, 2)*w for k, w in ((0, 1), (7, .8), (12, .6)))*adsr(t, .002, .012, d)*np.exp(-t*(2.2 if ring else 13)); i = int(s*s16*SR); g[i:i+len(x)] += x
            g = np.tanh(hp(g, 75)*5.5); put(lp(hp(g, 95), 4200, 2), t0, .40, side*.8)
        t = T(4*b); bass = np.zeros(len(t))
        for s in range(16):
            if gallop[s]: i = int(s*s16*SR); u = T(s16*.95); bass[i:i+len(u)] += (saw(hz(r), u)*.6+np.sin(2*np.pi*hz(r-12)*u))*np.exp(-u*7)*adsr(u, .002, .01, s16*.95)
        put(lp(np.tanh(bass*1.8), 1100), t0, .20)
        # string ostinato
        arp = [0, 7, 12, 7, ch[1]+12, 7, 12, 7, 15 if ch[1] == 3 else 16, 12, 7, 12, 19, 12, ch[1]+12, 7]
        for s, n in enumerate(arp):
            u = T(s16*1.6); x = lp(saw(hz(r+24+n), u, 14, 3), 3200)*np.exp(-u*9)*adsr(u, .004, .03, s16*1.6); put(x, t0+s*s16, .42 if big else .34, .55 if s % 2 else -.55)
        # choir pad: saws through vowel-like bands
        u = T(4*b+.35); pad = sum(saw(hz(r+24+k)*(1+.004*np.sin(2*np.pi*5.1*u)/2), u, 22, 5) for k in ch); pad = sum(hp(lp(pad, hi, 2), lo, 2)*w for lo, hi, w in ((420, 900, 1), (950, 1500, .55), (2400, 3100, .25)))*adsr(u, .16, .35, 4*b+.35); put(pad, t0, .75 if big else .5, 0); put(np.roll(pad, 380), t0, .22, .7)
    # lead: a climbing line in the second half (beat, length, midi)
    mel = [(0, 1.5, 74), (1.5, .5, 77), (2, 2, 81), (4, 1.5, 82), (5.5, .5, 81), (6, 1, 77), (7, 1, 74), (8, 1.5, 77), (9.5, .5, 79), (10, 1, 81), (11, 1, 84), (12, 3, 79), (15, 1, 76),
           (16, 1.5, 86), (17.5, .5, 84), (18, 1, 81), (19, 1, 77), (20, 1.5, 82), (21.5, .5, 84), (22, 2, 86), (24, 1, 87), (25, 1, 86), (26, 1, 82), (27, 1, 79), (28, 2, 81), (30, 1, 85), (31, 1, 88)]
    for at, ln, n in mel:
        d = ln*b*1.02; u = T(d+.12); vib = 1+.006*np.sin(2*np.pi*5.6*u)*np.clip(u*3-.4, 0, 1); ph = np.cumsum(hz(n)*vib)/SR; x = sum((2*((ph*q+rng.random()) % 1)-1) for q in (1, 1.004, .996))/3; x = np.tanh(lp(x, 4200)*2.2)*adsr(u, .012, .12, d+.12)
        for k, g, p in ((0, .46, 0), (int(b*.75*SR), .16, .6), (int(b*1.5*SR), .09, -.6)): put(x, 8*4*b+at*b+k/SR, g, p)
    for ch in range(2):          # master: trim the rumble, add presence, then a gentle limiter (circular filters keep the loop seamless)
        x = mix[ch]-mix[ch].mean(); x = hp(x, 36)+hp(x, 1400)*.9; mix[ch] = np.tanh(x*.62)
    return mix
def verb(x, sec, wet): n = int(sec*SR); ir = rng.normal(size=n)*np.exp(-np.arange(n)/SR*4.5/sec); m = len(x)+n; w = np.fft.irfft(np.fft.rfft(x, m)*np.fft.rfft(ir, m), m); return np.pad(x, (0, n))+w/np.abs(w).max()*np.abs(x).max()*wet
def boom():
    t = T(3.2); x = np.sin(2*np.pi*(26*t+95*(1-np.exp(-t*5))/5))*np.exp(-t*1.5)*1.5+lp(rng.normal(size=len(t)), 420)*np.exp(-t*2.2)*3+hp(rng.normal(size=len(t)), 900)*np.exp(-t*16)*.9
    crack = np.zeros(len(t)); 
    for k in range(26): i = int(rng.uniform(0, .9)**2*SR*1.4); u = T(.05); crack[i:i+len(u)] += hp(rng.normal(size=len(u)), 1500)*np.exp(-u*90)*rng.uniform(.4, 1.2)
    return np.tanh(verb(x+crack, 1.6, .5)*1.7)
def charge():
    t = T(3.6); k = t/3.6; f = 55*2**(k*2.6); ph = np.cumsum(f)/SR; x = sum(2*((ph*q) % 1)-1 for q in (1, 1.01, 1.498, 2.005))/4; trem = .5+.5*np.sin(2*np.pi*np.cumsum(6+22*k)/SR); n = hp(rng.normal(size=len(t)), 1200)*k**2.2
    return np.tanh((lp(x, 2600)*k**.7*(.45+.55*trem)+n*.55+np.sin(2*np.pi*np.cumsum(38+30*k)/SR)*.5*k)*2)*np.clip((3.6-t)*30, 0, 1)
def cut():
    L = int(2.6*SR); o = np.zeros(L)
    for k in range(37):          # thirty-seven blades, then everything lands
        u = T(.5); f = rng.uniform(2600, 7200); s = (np.sin(2*np.pi*f*u+3*np.sin(2*np.pi*f*1.41*u))+.5*np.sin(2*np.pi*f*1.93*u))*np.exp(-u*rng.uniform(9, 20))*.22+hp(rng.normal(size=len(u)), 3500)*np.exp(-u*55)*.35; i = int(k*.0065*SR); o[i:i+len(u)] += s
    t = T(2.0); i = int(.10*SR); o[i:i+len(t)] += np.sin(2*np.pi*(34*t+110*(1-np.exp(-t*9))/9))*np.exp(-t*2.6)*1.7+lp(rng.normal(size=len(t)), 900)*np.exp(-t*6)*1.6; return np.tanh(verb(o, 1.0, .35)*1.3)
if __name__ == "__main__":
    x = write(theme(), "scxr_theme", 5); write(boom(), "sin_boom"); write(charge(), "sin_charge"); write(cut(), "sin_cut")
    m = x.mean(0); P = np.abs(np.fft.rfft(m))**2; f = np.fft.rfftfreq(len(m), 1/SR); tot = P.sum(); print("theme %.2fs rms %.3f" % (x.shape[1]/SR, (m**2).mean()**.5), {f"{a}-{b}": round(P[(f >= a) & (f < b)].sum()/tot*100, 1) for a, b in ((20, 90), (90, 250), (250, 800), (800, 2500), (2500, 6000), (6000, 16000))}, "seam jump", round(abs(m[0]-m[-1]), 3))

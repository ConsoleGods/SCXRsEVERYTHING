"""1.6.0: Doe, the dealer who lives in every village: skin, voice, dialogue."""
import ctypes, json, math, os, subprocess, wave
import numpy as np
from gen_boss_textures import Tex, faces, lerp, hexc, save, ROOT, S
M = "scxrs_everything"; rng = np.random.default_rng(12)
# ------------------------------------------------------------------ skin
SK = [hexc(c) for c in ("6b3f2a", "a46a48", "cf9468", "ecb98c")]
def sk(x): x = max(0, min(.999, x))*3; i = int(x); return lerp(SK[i], SK[i+1], x-i)
C0, C1, C2 = map(hexc, ("3b2716", "6b4a2c", "94693f")); PL = hexc("7a2f8f"); GOLD, GOLD2 = hexc("e8b93f"), hexc("fff0a8"); INK = hexc("15100f"); HAIR = hexc("2b1a12"); RED = hexc("a51d2d")
coat = lambda u, v: lerp(lerp(C0, C1, .55+.45*math.sin(u*9+v*2)*math.sin(v*5+u*3)), C2, .25*max(0, 1-v*1.6))
def allf(t, u, v, w, h, d, c, n=4):
    f = faces(u, v, w, h, d)
    for s in f: t.fill(*f[s], c, n)
    return f
def skin():
    t = Tex(128, 128); P = t.px
    f = allf(t, 0, 0, 8, 8, 8, lambda u, v: sk(.62-.25*v)); t.fill(*f["front"], lambda u, v: sk(.92-.7*abs(u-.5)**1.2-.18*(v > .8)), 4)
    X, Y = int(f["front"][0]*S), int(f["front"][1]*S)
    for s in ("right", "left", "back"):                                   # hair under the hat, sideburns
        x, y, w, h = f[s]; t.fill(x, y, w, 3.4 if s != "back" else 5.4, HAIR, 6)
    t.fill(*f["top"], HAIR, 6)
    for i in range(32): 
        for j in range(5+(i < 4 or i > 27)*8): P(X+i, Y+j, HAIR)
    for s in (0, 1):                                                      # half-closed, scheming eyes with one raised brow
        x0 = X+5+s*14; up = 2*s
        for i in range(9): P(x0+i, Y+10-up+(i//4 if s == 0 else (8-i)//4), HAIR); P(x0+i, Y+11-up+(i//4 if s == 0 else (8-i)//4), HAIR)
        for j in range(5-(s == 0)):
            for i in range(8): P(x0+i, Y+14+(s == 0)+j, hexc("f4efe4"))
        for j in range(4-(s == 0)):
            for i in range(3): P(x0+3+i, Y+15+j, hexc("3f7a45") if (i, j) != (1, 1) else INK)
        for i in range(8): P(x0+i, Y+13+(s == 0), SK[0]); P(x0+i, Y+19, sk(.45))
    for i in range(-9, 10):                                               # moustache
        for j in range(3-abs(i)//4): P(X+16+i, Y+22+j+(abs(i) > 6)*-1, HAIR)
    for i in range(9): P(X+13+i, Y+26-(i > 6), hexc("7d3b30"))              # crooked grin, one gold tooth
    for i in range(3, 6): P(X+13+i, Y+27, hexc("f4efe4"))
    P(X+20, Y+26, GOLD); P(X+21, Y+26, GOLD2)
    for _ in range(70): i, j = rng.integers(2, 30), rng.integers(24, 32); c = t.a[Y+j, X+i, :3]; t.a[Y+j, X+i, :3] = c*.82
    allf(t, 32, 0, 2, 2.6, 1.8, lambda u, v: sk(.95-.35*v))
    j_ = faces(40, 0, 4, 1.8, .4); [t.fill(*j_[s], hexc("4a1210"), 3) for s in j_]; x, y, w, h = j_["front"]; t.fill(x, y, w, .5, hexc("f4efe4"), 3)
    # shirt, tie, belt
    b = allf(t, 16, 16, 8, 12, 4, lambda u, v: lerp(hexc("d8d0bd"), hexc("f4efe4"), .5+.5*math.sin(u*20)), 3); x, y, w, h = b["front"]; X1, Y1 = int(x*S), int(y*S)
    for j in range(36):
        hw = 2+j/14 if j > 4 else 3-j//3
        for i in range(-5, 6):
            if abs(i) <= hw: P(X1+16+i, Y1+1+j, PL if (i+j)//3 % 2 else lerp(PL, INK, .45))
    for s in ("front", "right", "left", "back"): x, y, w, h = b[s]; t.fill(x, y+10.2, w, 1.8, hexc("241812"), 4)
    for j in range(6):
        for i in range(7): P(X1+13+i, Y1+41+j, GOLD if 0 < i < 6 and 0 < j < 5 else GOLD2)
    # trench coat, hanging open
    b = allf(t, 16, 32, 8, 12, 4, coat); x, y, w, h = b["front"]; X1, Y1 = int(x*S), int(y*S)
    for j in range(48):
        gap = 3.5+6*(1-j/48)
        for i in range(32):
            d = abs(i-15.5)
            if d < gap: t.a[Y1+j, X1+i, 3] = 0
            elif d < gap+3.5 and j < 26: P(X1+i, Y1+j, lerp(C2, C1, j/26))
            elif d < gap+1.2: P(X1+i, Y1+j, PL)                            # purple lining shows
    for k in range(4):
        for s in (-1, 1):
            for a in range(3):
                for c in range(3): P(X1+15+s*12+a, Y1+14+k*8+c, GOLD2 if a+c < 2 else GOLD)
    x, y, w, h = b["back"]; X1, Y1 = int(x*S), int(y*S)
    for j in range(48): P(X1+16, Y1+j, C0)
    for (dx, L_) in ((5, 13), (22, 9)):                                    # watches on the inside of nothing: patched back
        for i in range(L_//2+3):
            for j in range(L_//2+2): P(X1+dx+i, Y1+22+j, lerp(PL, C1, .35) if 0 < i < L_//2+2 and 0 < j < L_//2+1 else C2)
    for u, v in ((64, 36), (64, 50)):
        b = allf(t, u, v, 4.5, 8, 5, coat); x, y, w, h = b["front"]; X1, Y1 = int(x*S), int(y*S); inner = 0 if u == 64 and v == 36 else 15
        for j in range(32):
            for i in range(3): P(X1+(i if v == 36 else 17-i), Y1+j, PL)
        for s in ("front", "back", "left", "right"):                       # frayed hem
            x, y, w, h = b[s]; X2, Y2, Wd = int(x*S), int((y+h)*S), int(w*S)
            for i in range(Wd): t.a[Y2-1-rng.integers(0, 3):Y2, X2+i, 3] = 0
    allf(t, 84, 36, 9.2, 2.4, 5.4, lambda u, v: lerp(C2, C1, v))
    # arms: sleeve over shirt cuff, ringed hand
    allf(t, 40, 16, 4, 12, 4, lambda u, v: hexc("efe8da") if v < .84 else sk(.85-.3*abs(u-.5)))
    b = allf(t, 40, 32, 4, 10, 4, coat)
    for s in ("front", "right", "left", "back"): x, y, w, h = b[s]; t.fill(x, y+h-1.4, w, 1.2, C2, 4)
    x, y, w, h = faces(40, 16, 4, 12, 4)["front"]; 
    for i in range(16): P(int(x*S)+i, int((y+11)*S), GOLD if i % 4 < 3 else INK)
    b = allf(t, 0, 16, 4, 12, 4, lambda u, v: lerp(hexc("23202b"), hexc("3a3547"), .5+.5*math.sin(u*28)) if v < .82 else hexc("1b120d"))
    x, y, w, h = b["front"]; t.fill(x, y+10.6, w, 1.4, lambda u, v: lerp(hexc("6a4630"), hexc("1b120d"), v), 3)
    # hat
    for a in ((64, 0, 13, 1, 13), (64, 14, 9, 4, 9), (64, 27, 6, 1, 7)): b = allf(t, *a, lambda u, v: lerp(C0, C1, .6+.3*math.sin(u*7+v*5)), 4)
    b = faces(64, 14, 9, 4, 9)
    for s in ("front", "right", "left", "back"): x, y, w, h = b[s]; t.fill(x, y+2.5, w, 1.3, PL, 5)
    x, y, w, h = b["front"]
    for j in range(8):                                                    # price tag tucked in the band
        for i in range(11): P(int(x*S)+22+i, int(y*S)+5+j, hexc("f4efe4") if 0 < i < 10 and 0 < j < 7 else INK)
    for i in range(3): P(int(x*S)+25+i, int(y*S)+8, RED); P(int(x*S)+26, int(y*S)+7+i, RED); P(int(x*S)+29, int(y*S)+7+i, RED)
    # briefcase
    b = allf(t, 84, 50, 2.4, 7, 10, lambda u, v: lerp(hexc("4c2213"), hexc("83462a"), .5+.4*math.sin(v*6+u*3)), 4)
    for s in ("right", "left"):
        x, y, w, h = b[s]; X1, Y1, Wd, Hd = int(x*S), int(y*S), int(w*S), int(h*S)
        for i in range(Wd):
            for j in range(Hd):
                e = min(i, Wd-1-i, j, Hd-1-j)
                if e == 0 or (min(i, Wd-1-i) < 5 and min(j, Hd-1-j) < 5 and min(i, Wd-1-i)+min(j, Hd-1-j) < 7): P(X1+i, Y1+j, GOLD if e else GOLD2)
        t.fill(x, y+2.4, w, .4, INK, 2)
        for k in (.25, .7): t.fill(x+w*k, y+1.8, .9, 1.4, GOLD, 8)
    allf(t, 110, 50, 1, 1.4, 3, hexc("2c1510"))
    save(t.image(), "entity/doe")
# ------------------------------------------------------------------ voice: a synthetic voice, sped up, pitched and driven hard
def speak(text, rate, pitch, rng_, voice=b"en-us"):
    import espeakng_loader as e
    lib = ctypes.CDLL(e.get_library_path()); sr = lib.espeak_Initialize(2, 0, str(e.get_data_path()).encode(), 0); out = []
    CB = ctypes.CFUNCTYPE(ctypes.c_int, ctypes.POINTER(ctypes.c_short), ctypes.c_int, ctypes.c_void_p)
    def cb(w, n, ev):
        if w and n: out.append(np.ctypeslib.as_array(w, (n,)).copy())
        return 0
    c = CB(cb); lib.espeak_SetSynthCallback(c); print("voice", lib.espeak_SetVoiceByName(voice))
    for k, v in ((1, rate), (2, 200), (3, pitch), (4, rng_)): lib.espeak_SetParameter(k, v, 0)
    b = text.encode(); lib.espeak_Synth(b, len(b)+1, 0, 0, 0, 1, None, None); lib.espeak_Synchronize()
    return np.concatenate(out).astype(float)/32768, sr
def voice():
    x, sr = speak("What's your DEAL, though!", 150, 62, 95)
    nz = np.nonzero(np.abs(x) > .01)[0]; x = x[nz[0]:nz[-1]+1]; n = len(x); t = np.arange(n)/sr
    x = np.interp(np.arange(0, n, 1.0)*1.0, np.arange(n), x)
    x /= np.abs(x).max(); X = np.fft.rfft(x); fr = np.fft.rfftfreq(len(x), 1/sr); X *= 1/(1+(160/np.maximum(fr, 1))**4)*(1+1.6*np.exp(-((fr-2600)/1300)**2)); x = np.fft.irfft(X, len(x)); x /= np.abs(x).max()
    env = np.sqrt(np.convolve(x*x, np.ones(int(.02*sr))/int(.02*sr), "same"))+.05; x = x/env**.55                # squash like a shout
    x = np.tanh(2.2*x/np.abs(x).max())
    y = np.concatenate([x, np.zeros(int(.45*sr))])                                                             # slap echo off the houses
    for d, g in ((.09, .22), (.19, .12), (.31, .06)): k = int(d*sr); y[k:k+len(x)] += x*g
    y *= .89/np.abs(y).max()
    with wave.open("/tmp/doe.wav", "wb") as w: w.setnchannels(1); w.setsampwidth(2); w.setframerate(sr); w.writeframes((y*32767).astype(np.int16).tobytes())
    subprocess.run(["ffmpeg", "-y", "-loglevel", "error", "-i", "/tmp/doe.wav", "-ar", "44100", "-c:a", "libvorbis", "-q:a", "5", ROOT+"/sounds/doe_yell.ogg"], check=True); print("yell %.2fs" % (len(y)/sr))
# ------------------------------------------------------------------ text
D = "doe."+M+"."
L = {"entity."+M+".doe": "Doe", "item."+M+".doe_spawn_egg": "Doe Spawn Egg", "subtitles."+M+".doe_yell": "Doe yells",
 D+"yell": "what's your deal though!",
 D+"hello1": "Psst. %s, right? You look like somebody who could use a deal.", D+"hello2": "Welcome, welcome! Everything in this coat is for sale. Except the coat.", D+"hello3": "Ah, a customer. Or a tourist. Which one is it, %s?",
 D+"sulk1": "No. I need a minute. You really hurt me back there.", D+"sulk2": "I'm not talking business with you right now, %s.", D+"sulk3": "Give me a moment. I'm still thinking about what you did.",
 D+"ask.deal": "Let's make a deal.", D+"ask.who": "Who are you?", D+"ask.rumour": "Heard anything interesting?", D+"ask.bye": "Bye.",
 D+"who1": "Name's Doe. Every village has a Doe. Don't think about it too hard.", D+"who2": "I'm a businessman. The briefcase is real leather. Probably.", D+"who3": "Doe. Just Doe. I buy, I sell, and I don't answer the other questions.",
 D+"rumour1": "They say there's a cathedral in the Scxr Realm, black stone, taller than the clouds. Hardly anyone ever finds it. I happen to know the way.", D+"rumour2": "If a man with wings starts smoking something red, hit him until he stops. Don't let him finish. Trust me.",
 D+"rumour3": "Build a frame out of Scxrite and light it with a Scxr Spark. What happens after that is not my problem.", D+"rumour4": "Some captain with a pipe for an arm still owes me money. If you see steam, back up.", D+"rumour5": "Sins come in packs of thirty-seven. Don't ask me why. Nobody will tell me either.",
 D+"bye1": "Don't be a stranger.", D+"bye2": "You'll be back. They always come back.", D+"bye3": "My coat is always open.",
 D+"offer.sell1": "Look at this. Fell off a cart. Not my cart.", D+"offer.sell2": "For you, a special price. The same special price everyone gets.", D+"offer.sell3": "Finest quality. No refunds, no questions.",
 D+"offer.buy1": "I'm looking for something. You bring it, I pay. Simple.", D+"offer.buy2": "Got any of these lying around? I know a guy who needs them.",
 D+"offer.directions": "Last one, and keep your voice down. A compass that points to Lord Scxr's cathedral. There aren't many of those buildings around.",
 D+"deal.yes": "Deal.", D+"deal.less": "That's too expensive.", D+"deal.more": "That's not enough.", D+"deal.other": "Show me something else.", D+"deal.no": "No deal.",
 D+"haggle.ask1": "Too expensive? You're breaking my heart. All right, say a number.", D+"haggle.ask2": "Oh, so we're doing this. Go on then.",
 D+"haggle.less1": "Take a little off.", D+"haggle.less2": "How about a third off?", D+"haggle.less3": "I'll pay almost nothing.", D+"haggle.more1": "Add a little on top.", D+"haggle.more2": "How about a third more?", D+"haggle.more3": "Pay me nearly double.",
 D+"haggle.back": "Never mind.", D+"haggle.relax": "Smart. So, where were we?", D+"haggle.enough": "That's my final price. I have a family. Somewhere.", D+"haggle.ok1": "Fine. Fine! But you're robbing me.", D+"haggle.ok2": "Don't tell the other villages I did this.", D+"haggle.ok3": "You drive a hard bargain. I like it. I hate it.",
 D+"done1": "Pleasure doing business.", D+"done2": "See? Everybody wins. Mostly me.", D+"done3": "Sold! Anything else?", D+"done.directions": "It only works in the Scxr Realm. And you didn't get it from me.",
 D+"directions.lost": "Huh. I lost the address. Keep your emeralds, I'll look for it.", D+"sold_out": "You cleaned me out. Come back tomorrow.", D+"too_late": "Too late, that one is gone.",
 D+"fail.sorry": "Sorry.", D+"fail.leave": "Walk away.", D+"you_give": "You give", D+"you_get": "You get",
 D+"compass": "Doe's Compass", D+"compass.where": "Scxr Cathedral, near x %s, z %s", D+"compass.only": "Points the way in the Scxr Realm"}
def data():
    p = ROOT+"/lang/en_us.json"; j = json.load(open(p)); j.update(L); json.dump(j, open(p, "w"), indent=2, ensure_ascii=False)
    p = ROOT+"/sounds.json"; j = json.load(open(p)); j["doe_yell"] = {"subtitle": "subtitles."+M+".doe_yell", "sounds": [M+":doe_yell"]}; json.dump(j, open(p, "w"), indent=2)
    json.dump({"parent": "minecraft:item/template_spawn_egg"}, open(ROOT+"/models/item/doe_spawn_egg.json", "w"), indent=2)
if __name__ == "__main__": skin(); voice(); data()

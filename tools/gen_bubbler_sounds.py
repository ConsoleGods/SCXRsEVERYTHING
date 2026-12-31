"""Makes the Void Bubbler sounds from scratch (needs numpy, scipy and ffmpeg). Run from the project root."""
import os, subprocess, sys, tempfile
import numpy as np
from scipy.io import wavfile
from scipy.signal import butter, sosfilt

SR = 44100
OUT = sys.argv[1] if len(sys.argv) > 1 else "src/main/resources/assets/scxrs_everything/sounds"
rng = np.random.default_rng(37)


def band(x, lo, hi, order=2):
    return sosfilt(butter(order, [lo, hi], "band", fs=SR, output="sos"), x)


def noise(n):
    return rng.standard_normal(n)


def fade(x, a, b):
    a, b = int(a * SR), int(b * SR)
    x = x.copy()
    x[:a] *= np.sin(np.linspace(0, np.pi / 2, a)) ** 2
    x[-b:] *= np.cos(np.linspace(0, np.pi / 2, b)) ** 2
    return x


def bubbles(n, rate, lo, hi):
    """Each bubble is a short ringing tone that slides up as it reaches the surface."""
    out = np.zeros(n + SR)
    for start in np.cumsum(rng.exponential(SR / rate, int(rate * n / SR * 2))).astype(int):
        if start >= n:
            break
        f = np.exp(rng.uniform(np.log(lo), np.log(hi)))
        d = rng.uniform(0.018, 0.055) * (300 / f) ** 0.3
        t = np.arange(int(d * 5 * SR)) / SR
        tone = np.sin(2 * np.pi * f * (t + rng.uniform(1, 5) * t * t)) * np.exp(-t / d) * np.minimum(t / 0.002, 1)
        out[start:start + len(t)] += tone * rng.uniform(0.3, 1) * (250 / f) ** 0.4
    return out[:n]


def draw(seconds):
    """The rip: water gurgling in the chamber, air rushing down the neck, a little crackle from the bowl."""
    n = int(seconds * SR)
    chug = np.interp(np.arange(n), np.arange(0, n + 1500, 1500), rng.uniform(0.25, 1, n // 1500 + 2))
    gurgle = bubbles(n, 75, 130, 420) + 0.45 * bubbles(n, 50, 420, 1000)
    chamber = band(noise(n), 140, 420) * chug
    air = band(noise(n), 900, 3800) * (0.5 + 0.5 * chug)
    crackle = np.zeros(n)
    for s in rng.integers(0, n - 200, int(16 * seconds)):
        crackle[s:s + 200] += noise(200) * np.exp(-np.arange(200) / 35) * rng.uniform(0.2, 1)
    x = gurgle * 0.55 * (0.55 + 0.45 * chug) + chamber * 1.1 + air * 0.07 + band(crackle, 2000, 9000) * 0.18
    return fade(np.tanh(x * 0.9), 0.10, 0.15)


def light():
    n = int(0.6 * SR)
    t = np.arange(n) / SR
    x = np.zeros(n)
    for at, amp in ((0.02, 0.5), (0.05, 0.9), (0.075, 0.6)):
        e = np.where(t >= at, np.exp(-np.maximum(t - at, 0) / 0.008), 0)
        x += band(noise(n), 2500, 9000) * e * amp
    flame = np.clip((t - 0.09) / 0.05, 0, 1) * np.exp(-np.maximum(t - 0.14, 0) / 0.22)
    return fade(x + band(noise(n), 200, 1400) * flame * 0.55, 0.002, 0.12)


def exhale():
    n = int(1.7 * SR)
    t = np.arange(n) / SR
    env = np.clip(t / 0.12, 0, 1) * np.exp(-np.maximum(t - 0.25, 0) / 0.6)
    x = band(noise(n), 350, 1100) + 0.55 * band(noise(n), 1300, 2800) + 0.15 * band(noise(n), 3500, 7000)
    return fade(x * env, 0.03, 0.35)


def save(name, x, peak):
    x = x / np.abs(x).max() * peak
    wav = os.path.join(tempfile.gettempdir(), name + ".wav")
    wavfile.write(wav, SR, (x * 32767).astype(np.int16))
    # mono, so Minecraft can place it in the world
    subprocess.run(["ffmpeg", "-loglevel", "error", "-y", "-i", wav, "-ac", "1", "-c:a", "libvorbis", "-q:a", "5", os.path.join(OUT, name + ".ogg")], check=True)
    os.remove(wav)


save("bubbler_light", light(), 0.7)
for i in range(1, 5):
    save(f"bubbler_draw_{i}", draw(0.65), 0.85)
save("bubbler_exhale", exhale(), 0.75)

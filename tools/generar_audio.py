#!/usr/bin/env python3
"""
Genera de forma procedimental (síntesis digital, sin muestras con derechos de autor)
los 15 paisajes sonoros / piezas musicales del museo (5 por sala) y el sonido de interfaz.

Técnicas: cuerda pulsada Karplus-Strong (arpa / laúd), flauta tipo ney con vibrato,
percusión de marco (darbuka / pandero), sistro metálico, drones vocales con formantes,
ruido filtrado (viento, agua, cantera) y reverberación por convolución.
Escala principal: modo Hijaz sobre Re (sonoridad asociada a la música del norte de África).

Uso:  python3 tools/generar_audio.py  ->  app/src/main/res/raw/*.ogg
Requiere: numpy, scipy, ffmpeg (con libvorbis).
"""
import os, subprocess, tempfile
import numpy as np
from scipy import signal
from scipy.io import wavfile

SR = 32000
OUT = os.path.join(os.path.dirname(os.path.abspath(__file__)), "..", "app", "src", "main", "res", "raw")
os.makedirs(OUT, exist_ok=True)
rng = np.random.default_rng(1922)  # año del descubrimiento de la tumba de Tutankamón

def secs(n): return int(n * SR)
def midi(m): return 440.0 * 2 ** ((m - 69) / 12)

HIJAZ_D = [62, 63, 66, 67, 69, 70, 72, 74, 75, 78, 79]  # Re Mib Fa# Sol La Sib Do Re ...

# ---------------------------------------------------------------- utilidades
def bandpass(x, lo, hi, order=2):
    sos = signal.butter(order, [lo, hi], btype="band", fs=SR, output="sos")
    return signal.sosfilt(sos, x)

def lowpass(x, f, order=2):
    sos = signal.butter(order, f, btype="low", fs=SR, output="sos")
    return signal.sosfilt(sos, x)

def highpass(x, f, order=2):
    sos = signal.butter(order, f, btype="high", fs=SR, output="sos")
    return signal.sosfilt(sos, x)

def pink(n):
    w = rng.standard_normal(n)
    b = [0.049922035, -0.095993537, 0.050612699, -0.004408786]
    a = [1, -2.494956002, 2.017265875, -0.522189400]
    return signal.lfilter(b, a, w)

def brown(n):
    x = np.cumsum(rng.standard_normal(n))
    x = highpass(x, 20)
    return x / (np.max(np.abs(x)) + 1e-9)

def lfo(n, f, lo=0.0, hi=1.0, phase=0.0):
    t = np.arange(n) / SR
    return lo + (hi - lo) * 0.5 * (1 + np.sin(2 * np.pi * f * t + phase))

def norm(x, peak=0.9):
    m = np.max(np.abs(x)) + 1e-9
    return x / m * peak

def reverb(x, seconds=2.0, mix=0.3, bright=4000):
    n = secs(seconds)
    ir = rng.standard_normal(n) * np.exp(-np.linspace(0, 7, n))
    ir = lowpass(ir, bright)
    wet = signal.fftconvolve(x, ir)[: len(x)]
    wet = norm(wet, np.max(np.abs(x)) + 1e-9)
    return (1 - mix) * x + mix * wet

def place(buf, snd, start):
    i = int(start * SR)
    if i >= len(buf): return
    j = min(len(buf), i + len(snd))
    buf[i:j] += snd[: j - i]

def env_adsr(n, a=0.01, r=0.3):
    e = np.ones(n)
    na, nr = max(1, secs(a)), max(1, min(n, secs(r)))
    e[:na] = np.linspace(0, 1, na)
    e[-nr:] *= np.linspace(1, 0, nr)
    return e

def loopable(x, fade=1.5):
    """Funde el final con el inicio para que el audio pueda repetirse sin cortes."""
    nf = secs(fade)
    head, tail = x[:nf].copy(), x[-nf:].copy()
    w = np.linspace(0, 1, nf)
    y = x[:-nf].copy()
    y[:nf] = head * w + tail * (1 - w)
    return y

# ---------------------------------------------------------------- instrumentos
def pluck(freq, dur, bright=0.5, decay=0.996):
    """Karplus-Strong mediante filtro IIR (arpa / laúd)."""
    n = secs(dur)
    N = max(2, int(SR / freq))
    exc = rng.uniform(-1, 1, N)
    exc = lowpass(np.concatenate([exc, np.zeros(16)]), 1500 + 6000 * bright)[:N]
    x = np.zeros(n); x[:N] = exc
    a = np.zeros(N + 2); a[0] = 1; a[N] = -decay * 0.5; a[N + 1] = -decay * 0.5
    y = signal.lfilter([1.0], a, x)
    return y * env_adsr(n, 0.002, 0.08)

def ney(freq, dur, vib=5.2, breath=0.25):
    """Flauta de caña con vibrato y soplo."""
    n = secs(dur); t = np.arange(n) / SR
    f = freq * (1 + 0.006 * np.sin(2 * np.pi * vib * t) * np.clip(t / 0.4, 0, 1))
    ph = 2 * np.pi * np.cumsum(f) / SR
    tone = np.sin(ph) + 0.25 * np.sin(2 * ph) + 0.08 * np.sin(3 * ph)
    air = bandpass(rng.standard_normal(n), freq * 0.8, min(freq * 6, SR / 2 - 100)) * breath
    e = env_adsr(n, min(0.25, dur * 0.3), min(0.35, dur * 0.4))
    return (tone * 0.8 + air) * e

def drum_dum(dur=0.6):
    n = secs(dur); t = np.arange(n) / SR
    f = 70 + 90 * np.exp(-t * 30)
    body = np.sin(2 * np.pi * np.cumsum(f) / SR) * np.exp(-t * 7)
    slap = bandpass(rng.standard_normal(n), 150, 900) * np.exp(-t * 60) * 0.5
    return body + slap

def drum_tek(dur=0.15):
    n = secs(dur); t = np.arange(n) / SR
    return bandpass(rng.standard_normal(n), 1800, 6000) * np.exp(-t * 55) * 0.8

def sistrum(dur=0.5):
    """Sistro: discos metálicos que tintinean."""
    n = secs(dur); t = np.arange(n) / SR
    out = np.zeros(n)
    for _ in range(6):
        f0 = rng.uniform(3200, 7500)
        dly = rng.uniform(0, 0.04)
        tt = np.clip(t - dly, 0, None)
        out += np.sin(2 * np.pi * f0 * tt) * np.exp(-tt * rng.uniform(18, 35)) * (t >= dly)
    out += highpass(rng.standard_normal(n), 5000) * np.exp(-t * 25) * 0.4
    return out * 0.35

def finger_cymbal(dur=1.5):
    n = secs(dur); t = np.arange(n) / SR
    out = sum(np.sin(2 * np.pi * f * t) * np.exp(-t * d) for f, d in [(2650, 3), (4120, 4.5), (6230, 6)])
    return out * 0.25

def chisel(dur=0.4, ring=2400):
    n = secs(dur); t = np.arange(n) / SR
    click = highpass(rng.standard_normal(n), 2500) * np.exp(-t * 120)
    tone = np.sin(2 * np.pi * ring * t) * np.exp(-t * 30) * 0.4 + np.sin(2 * np.pi * ring * 1.48 * t) * np.exp(-t * 40) * 0.2
    thud = lowpass(rng.standard_normal(n), 400) * np.exp(-t * 25) * 0.6
    return click + tone + thud

def drone(freq, dur, harmonics=6, wobble=0.15):
    n = secs(dur); t = np.arange(n) / SR
    out = np.zeros(n)
    for h in range(1, harmonics + 1):
        out += np.sin(2 * np.pi * freq * h * t + rng.uniform(0, 6)) / h * lfo(n, wobble * h * 0.37, 0.5, 1.0, rng.uniform(0, 6))
    return out

def voice_drone(freq, dur, vowel="a"):
    """Coro masculino sugerido mediante diente de sierra + filtros de formantes."""
    formants = {"a": [(800, 80), (1150, 90), (2900, 120)], "o": [(450, 70), (800, 80), (2830, 100)],
                "u": [(325, 50), (700, 60), (2530, 100)]}[vowel]
    n = secs(dur); t = np.arange(n) / SR
    f = freq * (1 + 0.004 * np.sin(2 * np.pi * 4.8 * t))
    saw = signal.sawtooth(2 * np.pi * np.cumsum(f) / SR)
    out = np.zeros(n)
    for fc, bw in formants:
        out += bandpass(saw, max(40, fc - bw), fc + bw)
    return out

def bird(dur=0.25):
    n = secs(dur); t = np.arange(n) / SR
    f0 = rng.uniform(2500, 4200)
    f = f0 + 900 * np.sin(2 * np.pi * rng.uniform(8, 20) * t)
    return np.sin(2 * np.pi * np.cumsum(f) / SR) * np.sin(np.pi * t / dur) ** 2 * 0.3

def bubble(dur=0.08):
    n = secs(dur); t = np.arange(n) / SR
    f = rng.uniform(500, 1300) * (1 + 3 * t)
    return np.sin(2 * np.pi * np.cumsum(f) / SR) * np.exp(-t * 60) * 0.25

def drip(dur=0.6):
    n = secs(dur); t = np.arange(n) / SR
    f = rng.uniform(900, 1600) * (1 + 1.5 * t)
    return np.sin(2 * np.pi * np.cumsum(f) / SR) * np.exp(-t * 18) * 0.3

def wind(n, lo=200, hi=1200, gust=0.07):
    base = pink(n)
    a = bandpass(base, lo, hi) * lfo(n, gust, 0.2, 1.0)
    b = bandpass(pink(n), hi, hi * 2.5) * lfo(n, gust * 1.7, 0.0, 0.5, 2.0)
    return norm(a + b, 0.6)

# ---------------------------------------------------------------- composición
def melody(buf, start, end, inst, scale, step=0.5, octave=0, density=0.8, dur_mult=2.5, gain=0.5):
    idx = 3; t = start
    while t < end - 1:
        if rng.random() < density:
            idx = int(np.clip(idx + rng.choice([-2, -1, -1, 0, 1, 1, 2]), 0, len(scale) - 1))
            f = midi(scale[idx] + 12 * octave)
            place(buf, inst(f, step * dur_mult) * gain, t)
        t += step * rng.choice([1, 1, 1, 2, 0.5])

def maqsum(buf, start, end, bpm=96, gain=0.5, with_sistrum=False):
    beat = 60 / bpm
    pattern = [("D", 0), ("T", 1), ("T", 1.5), ("D", 2.5), ("T", 3)]
    t = start
    while t < end - 1:
        for kind, off in pattern:
            place(buf, (drum_dum() if kind == "D" else drum_tek()) * gain, t + off * beat)
        if with_sistrum:
            for k in range(4):
                place(buf, sistrum() * gain * 0.7, t + k * beat + beat * 0.5)
        t += 4 * beat

def render(name, x, fade_loop=True):
    x = norm(x, 0.85)
    if fade_loop:
        x = loopable(x)
    else:
        nfo = min(secs(2.0), len(x) // 3); x[-nfo:] *= np.linspace(1, 0, nfo)
        x[: secs(0.01)] *= np.linspace(0, 1, secs(0.01))
    with tempfile.NamedTemporaryFile(suffix=".wav", delete=False) as f:
        wavfile.write(f.name, SR, (x * 32767).astype(np.int16))
        out = os.path.join(OUT, name + ".ogg")
        # Normalización de sonoridad (EBU R128) para que todas las pistas suenen parejas
        subprocess.run(["ffmpeg", "-y", "-loglevel", "error", "-i", f.name,
                        "-af", "loudnorm=I=-18:TP=-1.5:LRA=11", "-ar", str(SR),
                        "-c:a", "libvorbis", "-q:a", "4", out], check=True)
    os.unlink(f.name)
    print("✓", name, f"{len(x)/SR:.1f}s", os.path.getsize(out) // 1024, "KB")

D = 34.0  # duración (s) antes del fundido para loop

# ======================= VIDA COTIDIANA =======================
def vc_nilo_amanecer():
    n = secs(D); x = brown(n) * 0.25 + lowpass(pink(n), 700) * 0.4  # corriente del río
    x = x * lfo(n, 0.11, 0.6, 1.0)
    for _ in range(60): place(x, bubble(), rng.uniform(0, D))
    for _ in range(28): place(x, bird(rng.uniform(0.12, 0.35)), rng.uniform(0, D))
    x += wind(n, 150, 600, 0.05) * 0.25
    return reverb(x, 1.2, 0.15)

def vc_taller_artesanos():
    n = secs(D); x = bandpass(pink(n), 200, 1500) * 0.15 * lfo(n, 0.2, 0.5, 1)
    t = 0.3
    while t < D - 1:  # martillos y cinceles de joyeros, carpinteros y metalurgos
        place(x, chisel(0.4, rng.choice([1800, 2400, 3100])) * rng.uniform(0.4, 0.8), t)
        t += rng.choice([0.45, 0.45, 0.9, 0.3])
    t = 1.0
    while t < D - 1:  # sierra de carpintero
        seg = bandpass(rng.standard_normal(secs(0.35)), 1500, 4500) * np.sin(np.pi * np.linspace(0, 1, secs(0.35))) * 0.25
        for k in range(4): place(x, seg, t + k * 0.4)
        t += rng.uniform(4, 7)
    return reverb(x, 0.8, 0.2)

def vc_arpa_banquete():
    n = secs(D); x = np.zeros(n)
    x += drone(midi(50), D, 5) * 0.12
    melody(x, 0.5, D, lambda f, d: pluck(f, d, 0.6, 0.997), HIJAZ_D, step=0.42, gain=0.6)
    melody(x, 4, D, lambda f, d: pluck(f, d, 0.3, 0.995), HIJAZ_D, step=0.84, octave=-1, density=0.6, gain=0.4)
    maqsum(x, 2, D, bpm=84, gain=0.18)
    return reverb(x, 1.8, 0.28)

def vc_flauta_pastor():
    n = secs(D); x = drone(midi(38), D, 4) * 0.18 + wind(n, 200, 800, 0.04) * 0.12
    t = 0.8
    while t < D - 2:
        idx = rng.integers(2, 8)
        for _ in range(rng.integers(3, 6)):
            idx = int(np.clip(idx + rng.choice([-1, 0, 1, 2, -2]), 0, len(HIJAZ_D) - 1))
            d = rng.choice([0.6, 0.9, 1.4])
            place(x, ney(midi(HIJAZ_D[idx] + 12), d + 0.3) * 0.5, t)
            t += d
        t += rng.uniform(0.8, 1.6)
    return reverb(x, 2.5, 0.35)

def vc_danza_sistro():
    n = secs(D); x = np.zeros(n)
    maqsum(x, 0, D, bpm=112, gain=0.55, with_sistrum=True)
    melody(x, 1, D, lambda f, d: pluck(f, d, 0.8, 0.994), HIJAZ_D, step=0.268, gain=0.35)
    for k in range(0, int(D), 8): place(x, finger_cymbal() * 0.6, k + 0.01)
    return reverb(x, 1.0, 0.18)

# ======================= ARQUITECTURA =======================
def ar_viento_desierto():
    n = secs(D); x = wind(n, 120, 900, 0.06) + wind(n, 400, 2000, 0.09) * 0.5
    sand = highpass(rng.standard_normal(n), 4000) * lfo(n, 0.09, 0.0, 0.12, 1.0)
    return reverb(x + sand, 2.0, 0.2)

def ar_cantera():
    n = secs(D); x = wind(n, 120, 600, 0.05) * 0.3
    t = 0.2
    while t < D - 1:  # cinceles de cobre en la cantera, cuadrillas alternadas
        place(x, chisel(0.4, rng.choice([1500, 1900])) * 0.7, t)
        place(x, chisel(0.4, 2200) * 0.35, t + 0.22)
        t += 0.75
    t = 2.0
    while t < D - 3:  # bloque arrastrado sobre trineo
        dur = rng.uniform(1.5, 2.5)
        drag = lowpass(brown(secs(dur)), 300) * np.sin(np.pi * np.linspace(0, 1, secs(dur)))
        place(x, drag * 0.8, t)
        t += rng.uniform(5, 8)
    return reverb(x, 1.5, 0.25)

def ar_canto_obreros():
    n = secs(D); x = np.zeros(n)
    beat = 60 / 72; t = 0
    notes = [50, 50, 53, 55, 53, 50, 48, 50]
    i = 0
    while t < D - 2:  # llamada y respuesta de los equipos de trabajo
        f = midi(notes[i % len(notes)])
        place(x, voice_drone(f, beat * 1.9, "a") * np.hanning(secs(beat * 1.9)) * 0.6, t)
        place(x, voice_drone(f * 0.75, beat * 1.9, "o") * np.hanning(secs(beat * 1.9)) * 0.4, t + beat * 2)
        place(x, drum_dum(0.5) * 0.6, t); place(x, drum_dum(0.5) * 0.6, t + beat * 2)
        place(x, drum_tek() * 0.4, t + beat * 3)
        t += beat * 4; i += 1
    x += wind(n, 150, 700, 0.05) * 0.15
    return reverb(x, 1.6, 0.25)

def ar_templo_karnak():
    n = secs(D); x = drone(midi(38), D, 7, 0.08) * 0.5 + voice_drone(midi(38), D, "u") * 0.25
    for k in np.arange(1.0, D - 1, 3.2):
        place(x, sistrum(0.8) * 0.5, k); place(x, sistrum(0.6) * 0.35, k + 0.4)
    for _ in range(8): place(x, drip(), rng.uniform(0, D))
    return reverb(x, 4.0, 0.5, bright=2500)

def ar_amanecer_abu_simbel():
    n = secs(D); t = np.arange(n) / SR
    swell = np.clip(t / (D * 0.7), 0, 1) ** 1.5
    x = (drone(midi(38), D, 6) * 0.4 + drone(midi(45), D, 4) * 0.25) * (0.3 + 0.7 * swell)
    melody(x, 3, D, lambda f, d: pluck(f, d, 0.7, 0.998), HIJAZ_D, step=0.55, gain=0.45)
    melody(x, 12, D, lambda f, d: ney(f, d), HIJAZ_D, step=1.1, octave=1, density=0.7, dur_mult=1.2, gain=0.25)
    for k in np.arange(D * 0.6, D - 1, 4): place(x, finger_cymbal() * 0.5, k)
    return reverb(x, 2.5, 0.35)

# ======================= ARTE =======================
def at_taller_escultor():
    n = secs(D); x = bandpass(pink(n), 150, 900) * 0.1
    t = 0.3
    while t < D - 1:  # cincel fino sobre caliza y pulido con arena
        place(x, chisel(0.3, rng.choice([2800, 3300, 3600])) * rng.uniform(0.25, 0.55), t)
        t += rng.choice([0.35, 0.5, 0.7, 1.2])
    t = 3.0
    while t < D - 3:
        d = rng.uniform(1.0, 2.0)
        scrape = bandpass(rng.standard_normal(secs(d)), 2000, 7000) * np.sin(np.pi * np.linspace(0, 1, secs(d))) * 0.15
        place(x, scrape * lfo(secs(d), 3, 0.4, 1), t)
        t += rng.uniform(4, 6)
    return reverb(x, 1.0, 0.25)

def at_himno_aton():
    n = secs(D); x = drone(midi(50), D, 5) * 0.15
    melody(x, 0.5, D, lambda f, d: pluck(f, d, 0.4, 0.998), HIJAZ_D, step=0.7, gain=0.55)
    melody(x, 6, D, lambda f, d: ney(f, d), HIJAZ_D, step=1.4, octave=1, density=0.6, dur_mult=1.1, gain=0.22)
    return reverb(x, 3.0, 0.4)

def at_tumba_misterio():
    n = secs(D); x = drone(midi(31), D, 5, 0.05) * 0.4 + lowpass(brown(n), 200) * 0.3
    for _ in range(22): place(x, drip(), rng.uniform(0, D))
    for k in np.arange(4.0, D - 2, 9): place(x, voice_drone(midi(43), 3.5, "u") * np.hanning(secs(3.5)) * 0.3, k)
    return reverb(x, 4.5, 0.55, bright=1800)

def at_juicio_osiris():
    n = secs(D); x = drone(midi(38), D, 6) * 0.3
    beat = 60 / 60; t = 0
    while t < D - 1:  # pulso solemne, como el latido del corazón en la balanza
        place(x, drum_dum(0.9) * 0.8, t); place(x, drum_dum(0.7) * 0.5, t + beat * 0.35)
        place(x, sistrum(0.7) * 0.4, t + beat * 2)
        t += beat * 4
    melody(x, 4, D, lambda f, d: ney(f, d), HIJAZ_D, step=1.0, octave=0, density=0.55, dur_mult=1.3, gain=0.3)
    return reverb(x, 3.0, 0.4)

def at_oro_tutankamon():
    n = secs(D); x = np.zeros(n)
    melody(x, 0.3, D, lambda f, d: pluck(f, d, 0.9, 0.996), HIJAZ_D, step=0.3, octave=1, gain=0.4)
    melody(x, 0.3, D, lambda f, d: pluck(f, d, 0.5, 0.997), HIJAZ_D, step=0.6, gain=0.45)
    for k in np.arange(0.0, D - 1, 2.4): place(x, finger_cymbal() * 0.55, k)
    x += drone(midi(50), D, 4) * 0.12
    return reverb(x, 2.2, 0.32)

def ui_toque():
    """Sonido corto de interfaz: sistro + crótalo."""
    x = np.zeros(secs(1.2))
    place(x, finger_cymbal(1.1) * 0.8, 0); place(x, sistrum(0.4) * 0.6, 0.02)
    return x

if __name__ == "__main__":
    tracks = [vc_nilo_amanecer, vc_taller_artesanos, vc_arpa_banquete, vc_flauta_pastor, vc_danza_sistro,
              ar_viento_desierto, ar_cantera, ar_canto_obreros, ar_templo_karnak, ar_amanecer_abu_simbel,
              at_taller_escultor, at_himno_aton, at_tumba_misterio, at_juicio_osiris, at_oro_tutankamon]
    for fn in tracks:
        render(fn.__name__, fn())
    render("ui_toque", ui_toque(), fade_loop=False)

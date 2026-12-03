#!/usr/bin/env python3
"""
Renderiza el video de bienvenida local (res/raw/intro_museo.mp4) que se reproduce con
Media3 ExoPlayer: amanecer sobre Guiza, el Nilo, títulos en Cinzel y banda de jeroglíficos.
La música es la pista generada ar_amanecer_abu_simbel.ogg (ejecutar antes generar_audio.py).
Requiere: numpy, Pillow, ffmpeg (libx264 + aac).
"""
import os, subprocess
import numpy as np
from PIL import Image, ImageDraw, ImageFont, ImageFilter

ROOT = os.path.join(os.path.dirname(os.path.abspath(__file__)), "..")
RAW = os.path.join(ROOT, "app/src/main/res/raw")
FONT = os.path.join(ROOT, "app/src/main/res/font")
W, H, FPS, DUR = 1280, 720, 24, 14
cinzel_big = ImageFont.truetype(os.path.join(FONT, "cinzel.ttf"), 58)
cinzel_small = ImageFont.truetype(os.path.join(FONT, "cinzel.ttf"), 30)
glyph_font = ImageFont.truetype(os.path.join(FONT, "noto_hieroglyphs.ttf"), 40)
GLYPHS = "𓂀 𓋹 𓆣 𓇳 𓊝 𓃭 𓅓 𓁹 𓋹 𓂀 𓆣 𓇳 𓊝 𓃭 𓅓"
rng = np.random.default_rng(7)
stars = [(rng.uniform(0, W), rng.uniform(0, H * 0.55), rng.uniform(0.6, 2.2)) for _ in range(160)]

def lerp(a, b, t): return tuple(int(a[i] + (b[i] - a[i]) * t) for i in range(3))
def ease(t): return t * t * (3 - 2 * t)

def frame(i):
    t = i / FPS; p = min(1.0, t / 9.0)  # progreso del amanecer
    img = Image.new("RGB", (W, H))
    d = ImageDraw.Draw(img)
    top = lerp((8, 12, 40), (31, 58, 147), ease(p)); mid = lerp((20, 20, 60), (233, 150, 70), ease(p))
    horizon = int(H * 0.68)
    for y in range(horizon):
        d.line([(0, y), (W, y)], fill=lerp(top, mid, (y / horizon) ** 1.6))
    for (x, y, r) in stars:  # estrellas que se desvanecen
        a = max(0.0, 1 - p * 1.6)
        if a > 0: d.ellipse([x - r, y - r, x + r, y + r], fill=lerp(top, (255, 250, 220), a))
    # sol naciente con halo
    sy = horizon + 60 - ease(p) * 260; sx = W * 0.62
    glow = Image.new("RGBA", (W, H), (0, 0, 0, 0)); g = ImageDraw.Draw(glow)
    for rad, alpha in [(190, 30), (130, 55), (90, 90)]:
        g.ellipse([sx - rad, sy - rad, sx + rad, sy + rad], fill=(255, 200, 90, alpha))
    g.ellipse([sx - 55, sy - 55, sx + 55, sy + 55], fill=(255, 226, 140, 255))
    img = Image.alpha_composite(img.convert("RGBA"), glow.filter(ImageFilter.GaussianBlur(18))).convert("RGB")
    d = ImageDraw.Draw(img)
    # desierto
    sand_top = lerp((40, 30, 30), (201, 160, 90), ease(p)); sand_bot = lerp((25, 18, 18), (150, 105, 55), ease(p))
    for y in range(horizon, H):
        d.line([(0, y), (W, y)], fill=lerp(sand_top, sand_bot, (y - horizon) / (H - horizon)))
    # el Nilo
    river = lerp((15, 25, 60), (42, 157, 143), ease(p))
    d.polygon([(0, H * 0.86), (W * 0.35, H * 0.80), (W, H * 0.84), (W, H * 0.92), (W * 0.4, H * 0.90), (0, H * 0.96)], fill=river)
    # pirámides de Guiza (Keops, Kefrén, Micerinos) con cara iluminada
    lit = lerp((30, 22, 25), (226, 180, 105), ease(p)); shade = lerp((18, 14, 18), (150, 108, 62), ease(p))
    for cx, base, hgt in [(W * 0.30, 300, 230), (W * 0.52, 270, 205), (W * 0.70, 150, 115)]:
        apex = (cx, horizon - hgt); l = (cx - base / 2, horizon + 6); r = (cx + base / 2, horizon + 6)
        d.polygon([apex, l, (cx, horizon + 6)], fill=shade); d.polygon([apex, (cx, horizon + 6), r], fill=lit)
    # títulos
    a1 = max(0.0, min(1.0, (t - 3.0) / 1.5)); a2 = max(0.0, min(1.0, (t - 5.0) / 1.5))
    gold = (233, 196, 106)
    if a1 > 0:
        over = Image.new("RGBA", (W, H), (0, 0, 0, 0)); o = ImageDraw.Draw(over)
        o.text((W / 2, H * 0.17), "Museo Interactivo", font=cinzel_big, fill=gold + (int(255 * a1),), anchor="mm")
        o.text((W / 2, H * 0.27), "de Arte del Antiguo Egipto", font=cinzel_big, fill=gold + (int(255 * a1),), anchor="mm")
        if a2 > 0:
            o.text((W / 2, H * 0.37), "Un viaje de 5 000 años por el valle del Nilo", font=cinzel_small,
                   fill=(250, 243, 221, int(255 * a2)), anchor="mm")
            o.text((W / 2, H * 0.06), GLYPHS, font=glyph_font, fill=gold + (int(200 * a2),), anchor="mm")
        img = Image.alpha_composite(img.convert("RGBA"), over).convert("RGB")
    fade = min(1.0, t / 1.0, (DUR - t) / 1.0)  # fundido de entrada y salida
    if fade < 1: img = Image.eval(img, lambda v: int(v * max(0, fade)))
    return img

if __name__ == "__main__":
    out = os.path.join(RAW, "intro_museo.mp4")
    music = os.path.join(RAW, "ar_amanecer_abu_simbel.ogg")
    cmd = ["ffmpeg", "-y", "-loglevel", "error", "-f", "rawvideo", "-pix_fmt", "rgb24", "-s", f"{W}x{H}", "-r", str(FPS),
           "-i", "-", "-i", music, "-t", str(DUR), "-c:v", "libx264", "-profile:v", "main", "-pix_fmt", "yuv420p",
           "-crf", "26", "-preset", "slow", "-c:a", "aac", "-b:a", "96k", "-af", f"afade=t=out:st={DUR-1.5}:d=1.5",
           "-movflags", "+faststart", out]
    p = subprocess.Popen(cmd, stdin=subprocess.PIPE)
    for i in range(FPS * DUR):
        p.stdin.write(frame(i).tobytes())
    p.stdin.close(); p.wait()
    print("✓", out, os.path.getsize(out) // 1024, "KB")

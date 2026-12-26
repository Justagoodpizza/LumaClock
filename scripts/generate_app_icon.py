"""Generate the 1024x1024 LumaClock app icon (no external assets required)."""

from __future__ import annotations

import math
from pathlib import Path

import numpy as np
from PIL import Image, ImageDraw, ImageFilter

SIZE = 2048  # Render at 2x, then downsample for crisp edges.
OUT_SIZE = 1024
SCALE = SIZE / 1024.0

ROOT = Path(__file__).resolve().parents[1]
OUTPUT = ROOT / "LumaClock" / "Resources" / "Assets.xcassets" / "AppIcon.appiconset" / "AppIcon.png"


def px(value: float) -> float:
    return value * SCALE


def hex_rgb(value: int) -> np.ndarray:
    return np.array([(value >> 16) & 0xFF, (value >> 8) & 0xFF, value & 0xFF], dtype=np.float64)


def add_glow(canvas: np.ndarray, cx: float, cy: float, radius: float, color: int, strength: float) -> np.ndarray:
    h, w, _ = canvas.shape
    yy, xx = np.mgrid[0:h, 0:w].astype(np.float64)
    distance = np.sqrt((xx - px(cx)) ** 2 + (yy - px(cy)) ** 2)
    falloff = np.exp(-((distance / px(radius)) ** 2) * 2.2) * strength
    tint = hex_rgb(color)[None, None, :] / 255.0
    glow = falloff[..., None] * tint
    canvas = 1.0 - (1.0 - canvas) * (1.0 - np.clip(glow, 0.0, 1.0))
    return canvas


def build_background() -> Image.Image:
    h = w = SIZE
    yy, xx = np.mgrid[0:h, 0:w].astype(np.float64)
    t = np.clip((xx + yy) / (w + h - 2), 0.0, 1.0)

    c0 = hex_rgb(0x051622) / 255.0
    c1 = hex_rgb(0x0B303F) / 255.0
    c2 = hex_rgb(0x1A1B52) / 255.0

    first_half = np.clip(t * 2.0, 0.0, 1.0)[..., None]
    second_half = np.clip(t * 2.0 - 1.0, 0.0, 1.0)[..., None]
    canvas = c0 * (1.0 - first_half) + c1 * first_half
    canvas = canvas * (1.0 - second_half) + c2 * second_half

    canvas = add_glow(canvas, 185, 150, 390, 0x35F2B2, 0.88)
    canvas = add_glow(canvas, 880, 560, 520, 0x6A6CFF, 0.82)
    canvas = add_glow(canvas, 640, 960, 340, 0x20C7E0, 0.55)

    # Gentle vignette to keep the center dial luminous.
    cx, cy = w / 2.0, h / 2.0
    distance = np.sqrt(((xx - cx) / (w * 0.72)) ** 2 + ((yy - cy) / (h * 0.72)) ** 2)
    vignette = 1.0 - 0.30 * np.clip(distance, 0.0, 1.0) ** 2.2
    canvas *= vignette[..., None]

    rgb = (np.clip(canvas, 0.0, 1.0) * 255.0).round().astype(np.uint8)
    return Image.fromarray(rgb, "RGB").convert("RGBA")


def ring_gradient(size: int) -> Image.Image:
    """Diagonal mint -> cyan -> periwinkle gradient for the clock ring."""
    stops = [
        (0.00, hex_rgb(0x6EF7C5)),
        (0.42, hex_rgb(0x7DEBFF)),
        (1.00, hex_rgb(0x8DA6FF)),
    ]
    yy, xx = np.mgrid[0:size, 0:size].astype(np.float64)
    t = np.clip((xx + yy) / (2.0 * (size - 1)), 0.0, 1.0)
    out = np.zeros((size, size, 3), dtype=np.float64)
    for index in range(len(stops) - 1):
        start, color_a = stops[index]
        end, color_b = stops[index + 1]
        mask = (t >= start) & (t <= end)
        local = np.clip((t - start) / (end - start), 0.0, 1.0)[..., None]
        blended = color_a * (1.0 - local) + color_b * local
        out[mask] = blended[mask]
    rgb = out.round().astype(np.uint8)
    alpha = np.full((size, size), 255, dtype=np.uint8)
    return Image.fromarray(np.dstack([rgb, alpha]), "RGBA")


def draw_clock_icon() -> Image.Image:
    base = build_background()
    center = (px(512), px(516))
    ring_radius = px(307)

    # Soft mint halo behind the dial.
    halo = Image.new("RGBA", (SIZE, SIZE), (0, 0, 0, 0))
    halo_draw = ImageDraw.Draw(halo)
    halo_draw.ellipse(
        [center[0] - ring_radius, center[1] - ring_radius, center[0] + ring_radius, center[1] + ring_radius],
        outline=(110, 247, 197, 120),
        width=int(px(34)),
    )
    halo = halo.filter(ImageFilter.GaussianBlur(px(34)))
    base = Image.alpha_composite(base, halo)

    # Frosted dial interior.
    glass = Image.new("RGBA", (SIZE, SIZE), (0, 0, 0, 0))
    glass_draw = ImageDraw.Draw(glass)
    inner_radius = ring_radius - px(14)
    glass_draw.ellipse(
        [center[0] - inner_radius, center[1] - inner_radius, center[0] + inner_radius, center[1] + inner_radius],
        fill=(5, 17, 30, 92),
    )
    # Soft upper-left sheen inside the glass.
    sheen = Image.new("RGBA", (SIZE, SIZE), (0, 0, 0, 0))
    sheen_draw = ImageDraw.Draw(sheen)
    sheen_draw.ellipse(
        [
            center[0] - px(236),
            center[1] - px(258),
            center[0] + px(92),
            center[1] - px(28),
        ],
        fill=(255, 255, 255, 22),
    )
    sheen = sheen.filter(ImageFilter.GaussianBlur(px(46)))
    glass_mask = Image.new("L", (SIZE, SIZE), 0)
    ImageDraw.Draw(glass_mask).ellipse(
        [center[0] - inner_radius, center[1] - inner_radius, center[0] + inner_radius, center[1] + inner_radius],
        fill=255,
    )
    glass = Image.alpha_composite(glass, Image.composite(sheen, Image.new("RGBA", (SIZE, SIZE), (0, 0, 0, 0)), glass_mask))
    base = Image.alpha_composite(base, glass)

    # Gradient ring, masked to an annulus.
    ring_mask = Image.new("L", (SIZE, SIZE), 0)
    ring_draw = ImageDraw.Draw(ring_mask)
    ring_width = int(round(px(23)))
    ring_draw.ellipse(
        [center[0] - ring_radius, center[1] - ring_radius, center[0] + ring_radius, center[1] + ring_radius],
        outline=255,
        width=ring_width,
    )
    ring = ring_gradient(SIZE)
    ring.putalpha(ring_mask)
    base = Image.alpha_composite(base, ring)

    # Thin inner highlight along the ring.
    highlight = Image.new("RGBA", (SIZE, SIZE), (0, 0, 0, 0))
    highlight_draw = ImageDraw.Draw(highlight)
    highlight_radius = ring_radius - px(15)
    highlight_draw.ellipse(
        [
            center[0] - highlight_radius,
            center[1] - highlight_radius,
            center[0] + highlight_radius,
            center[1] + highlight_radius,
        ],
        outline=(255, 255, 255, 40),
        width=int(round(px(3))),
    )
    base = Image.alpha_composite(base, highlight)

    # Hour ticks.
    ticks = Image.new("RGBA", (SIZE, SIZE), (0, 0, 0, 0))
    ticks_draw = ImageDraw.Draw(ticks)
    for index in range(12):
        angle = math.radians(index * 30.0 - 90.0)
        is_cardinal = index % 3 == 0
        inner = px(222 if is_cardinal else 228)
        outer = px(250 if is_cardinal else 244)
        width = int(round(px(11 if is_cardinal else 7)))
        alpha = 210 if is_cardinal else 115
        x1 = center[0] + math.cos(angle) * inner
        y1 = center[1] + math.sin(angle) * inner
        x2 = center[0] + math.cos(angle) * outer
        y2 = center[1] + math.sin(angle) * outer
        ticks_draw.line([(x1, y1), (x2, y2)], fill=(255, 255, 255, alpha), width=width)
    base = Image.alpha_composite(base, ticks)

    # Clock hands for 10:10:32.
    def hand_layer(angle_degrees: float, length: float, width: float, color: tuple[int, int, int, int]) -> Image.Image:
        layer = Image.new("RGBA", (SIZE, SIZE), (0, 0, 0, 0))
        draw = ImageDraw.Draw(layer)
        angle = math.radians(angle_degrees - 90.0)
        tip = (center[0] + math.cos(angle) * px(length), center[1] + math.sin(angle) * px(length))
        half = px(width) / 2.0
        draw.line([center, tip], fill=color, width=int(round(px(width))))
        draw.ellipse([tip[0] - half, tip[1] - half, tip[0] + half, tip[1] + half], fill=color)
        draw.ellipse([center[0] - half, center[1] - half, center[0] + half, center[1] + half], fill=color)
        return layer

    hour_angle = (10 + 10 / 60.0) * 30.0          # 305 degrees
    minute_angle = 10 * 6.0                       # 60 degrees
    second_angle = 32 * 6.0                       # 192 degrees

    shadow = Image.new("RGBA", (SIZE, SIZE), (0, 0, 0, 0))
    for layer in (
        hand_layer(hour_angle, 138, 34, (0, 0, 0, 110)),
        hand_layer(minute_angle, 190, 26, (0, 0, 0, 110)),
    ):
        shadow = Image.alpha_composite(shadow, layer)
    shadow = shadow.filter(ImageFilter.GaussianBlur(px(12)))
    shifted = Image.new("RGBA", (SIZE, SIZE), (0, 0, 0, 0))
    shifted.alpha_composite(shadow, (int(px(8)), int(px(12))))
    base = Image.alpha_composite(base, shifted)

    base = Image.alpha_composite(base, hand_layer(hour_angle, 138, 34, (255, 255, 255, 255)))
    base = Image.alpha_composite(base, hand_layer(minute_angle, 190, 26, (255, 255, 255, 255)))

    # Second hand with a soft gold glow and a tail.
    second_angle_rad = math.radians(second_angle - 90.0)
    tail = (
        center[0] - math.cos(second_angle_rad) * px(58),
        center[1] - math.sin(second_angle_rad) * px(58),
    )
    tip = (
        center[0] + math.cos(second_angle_rad) * px(212),
        center[1] + math.sin(second_angle_rad) * px(212),
    )
    second_glow = Image.new("RGBA", (SIZE, SIZE), (0, 0, 0, 0))
    second_glow_draw = ImageDraw.Draw(second_glow)
    second_glow_draw.line([tail, tip], fill=(255, 205, 117, 200), width=int(round(px(12))))
    second_glow = second_glow.filter(ImageFilter.GaussianBlur(px(10)))
    base = Image.alpha_composite(base, second_glow)

    second = Image.new("RGBA", (SIZE, SIZE), (0, 0, 0, 0))
    second_draw = ImageDraw.Draw(second)
    second_draw.line([tail, tip], fill=(255, 205, 117, 255), width=int(round(px(8))))
    second_draw.ellipse(
        [tip[0] - px(13), tip[1] - px(13), tip[0] + px(13), tip[1] + px(13)],
        fill=(255, 205, 117, 255),
    )
    second_draw.ellipse(
        [tail[0] - px(6), tail[1] - px(6), tail[0] + px(6), tail[1] + px(6)],
        fill=(255, 205, 117, 255),
    )
    base = Image.alpha_composite(base, second)

    # Center hub.
    hub = Image.new("RGBA", (SIZE, SIZE), (0, 0, 0, 0))
    hub_draw = ImageDraw.Draw(hub)
    hub_draw.ellipse(
        [center[0] - px(29), center[1] - px(29), center[0] + px(29), center[1] + px(29)],
        fill=(255, 255, 255, 255),
    )
    hub_draw.ellipse(
        [center[0] - px(12), center[1] - px(12), center[0] + px(12), center[1] + px(12)],
        fill=(8, 31, 46, 255),
    )
    base = Image.alpha_composite(base, hub)

    # Small sun riding the upper-right of the ring: a quiet weather cue.
    sun_center = (px(727), px(301))
    sun_radius = px(32)
    sun_glow = Image.new("RGBA", (SIZE, SIZE), (0, 0, 0, 0))
    sun_glow_draw = ImageDraw.Draw(sun_glow)
    sun_glow_draw.ellipse(
        [sun_center[0] - px(66), sun_center[1] - px(66), sun_center[0] + px(66), sun_center[1] + px(66)],
        fill=(255, 195, 107, 105),
    )
    sun_glow = sun_glow.filter(ImageFilter.GaussianBlur(px(28)))
    base = Image.alpha_composite(base, sun_glow)

    # Cut a clean window out of the ring behind the sun.
    window = Image.new("RGBA", (SIZE, SIZE), (0, 0, 0, 0))
    window_draw = ImageDraw.Draw(window)
    window_draw.ellipse(
        [sun_center[0] - px(50), sun_center[1] - px(50), sun_center[0] + px(50), sun_center[1] + px(50)],
        fill=(7, 24, 40, 255),
    )
    base = Image.alpha_composite(base, window)

    rays = Image.new("RGBA", (SIZE, SIZE), (0, 0, 0, 0))
    rays_draw = ImageDraw.Draw(rays)
    for index in range(8):
        angle = math.radians(index * 45.0)
        inner_r = px(43)
        outer_r = px(56)
        x1 = sun_center[0] + math.cos(angle) * inner_r
        y1 = sun_center[1] + math.sin(angle) * inner_r
        x2 = sun_center[0] + math.cos(angle) * outer_r
        y2 = sun_center[1] + math.sin(angle) * outer_r
        rays_draw.line([(x1, y1), (x2, y2)], fill=(255, 211, 130, 255), width=int(round(px(8))))
        cap = px(4)
        rays_draw.ellipse([x2 - cap, y2 - cap, x2 + cap, y2 + cap], fill=(255, 211, 130, 255))
    base = Image.alpha_composite(base, rays)

    sun = Image.new("RGBA", (SIZE, SIZE), (0, 0, 0, 0))
    sun_draw = ImageDraw.Draw(sun)
    sun_draw.ellipse(
        [sun_center[0] - sun_radius, sun_center[1] - sun_radius, sun_center[0] + sun_radius, sun_center[1] + sun_radius],
        fill=(255, 205, 117, 255),
    )
    # Small highlight on the sun.
    sun_draw.ellipse(
        [
            sun_center[0] - px(17),
            sun_center[1] - px(19),
            sun_center[0] + px(3),
            sun_center[1] + px(1),
        ],
        fill=(255, 236, 190, 170),
    )
    base = Image.alpha_composite(base, sun)

    final = base.convert("RGB").resize((OUT_SIZE, OUT_SIZE), Image.Resampling.LANCZOS)
    return final


def main() -> None:
    OUTPUT.parent.mkdir(parents=True, exist_ok=True)
    icon = draw_clock_icon()
    icon.save(OUTPUT, format="PNG", optimize=True)
    print(f"Wrote {OUTPUT} ({icon.size[0]}x{icon.size[1]}, mode={icon.mode})")


if __name__ == "__main__":
    main()

#!/usr/bin/env python3
"""Original procedural launcher icon (golden frontier sunset + silhouettes of mesas + covered wagon wheel)
for all Android mipmap densities. Pure Python (zero external deps/assets).
usage: make_icon.py <res dir>"""
import math, os, struct, sys, zlib

def write_png(path, w, h, rgba):
    def chunk(tag, data):
        return struct.pack('>I', len(data)) + tag + data + struct.pack('>I', zlib.crc32(tag + data) & 0xFFFFFFFF)
    raw = bytearray()
    row = w * 4
    for y in range(h):
        raw.append(0)
        raw.extend(rgba[y * row:(y + 1) * row])
    png = b'\x89PNG\r\n\x1a\n'
    png += chunk(b'IHDR', struct.pack('>IIBBBBB', w, h, 8, 6, 0, 0, 0))
    png += chunk(b'IDAT', zlib.compress(bytes(raw), 9))
    png += chunk(b'IEND', b'')
    os.makedirs(os.path.dirname(path) or '.', exist_ok=True)
    with open(path, 'wb') as f:
        f.write(png)

def render(size):
    out = bytearray(size * size * 4)
    s = size / 512.0
    for y in range(size):
        for x in range(size):
            px, py = (x + 0.5) / s, (y + 0.5) / s
            bx = max(16 + 108 - px, px - (496 - 108), 0.0)
            by = max(16 + 108 - py, py - (496 - 108), 0.0)
            if bx * bx + by * by > 108 * 108:
                continue
            # Warm prairie sunset gradient
            t = max(0.0, min(1.0, py / 380.0))
            r = int(42 + 188 * t)
            g = int(34 + 102 * t)
            b = int(68 + 10 * t)
            a = 255

            # Setting sun behind the trail
            sd = math.hypot(px - 256.0, py - 245.0)
            if sd < 92.0:
                r, g, b = 252, 212, 118
            elif sd < 170.0:
                f = (1.0 - (sd - 92.0) / 78.0) ** 2
                r = min(255, int(r + 65 * f))
                g = min(255, int(g + 55 * f))
                b = min(255, int(b + 25 * f))

            # Distant frontier mountains / mesas
            ridge = 295.0 - 44.0 * math.exp(-((px - 120.0) / 72.0) ** 2) - 54.0 * math.exp(-((px - 395.0) / 86.0) ** 2)
            if py >= ridge:
                r, g, b = 96, 52, 38

            # Prairie ground + winding dirt trail
            if py >= 338.0:
                r, g, b = 62, 42, 26
                trail_cx = 256.0 + (py - 338.0) * 0.25
                trail_hw = 28.0 + (py - 338.0) * 0.55
                if abs(px - trail_cx) < trail_hw:
                    r, g, b = 132, 92, 54

            # Covered wagon canvas hoop (cream cloth silhouette)
            wx, wy = px - 256.0, py - 275.0
            if -118.0 <= wx <= 108.0 and -92.0 <= wy <= 18.0:
                arch = -92.0 + 0.0045 * (wx + 5.0) ** 2
                if wy >= arch:
                    rib = 1 if int((wx + 120.0) / 42.0) % 2 == 0 else 0
                    r, g, b = (242 - rib * 12, 228 - rib * 12, 198 - rib * 10)
                    if wy < arch + 9.0:
                        r, g, b = 252, 242, 220

            # Wooden wagon bed
            if 138.0 <= px <= 372.0 and 290.0 <= py <= 346.0:
                plank = 1 if (int(py) // 14) % 2 == 0 else 0
                r, g, b = (88 + plank * 12, 52 + plank * 8, 28 + plank * 5)

            # Two spoked wooden wagon wheels
            for cx, cy, rad in ((188.0, 356.0, 52.0), (324.0, 356.0, 52.0)):
                d = math.hypot(px - cx, py - cy)
                if rad - 10.0 <= d <= rad:
                    r, g, b = 52, 30, 16
                elif d < 12.0:
                    r, g, b = 212, 166, 86
                elif d < rad - 10.0:
                    ang = math.atan2(py - cy, px - cx)
                    spoke = abs(math.sin(ang * 4.0))
                    if spoke < 0.16:
                        r, g, b = 74, 44, 22

            idx = (y * size + x) * 4
            out[idx:idx + 4] = bytes((r, g, b, a))
    return out

def main():
    res = sys.argv[1]
    sizes = {'mdpi': 48, 'hdpi': 72, 'xhdpi': 96, 'xxhdpi': 144, 'xxxhdpi': 192}
    for k, sz in sizes.items():
        write_png(f'{res}/mipmap-{k}/ic_launcher.png', sz, sz, render(sz))
    write_png('docs/icon_512.png', 512, 512, render(512))

if __name__ == '__main__':
    main()

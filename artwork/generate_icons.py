#!/usr/bin/env python3
"""Generate all TactileClock icons from one geometry.

Run from the repository root:  python3 artwork/generate_icons.py
Needs rsvg-convert (librsvg) and Pillow.

Output:
- app/src/main/res/drawable/ic_launcher_foreground.xml   adaptive icon foreground (vector)
- app/src/main/res/drawable/ic_launcher_monochrome.xml   themed icon layer, Android 13+ (vector)
- app/src/main/res/drawable/ic_notification.xml          status bar icon, white silhouette (vector)
- app/src/main/res/mipmap-*dpi/ic_launcher.png           legacy round icon for Android 6 and 7
- fastlane/metadata/android/en-US/images/icon.png        Play Store icon, 512 x 512, opaque
- fastlane/metadata/android/en-US/images/featureGraphic.png   1024 x 500, opaque

The background color of the adaptive icon is the color ic_launcher_background in res/values/colors.xml.

Canvas: 108 x 108 units (adaptive icon dp), center (54, 54).
Launchers show the inner 72 x 72 area. All content stays in the safe zone,
a circle with radius 33 around the center, so no mask cuts it off.
"""
import io, math, os, subprocess, tempfile
from PIL import Image, ImageDraw

RES = 'app/src/main/res'
STORE = 'fastlane/metadata/android/en-US/images'

TEAL = '#2F8A7A'
BLACK = '#000000'
WHITE = '#FFFFFF'
GREEN = '#9AD434'

C = 54.0           # center
R = 25.0           # outer radius of the clock rim
RIM = 3.2          # rim width
K = R / 242.0      # scale from the original 512 px artwork (outer radius 242 px)


def f(v):
    return ('%.2f' % v).rstrip('0').rstrip('.')


def poly(points):
    return 'M' + ' L'.join('%s,%s' % (f(x), f(y)) for x, y in points)


def circle_path(cx, cy, r):
    return 'M%s,%s A%s,%s 0 1,1 %s,%s A%s,%s 0 1,1 %s,%s Z' % (
        f(cx - r), f(cy), f(r), f(r), f(cx + r), f(cy), f(r), f(r), f(cx - r), f(cy))


def rel(points):
    """points relative to the center in units of the original 512 px artwork"""
    return [(C + x * K, C + y * K) for x, y in points]


def build_shapes():
    """list of (kind, path, color, stroke width); kind is face, stroke or fill"""
    shapes = []
    face_r = R - RIM
    # white clock face
    shapes.append(('face', circle_path(C, C, face_r), WHITE, 0))
    # rim
    shapes.append(('stroke', circle_path(C, C, R - RIM / 2), BLACK, RIM))
    # 12 ticks
    for i in range(12):
        a = math.radians(i * 30)
        r1, r2 = face_r - 2.6, face_r - 0.6
        shapes.append(('stroke', poly([(C + r1 * math.sin(a), C - r1 * math.cos(a)),
                                       (C + r2 * math.sin(a), C - r2 * math.cos(a))]), BLACK, 1.0))
    # hour hand: black zigzag to the left
    hour = rel([(0, 0), (-51, -3), (-73, -38), (-96, 2), (-119, -38), (-138, -4), (-158, -4)])
    shapes.append(('stroke', poly(hour), BLACK, 1.9))
    # minute hand: green zigzag to the upper right
    minute = rel([(0, 0), (40, -12), (26, -70), (68, -38), (62, -100), (106, -68), (106, -124), (150, -96)])
    shapes.append(('stroke', poly(minute), GREEN, 2.4))
    # center dot
    shapes.append(('fill', circle_path(C, C, 2.3), BLACK, 0))
    # vibration zigzags at the four diagonals, like in the original artwork:
    # a slanted sawtooth of 4 long strokes, which point outwards,
    # joined by 3 diagonal strokes, the whole zigzag runs tangentially to the clock
    # built for the upper left corner, mirrored for the other corners
    t = (math.sqrt(0.5), -math.sqrt(0.5))      # tangential direction, to the upper right
    n = (-math.sqrt(0.5), -math.sqrt(0.5))     # radial direction, outwards
    pitch = 3.5                                 # distance between the long strokes, along t
    up_s, up_o = 2.9, 4.1                       # long stroke: along t and outwards
    d0 = 27.5                                   # distance of the inner points from the clock center
    half = (3 * pitch + up_s) / 2
    local = []
    for i in range(4):
        local.append((-half + i * pitch, 0.0))
        local.append((-half + i * pitch + up_s, up_o))
    upper_left = [(C + (d0 + o) * n[0] + s * t[0], C + (d0 + o) * n[1] + s * t[1]) for s, o in local]
    for mirror_x, mirror_y in ((False, False), (True, False), (False, True), (True, True)):
        pts = [(2 * C - x if mirror_x else x, 2 * C - y if mirror_y else y) for x, y in upper_left]
        shapes.append(('stroke', poly(pts), BLACK, 0.9))
    return shapes


def layer_items(shapes, mono):
    for kind, d, color, sw in shapes:
        if mono:
            # themed icons use only the alpha channel: leave out the face
            if kind == 'face':
                continue
            color = BLACK
        yield kind, d, color, sw


def svg(shapes, size, crop=(0, 0, 108, 108), background=True, mono=False):
    x0, y0, w, h = crop
    out = ['<svg xmlns="http://www.w3.org/2000/svg" width="%d" height="%d" viewBox="%s %s %s %s">'
           % (size[0], size[1], f(x0), f(y0), f(w), f(h))]
    if background:
        out.append('<rect x="-500" y="-500" width="1108" height="1108" fill="%s"/>' % TEAL)
    for kind, d, color, sw in layer_items(shapes, mono):
        if kind == 'stroke':
            out.append('<path d="%s" fill="none" stroke="%s" stroke-width="%s"/>' % (d, color, f(sw)))
        else:
            out.append('<path d="%s" fill="%s"/>' % (d, color))
    out.append('</svg>')
    return '\n'.join(out)


def vector(shapes, mono=False):
    out = ['<?xml version="1.0" encoding="utf-8"?>',
           '<!-- generated by artwork/generate_icons.py, do not edit -->',
           '<vector xmlns:android="http://schemas.android.com/apk/res/android"',
           '    android:width="108dp"',
           '    android:height="108dp"',
           '    android:viewportWidth="108"',
           '    android:viewportHeight="108">']
    for kind, d, color, sw in layer_items(shapes, mono):
        if kind == 'stroke':
            out.append('    <path\n'
                       '        android:pathData="%s"\n'
                       '        android:strokeColor="%s"\n'
                       '        android:strokeWidth="%s" />' % (d, color, f(sw)))
        else:
            out.append('    <path\n'
                       '        android:pathData="%s"\n'
                       '        android:fillColor="%s" />' % (d, color))
    out.append('</vector>')
    return '\n'.join(out) + '\n'


def notification_vector(shapes):
    """status bar icon: rim, hands and center dot, cropped to the clock, white
    ticks and corner zigzags are left out, they would be too thin at 24 dp"""
    r = R + 1.0
    out = ['<?xml version="1.0" encoding="utf-8"?>',
           '<!-- generated by artwork/generate_icons.py, do not edit -->',
           '<vector xmlns:android="http://schemas.android.com/apk/res/android"',
           '    android:width="24dp"',
           '    android:height="24dp"',
           '    android:viewportWidth="%s"' % f(2 * r),
           '    android:viewportHeight="%s"' % f(2 * r),
           '    android:tint="#FFFFFF">',
           '    <group\n        android:translateX="%s"\n        android:translateY="%s">' % (f(r - C), f(r - C))]
    rim, hour, minute, dot = shapes[1], shapes[14], shapes[15], shapes[16]
    for kind, d, color, sw in (rim, hour, minute):
        out.append('        <path\n'
                   '            android:pathData="%s"\n'
                   '            android:strokeColor="#FFFFFF"\n'
                   '            android:strokeWidth="%s" />' % (d, f(sw * 1.3)))
    out.append('        <path\n'
               '            android:pathData="%s"\n'
               '            android:fillColor="#FFFFFF" />' % dot[1])
    out.append('    </group>')
    out.append('</vector>')
    return '\n'.join(out) + '\n'


def render(svg_text):
    with tempfile.NamedTemporaryFile('w', suffix='.svg', delete=False) as tmp:
        tmp.write(svg_text)
    try:
        png = subprocess.run(['rsvg-convert', tmp.name], check=True, capture_output=True).stdout
    finally:
        os.unlink(tmp.name)
    return Image.open(io.BytesIO(png))


def main():
    shapes = build_shapes()

    # adaptive icon layers
    with open(os.path.join(RES, 'drawable/ic_launcher_foreground.xml'), 'w') as fh:
        fh.write(vector(shapes))
    with open(os.path.join(RES, 'drawable/ic_launcher_monochrome.xml'), 'w') as fh:
        fh.write(vector(shapes, mono=True))
    with open(os.path.join(RES, 'drawable/ic_notification.xml'), 'w') as fh:
        fh.write(notification_vector(shapes))

    # legacy icons: visible 72 dp area as a circle, 44 dp in a 48 dp icon
    for density, px in (('mdpi', 48), ('hdpi', 72), ('xhdpi', 96), ('xxhdpi', 144), ('xxxhdpi', 192)):
        inner = round(px * 44 / 48)
        scale = 4
        big = render(svg(shapes, (inner * scale, inner * scale), crop=(18, 18, 72, 72))).convert('RGBA')
        mask = Image.new('L', big.size, 0)
        ImageDraw.Draw(mask).ellipse([0, 0, big.size[0] - 1, big.size[1] - 1], fill=255)
        big.putalpha(mask)
        icon = Image.new('RGBA', (px, px), (0, 0, 0, 0))
        small = big.resize((inner, inner), Image.LANCZOS)
        icon.paste(small, ((px - inner) // 2, (px - inner) // 2), small)
        folder = os.path.join(RES, 'mipmap-' + density)
        os.makedirs(folder, exist_ok=True)
        icon.save(os.path.join(folder, 'ic_launcher.png'), optimize=True)

    # Play Store icon: full square, opaque, Google Play applies the rounded corners (radius 20 %)
    # no safe zone as for adaptive icons, so a larger cut-out of 64 units:
    # the clock fills about 78 % of the width, the zigzags stay clear of the rounded corners
    render(svg(shapes, (512, 512), crop=(22, 22, 64, 64))).convert('RGB').save(
        os.path.join(STORE, 'icon.png'), optimize=True)

    # feature graphic: 1024 x 500, clock and zigzags centered, about 55 px margin at top and bottom
    # the zigzags reach up to 33 units from the center
    scale = (250 - 55) / 33.0
    w, h = 1024 / scale, 500 / scale
    render(svg(shapes, (1024, 500), crop=(C - w / 2, C - h / 2, w, h))).convert('RGB').save(
        os.path.join(STORE, 'featureGraphic.png'), optimize=True)
    print('done')


if __name__ == '__main__':
    main()

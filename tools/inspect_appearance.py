"""Inspect captured Android 14 chapter controls. Usage: python tools/inspect_appearance.py PATH
Requires Pillow for read-only pixel counts. PATH contains appearance PNG and XML files.
"""
from pathlib import Path
import re
import sys
from xml.etree import ElementTree
from PIL import Image


def luminance(rgb):
    def linear(c):
        x = c / 255
        return x / 12.92 if x <= .04045 else ((x + .055) / 1.055) ** 2.4
    return sum(linear(c) * w for c, w in zip(rgb, (.2126, .7152, .0722)))


def inspect(folder):
    for rotation, bg, fg in ((0, (254,247,255), (29,27,32)), (1, (20,18,24), (230,224,233))):
        for scale in ("1.0", "1.3", "1.5", "2.0"):
            name = f"{scale}-{rotation}"
            tree = ElementTree.parse(folder / (name + ".xml"))
            assert tree.getroot().get("rotation") == str(rotation)
            widths = []
            for label in ("English", "தமிழ்", "Both"):
                nodes = [node for node in tree.iter("node")
                         if node.get("clickable") == "true"
                         and any(child.get("text") == label for child in node.iter("node"))]
                assert len(nodes) == 1, (name, label)
                x, y, right, bottom = map(int, re.findall(r"-?\d+", nodes[0].get("bounds")))
                # CI fixes the emulator at 320 dpi.
                widths.append(((right-x)/2, (bottom-y)/2))
            assert all(min(size) >= 48 for size in widths), (name, widths)
            print(name, "language targets dp", widths)
        with Image.open(folder / f"body-{rotation}.png") as image:
            counts = {color: n for n, color in image.convert("RGB").getcolors(1 << 24)}
            assert min(counts.get(bg, 0), counts.get(fg, 0)) > 1000
        low, high = sorted([luminance(bg), luminance(fg)])
        print("Body palette", bg, fg, "contrast", round((high+.05)/(low+.05), 2))


if __name__ == "__main__":
    inspect(Path(sys.argv[1]))

"""Black-box check for the exact reviewer APK on a disposable API 23 emulator."""
import re
import subprocess
import time
from pathlib import Path
from xml.etree import ElementTree as ET

package = "org.gasczoology.valueeducation"


def shell(*args):
    for attempt in range(4):
        output = subprocess.check_output(["adb", "shell", *map(str, args)]).decode().strip()
        if "Aborted" not in output and "System has crashed" not in output:
            return output
        print("Android shell failure", args[0], output[:100], flush=True)
        time.sleep(1)
    raise RuntimeError((args[0], output[:200]))


def find(label, tap=False, scroll=False):
    root = ET.Element("empty")
    for attempt in range(10):
        time.sleep(.5)
        path = "/sdcard/control.xml"
        output = shell("uiautomator", "dump", path)
        if "dumped to" not in output.lower():
            print("No fresh dump", output[:150], flush=True)
            continue
        root = ET.fromstring(shell("cat", path))
        for node in root.iter("node"):
            if node.get("text", "").startswith(label):
                if tap:
                    x, y, r, b = map(int, re.findall(r"-?\d+", node.get("bounds")))
                    shell("input", "tap", (x+r)//2, (y+b)//2)
                print("Found", label, flush=True)
                return
        if scroll and attempt:
            shell("input", "swipe", 320, 1030, 320, 480, 420)
    raise AssertionError((label, [n.get("text", "")[:60] for n in root.iter("node")]))


def launch():
    shell("am", "start", "-W", "-n", package + "/.MainActivity")
    find("VALUE EDUCATION")


if __name__ == "__main__":
    assert shell("getprop", "ro.kernel.qemu") == "1"
    assert shell("getprop", "ro.build.version.sdk") == "23"
    try:
        launch()
        find("English", True)
        find("Search all chapters", True, True)
        find("Search English or Tamil", True)
        shell("input", "text", "justice")
        find("Meaning and Need for Social Justice", True)
        find("Bookmark", True, True)
        find("Mark read", True, True)
        find("Completed")
        find("தமிழ்", True)
        find("1. சமூக")
        find("English", True)
        shell("am", "force-stop", package)
        launch()
        find("Completed chapters: 1/30", scroll=True)
        find("Continue reading", True, True)
        find("Saved", scroll=True)
        shell("input", "keyevent", "KEYCODE_BACK")
        find("VALUE EDUCATION")
        find("All assessment questions", True, True)
        find("1/300")
        shell("input", "keyevent", "KEYCODE_BACK")
        find("VALUE EDUCATION")
    finally:
        Path("control-log.txt").write_bytes(subprocess.check_output(["adb", "logcat", "-d", "-t", "1000"]))

"""Capture actual Android compositor output and accessibility trees on CI."""
import subprocess,time,re
from pathlib import Path
from xml.etree import ElementTree as ET

def adb(*args):
    return subprocess.check_output(["adb",*args])

def shell(*args):
    return adb("shell",*args).decode().strip()

def tree():
    shell("uiautomator","dump","/sdcard/scale.xml")
    return shell("cat","/sdcard/scale.xml")

def tap(label):
    for _ in range(9):
        for n in ET.fromstring(tree()).iter("node"):
            if n.get("text","").startswith(label):
                x,y,r,b=map(int,re.findall("[0-9]+",n.get("bounds")))
                shell("input","tap",str((x+r)//2),str((y+b)//2))
                time.sleep(.5)
                return
        shell("input","swipe","300","1040","300","540","400")
    raise AssertionError(label)

out=Path("appearance")
out.mkdir(exist_ok=True)
tap("English")
tap("Continue reading")
tap("தமிழ்")
# Rotate once per group. Wait for the actual accessibility tree and for
# configuration changes to settle instead of assuming a fixed delay.
for rotation in ["0","1"]:
    mode = "yes" if rotation == "1" else "no"
    shell("cmd","uimode","night",mode)
    assert mode in shell("cmd","uimode","night").lower()
    shell("settings","put","system","accelerometer_rotation","0")
    shell("settings","put","system","user_rotation",rotation)
    shell("wm","user-rotation","lock",rotation)
    for scale in ["1.0","1.3","1.5","2.0"]:
        shell("settings","put","system","font_scale",scale)
        time.sleep(3)
        for attempt in range(8):
            xml=tree()
            root=ET.fromstring(xml)
            if root.get("rotation")==rotation and "தமிழ்" in xml and "சமூக" in xml:
                break
            time.sleep(1)
            shell("wm","user-rotation","lock",rotation)
        name=scale+"-"+rotation
        (out/(name+".xml")).write_text(xml,encoding="utf8")
        (out/(name+".png")).write_bytes(adb("exec-out","screencap","-p"))
        assert root.get("rotation")==rotation,(name,root.get("rotation"))
        assert "தமிழ்" in xml and "சமூக" in xml,name
        assert float(shell("settings","get","system","font_scale"))==float(scale)
        print("Captured",name,flush=True)
    # Capture a paragraph at the largest scale as well as the chapter controls.
    if rotation=="0":
        y1,y2="1120","530"
    else:
        y1,y2="620","340"
    for attempt in range(7):
        shell("input","swipe","300",y1,"300",y2,"600")
        time.sleep(.7)
        xml=tree()
        if "கண்ணியத்துடன்" in xml:
            # Move the paragraph above the fold even when only its semantics were visible.
            shell("input","swipe","300",y1,"300",y2,"550")
            time.sleep(.8)
            break
    (out/("body-"+rotation+".png")).write_bytes(adb("exec-out","screencap","-p"))
    assert "கண்ணியத்துடன்" in xml,"Paragraph could not be reached"
    for _ in range(3):
        shell("input","swipe","300",y2,"300",y1,"100")
        time.sleep(.4)

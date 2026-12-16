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
for scale in ["1.0","1.3","1.5","2.0"]:
    shell("settings","put","system","font_scale",scale)
    for rotation in ["0","1"]:
        shell("wm","user-rotation","lock",rotation)
        time.sleep(2)
        xml=tree()
        name=scale+"-"+rotation
        (out/(name+".xml")).write_text(xml,encoding="utf8")
        (out/(name+".png")).write_bytes(adb("exec-out","screencap","-p"))
        root=ET.fromstring(xml)
        assert root.get("rotation")==rotation,(name,root.get("rotation"))
        assert "தமிழ்" in xml and "சமூக" in xml,name
        print("Captured",name)

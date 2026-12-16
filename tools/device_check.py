"""Run on the disposable Actions emulator after installing the debug APK."""
import re
import subprocess
import time
from xml.etree import ElementTree as ET

PACKAGE = "org.gasczoology.valueeducation"
def shell(*args):
    return subprocess.check_output(["adb", "shell", *map(str,args)]).decode("utf8").strip()

def launch():
    shell("am","start","-W","-n",PACKAGE+"/.MainActivity")

def screen():
    shell("uiautomator","dump","/sdcard/current.xml")
    return ET.fromstring(shell("cat","/sdcard/current.xml"))

def locate(label, scroll=False):
    for attempt in range(9):
        tree = screen()
        for node in tree.iter("node"):
            if node.get("text","").startswith(label):
                return node
        if scroll and attempt:
            shell("input","swipe",360,1030,360,435,430)
        time.sleep(.35)
    raise AssertionError((label,[n.get("text","")[:70] for n in tree.iter("node")]))

def tap(label):
    node=locate(label,True)
    x,y,r,b=map(int,re.findall(r"-?[0-9]+",node.get("bounds")))
    shell("input","tap",(x+r)//2,(y+b)//2)
    time.sleep(.45)

if shell("getprop","ro.kernel.qemu") != "1":
    raise RuntimeError("A disposable emulator is required")
shell("cmd","overlay","enable-exclusive","--category","com.android.internal.systemui.navbar.gestural")
shell("settings","put","system","font_scale","1.3")
time.sleep(2)
print("Font scale",shell("settings","get","system","font_scale"))
print("Navigation mode",shell("settings","get","secure","navigation_mode"))
shell("pm","clear",PACKAGE)
launch()
tap("English")
tap("1. Social Justice")
tap("1. Meaning and Need")
tap("Bookmark")
tap("Mark read")
locate("Completed")
old=shell("pidof",PACKAGE)
shell("am","force-stop",PACKAGE)
launch()
new=shell("pidof",PACKAGE)
assert old != new
locate("Completed chapters: 1/30",True)
tap("Continue reading")
locate("Saved",True)
locate("Completed",True)
print("Restored completion, language, recent chapter and bookmark after force-stop",old,new)
tap("தமிழ்")
locate("1. சமூக")
tap("Both")
locate("1. Meaning")
shell("input","swipe",1,660,510,665,330)
time.sleep(1)
locate("VALUE EDUCATION")
print("Edge Back returned to home, enlarged text checks passed")

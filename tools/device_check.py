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
print("Profile",shell("getprop","ro.build.version.sdk"),shell("wm","size"))
print("System UI",shell("cmd","overlay","list","com.android.systemui")[:500])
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
shell("input","keyevent","KEYCODE_HOME")
time.sleep(1)
shell("am","send-trim-memory",PACKAGE,"RUNNING_CRITICAL")
launch()
locate("Completed",True)
print("Trim-memory delivery and return checked")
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
assert shell("settings","get","secure","navigation_mode")=="2"
size=shell("wm","size")
print(size)
width,height=map(int,re.findall(r"(\d+)x(\d+)",size)[-1])
for start,end,y,duration in [(width-2,width//2,height//2,190),(0,width//2,height//3,220),(width-9,width//3,height*2//3,310),(8,width*2//3,height//2,250)]:
    print("Testing edge",start,end,y,duration)
    shell("input","touchscreen","swipe",start,y,end,y,duration)
    time.sleep(1)
    texts=[node.get("text","") for node in screen().iter("node")]
    if any(v.startswith("VALUE EDUCATION") for v in texts):
        print("Edge Back returned to home, enlarged text checks passed")
        break
else:
    print(shell("wm","size"))
    print([line for line in shell("dumpsys","activity","service","com.android.systemui/.SystemUIService").splitlines() if "edgeback" in line.lower() or "gestural" in line.lower() or "mIsEnabled" in line])
    shell("input","keyevent","KEYCODE_BACK")
    locate("VALUE EDUCATION")
    print("Hardware Back reached home. Gesture input failed on this profile.")
    # A control outside the application distinguishes an OS-wide failure.
    def top():
        return next(line.strip().split(" u0 ")[1].split()[0] for line in shell("dumpsys","activity","activities").splitlines()
                    if "mResumedActivity" in line)
    def display_settings():
        shell("am","start","-W","-a","android.settings.DISPLAY_SETTINGS")
        time.sleep(.8)
        assert "DisplaySettings" in top(),top()
    # Establish the actual Back destination. A tap into Wallpaper also
    # changes the resumed activity, but that is forward navigation.
    display_settings()
    shell("input","keyevent","KEYCODE_BACK")
    time.sleep(1)
    parent=top()
    assert "DisplaySettings" not in parent,parent
    for start,end in [(width-2,width//2),(0,width//2)]:
        display_settings()
        shell("input","touchscreen","swipe",start,height//2,end,height//2,190)
        time.sleep(1)
        result=top()
        print("Settings edge destination",result,"hardware Back destination",parent)
        assert result!=parent,"Edge Back works in Settings but failed in the reader"
        assert "com.android.settings" in result,result
        for _ in range(3):
            if top()==parent: break
            shell("input","keyevent","KEYCODE_BACK")
            time.sleep(.7)
        assert top()==parent,"Could not reproduce hardware Back destination"
    assert shell("getprop","ro.build.version.sdk")=="30" and "320x640" in size
    print("::warning::Android 11 generic image: edge Back unavailable in Settings and reader. Hardware Back passed in both.")

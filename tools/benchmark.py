"""Time a fresh task with a new process and then a retained process."""
import json, re, statistics, subprocess, time
from pathlib import Path

def adb(*args):
    return subprocess.check_output(["adb",*args],text=True).strip()

pkg="org.gasczoology.valueeducation"
rows=[]
for label,path in [("before","baseline"),("after","app/build/outputs/apk/debug")]:
    subprocess.run(["adb","uninstall",pkg],capture_output=True)
    print(adb("install",path+"/app-debug.apk"))
    for iteration in range(5):
        for mode in ("cold","warm"):
            if mode=="cold":
                adb("shell","am","force-stop",pkg)
            else:
                pid=adb("shell","pidof",pkg)
            adb("logcat","-c")
            # Both timestamps use Android boot time, including sleep.
            output=adb("shell","cat /proc/uptime; am start -W -f 0x10008000 -n "+pkg+"/.MainActivity")
            start=round(float(output.split()[0])*1000)
            for retry in range(100):
                log=adb("logcat","-d","-s","ReaderTiming:I")
                match=re.search(r"home=(\d+) renderMs=(\d+)",log)
                if match: break
                time.sleep(.35)
            assert match,(output,log)
            if mode=="warm":
                assert adb("shell","pidof",pkg)==pid,"warm process replaced"
            phases=dict(re.findall(r"([\w-]+)=(\d+)us",log))
            result=dict(build=label,mode=mode,iteration=iteration+1,homeMs=int(match[1])-start,
                        compositionToFramesMs=int(match[2]),phasesUs=phases)
            rows.append(result)
            print(result,flush=True)
            Path("timings.json").write_text(json.dumps(rows,indent=2))
            time.sleep(.6)
    for mode in ("cold","warm"):
        values=[v["homeMs"] for v in rows if v["build"]==label and v["mode"]==mode]
        print(label,mode,"median",statistics.median(values),"max",max(values),flush=True)

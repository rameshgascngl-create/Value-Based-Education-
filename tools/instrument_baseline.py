"""Apply timing probes only to an archived copy of f6b2269."""
from pathlib import Path
import sys
main=next(Path(sys.argv[1]).glob("app/src/main/java/**/MainActivity.kt"))
source=main.read_text("utf8")
reader=next(Path("app/src/main/java").rglob("MainActivity.kt")).read_text("utf8")
probe=reader[reader.index("    val firstRender="):reader.index("    val context=LocalContext.current")]
restore=reader[reader.index('    remember {\n        Log.i("ReaderTiming","restore='):reader.index('    LaunchedEffect(route,ready)')]
source=source.replace("import android.os.Bundle","import android.os.Bundle\nimport android.os.SystemClock\nimport android.util.Log")
source=source.replace("    val context=LocalContext.current",probe+"    val context=LocalContext.current")
source=source.replace("    LaunchedEffect(route) {",restore+"    LaunchedEffect(route) {")
helper=reader[reader.index("private inline fun <T> timed"):reader.index("private class Content")]
source=source.replace("private class Content",helper+"private class Content")
line=next(l for l in source.splitlines() if "val result=Content(augment" in l)
source=source.replace(line, """
                val book=timed("read-base"){ read("content.json") }
                val root=timed("parse-base"){parseBook(book)}
                val overlay=timed("read-overlay"){read("phase11.json")}
                val updates=timed("parse-overlay"){JSONObject(overlay)}
                val bundle=timed("merge"){augment(root,updates)}
                val result=timed("indexes"){Content(bundle)}
""")
main.write_text(source,"utf8")
learning=main.with_name("Learning.kt")
t=learning.read_text("utf8").replace("val units = root.getJSONArray","val start=android.os.SystemClock.elapsedRealtimeNanos()\n    val units = root.getJSONArray").replace("    return root", '    android.util.Log.i("ReaderTiming","validation="+(android.os.SystemClock.elapsedRealtimeNanos()-start)/1000+"us")\n    return root')
learning.write_text(t,"utf8")

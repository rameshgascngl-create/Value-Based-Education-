"""Produce separate blind review sheets and a keyed discussion sheet for faculty."""
import csv
import json
import subprocess
import sys
import tempfile
from pathlib import Path


def export(folder, destination):
    def load(name):
        return json.loads((folder / (name + ".json")).read_bytes())

    questions = []
    for unit in load("catalog")["units"]:
        for chapter in unit["chapters"]:
            questions.extend(load(chapter["id"])["quiz"])
        questions.extend(unit["reviewQuiz"])
    assert len({q["id"] for q in questions}) == len(questions) == 300
    destination.mkdir(parents=True, exist_ok=True)

    def save(name, header, rows):
        path = destination / (name + ".csv")
        with path.open("w", encoding="utf-8-sig", newline="") as stream:
            writer = csv.writer(stream, lineterminator="\n")
            writer.writerow(header)
            for row in rows:
                assert len(row) == len(header)
                # Preserve teaching text as text in spreadsheet programs.
                writer.writerow(["'" + x if x.lstrip().startswith(("=", "+", "-", "@")) else x
                                 for x in row])
        with path.open(encoding="utf-8-sig", newline="") as stream:
            readback = list(csv.reader(stream))
        assert len(readback) == 301 and all(len(r) == len(header) for r in readback)
        assert [r[0] for r in readback[1:]] == [q["id"] for q in questions]

    for lang in ("en", "ta"):
        header = (["ID", "Question", "A", "B", "C", "D", "Choice", "Other defensible choice",
                   "Reason or revision", "Source", "Reviewer"] if lang == "en" else
                  ["ID", "வினா", "A", "B", "C", "D", "தேர்ந்தெடுத்த விடை", "ஏற்கத்தக்க மற்றொரு விடை",
                   "காரணம் அல்லது திருத்தம்", "சான்று", "மதிப்பாய்வாளர்"])
        save("blind-" + lang, header,
             ([q["id"], q["question"][lang], *[o[lang] for o in q["options"]], "", "", "", "", ""]
              for q in questions))

    save("discussion", ["ID", "Key", "Answer", "விடை", "Reason", "விளக்கம்",
                        "EN and TA equivalent?", "Options to revise", "Decision", "Retest"],
         ([q["id"], "ABCD"[q["correctIndex"]],
           *[q["options"][q["correctIndex"]][lang] for lang in ("en", "ta")],
           *[q["explanation"][lang] for lang in ("en", "ta")], "", "", "", ""]
          for q in questions))


if __name__ == "__main__":
    with tempfile.TemporaryDirectory() as tmp:
        subprocess.run([sys.executable, "tools/pack.py", tmp], check=True)
        export(Path(tmp), Path("docs/phase-xiii-faculty"))

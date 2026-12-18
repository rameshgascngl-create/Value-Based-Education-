"""Generate a bilingual moderation sheet from the actual packaged bank."""
import csv
import json
import re
import subprocess
import sys
import tempfile
from collections import Counter
from pathlib import Path


def normalized(text):
    return re.sub(r"[^\w\u0b80-\u0bff]+", " ", text.casefold()).strip()


def review(folder, out):
    def read(name):
        return json.loads((folder / (name + ".json")).read_bytes())

    writer = csv.writer(out, lineterminator="\n")
    writer.writerow(["Unit", "ID", "Key", "EN", "TA", "Answer EN", "Answer TA",
                     "Indicators for faculty", "Review decision"])
    seen = set()
    positions = Counter()
    for unit in read("catalog")["units"]:
        questions = [q for chapter in unit["chapters"] for q in read(chapter["id"])["quiz"]]
        for q in questions + unit["reviewQuiz"]:
            key = q["correctIndex"]
            positions[key] += 1
            assert q["id"] not in seen
            seen.add(q["id"])
            flags = []
            for lang in ("en", "ta"):
                choices = [normalized(o[lang]) for o in q["options"]]
                assert len(set(choices)) == 4, q["id"]
                words = [len(c.split()) for c in choices]
                others = [n for i, n in enumerate(words) if i != key]
                if words[key] > 1.5 * max(others):
                    flags.append(lang + " length cue")
                if min(others) == 1 and max(words) >= 5:
                    flags.append(lang + " uneven alternatives")
                if len(q["explanation"][lang].split()) < 10:
                    flags.append(lang + " brief explanation")
                if any(a in b for a in choices for b in choices if a != b and len(a) > 4):
                    flags.append(lang + " option overlap")
            if q["id"].endswith("xi-3"):
                flags.append("definition matching")
            if q["id"].endswith("xi-4"):
                flags.append("check competing priorities")
            writer.writerow([unit["number"], q["id"], "ABCD"[key],
                             *[q["question"][l] for l in ("en","ta")],
                             *[q["options"][key][l] for l in ("en","ta")],
                             ", ".join(flags), "Pending"])
    assert len(seen) == 300
    print("Answer positions", sorted(positions.items()))


if __name__ == "__main__":
    with tempfile.TemporaryDirectory() as tmp:
        subprocess.run([sys.executable, "tools/pack.py", tmp], check=True)
        with Path("docs/phase-xiii-moderation.csv").open("w", encoding="utf8", newline="") as out:
            review(Path(tmp), out)

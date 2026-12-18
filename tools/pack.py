"""Build the offline reader files. No network access or third-party packages."""
import json
import pathlib
import re
import sys
import unicodedata

base = pathlib.Path(__file__).resolve().parents[1]
assets = base / "app/src/main/assets"
out = pathlib.Path(sys.argv[1])
out.mkdir(parents=True, exist_ok=True)

def load(name):
    return json.loads((assets / name).read_bytes())

def write(name, value):
    (out / name).write_bytes(json.dumps(value, ensure_ascii=False, separators=(",", ":")).encode())

def flatten(value):
    if isinstance(value, str):
        yield value
    elif isinstance(value, list):
        for v in value:
            yield from flatten(v)
    elif isinstance(value, dict):
        for k, v in value.items():
            if k not in {"id","chapterId","referenceIds","sectionId","linkedCaseId","sourceId"}:
                yield from flatten(v)

def index(text):
    text = unicodedata.normalize("NFC",re.sub("[\u200b-\u200d\ufeff]", "", text)).lower()
    text = "".join(" " if unicodedata.category(ch).startswith("P") else ch for ch in text)
    return " ".join(aliases.get(w,w) for w in text.split())

root = load("content.json")
xi = load("phase11.json")
patch = load("phase12.json")
aliases = load("aliases.json")
edits = {**xi["changes"],**patch["changes"]}
root["glossary"].extend(xi["glossary"])
glossary = {g["id"]:g for g in root["glossary"]}
for key,pair in patch["definitions"].items():
    glossary[key]["definition"] = pair
root.update(papers=xi["papers"],links=xi["links"])
catalog = {k:root.pop(k) for k in ("objective","units","contentVersion")}
catalog["revised"] = list(xi["changes"])
# Keep Phase XI attempts when only explanatory text was edited.
previous = {q["id"]: q for unit in catalog["units"]
            for c in unit["chapters"] for q in c["quiz"] + xi["extra"][c["id"]]}
previous.update({q["id"]: q for u in catalog["units"] for q in u["reviewQuiz"]})
previous.update(xi["changes"])
catalog["changed"] = [key for key, q in patch["changes"].items()
                      if any(q[field] != previous[key][field]
                             for field in ("question", "options", "correctIndex"))]
search = {}
identifiers = []
for unit in catalog["units"]:
    unit["reviewQuiz"] = [edits.get(q["id"],q) for q in unit["reviewQuiz"]]
    for i,c in enumerate(unit["chapters"]):
        key = c["id"]
        identifiers.append(key)
        c["quiz"] = [edits.get(q["id"],q) for q in c["quiz"] + xi["extra"][key]]
        for section in c["sections"]:
            if section["id"] in patch["sections"]:
                section["body"] = patch["sections"][section["id"]]
        write(key+".json",c)
        unit["chapters"][i] = {k:c[k] for k in ("id","number","title")}
        terms = [glossary[t]["term"] for t in xi["links"][key]]
        search[key] = index(" ".join(flatten([c,terms])))
assert len(set(identifiers)) == 30 and len(glossary)==200
write("catalog.json",catalog)
write("resources.json",root)
write("search.json",search)
write("aliases.json",aliases)

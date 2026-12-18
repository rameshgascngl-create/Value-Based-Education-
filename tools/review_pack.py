"""Audit generated assets and report review flags. Run with Python 3 from the repo root."""
import json
import re
import subprocess
import sys
import tempfile
from collections import Counter
from pathlib import Path


def bilingual(node, key):
    if isinstance(node, list):
        for i, child in enumerate(node):
            yield from bilingual(child, f"{key}/{i}")
    if isinstance(node, dict):
        key = node.get("id", key)
        if "en" in node or "ta" in node:
            en, ta = node["en"].strip(), node["ta"].strip()
            assert en and ta and "�" not in en + ta, key
            yield key, en, ta
        for field, child in node.items():
            yield from bilingual(child, f"{key}/{field}")


def audit(folder):
    def load(name):
        return json.loads((folder / (name + ".json")).read_bytes())

    resources = load("resources")
    units = load("catalog")["units"]
    owners, sections, questions = {}, {}, {}
    cases, actions, pairs = set(), Counter(), list(bilingual(resources, "resources"))
    for unit in units:
        pairs.extend(bilingual(unit, unit["id"]))
        chapters = [load(c["id"]) for c in unit["chapters"]]
        quiz = list(unit["reviewQuiz"])
        bodies = []
        for c in chapters:
            pairs.extend(bilingual(c, c["id"]))
            sections[c["id"]] = {s["id"]: s for s in c["sections"]}
            bodies.extend(s["body"] for s in c["sections"])
            quiz.extend(c["quiz"])
            for case in [c["caseStudy"], *c["additionalCaseStudies"]]:
                for lang in ("en", "ta"):
                    assert case["scenario"][lang] != case["modelResponse"][lang]
                    assert case["scenario"][lang] not in cases, c["id"]
                    cases.add(case["scenario"][lang])
            for lab in c["decisionLab"]:
                choices = lab["choices"]
                assert 0 <= lab["preferredIndex"] < len(choices)
                actions[lab["preferredIndex"]] += 1
                if "linkedCaseId" in lab:
                    assert lab["linkedCaseId"] in {x["id"] for x in c["additionalCaseStudies"]}
                for lang in ("en", "ta"):
                    for field in ("action", "feedback"):
                        assert len({x[field][lang].strip() for x in choices}) == len(choices), lab["id"]
        for q in quiz:
            owners[q["id"]] = unit["id"]
            questions[q["id"]] = q
        longest = [max(len(sentence.split()) for b in bodies
                       for sentence in re.split(r"[.!?]", b[lang])) for lang in ("en", "ta")]
        print(unit["number"], len(chapters), len(bodies), len(quiz),
              sorted(Counter(q["correctIndex"] for q in quiz).items()), longest)
    assert len(questions) == 300
    print("Decision positions", sorted(actions.items()))
    for paper in resources["papers"]:
        assert set(owners[q] for q in paper["questions"]) == {u["id"] for u in units}
        assert len(paper["questions"]) + sum(x["marks"] for x in paper["written"]) == 25
    for entry in resources["socialReformersGallery"]["entries"]:
        assert sections[entry["chapterId"]][entry["sectionId"]]["body"]
    cards = resources["constitutionalLiteracy"]["cards"]
    assert len({str(c["provision"]) for c in cards}) == 20
    print("Paired fields including catalogue labels", len(pairs))
    for key, en, ta in pairs:
        if not re.search("[஀-௿]", ta):
            print("Script review", key, ta[:50])
        if sorted(re.findall(r"\d+", en)) != sorted(re.findall(r"\d+", ta)):
            print("Number review", key, re.findall(r"\d+", en), re.findall(r"\d+", ta))


if __name__ == "__main__":
    with tempfile.TemporaryDirectory() as tmp:
        subprocess.run([sys.executable, "tools/pack.py", tmp], check=True)
        audit(Path(tmp))

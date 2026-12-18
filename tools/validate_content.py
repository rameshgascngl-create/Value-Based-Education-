#!/usr/bin/env python3
"""Verify the bundled dataset and every reference needed by the reader."""
import collections
import json
from pathlib import Path
import hashlib

path = Path(__file__).resolve().parents[1] / 'app/src/main/assets/content.json'
raw = path.read_bytes()
assert hashlib.sha256(raw).hexdigest() == json.loads((path.parents[4] / "content-validation.json").read_text())["sha256"]
root = json.loads(raw.decode('utf-8'))
units = root['units']
chapters = [chapter for unit in units for chapter in unit['chapters']]
assert len(units) == 5 and len(chapters) == 30
assert [c['number'] for c in chapters] == list(range(1,31))
ids = []
bilingual_fields = 0
references = {ref['id'] for ref in root['references']}
def walk(node):
    global bilingual_fields
    if isinstance(node, dict):
        if 'id' in node:
            assert isinstance(node['id'], str) and node['id'].strip(), node
            ids.append(node['id'])
        if 'en' in node or 'ta' in node:
            assert all(isinstance(node.get(k), str) and node[k].strip() for k in ('en','ta')), node
            bilingual_fields += 1
        if 'referenceIds' in node:
            assert set(node['referenceIds']) <= references, node['referenceIds']
        if 'sourceId' in node:
            assert node['sourceId'] in references, node['sourceId']
        for child in node.values(): walk(child)
    elif isinstance(node, list):
        for child in node: walk(child)
walk(root)
assert len(ids) == len(set(ids)), [i for i,n in collections.Counter(ids).items() if n>1]
questions = [q for c in chapters for q in c['quiz']] + [q for u in units for q in u['reviewQuiz']]
assert len(questions) == 175
for q in questions:
    assert len(q['options']) == 4 and type(q['correctIndex']) is int and 0 <= q['correctIndex'] < 4, q['id']
    assert all(key in q for key in ('question','explanation')), q['id']
for c in chapters:
    assert c['sections'] and c['caseStudy'] and len(c['additionalCaseStudies']) == 1, c['id']
    assert sorted(e['marks'] for e in c['examPrep']) == [2,5,8], c['id']
    assert next(e for e in c['examPrep'] if e['marks']==8)['extendedModelAnswer'], c['id']
    assert len(c['decisionLab']) == 1 and len(c['commonMisconceptions']) == 1, c['id']
    for lab in c['decisionLab']:
        assert len(lab['choices']) >= 2 and all('feedback' in a and 'action' in a for a in lab['choices']), lab['id']
chapter_by_id = {c['id']:c for c in chapters}
for entry in root['socialReformersGallery']['entries']:
    assert entry['sectionId'] in {s['id'] for s in chapter_by_id[entry['chapterId']]['sections']}, entry['id']
print(json.dumps({'units':len(units),'chapters':len(chapters),'questions':len(questions),'unique_ids':len(ids),'bilingual_fields':bilingual_fields,'glossary':len(root['glossary']),'case_studies':sum(1+len(c['additionalCaseStudies']) for c in chapters),'decision_labs':sum(len(c['decisionLab']) for c in chapters),'evidence_labs':sum(len(c.get('evidenceLabs',[])) for c in chapters),'sha256':hashlib.sha256(raw).hexdigest()},indent=2))

cards = root['constitutionalLiteracy']['cards']
assert len(cards) == 20
def check_text(entries, *fields):
    for entry in entries:
        for field in fields:
            for language in ('en', 'ta'):
                assert entry[field][language].strip(), (field, language)
check_text(cards, 'title', 'summary', 'caution')
check_text(chapters, 'title')
for chapter in chapters:
    check_text(chapter['sections'], 'body')
    check_text(chapter['examPrep'], 'question', 'modelAnswer')
    check_text([chapter['caseStudy'], *chapter['additionalCaseStudies']], 'scenario', 'modelResponse')
    for lab in chapter['decisionLab']:
        check_text(lab['choices'], 'action', 'feedback')
for question in questions:
    assert all(option[lang].strip() for option in question['options'] for lang in ('en','ta'))
print('Verified bilingual lessons, 90 exam answers, cases, decisions, options and 20 constitutional cards')

# Phase XI is an overlay. The original file and identifiers above must still validate.
extra = json.loads(path.with_name("phase11.json").read_bytes())
old = {q["id"]: q for q in questions}
assert extra["changes"].keys() <= old.keys()
for key, revised in extra["changes"].items():
    assert revised["id"] == key and revised["correctIndex"] == old[key]["correctIndex"]
    walk({k:v for k,v in revised.items() if k!="id"})
walk(extra["extra"])
walk(extra["glossary"])
walk(extra["papers"])
assert len(set(ids))==len(ids)
assert set(extra["extra"]) == set(chapter_by_id) == set(extra["links"])
bank = {**old, **extra["changes"]}
for group in extra["extra"].values():
    assert len(group) in (4,5)
    bank.update({q["id"]:q for q in group})
assert len(bank)==300
glossary = root["glossary"]+extra["glossary"]
terms = {g["id"] for g in glossary}
assert len(terms)==200
for lang in ("en","ta"):
    assert len({g["term"][lang].strip().casefold() for g in glossary})==200
    assert len({q["question"][lang].strip() for q in bank.values()})==300
    for q in bank.values():
        assert len(q["options"])==4 and 0<=q["correctIndex"]<4
        assert len({o[lang].strip().casefold() for o in q["options"]})==4,q["id"]
        assert q["explanation"][lang].strip()
for links in extra["links"].values():
    assert len(set(links))==5 and set(links)<=terms
assert len(extra["papers"])==5
for paper in extra["papers"]:
    assert len(set(paper["questions"]))==10 and set(paper["questions"])<=bank.keys()
    assert [w["marks"] for w in paper["written"]]==[2,5,8]
    for w in paper["written"]:
        assert any(e["marks"]==w["marks"] for e in chapter_by_id[w["chapterId"]]["examPrep"])
for guide in root["examMarkingGuide"]:
    assert sum(c["marks"] for c in guide["criteria"])==guide["marks"]
print("Phase XI verified: 300 questions, 200 terms, 150 flashcard links, 5 practice papers")

# Check the exact derived files consumed by the Phase XII app.
import subprocess
import sys
import tempfile
patch=json.loads(path.with_name("phase12.json").read_bytes())
assert patch["changes"].keys() <= bank.keys()
for key,new in patch["changes"].items():
    assert key==new["id"] and new["correctIndex"]==bank[key]["correctIndex"]
invalidated = {key for key, q in patch["changes"].items()
               if any(q[field] != bank[key][field] for field in ("options", "question", "correctIndex"))}
bank.update(patch["changes"])
assert patch["definitions"].keys() <= terms
assert patch["sections"].keys() <= {s["id"] for c in chapters for s in c["sections"]}
for fields in [patch["sections"],patch["definitions"]]:
    for pair in fields.values():
        assert all(pair[lang].strip() for lang in ("en","ta"))
with tempfile.TemporaryDirectory() as tmp:
    subprocess.run([sys.executable,str(Path(__file__).with_name("pack.py")),tmp],check=True)
    def packed(name):
        return json.loads((Path(tmp)/(name+".json")).read_bytes())
    catalog=packed("catalog")
    assert set(catalog["changed"]) == invalidated
    resources=packed("resources")
    assert set(packed("search")) == chapter_by_id.keys()
    assert len(resources["glossary"])==200
    assert {g["id"] for g in resources["glossary"]}==terms
    assert len(resources["papers"])==5
    merged=[q for u in catalog["units"] for q in u["reviewQuiz"]]
    for original in chapters:
        actual=packed(original["id"])
        assert actual["id"]==original["id"]
        assert [a["id"] for a in actual["sections"]]==[a["id"] for a in original["sections"]]
        for field in original.keys()-{"sections","quiz"}:
            assert original[field]==actual[field]
        for section in actual["sections"]:
            if section["id"] in patch["sections"]:
                assert section["body"]==patch["sections"][section["id"]]
        merged+=actual["quiz"]
    assert len(merged)==300 and {q["id"]:q for q in merged}==bank
    for lang in ("en","ta"):
        assert len({q["question"][lang].strip() for q in merged})==300
        for q in merged:
            options=[o[lang].strip() for o in q["options"]]
            assert len(set(options))==len(options)==4 and all(options),q["id"]
            assert q["explanation"][lang].strip()
print("Phase XII packed content passed: 30 chapters, 300 questions, 200 terms, 5 papers")

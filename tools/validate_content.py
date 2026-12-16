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

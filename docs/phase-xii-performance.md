# Phase XII startup experiment

[Benchmark job](https://github.com/rameshgascngl-create/Value-Based-Education-/actions/runs/49789299733/job/153392433157) · [Raw measurements](phase-xii-startup.json)

Compared f6b2269 with 669c558. The performance job passed independently of other jobs. Both debug builds ran on one API 34 x86-64 Pixel 2 emulator with animations disabled. The archived baseline gets timing probes only. Both use the same Gradle toolchain. Each build was installed afresh. Each pair used force-stop then launch, followed by clearing and recreating the task with the process retained. The script rejects a warm pair if the PID changes.

Time starts at the emulator boot-clock sample immediately before Activity Manager launch and ends at the second frame callback after the home composition starts. This includes launch overhead. It approximates availability of the UI, not time to a completed tap. It is distinct from the old 15.432-second outlier, which measured only asset work. Do not mix the two endpoints.

## Observed milliseconds

| Build | Start | Five observations | Median | Slowest |
|---|---|---|---:|---:|
| before | cold | 14674, 8530, 11187, 6100, 6123 | 8530 | 14674 |
| before | warm | 5714, 3490, 4310, 2706, 5473 | 4310 | 5714 |
| after | cold | 1636, 1926, 1317, 1383, 1433 | 1433 | 1926 |
| after | warm | 485, 330, 387, 480, 427 | 427 | 485 |

## Phase medians in milliseconds

| Build | Start | Stage | Median |
|---|---|---|---:|
| before | cold | read-base | 381.16 |
| before | cold | validation | 0.89 |
| before | cold | parse-base | 343.46 |
| before | cold | read-overlay | 13.68 |
| before | cold | parse-overlay | 37.82 |
| before | cold | merge | 9.02 |
| before | cold | indexes | 5074.88 |
| before | cold | restore | 5.93 |
| before | cold | Composition through two frames | 333 |
| before | warm | read-base | 184.30 |
| before | warm | validation | 0.47 |
| before | warm | parse-base | 181.66 |
| before | warm | read-overlay | 9.45 |
| before | warm | parse-overlay | 26.46 |
| before | warm | merge | 3.11 |
| before | warm | indexes | 3528.89 |
| before | warm | restore | 0.85 |
| before | warm | Composition through two frames | 116 |
| after | cold | read-catalog | 24.96 |
| after | cold | parse-catalog | 26.69 |
| after | cold | validation | 0.23 |
| after | cold | restore | 7.03 |
| after | cold | Composition through two frames | 228 |
| after | warm | restore | 7.40 |
| after | warm | Composition through two frames | 280 |

Baseline validation is nested in base parsing. Composition includes state restoration. Do not sum these numbers. The old indexes stage includes eager flattening, normalization, glossary lookup, assessment and chapter indexes. On the slowest baseline cold start the index stage took 9.329 s of 14.674 s. Phase XII builds text search data offline, loads only a catalogue for Home, defers chapter and assessment processing to their routes and retains parsed data for the process. Missing warm catalogue stages are cache hits. The full performance cost of an initial search or opening all assessments has not been benchmarked.

The baseline ran first. Five observations are too few to infer tail percentiles. Host load, filesystem cache, VM warmup and thermal behaviour are not controlled. The workflow repeats this comparison on every push. Use its startup-benchmark artifact for the exact final commit. No physical-device inference is warranted.

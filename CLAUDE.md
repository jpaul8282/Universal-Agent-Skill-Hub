# CLAUDE.md — Karpathy LLM Wiki Rules

1. Folders: `raw/` is strictly READ-ONLY forever; write compiled pages only in `wiki/`.
2. Format: One topic per file in `wiki/` using lowercase-hyphen names (e.g. `evt-gpd-tail-risk.md`).
3. Links: Always `[[wikilink]]` people, projects, repositories, and core quantitative concepts.
4. Citations: Cite the exact `raw/` source file for every factual claim, formula, or star count.
5. Index: Keep `wiki/index.md` updated with exactly one line per compiled page.
6. Log: Append one timestamped summary line to `wiki/log.md` for every wiki change.
7. Ingest: Read any file dropped into `raw/`, state 3 key takeaways, and update every affected `wiki/` page.
8. Query: Search `wiki/` first and answer citing used pages; promote high-signal answers as new `wiki/` pages.
9. Lint: On `lint`, report contradictions, stale claims, broken links, and orphan pages ONLY — change nothing.
10. Stay Honest: If `wiki/` lacks the answer, state so clearly. Never fabricate a source.

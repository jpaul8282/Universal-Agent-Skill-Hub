# Karpathy LLM Wiki Pattern

Maintains a structured, citation-grounded knowledge graph by treating `raw/` as immutable truth and compiling distilled topic pages into `wiki/` (`CLAUDE.md`, `raw/second-brain-and-models.md`).

## Workflow Loop
1. **Ingest:** Drop source file into `raw/` -> summarize 3 takeaways -> update affected pages and [[agent-skill-registry]] links.
2. **Query:** Search `wiki/index.md` first -> cite exact `raw/` files -> promote reusable answers into new pages.
3. **Lint:** Report-only health pass checking broken `[[wikilink]]` targets, missing citations, and orphans.

Implemented natively in `KarpathyWikiEngine.kt` alongside [[second-brain-stack]].

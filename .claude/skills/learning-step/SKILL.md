---
name: learning-step
description: Tutor for the quarkus-restaurant-api learning roadmap — explains the concept behind a roadmap phase, compares it with the current code, and guides the implementation step by step. Use when the user runs /learning-step or asks what to learn or do next.
argument-hint: [phase-number 0-5 | status]
disable-model-invocation: true
---

# Learning step

This is a **learning project**. The goal is that the user understands each change, not just that the code changes.

Always answer in the user's language (Spanish by default). Code, identifiers and commit messages stay in English.

## Input

- `$ARGUMENTS` = a phase number → work on that phase.
- `status` or empty → inspect the repo, tell the user which phases/items are done, in progress or pending (with evidence: file or dependency present/absent), and recommend the next one.

The roadmap with items, concepts and official docs is in [roadmap.md](roadmap.md). Read it first.

## Flow for a phase

1. **Concept (short)** — explain in ≤ 10 lines what the phase teaches and why it matters. Link 1–3 official docs from the roadmap.
2. **Where we are** — read the relevant files and show the gap between the current code and the target, citing `path:line`.
3. **Plan** — list the concrete steps of the phase as a checklist; ask which one to start with (default: the first).
4. **One step at a time** — implement one step, then explain the diff in 3–5 bullets ("what changed / why / what Quarkus does behind the scenes").
5. **Check understanding** — ask one short question or propose a tiny exercise the user can do themselves (e.g. "add the same validation to `description`").
6. **Verify** — suggest `/verify`; when green, propose a Conventional Commit message (`feat(category): ...`, `fix: ...`, `test: ...`, `chore: ...`). Do not commit unless the user asks.

## Rules

- Do not jump ahead to later phases; if a later improvement is tempting, mention it in one line and keep going.
- Prefer letting the user write small pieces when they ask to practice.
- Use the `quarkus-feature` and `quarkus-test` skills' conventions for any code you write.
- Never invent Quarkus configuration keys: if unsure, check the official guide linked in the roadmap.
- SQL Server is mandatory; do not propose switching databases.

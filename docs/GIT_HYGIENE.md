# Git Hygiene

Clean history is a stated project feature — treat it with the same discipline as the code. An interviewer opening your commit log or PR list is a second, unscripted interview.

## Commit prefixes (Conventional Commits)

```
feat:     new capability (a middleware layer, a route, a feature)
eval:     eval module additions or changes to a metric/threshold
fix:      bug fix
docs:     README / docs/ changes
refactor: no behavior change
chore:    tooling, deps, config, CI
test:     tests not covered by feat/fix
```

Every `feat:` commit that adds a middleware layer ships its eval coverage and its README section in the **same commit or same PR** — not deferred. A layer without its eval isn't done, per `EVAL.md`.

## Branch + PR discipline (even solo)

One feature branch per middleware layer, merged via a self-reviewed PR — not because anyone else is reviewing, but because:
1. The PR description becomes a ready-made interview artifact ("here's the PR where I added semantic caching — note the threshold-tuning discussion in the description").
2. It forces you to write down *why*, not just *what*, before merging — the discipline of explaining a decision to an imagined reviewer catches hand-wavy choices before an interviewer does.
3. Squash-merge to main keeps main linear and readable; keep granular WIP commits on the branch if useful, but don't let "wip", "fix typo", "actually fix it" commits land on main.

```
git checkout -b feat/semantic-cache
# ... work, commit freely on the branch ...
git checkout main
git merge --squash feat/semantic-cache
git commit -m "feat: semantic cache with cosine-similarity match

- Ollama embeddings + cosine similarity, threshold 0.92 (see EVAL.md for tuning data)
- Redis-backed cache keyed by tenant + embedding
- eval: cache_hit_rate, cache_false_hit_rate added to make eval"
```

## Commit message template

```
<prefix>: <short summary, imperative mood>

- what changed
- why this approach (1-2 lines max — link to DESIGN.md for longer rationale)
- eval impact if applicable: metric name + result
```

## Milestone tags

Tag main at the end of each phase — these become the "chapters" of the project, and each is independently checkoutable/demoable.

```
v0.1-passthrough              # single endpoint, one Ollama model, no middleware
v0.2-routing-failover          # router + retries + circuit breaker across 3 models
v0.3-caching-cost              # semantic cache + fake cost model + accounting
v0.4-redaction-quota           # PII redaction + per-tenant quota
v1.0                           # polish, dashboard, full README, demo script verified
```

```
git tag -a v0.1-passthrough -m "Dumbest possible proxy: one endpoint, one model, no middleware"
git push origin v0.1-passthrough
```

## Rules, not suggestions

- No commits titled "wip", "fix", "update", or "asdf" on `main` — ever. They're fine on a scratch branch, never squashed into history that ships.
- No commit adds more than one middleware layer. If a commit touches routing AND caching, split it — that's a signal you skipped a milestone.
- README gets a new section in the same PR as the layer it documents, not batched into a "docs" pass at the end. A README written after the fact reads generic; written alongside the code it reads like you understood the tradeoffs in the moment.
- Every tagged milestone must pass `make eval` with no gated metric failing, before the tag is pushed.

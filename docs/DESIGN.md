# Design

## Request flow

```mermaid
flowchart LR
    Client --> Auth[Auth]
    Auth --> Quota[Per-tenant Quota]
    Quota --> PII[PII Redaction]
    PII --> Cache{Semantic Cache}
    Cache -- hit --> Response
    Cache -- miss --> Router[Router]
    Router --> P1[deepseek-r1:8b]
    Router --> P2[qwen3:8b]
    Router --> P3[llama3.2:3b]
    P1 -. fail .-> Failover[Failover]
    P2 -. fail .-> Failover
    P3 -. fail .-> Failover
    Failover --> Router
    P1 --> Accounting[Token / Cost Accounting]
    P2 --> Accounting
    P3 --> Accounting
    Accounting --> Response
```

Build order matches middleware order top to bottom: pass-through → routing/failover → semantic cache + cost → PII + quota → polish. Each arrow above becomes a real code path exactly once, not refactored later — that's the point of the incremental build.

## Runtime topology

| Component     | Where it runs                          | Why |
|---|---|---|
| Ollama        | Native on host (Metal GPU)              | Docker on macOS has no GPU passthrough to the Linux VM — containerized Ollama is CPU-only and unusably slow for local inference. |
| Spring Boot gateway | Native (IDE/Gradle) during dev, containerized at each milestone tag | Fast edit-compile-test loop now; matches `docker compose up` definition-of-done at demo time. |
| Redis         | Docker (Compose)                        | Stateless-ish, no GPU need, container is the honest representation of how it'd run in prod. |
| Postgres      | Docker (Compose), optional              | Same reasoning — only added once cost/audit logging needs durable storage beyond Redis. |

Config is profile-switched, not code-switched, between native and containerized gateway (`application-local.yml` vs `application-docker.yml` — differs only in `ollama.base-url` and `redis.host`). This is itself a talking point: externalized env config, zero code branching between environments.

## Fake cost model

Ollama is free and local. Cost tracking is only meaningful if there's a real cost differential to route on. Assign per-model $/1k-token rates that mirror a realistic tiered-provider structure. Models below reflect what's actually pulled locally (`ollama list`), not a hypothetical set:

| Model | Tier | Input $/1k | Output $/1k | Rationale |
|---|---|---|---|---|
| deepseek-r1:8b | Premium | 0.0020 | 0.0040 | Reasoning model — best quality, noticeably slower due to chain-of-thought, priced like a "smart" tier |
| qwen3:8b | Standard | 0.0008 | 0.0016 | Mid quality/cost tradeoff |
| llama3.2:3b | Economy | 0.0003 | 0.0006 | Smallest/fastest — priced like a "cheap" tier, also the v0.1 pass-through target |

`codellama:7b` is intentionally **not** in the cost ladder — it's a specialized-task model, not a quality tier. Held as an optional v1.0 stretch: task-type routing (route code-shaped prompts here regardless of declared cost tier), demonstrating routing-by-capability as a second axis alongside routing-by-cost. Not core scope; don't build it before the four required milestones are done.

Router logic: pick cheapest model satisfying a request's declared quality/task requirement (a header or tenant-tier field), falling back up the tier chain on failure. This makes routing a real decision with a real dollar consequence to report in the eval — not just round-robin.

**Reasoning-model gotcha (deepseek-r1):** reasoning models stream chain-of-thought content before the final answer. Ollama's `eval_count` for this model will include reasoning tokens, not just the final response — if cost accounting naively sums `eval_count` across models, deepseek-r1's cost will look inflated relative to its actual answer length, skewing the cost comparison in `make eval`. Decide explicitly whether reasoning tokens count toward billed cost (arguably yes — a real provider would charge for them) and document the choice, rather than let it be an unexamined accident of how the number was computed.

## Semantic cache

Embed prompt via Ollama's embeddings endpoint, cosine-similarity match against a cache of past (embedding → response) pairs. Same embeddings + vector-similarity primitives as the Streaming RAG project — explicitly reuse that logic, don't re-derive it; the reuse itself is worth a sentence in the README ("built on the same embedding-similarity core as [other project]").

- Similarity threshold starts at 0.92, tunable via config — document *why* whatever value you land on, since "how did you pick the threshold" is a guaranteed interview question. Answer needs data (see `EVAL.md`), not a guess.
- Cache key includes tenant ID — no cross-tenant cache bleed, this is also a security-adjacent talking point (relevant given quota/auth exist in the same request path).
- Store in Redis: embedding vector + response + cost/latency metadata, so a cache hit can report "latency saved" and "cost avoided" in the demo.

## Failover

Per-provider circuit breaker (Resilience4j) — a few consecutive failures trips the breaker, router skips that provider for a cooldown window and falls through the tier chain. Kill a model process/container mid-test; requests should still succeed via the next tier. This is a demo requirement (`docker compose up` → kill a model → confirm requests still succeed) — build the retry/circuit-breaker logic to be manually triggerable in the demo script, not just theoretically correct.

## Explicit non-goals

Write these down so scope creep has something to point at:
- No multi-tenant auth beyond a static per-tenant header/API-key check (no OAuth, no real IdP).
- No real payment/billing integration — cost tracking is internal accounting only.
- No Kubernetes deployment in the base scope (optional stretch: Rancher Desktop's bundled k3s if there's time after `v1.0`).
- No general-purpose admin UI — dashboard (if built) is read-only metrics, not a management console.

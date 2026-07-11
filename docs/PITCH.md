# One-Sentence Pitch

**Primary (interview / conversation):**
I built a production-grade LLM gateway — semantic caching, cost-aware routing, PII redaction, and automatic failover across local models — solving the same problem Confluent/Uber/OpenAI-adjacent platform teams solve at scale, just single-node and fully inspectable.

**Backup (shorter, for verbal delivery under pressure):**
A mini-LiteLLM: one Spring Boot service that proxies requests across multiple local LLMs with real cost tracking, semantic cache hits, and failover — built to be fully explainable in an interview, not just fully functional.

**Resume / LinkedIn line:**
AI Gateway: Spring Boot LLM proxy with semantic caching, cost-aware routing, PII redaction, and failover — systems-evaluated (cache hit-rate, routing accuracy, redaction recall), not vibes-evaluated.

**README opener (first line under the title):**
A local-first LLM gateway that treats Ollama models as if they were paid provider APIs — real cost accounting, real routing decisions, real failure injection — so every middleware layer is a standalone, defensible engineering decision.

## Why this framing, not another
- Leads with **infra concepts you already own** (routing, failover, cost accounting) — AI is the differentiator layer, not the whole story.
- "Systems eval, not vibes eval" pre-empts the obvious interviewer objection ("how do you know it works?") before they ask it.
- Explicitly cheap to say out loud in under 10 seconds. If you can't, the scope drifted — go back to `ROADMAP.md`.

## Test before you start coding
Say the Primary pitch out loud, unscripted, three times. If you stumble or need to add clauses, the scope isn't locked yet — fix the pitch, not the code.

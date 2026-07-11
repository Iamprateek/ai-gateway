# AI Gateway

A local-first LLM gateway that treats Ollama models as if they were paid provider APIs — real cost accounting, real routing decisions, real failure injection — so every middleware layer is a standalone, defensible engineering decision.

Full project docs: [`docs/PITCH.md`](docs/PITCH.md) · [`docs/DESIGN.md`](docs/DESIGN.md) · [`docs/EVAL.md`](docs/EVAL.md) · [`docs/GIT_HYGIENE.md`](docs/GIT_HYGIENE.md)

## v0.1 — Pass-through proxy

The dumbest possible proxy: one endpoint, one model, no middleware.

- `POST /v1/chat/completions` — OpenAI-compatible request/response shape, forwards to a hardcoded Ollama model (`llama3.2:3b`).
- No auth, quota, cache, routing, or retries yet — those land in later milestones, one per commit/tag (see `docs/GIT_HYGIENE.md`).
- Token usage in the response comes straight from Ollama's own `prompt_eval_count` / `eval_count` — no separate tokenizer needed at this stage.

### Prereqs

- JDK 17
- Maven
- [Ollama](https://ollama.com) running locally with `llama3.2:3b` pulled — check with `ollama list`

### Run

```bash
mvn spring-boot:run -Dspring-boot.run.profiles=local
```

### Test

```bash
curl -X POST http://localhost:8080/v1/chat/completions \
  -H "Content-Type: application/json" \
  -d '{"model":"llama3.2:3b","messages":[{"role":"user","content":"Say hello in one sentence."}]}'
```

Expected: an OpenAI-shaped JSON response with `choices[0].message.content` and a `usage` block populated from Ollama's real token counts.

## Infra

Redis (used from Phase 2 onward for semantic cache + rate-limit state) runs via Compose, independent of the gateway's own run mode:

```bash
docker compose up -d
```

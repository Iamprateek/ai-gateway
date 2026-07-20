# Eval Baselines

All four metrics are **systems eval** — deterministic, scripted, no LLM-as-judge. Each feature eval is implemented as a dataset-based JUnit test under `src/test`; eval support code does not run inside the production Spring Boot application. `make eval` selects tests named `*EvalTest` and, once the first feature eval exists, prints a table: `metric | result | threshold | pass/fail`.

Commit an eval in the same PR as the feature it measures — a feature without its eval landing in the same commit isn't done. An empty suite must fail rather than report success, and unimplemented features are omitted rather than represented by passing or pending placeholder metrics. Until then, `make eval-support-test` verifies only the reusable reporting harness; it is not a feature baseline.

Write down the thresholds *before* the feature exists. Retrofitting a bar after seeing your own numbers is how portfolio projects quietly ship broken features that "pass."

---

## 1. Cache hit-rate

**Test set:** N prompts (start with N=50) built from ~15 base prompts, each with 2–3 paraphrased near-duplicates (different wording, same intent) plus a control set of fully unrelated prompts (~15) that must **never** hit.

**Method:** send the full set sequentially through the gateway, read the cache-hit response header/flag on each, tally.

```
hit_rate            = hits_on_paraphrase_group / total_paraphrase_requests
false_hit_rate       = hits_on_control_set / total_control_requests
```

**Threshold:** hit_rate ≥ 80%, false_hit_rate ≤ 5% (near 0% is the real target — any false hit is worth manually inspecting the similarity score that caused it).

**Why both numbers:** hit-rate alone is meaningless if the threshold is loose enough to false-hit constantly. Reporting both is what makes this defensible under interview questioning ("recall-only metrics can be gamed" — pre-empt that).

---

## 2. Routing accuracy

**Test set:** prompts each tagged with an expected target model, derived directly from your routing rule (e.g. tenant tier → cheapest model satisfying tier, or explicit task-complexity header). Since routing is rule-based, not ML-based, this is not a fuzzy metric.

```
routing_accuracy = requests_routed_to_expected_model / total_requests
```

**Threshold:** 100%. Anything less is a bug in the router, not "eval noise" — treat any failure here as a defect, not a statistic to report.

---

## 3. PII redaction recall

**Test set:** seeded corpus of prompts containing known PII instances — emails, phone numbers, SSN-shaped strings, credit-card-shaped strings, full names — with a ground-truth count of PII entities per prompt.

```
recall    = pii_entities_redacted / total_pii_entities_seeded
precision = pii_entities_redacted / total_redaction_events   (secondary, tracked not gated)
```

**Threshold:** recall ≥ 95% — hard bar. A miss here is a leak, not a false negative to shrug off. Precision is worth reporting but over-redaction (false positives) is the acceptable failure mode, under-redaction is not.

**Note for the demo:** the "(c) a redacted prompt" demo-script requirement should show a redaction miss-free example live, but the recall number in `make eval` output is what proves it's not cherry-picked.

---

## 4. Failover success

**Method:** kill a provider (container stop or process kill) mid-test-run while requests are actively being routed to it. Confirm subsequent requests still succeed via the fallback chain.

```
failover_success_rate = successful_requests_during_outage / total_requests_during_outage
```

Also record: added latency (p50/p95) during failover vs. steady-state — this quantifies the cost of resilience, another concrete number for interviews.

**Threshold:** 100% success rate — zero dropped requests. Latency overhead has no pass/fail bar, just report it honestly.

---

## Target output format for `make eval`

```
Metric                  Result     Threshold    Status
cache_hit_rate          84%        ≥80%         PASS
cache_false_hit_rate    2%         ≤5%          PASS
routing_accuracy        100%       100%         PASS
pii_redaction_recall    97%        ≥95%         PASS
pii_redaction_precision 91%        (tracked)    —
failover_success_rate   100%       100%         PASS
failover_p95_latency_ms 340        (tracked)    —
```

If any gated metric is below threshold, `make eval` should exit non-zero — this becomes a CI gate later if you add one, and it's the honest signal that "done" means something.

The values above illustrate the output format; they are not measured results from the current application. A result becomes a baseline only after its feature and dataset exist and the eval has actually run in a documented environment.

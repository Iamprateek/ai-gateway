package com.aigateway.eval;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Executes eval metrics without coupling them to the production Spring lifecycle.
 */
public final class EvalSuite {

    private EvalSuite() {
    }

    public static EvalReport run(List<NamedEvalMetric> metrics) {
        Objects.requireNonNull(metrics, "metrics");
        if (metrics.isEmpty()) {
            throw new IllegalArgumentException("An eval suite must contain at least one metric");
        }

        List<EvalResult> results = new ArrayList<>();
        for (NamedEvalMetric metric : metrics) {
            Objects.requireNonNull(metric, "metric");
            try {
                List<EvalResult> metricResults =
                        Objects.requireNonNull(metric.metric().evaluate(), "metric results");
                if (metricResults.isEmpty()) {
                    results.add(EvalResult.executionFailure(metric.name(), "NO RESULTS"));
                } else {
                    metricResults.forEach(result ->
                            results.add(Objects.requireNonNull(result, "eval result")));
                }
            } catch (Exception exception) {
                results.add(EvalResult.executionFailure(
                        metric.name(),
                        "ERROR: " + exception.getClass().getSimpleName()));
            }
        }

        return new EvalReport(results);
    }

    public record NamedEvalMetric(String name, EvalMetric metric) {

        public NamedEvalMetric {
            Objects.requireNonNull(name, "name");
            Objects.requireNonNull(metric, "metric");
            if (name.isBlank()) {
                throw new IllegalArgumentException("Metric name must not be blank");
            }
        }
    }
}

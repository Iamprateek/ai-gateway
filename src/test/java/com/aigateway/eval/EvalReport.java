package com.aigateway.eval;

import java.util.List;
import java.util.function.Function;

/**
 * Immutable result of one eval-suite execution.
 */
public final class EvalReport {

    private final List<EvalResult> results;

    EvalReport(List<EvalResult> results) {
        this.results = List.copyOf(results);
    }

    public List<EvalResult> results() {
        return results;
    }

    public boolean passed() {
        return results.stream().noneMatch(EvalResult::failed);
    }

    public String render() {
        int metricWidth = width("Metric", EvalResult::metric, 24);
        int resultWidth = width("Result", EvalResult::result, 10);
        int thresholdWidth = width("Threshold", EvalResult::threshold, 12);

        StringBuilder table = new StringBuilder();
        table.append(row(
                metricWidth, resultWidth, thresholdWidth,
                "Metric", "Result", "Threshold", "Status"));

        results.forEach(result -> table.append(row(
                metricWidth, resultWidth, thresholdWidth,
                result.metric(),
                result.result(),
                result.threshold(),
                result.status().label())));

        return table.toString();
    }

    private int width(String header, Function<EvalResult, String> field, int minimum) {
        int measured = results.stream()
                .map(field)
                .mapToInt(String::length)
                .max()
                .orElse(header.length());
        return Math.max(minimum, Math.max(header.length(), measured));
    }

    private String row(
            int metricWidth,
            int resultWidth,
            int thresholdWidth,
            String metric,
            String result,
            String threshold,
            String status) {
        return String.format(
                "%-" + metricWidth + "s  %-" + resultWidth + "s  %-"
                        + thresholdWidth + "s  %s%n",
                metric, result, threshold, status);
    }
}

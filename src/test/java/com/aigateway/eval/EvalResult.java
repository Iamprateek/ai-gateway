package com.aigateway.eval;

import java.util.Objects;

/**
 * One row in an eval report.
 */
public record EvalResult(
        String metric,
        String result,
        String threshold,
        EvalStatus status) {

    public EvalResult {
        Objects.requireNonNull(metric, "metric");
        Objects.requireNonNull(result, "result");
        Objects.requireNonNull(threshold, "threshold");
        Objects.requireNonNull(status, "status");
    }

    public static EvalResult gated(
            String metric,
            String result,
            String threshold,
            boolean passed) {
        return new EvalResult(
                metric,
                result,
                threshold,
                passed ? EvalStatus.PASS : EvalStatus.FAIL);
    }

    public static EvalResult tracked(String metric, String result) {
        return new EvalResult(metric, result, "(tracked)", EvalStatus.TRACKED);
    }

    static EvalResult executionFailure(String metric, String detail) {
        return new EvalResult(metric, detail, "must execute", EvalStatus.FAIL);
    }

    public boolean failed() {
        return status == EvalStatus.FAIL;
    }
}

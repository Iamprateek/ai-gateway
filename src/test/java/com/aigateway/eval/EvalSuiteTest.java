package com.aigateway.eval;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.List;

import org.junit.jupiter.api.Test;

import com.aigateway.eval.EvalSuite.NamedEvalMetric;

class EvalSuiteTest {

    @Test
    void reportsGatedAndTrackedResults() {
        EvalReport report = EvalSuite.run(List.of(
                new NamedEvalMetric("routing", () -> List.of(
                        EvalResult.gated("routing_accuracy", "100%", "100%", true),
                        EvalResult.tracked("routing_cases", "50")))));

        assertThat(report.passed()).isTrue();
        assertThat(report.render())
                .contains("routing_accuracy", "100%", "PASS")
                .contains("routing_cases", "(tracked)");
    }

    @Test
    void reportsThresholdFailure() {
        EvalReport report = EvalSuite.run(List.of(
                new NamedEvalMetric("routing", () -> List.of(
                        EvalResult.gated("routing_accuracy", "98%", "100%", false)))));

        assertThat(report.passed()).isFalse();
    }

    @Test
    void refusesToPassAnEmptySuite() {
        assertThatThrownBy(() -> EvalSuite.run(List.of()))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("at least one metric");
    }

    @Test
    void treatsExecutionErrorAsFailure() {
        EvalReport report = EvalSuite.run(List.of(
                new NamedEvalMetric("cache", () -> {
                    throw new IllegalStateException("Redis unavailable");
                })));

        assertThat(report.passed()).isFalse();
        assertThat(report.render()).contains("cache", "ERROR: IllegalStateException", "FAIL");
    }

    @Test
    void treatsMissingMetricResultsAsFailure() {
        EvalReport report = EvalSuite.run(List.of(
                new NamedEvalMetric("redaction", List::of)));

        assertThat(report.passed()).isFalse();
        assertThat(report.render()).contains("redaction", "NO RESULTS", "FAIL");
    }
}

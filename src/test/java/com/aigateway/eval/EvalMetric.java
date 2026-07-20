package com.aigateway.eval;

import java.util.List;

/**
 * A deterministic, dataset-based system evaluation.
 *
 * <p>Implementations belong beside the feature they measure in {@code src/test}.
 * A metric may emit more than one result, such as cache hit rate and false-hit rate.
 */
@FunctionalInterface
public interface EvalMetric {

    List<EvalResult> evaluate() throws Exception;
}

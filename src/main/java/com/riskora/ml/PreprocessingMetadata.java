package com.riskora.ml;

import java.util.List;
import java.util.Map;

public record PreprocessingMetadata(
        int schemaVersion,
        Map<String, NumericStat> numericStats,
        Map<String, List<String>> categories
) {
    public record NumericStat(double mean, double standardDeviation) {
    }
}

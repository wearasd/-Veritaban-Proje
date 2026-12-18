package com.riskora.ml;

import java.util.List;
import java.util.Map;

public record TrainingMetrics(
        String model,
        String dataSource,
        int totalRows,
        int trainRows,
        int testRows,
        Map<String, Integer> classDistribution,
        double accuracy,
        double precision,
        double recall,
        double f1Score,
        double rocAuc,
        List<List<Integer>> confusionMatrix,
        int treeCount,
        int maxDepth,
        long randomSeed,
        String trainedAt
) {
}

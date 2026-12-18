package com.riskora.ml;

import com.riskora.domain.CreditFeatures;
import com.riskora.domain.CreditRow;
import org.tribuo.Example;
import org.tribuo.classification.Label;
import org.tribuo.classification.LabelFactory;
import org.tribuo.impl.ArrayExample;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;

/**
 * Ham kredi özelliklerini Tribuo'nun anlayacağı sayısal vektörlere dönüştürür.
 * Sayısal alanlara z-score standardizasyonu (ortalama=0, std=1),
 * kategorik alanlara ise one-hot kodlama uygular.
 */
public final class FeatureEncoder {
    public static final int SCHEMA_VERSION = 1;
    private static final LabelFactory LABEL_FACTORY = new LabelFactory();

    private final PreprocessingMetadata metadata;

    public FeatureEncoder(PreprocessingMetadata metadata) {
        this.metadata = metadata;
        if (metadata.schemaVersion() != SCHEMA_VERSION) {
            throw new IllegalArgumentException("Desteklenmeyen model şema sürümü: " + metadata.schemaVersion());
        }
    }

    /** Sadece eğitim kümesi üzerinden ortalama, standart sapma ve geçerli kategori listelerini öğrenir. */
    public static PreprocessingMetadata fit(List<CreditRow> trainingRows) {
        if (trainingRows.isEmpty()) {
            throw new IllegalArgumentException("Ön işleme boş eğitim kümesiyle oluşturulamaz.");
        }

        Map<String, PreprocessingMetadata.NumericStat> stats = new LinkedHashMap<>();
        CreditFeatureSchema.NUMERIC_FIELDS.forEach((name, extractor) -> {
            double mean = trainingRows.stream()
                    .mapToDouble(row -> extractor.apply(row.features()))
                    .average()
                    .orElseThrow();
            double variance = trainingRows.stream()
                    .mapToDouble(row -> {
                        double difference = extractor.apply(row.features()) - mean;
                        return difference * difference;
                    })
                    .average()
                    .orElse(0.0);
            double standardDeviation = Math.sqrt(variance);
            // Sabit değerli bir sütunda sıfıra bölme hatasını önlemek için 1.0 kabul edilir.
            if (standardDeviation < 1.0e-12) {
                standardDeviation = 1.0;
            }
            stats.put(name, new PreprocessingMetadata.NumericStat(mean, standardDeviation));
        });

        Map<String, List<String>> categories = new LinkedHashMap<>();
        CreditFeatureSchema.CATEGORICAL_FIELDS.forEach((name, extractor) -> {
            LinkedHashSet<String> values = new LinkedHashSet<>();
            for (CreditRow row : trainingRows) {
                values.add(extractor.apply(row.features()));
            }
            categories.put(name, new ArrayList<>(values));
        });
        return new PreprocessingMetadata(SCHEMA_VERSION, stats, categories);
    }

    public Example<Label> encodeTraining(CreditRow row, float weight) {
        return encode(row.features(), new Label(Integer.toString(row.temerrut())), weight);
    }

    public Example<Label> encodeEvaluation(CreditRow row) {
        return encode(row.features(), new Label(Integer.toString(row.temerrut())), Example.DEFAULT_WEIGHT);
    }

    public Example<Label> encodePrediction(CreditFeatures features) {
        return encode(features, LABEL_FACTORY.getUnknownOutput(), Example.DEFAULT_WEIGHT);
    }

    private Example<Label> encode(CreditFeatures features, Label label, float weight) {
        ArrayExample<Label> example = new ArrayExample<>(label, weight);
        CreditFeatureSchema.NUMERIC_FIELDS.forEach((name, extractor) -> {
            PreprocessingMetadata.NumericStat stat = metadata.numericStats().get(name);
            if (stat == null) {
                throw new IllegalStateException("Sayısal ön işleme bilgisi eksik: " + name);
            }
            double scaled = (extractor.apply(features) - stat.mean()) / stat.standardDeviation();
            example.add("num__" + name, scaled);
        });
        CreditFeatureSchema.CATEGORICAL_FIELDS.forEach((name, extractor) -> {
            String value = extractor.apply(features);
            List<String> allowed = metadata.categories().get(name);
            if (allowed == null || !allowed.contains(value)) {
                throw new IllegalArgumentException(name + " için bilinmeyen kategori: " + value);
            }
            example.add("cat__" + name + "=" + value, 1.0);
        });
        return example;
    }

    public PreprocessingMetadata metadata() {
        return metadata;
    }
}

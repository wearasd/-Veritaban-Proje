package com.riskora.ml;

import com.riskora.domain.CreditFeatures;
import com.riskora.domain.CreditRow;
import org.junit.jupiter.api.Test;
import org.tribuo.Example;
import org.tribuo.Feature;
import org.tribuo.classification.Label;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class FeatureEncoderTest {
    @Test
    void scalesNumericFieldsAndOneHotEncodesCategories() {
        List<CreditRow> rows = List.of(
                new CreditRow(features(20, "E", "Ankara"), 0),
                new CreditRow(features(40, "K", "İstanbul"), 1)
        );
        FeatureEncoder encoder = new FeatureEncoder(FeatureEncoder.fit(rows));

        Example<Label> example = encoder.encodePrediction(features(40, "K", "İstanbul"));
        Map<String, Double> values = new HashMap<>();
        for (Feature feature : example) {
            values.put(feature.getName(), feature.getValue());
        }

        assertThat(values.get("num__yas")).isEqualTo(1.0);
        assertThat(values.get("cat__cinsiyet=K")).isEqualTo(1.0);
        assertThat(values.get("cat__sehir=İstanbul")).isEqualTo(1.0);
        assertThat(values).doesNotContainKey("cat__cinsiyet=E");
    }

    @Test
    void rejectsCategoryNotObservedInTrainingData() {
        FeatureEncoder encoder = new FeatureEncoder(FeatureEncoder.fit(List.of(
                new CreditRow(features(20, "E", "Ankara"), 0),
                new CreditRow(features(40, "K", "İstanbul"), 1)
        )));

        assertThatThrownBy(() -> encoder.encodePrediction(features(30, "E", "İzmir")))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("bilinmeyen kategori");
    }

    static CreditFeatures features(int age, String gender, String city) {
        return new CreditFeatures(
                age, gender, city, "Lisans", "Maaşlı", "Finans",
                50_000 + age * 100.0, 5, 8, 650 + age,
                100_000, 30, 30_000, 200_000, 36, 8_000,
                90_000, 0.25, 1, 5, 0.95, 0.20, 60, 3, 75
        );
    }
}

package com.riskora.ml;

import com.riskora.domain.CreditFeatures;
import com.riskora.domain.CreditRow;
import com.riskora.repository.TrainingDataRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.tribuo.Model;
import org.tribuo.classification.Label;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.json.JsonMapper;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class ModelTrainingServiceTest {
    @TempDir
    Path temporaryDirectory;

    @Test
    void createsExactStratifiedEightyTwentySplit() {
        List<CreditRow> rows = syntheticRows(100);

        ModelTrainingService.DatasetSplit split = ModelTrainingService.stratifiedSplit(rows);

        assertThat(split.training()).hasSize(80);
        assertThat(split.test()).hasSize(20);
        assertThat(split.test().stream().filter(row -> row.temerrut() == 1)).hasSize(10);
        assertThat(split.test().stream().filter(row -> row.temerrut() == 0)).hasSize(10);
    }

    @Test
    void trainedProtobufModelCanBeReloaded() throws Exception {
        TrainingDataRepository repository = mock(TrainingDataRepository.class);
        when(repository.findAll()).thenReturn(syntheticRows(120));
        ObjectMapper mapper = JsonMapper.builder().build();
        ModelArtifacts artifacts = new ModelArtifacts(temporaryDirectory.toString());
        ModelTrainingService service = new ModelTrainingService(repository, artifacts, mapper);

        TrainingMetrics metrics = service.train();

        assertThat(metrics.trainRows()).isEqualTo(96);
        assertThat(metrics.testRows()).isEqualTo(24);
        assertThat(metrics.confusionMatrix().stream().flatMap(List::stream).mapToInt(Integer::intValue).sum())
                .isEqualTo(24);
        assertThat(metrics.accuracy()).isBetween(0.0, 1.0);
        assertThat(metrics.rocAuc()).isBetween(0.0, 1.0);
        assertThat(artifacts.complete()).isTrue();

        Model<?> reloaded = Model.deserializeFromFile(artifacts.modelPath());
        assertThat(reloaded.validate(Label.class)).isTrue();
    }

    private static List<CreditRow> syntheticRows(int count) {
        List<CreditRow> rows = new ArrayList<>();
        for (int index = 0; index < count; index++) {
            int label = index % 2;
            int age = 20 + index % 40;
            CreditFeatures features = new CreditFeatures(
                    age,
                    label == 0 ? "K" : "E",
                    label == 0 ? "İstanbul" : "Ankara",
                    label == 0 ? "Lisans" : "Lise",
                    label == 0 ? "Maaşlı" : "Serbest",
                    label == 0 ? "Teknoloji" : "Hizmet",
                    label == 0 ? 80_000 + index : 25_000 + index,
                    label == 0 ? 10 : 2,
                    label == 0 ? 12 : 2,
                    label == 0 ? 780 : 430,
                    120_000,
                    label == 0 ? 20 : 90,
                    label == 0 ? 24_000 : 108_000,
                    label == 0 ? 150_000 : 450_000,
                    label == 0 ? 24 : 60,
                    label == 0 ? 7_000 : 15_000,
                    label == 0 ? 60_000 : 500_000,
                    label == 0 ? 0.15 : 1.30,
                    label == 0 ? 0 : 8,
                    label == 0 ? 0 : 90,
                    label == 0 ? 1.05 : 0.40,
                    label == 0 ? 0.12 : 0.85,
                    label == 0 ? 120 : 18,
                    label == 0 ? 5 : 2,
                    label == 0 ? 90 : 30
            );
            rows.add(new CreditRow(features, label));
        }
        return rows;
    }
}

package com.riskora.ml;

import com.riskora.domain.CreditRow;
import com.riskora.repository.TrainingDataRepository;
import org.springframework.stereotype.Service;
import org.tribuo.Example;
import org.tribuo.Model;
import org.tribuo.MutableDataset;
import org.tribuo.classification.Label;
import org.tribuo.classification.LabelFactory;
import org.tribuo.classification.dtree.CARTClassificationTrainer;
import org.tribuo.classification.ensemble.VotingCombiner;
import org.tribuo.classification.evaluation.LabelEvaluation;
import org.tribuo.classification.evaluation.LabelEvaluator;
import org.tribuo.common.tree.RandomForestTrainer;
import org.tribuo.datasource.ListDataSource;
import org.tribuo.provenance.SimpleDataSourceProvenance;
import tools.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.nio.file.Files;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Random;

/**
 * PostgreSQL'deki ham kredi verilerini çekip Tribuo Random Forest modelini eğiten,
 * test metriklerini hesaplayan ve çıktıları diske kaydeden eğitim servisi.
 */
@Service
public class ModelTrainingService {
    // Tekrarlanabilir sonuçlar için sabit rastgelelik tohumu (seed) kullanılır.
    static final long RANDOM_SEED = 42L;
    static final int TREE_COUNT = 100;
    static final int MAX_DEPTH = 12;

    private final TrainingDataRepository trainingDataRepository;
    private final ModelArtifacts artifacts;
    private final ObjectMapper objectMapper;

    public ModelTrainingService(
            TrainingDataRepository trainingDataRepository,
            ModelArtifacts artifacts,
            ObjectMapper objectMapper
    ) {
        this.trainingDataRepository = trainingDataRepository;
        this.artifacts = artifacts;
        this.objectMapper = objectMapper;
    }

    /**
     * Uçtan uca eğitim akışını çalıştırır:
     * 1) PostgreSQL'den veriyi okur,
     * 2) Sınıf dağılımını koruyarak %80 eğitim / %20 test olarak böler,
     * 3) Ön işlemeyi sadece eğitim kümesinde öğrenir (veri sızıntısını önlemek için),
     * 4) Dengeli örnek ağırlıklarıyla 100 ağaçlı Random Forest eğitir,
     * 5) Test kümesinde metrikleri hesaplayıp model + JSON dosyalarını diske yazar.
     */
    public TrainingMetrics train() throws IOException {
        // Test ortamları da dahil Türkçe locale'in Tribuo protobuf yansımasını bozmaması için.
        Locale.setDefault(Locale.ROOT);
        List<CreditRow> allRows = trainingDataRepository.findAll();
        if (allRows.isEmpty()) {
            throw new IllegalStateException("raw_kredi_verileri tablosunda eğitim verisi bulunamadı.");
        }

        DatasetSplit split = stratifiedSplit(allRows);
        // Ortalama ve standart sapma sadece eğitim kümesinden hesaplanır; test verisi sızdırılmaz.
        PreprocessingMetadata metadata = FeatureEncoder.fit(split.training());
        FeatureEncoder encoder = new FeatureEncoder(metadata);
        LabelFactory labelFactory = new LabelFactory();

        // Veri dengesiz olduğu için (%87 normal, %13 temerrüt) azınlık sınıfa daha yüksek ağırlık verilir.
        Map<Integer, Long> trainCounts = classCounts(split.training());
        int trainingSize = split.training().size();
        List<Example<Label>> trainingExamples = new ArrayList<>(trainingSize);
        for (CreditRow row : split.training()) {
            long classCount = trainCounts.getOrDefault(row.temerrut(), 1L);
            float balancedWeight = (float) trainingSize / (2.0f * classCount);
            trainingExamples.add(encoder.encodeTraining(row, balancedWeight));
        }
        List<Example<Label>> testExamples = split.test().stream()
                .map(encoder::encodeEvaluation)
                .toList();

        MutableDataset<Label> trainingDataset = new MutableDataset<>(new ListDataSource<>(
                trainingExamples,
                labelFactory,
                new SimpleDataSourceProvenance("PostgreSQL raw_kredi_verileri / eğitim", labelFactory)
        ));
        MutableDataset<Label> testDataset = new MutableDataset<>(new ListDataSource<>(
                testExamples,
                labelFactory,
                new SimpleDataSourceProvenance("PostgreSQL raw_kredi_verileri / test", labelFactory)
        ));

        // Her karar ağacı bölünmesinde özelliklerin karekökü kadar rastgele alt küme seçilir (Random Forest kuralı).
        int featureCount = trainingDataset.getFeatureMap().size();
        float featureFraction = (float) (Math.sqrt(featureCount) / featureCount);
        CARTClassificationTrainer treeTrainer = new CARTClassificationTrainer(
                MAX_DEPTH, featureFraction, RANDOM_SEED
        );
        RandomForestTrainer<Label> trainer = new RandomForestTrainer<>(
                treeTrainer, new VotingCombiner(), TREE_COUNT, RANDOM_SEED
        );
        Model<Label> model = trainer.train(trainingDataset);

        LabelEvaluation evaluation = new LabelEvaluator().evaluate(model, testDataset);
        Label negative = new Label("0");
        Label positive = new Label("1");
        List<List<Integer>> confusionMatrix = List.of(
                List.of(
                        toInt(evaluation.confusion(negative, negative)),
                        toInt(evaluation.confusion(positive, negative))
                ),
                List.of(
                        toInt(evaluation.confusion(negative, positive)),
                        toInt(evaluation.confusion(positive, positive))
                )
        );

        Map<String, Integer> distribution = new LinkedHashMap<>();
        classCounts(allRows).forEach((key, value) -> distribution.put(Integer.toString(key), Math.toIntExact(value)));
        TrainingMetrics metrics = new TrainingMetrics(
                "Tribuo RandomForestTrainer",
                "PostgreSQL / raw_kredi_verileri",
                allRows.size(),
                split.training().size(),
                split.test().size(),
                distribution,
                round(evaluation.accuracy()),
                round(evaluation.precision(positive)),
                round(evaluation.recall(positive)),
                round(evaluation.f1(positive)),
                round(evaluation.AUCROC(positive)),
                confusionMatrix,
                TREE_COUNT,
                MAX_DEPTH,
                RANDOM_SEED,
                OffsetDateTime.now(ZoneOffset.UTC).toString()
        );

        Files.createDirectories(artifacts.directory());
        model.serializeToFile(artifacts.modelPath());
        objectMapper.writerWithDefaultPrettyPrinter().writeValue(artifacts.preprocessingPath().toFile(), metadata);
        objectMapper.writerWithDefaultPrettyPrinter().writeValue(artifacts.metricsPath().toFile(), metrics);
        return metrics;
    }

    /** Veriyi her sınıftan aynı oranda (%80 eğitim, %20 test) olacak şekilde böler (Stratified Split). */
    static DatasetSplit stratifiedSplit(List<CreditRow> rows) {
        Map<Integer, List<CreditRow>> byClass = new LinkedHashMap<>();
        rows.forEach(row -> byClass.computeIfAbsent(row.temerrut(), ignored -> new ArrayList<>()).add(row));
        int targetTestSize = (int) Math.round(rows.size() * 0.20);
        List<CreditRow> training = new ArrayList<>();
        List<CreditRow> test = new ArrayList<>();
        int assignedTest = 0;
        int classIndex = 0;
        for (Map.Entry<Integer, List<CreditRow>> entry : byClass.entrySet()) {
            List<CreditRow> classRows = new ArrayList<>(entry.getValue());
            Collections.shuffle(classRows, new Random(RANDOM_SEED + entry.getKey()));
            classIndex++;
            int testCount = classIndex == byClass.size()
                    ? targetTestSize - assignedTest
                    : (int) Math.round(classRows.size() * 0.20);
            assignedTest += testCount;
            test.addAll(classRows.subList(0, testCount));
            training.addAll(classRows.subList(testCount, classRows.size()));
        }
        Collections.shuffle(training, new Random(RANDOM_SEED));
        Collections.shuffle(test, new Random(RANDOM_SEED));
        return new DatasetSplit(List.copyOf(training), List.copyOf(test));
    }

    private static Map<Integer, Long> classCounts(List<CreditRow> rows) {
        Map<Integer, Long> counts = new LinkedHashMap<>();
        rows.forEach(row -> counts.merge(row.temerrut(), 1L, Long::sum));
        return counts;
    }

    private static int toInt(double value) {
        return (int) Math.round(value);
    }

    private static double round(double value) {
        return Math.round(value * 10_000.0) / 10_000.0;
    }

    record DatasetSplit(List<CreditRow> training, List<CreditRow> test) {
    }
}

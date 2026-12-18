package com.riskora.ml;

import com.riskora.domain.CreditFeatures;
import jakarta.annotation.PostConstruct;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;
import org.tribuo.Model;
import org.tribuo.Prediction;
import org.tribuo.classification.Label;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.util.Map;
import java.util.Locale;

/**
 * API ayağa kalkarken eğitilmiş protobuf modelini ve ön işleme ayarlarını belleğe yükler,
 * gelen yeni başvurular için anlık temerrüt sınıfı ve olasılığı hesaplar.
 */
@Component
@Profile("!trainer")
public class ModelRuntime {
    private final ModelArtifacts artifacts;
    private final ObjectMapper objectMapper;

    private Model<Label> model;
    private FeatureEncoder encoder;
    private Map<String, Object> metrics;

    public ModelRuntime(ModelArtifacts artifacts, ObjectMapper objectMapper) {
        this.artifacts = artifacts;
        this.objectMapper = objectMapper;
    }

    /** Uygulama başlangıcında diskten model, ön işleme ve metrik dosyalarını belleğe alır. */
    @PostConstruct
    public void load() throws IOException {
        Locale.setDefault(Locale.ROOT);
        if (!artifacts.complete()) {
            throw new IllegalStateException(
                    "Model dosyaları bulunamadı: " + artifacts.directory()
                            + ". Önce trainer profilini çalıştırın."
            );
        }
        Model<?> loaded = Model.deserializeFromFile(artifacts.modelPath());
        if (!loaded.validate(Label.class)) {
            throw new IllegalStateException("Model sınıflandırma etiketiyle uyumlu değil.");
        }
        model = loaded.castModel(Label.class);
        PreprocessingMetadata metadata = objectMapper.readValue(
                artifacts.preprocessingPath().toFile(), PreprocessingMetadata.class
        );
        encoder = new FeatureEncoder(metadata);
        metrics = objectMapper.readValue(
                artifacts.metricsPath().toFile(), new TypeReference<Map<String, Object>>() { }
        );
    }

    /** Tek bir müşteri başvurusunu kodlayıp Random Forest modelinden sınıf (0/1) ve olasılık alır. */
    public ModelPrediction predict(CreditFeatures features) {
        Prediction<Label> prediction = model.predict(encoder.encodePrediction(features));
        Label positiveScore = prediction.getOutputScores().get("1");
        double probability = positiveScore == null
                ? ("1".equals(prediction.getOutput().getLabel()) ? 1.0 : 0.0)
                : positiveScore.getScore();
        int predictedClass = "1".equals(prediction.getOutput().getLabel()) ? 1 : 0;
        return new ModelPrediction(predictedClass, probability);
    }

    public Map<String, Object> metrics() {
        return metrics;
    }

    public int featureCount() {
        return model.getFeatureIDMap().size();
    }

    public record ModelPrediction(int predictedClass, double defaultProbability) {
    }
}

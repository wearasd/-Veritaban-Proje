package com.riskora.ml;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

/**
 * Uygulama {@code trainer} profiliyle başlatıldığında çalışan tek seferlik görev.
 * Model dosyaları zaten varsa eğitimi atlar; yoksa veya {@code FORCE_RETRAIN=true} ise
 * PostgreSQL'den veriyi çekip modeli eğitir ve ardından uygulamayı temizce kapatır.
 */
@Component
@Profile("trainer")
public class ModelTrainingRunner implements ApplicationRunner {
    private static final Logger LOGGER = LoggerFactory.getLogger(ModelTrainingRunner.class);

    private final ModelTrainingService trainingService;
    private final ModelArtifacts artifacts;
    private final ConfigurableApplicationContext context;
    private final boolean forceRetrain;

    public ModelTrainingRunner(
            ModelTrainingService trainingService,
            ModelArtifacts artifacts,
            ConfigurableApplicationContext context,
            @Value("${riskora.force-retrain:false}") boolean forceRetrain
    ) {
        this.trainingService = trainingService;
        this.artifacts = artifacts;
        this.context = context;
        this.forceRetrain = forceRetrain;
    }

    @Override
    public void run(ApplicationArguments args) throws Exception {
        try {
            if (artifacts.complete() && !forceRetrain) {
                LOGGER.info("Model dosyaları mevcut; eğitim atlandı. Yeniden eğitim için FORCE_RETRAIN=true kullanın.");
            } else {
                LOGGER.info("PostgreSQL verisiyle Java Random Forest eğitimi başlıyor.");
                TrainingMetrics metrics = trainingService.train();
                LOGGER.info("Eğitim tamamlandı: accuracy={}, recall={}, rocAuc={}",
                        metrics.accuracy(), metrics.recall(), metrics.rocAuc());
            }
        } finally {
            context.close();
        }
    }
}

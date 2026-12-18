package com.riskora.service;

import com.riskora.api.HistoryItem;
import com.riskora.api.HistoryResponse;
import com.riskora.api.KrediBasvuruRequest;
import com.riskora.api.PredictionResponse;
import com.riskora.ml.ModelRuntime;
import com.riskora.repository.PredictionRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Profile;
import org.springframework.dao.DataAccessException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.ObjectMapper;

import java.util.List;

/**
 * Kredi riski tahmin iş akışını yöneten servis katmanı.
 * Modelden tahmini alır, tam girdi JSON'u ile birlikte PostgreSQL'e kaydeder;
 * veritabanı kaydı başarısız olursa işlemi geri alıp 503 hatası üretir.
 */
@Service
@Profile("!trainer")
public class PredictionService {
    private static final Logger LOGGER = LoggerFactory.getLogger(PredictionService.class);

    private final ModelRuntime modelRuntime;
    private final PredictionRepository predictionRepository;
    private final ObjectMapper objectMapper;

    public PredictionService(
            ModelRuntime modelRuntime,
            PredictionRepository predictionRepository,
            ObjectMapper objectMapper
    ) {
        this.modelRuntime = modelRuntime;
        this.predictionRepository = predictionRepository;
        this.objectMapper = objectMapper;
    }

    @Transactional
    public PredictionResponse predict(KrediBasvuruRequest request) {
        ModelRuntime.ModelPrediction prediction = modelRuntime.predict(request.toFeatures());
        try {
            String inputJson = objectMapper.writeValueAsString(request);
            PredictionRepository.SavedPrediction saved = predictionRepository.save(
                    request,
                    prediction.predictedClass(),
                    prediction.defaultProbability(),
                    inputJson
            );
            String decision = prediction.predictedClass() == 1
                    ? "RED - YÜKSEK TEMERRÜT RİSKİ"
                    : "ONAY - DÜŞÜK RİSK";
            return new PredictionResponse(
                    "BASARILI",
                    saved.id(),
                    request.musteriId(),
                    decision,
                    prediction.predictedClass(),
                    roundPercent(prediction.defaultProbability() * 100.0),
                    "Kaydedildi",
                    saved.createdAt()
            );
        } catch (DataAccessException exception) {
            LOGGER.error("Tahmin kaydı PostgreSQL'e yazılamadı.", exception);
            throw new ServiceUnavailableException(
                    "Tahmin üretildi ancak veritabanına kaydedilemedi. İşlem tamamlanmadı.", exception
            );
        } catch (JacksonException exception) {
            throw new IllegalStateException("Tahmin girdisi JSON biçimine dönüştürülemedi.", exception);
        }
    }

    public HistoryResponse history(int limit) {
        try {
            List<HistoryItem> items = predictionRepository.findLatest(limit);
            return new HistoryResponse(items, items.size());
        } catch (DataAccessException exception) {
            LOGGER.error("Tahmin geçmişi PostgreSQL'den okunamadı.", exception);
            throw new ServiceUnavailableException(
                    "Tahmin geçmişi için veritabanına ulaşılamadı.", exception
            );
        }
    }

    private static double roundPercent(double value) {
        return Math.round(value * 100.0) / 100.0;
    }
}

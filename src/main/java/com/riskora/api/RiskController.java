package com.riskora.api;

import com.riskora.ml.CreditFeatureSchema;
import com.riskora.ml.ModelRuntime;
import com.riskora.service.PredictionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import org.springframework.context.annotation.Profile;
import org.springframework.dao.DataAccessException;
import org.springframework.http.ResponseEntity;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Web arayüzü ve Swagger üzerinden gelen kredi riski tahmin, geçmiş,
 * model bilgisi ve sistem sağlığı isteklerini karşılayan REST denetleyicisi.
 * Sadece API modunda aktiftir; tek seferlik trainer profilinde yüklenmez.
 */
@RestController
@Validated
@Profile("!trainer")
@Tag(name = "Kredi Risk Sistemi")
public class RiskController {
    private final PredictionService predictionService;
    private final ModelRuntime modelRuntime;
    private final JdbcTemplate jdbcTemplate;

    public RiskController(
            PredictionService predictionService,
            ModelRuntime modelRuntime,
            JdbcTemplate jdbcTemplate
    ) {
        this.predictionService = predictionService;
        this.modelRuntime = modelRuntime;
        this.jdbcTemplate = jdbcTemplate;
    }

    /** Başvuru verisini doğrulayıp modelden tahmin alır ve sonucu PostgreSQL'e kaydeder. */
    @PostMapping("/api/predict")
    @Operation(summary = "Kredi temerrüt riski tahmini üretir ve PostgreSQL'e kaydeder")
    public PredictionResponse predict(@Valid @RequestBody KrediBasvuruRequest request) {
        return predictionService.predict(request);
    }

    /** Son yapılan tahmin kayıtlarını en yeniden eskiye doğru listeler (en fazla 50 kayıt). */
    @GetMapping("/api/history")
    @Operation(summary = "Son tahmin kayıtlarını PostgreSQL'den getirir")
    public HistoryResponse history(
            @RequestParam(defaultValue = "8") @Min(1) @Max(50) int limit
    ) {
        return predictionService.history(limit);
    }

    /** Ön yüzdeki seçim kutuları için geçerli kategorik değer listelerini döner. */
    @GetMapping("/api/form-options")
    @Operation(summary = "Formdaki kategorik alanların geçerli seçeneklerini döndürür")
    public Map<String, ?> formOptions() {
        return CreditFeatureSchema.FORM_OPTIONS;
    }

    /** Yüklü Random Forest modelinin algoritmasını, özellik sayısını ve eğitim metriklerini döner. */
    @GetMapping("/api/model-info")
    @Operation(summary = "Eğitilmiş modelin algoritma ve performans metriklerini döndürür")
    public Map<String, Object> modelInfo() {
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("algoritma", "Tribuo RandomForestTrainer");
        result.put("ozellik_sayisi", modelRuntime.featureCount());
        result.put("metrikler", modelRuntime.metrics());
        return result;
    }

    /** API, bellek içi ML modeli ve PostgreSQL bağlantısının hazır olup olmadığını kontrol eder. */
    @GetMapping("/api/health")
    @Operation(summary = "API, model ve veritabanı bağlantı durumunu kontrol eder")
    public ResponseEntity<Map<String, Object>> health() {
        boolean databaseConnected;
        try {
            // Veritabanı bağlantısını hafif bir sorgu ile doğrular.
            jdbcTemplate.queryForObject("SELECT 1", Integer.class);
            databaseConnected = true;
        } catch (DataAccessException exception) {
            databaseConnected = false;
        }
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("status", databaseConnected ? "online" : "kısmi");
        result.put("api", "çalışıyor");
        result.put("model", "yüklendi");
        result.put("veritabani", databaseConnected ? "bağlı" : "bağlantı_yok");
        result.put("ozellik_sayisi", modelRuntime.featureCount());
        return ResponseEntity.ok(result);
    }
}

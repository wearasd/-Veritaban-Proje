package com.riskora.service;

import com.riskora.api.KrediBasvuruRequest;
import com.riskora.api.PredictionResponse;
import com.riskora.ml.ModelRuntime;
import com.riskora.repository.PredictionRepository;
import org.junit.jupiter.api.Test;
import tools.jackson.databind.ObjectMapper;

import java.time.OffsetDateTime;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyDouble;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

public class PredictionServiceTest {
    @Test
    void mapsLowRiskToApprovalAndPersistsIt() throws Exception {
        ModelRuntime runtime = mock(ModelRuntime.class);
        PredictionRepository repository = mock(PredictionRepository.class);
        ObjectMapper mapper = mock(ObjectMapper.class);
        KrediBasvuruRequest request = validRequest("MUST-001");
        when(runtime.predict(any())).thenReturn(new ModelRuntime.ModelPrediction(0, 0.12345));
        when(mapper.writeValueAsString(request)).thenReturn("{}");
        when(repository.save(any(), anyInt(), anyDouble(), anyString()))
                .thenReturn(new PredictionRepository.SavedPrediction(11L, OffsetDateTime.parse("2026-11-08T12:00:00Z")));

        PredictionResponse response = new PredictionService(runtime, repository, mapper).predict(request);

        assertThat(response.karar()).isEqualTo("ONAY - DÜŞÜK RİSK");
        assertThat(response.temerrutTahmini()).isZero();
        assertThat(response.temerrutOlasiligiYuzde()).isEqualTo(12.35);
        assertThat(response.tahminId()).isEqualTo(11L);
    }

    @Test
    void mapsHighRiskToRejection() throws Exception {
        ModelRuntime runtime = mock(ModelRuntime.class);
        PredictionRepository repository = mock(PredictionRepository.class);
        ObjectMapper mapper = mock(ObjectMapper.class);
        KrediBasvuruRequest request = validRequest("MUST-001");
        when(runtime.predict(any())).thenReturn(new ModelRuntime.ModelPrediction(1, 0.87654));
        when(mapper.writeValueAsString(request)).thenReturn("{}");
        when(repository.save(any(), anyInt(), anyDouble(), anyString()))
                .thenReturn(new PredictionRepository.SavedPrediction(12L, OffsetDateTime.parse("2026-11-08T12:00:00Z")));

        PredictionResponse response = new PredictionService(runtime, repository, mapper).predict(request);

        assertThat(response.karar()).isEqualTo("RED - YÜKSEK TEMERRÜT RİSKİ");
        assertThat(response.temerrutTahmini()).isEqualTo(1);
        assertThat(response.temerrutOlasiligiYuzde()).isEqualTo(87.65);
    }

    public static KrediBasvuruRequest validRequest(String customerId) {
        return new KrediBasvuruRequest(
                customerId, 35, "E", "İstanbul", "Lisans", "Maaşlı", "Finans",
                65_000.0, 8.0, 10.0, 740, 120_000.0, 22.0, 26_400.0,
                220_000.0, 36, 8_200.0, 95_000.0, 0.24, 0, 0,
                1.05, 0.16, 96, 4, 82
        );
    }
}

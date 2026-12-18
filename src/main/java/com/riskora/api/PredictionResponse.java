package com.riskora.api;

import java.time.OffsetDateTime;

public record PredictionResponse(
        String islemKodu,
        long tahminId,
        String musteriId,
        String karar,
        int temerrutTahmini,
        double temerrutOlasiligiYuzde,
        String veritabaniKaydi,
        OffsetDateTime olusturmaZamani
) {
}

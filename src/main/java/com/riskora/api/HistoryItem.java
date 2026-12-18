package com.riskora.api;

import java.time.OffsetDateTime;

public record HistoryItem(
        long tahminId,
        String musteriId,
        int krediSkoru,
        double krediTutariTl,
        int tahminEdilenTemerrut,
        double temerrutOlasiligiYuzde,
        OffsetDateTime olusturmaZamani
) {
}

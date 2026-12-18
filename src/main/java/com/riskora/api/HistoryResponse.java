package com.riskora.api;

import java.util.List;

public record HistoryResponse(List<HistoryItem> kayitlar, int adet) {
}

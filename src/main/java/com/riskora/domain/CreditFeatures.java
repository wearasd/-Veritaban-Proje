package com.riskora.domain;

public record CreditFeatures(
        int yas,
        String cinsiyet,
        String sehir,
        String egitimDurumu,
        String calismaDurumu,
        String sektor,
        double aylikGelirTl,
        double calismaSuresiYil,
        double krediGecmisiYil,
        int krediSkoru,
        double krediKartiLimitiTl,
        double krediKartiKullanimOrani,
        double krediKartiBorcuTl,
        double krediTutariTl,
        int krediVadesiAy,
        double aylikKrediOdemesiTl,
        double toplamBorcTl,
        double borcGelirOrani,
        int gecOdemeSayisi12Ay,
        int maksimumGecikmeGunu,
        double son12AyOdemeOrani,
        double aylikBorcOdemeOrani,
        int bankaMusterilikSuresiAy,
        int aktifUrunSayisi,
        int dijitalBankacilikKullanimSkoru
) {
}

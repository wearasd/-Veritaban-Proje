package com.riskora.api;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.riskora.domain.CreditFeatures;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * Ön yüzden veya Swagger'dan gelen kredi başvuru JSON isteği.
 * Alanlar snake_case olarak alınır ve Bean Validation kurallarıyla doğrulanır.
 */
public record KrediBasvuruRequest(
        @JsonProperty("musteri_id") @NotBlank @Size(min = 3, max = 40) String musteriId,
        @JsonProperty("yas") @NotNull @Min(18) @Max(100) Integer yas,
        @JsonProperty("cinsiyet") @NotBlank @Size(max = 20) String cinsiyet,
        @JsonProperty("sehir") @NotBlank @Size(min = 2, max = 80) String sehir,
        @JsonProperty("egitim_durumu") @NotBlank @Size(min = 2, max = 60) String egitimDurumu,
        @JsonProperty("calisma_durumu") @NotBlank @Size(min = 2, max = 60) String calismaDurumu,
        @JsonProperty("sektor") @NotBlank @Size(min = 2, max = 80) String sektor,
        @JsonProperty("aylik_gelir_tl") @NotNull @DecimalMin("0") Double aylikGelirTl,
        @JsonProperty("calisma_suresi_yil") @NotNull @DecimalMin("0") Double calismaSuresiYil,
        @JsonProperty("kredi_gecmisi_yil") @NotNull @DecimalMin("0") Double krediGecmisiYil,
        @JsonProperty("kredi_skoru") @NotNull @Min(300) @Max(900) Integer krediSkoru,
        @JsonProperty("kredi_karti_limiti_tl") @NotNull @DecimalMin("0") Double krediKartiLimitiTl,
        @JsonProperty("kredi_karti_kullanim_orani") @NotNull @DecimalMin("0") Double krediKartiKullanimOrani,
        @JsonProperty("kredi_karti_borcu_tl") @NotNull @DecimalMin("0") Double krediKartiBorcuTl,
        @JsonProperty("kredi_tutari_tl") @NotNull @DecimalMin("0") Double krediTutariTl,
        @JsonProperty("kredi_vadesi_ay") @NotNull @Min(0) @Max(360) Integer krediVadesiAy,
        @JsonProperty("aylik_kredi_odemesi_tl") @NotNull @DecimalMin("0") Double aylikKrediOdemesiTl,
        @JsonProperty("toplam_borc_tl") @NotNull @DecimalMin("0") Double toplamBorcTl,
        @JsonProperty("borc_gelir_orani") @NotNull @DecimalMin("0") Double borcGelirOrani,
        @JsonProperty("gec_odeme_sayisi_12_ay") @NotNull @Min(0) @Max(12) Integer gecOdemeSayisi12Ay,
        @JsonProperty("maksimum_gecikme_gunu") @NotNull @Min(0) Integer maksimumGecikmeGunu,
        @JsonProperty("son_12_ay_odeme_orani") @NotNull @DecimalMin("0") Double son12AyOdemeOrani,
        @JsonProperty("aylik_borc_odeme_orani") @NotNull @DecimalMin("0") Double aylikBorcOdemeOrani,
        @JsonProperty("banka_musterilik_suresi_ay") @NotNull @Min(0) Integer bankaMusterilikSuresiAy,
        @JsonProperty("aktif_urun_sayisi") @NotNull @Min(0) Integer aktifUrunSayisi,
        @JsonProperty("dijital_bankacilik_kullanim_skoru") @NotNull @Min(0) @Max(100) Integer dijitalBankacilikKullanimSkoru
) {
    public CreditFeatures toFeatures() {
        return new CreditFeatures(
                yas, cinsiyet, sehir, egitimDurumu, calismaDurumu, sektor,
                aylikGelirTl, calismaSuresiYil, krediGecmisiYil, krediSkoru,
                krediKartiLimitiTl, krediKartiKullanimOrani, krediKartiBorcuTl,
                krediTutariTl, krediVadesiAy, aylikKrediOdemesiTl, toplamBorcTl,
                borcGelirOrani, gecOdemeSayisi12Ay, maksimumGecikmeGunu,
                son12AyOdemeOrani, aylikBorcOdemeOrani, bankaMusterilikSuresiAy,
                aktifUrunSayisi, dijitalBankacilikKullanimSkoru
        );
    }
}

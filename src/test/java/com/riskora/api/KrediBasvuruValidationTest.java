package com.riskora.api;

import jakarta.validation.Validation;
import jakarta.validation.Validator;
import org.junit.jupiter.api.Test;
import tools.jackson.databind.json.JsonMapper;

import static com.riskora.service.PredictionServiceTest.validRequest;
import static org.assertj.core.api.Assertions.assertThat;

class KrediBasvuruValidationTest {
    private final Validator validator = Validation.buildDefaultValidatorFactory().getValidator();

    @Test
    void acceptsValidRequest() {
        assertThat(validator.validate(validRequest("MUST-001"))).isEmpty();
    }

    @Test
    void rejectsCustomerIdShorterThanThreeCharacters() {
        assertThat(validator.validate(validRequest("X")))
                .anyMatch(violation -> violation.getPropertyPath().toString().equals("musteriId"));
    }

    @Test
    void readsExactFrontendSnakeCaseContract() throws Exception {
        String json = """
                {"musteri_id":"MUST-001","yas":38,"cinsiyet":"K","sehir":"İstanbul",
                "egitim_durumu":"Lisans","calisma_durumu":"Maaşlı","sektor":"Teknoloji",
                "aylik_gelir_tl":85000,"calisma_suresi_yil":12,"kredi_gecmisi_yil":14,
                "kredi_skoru":790,"kredi_karti_limiti_tl":160000,"kredi_karti_kullanim_orani":18,
                "kredi_karti_borcu_tl":28800,"kredi_tutari_tl":180000,"kredi_vadesi_ay":24,
                "aylik_kredi_odemesi_tl":9500,"toplam_borc_tl":72000,"borc_gelir_orani":0.12,
                "gec_odeme_sayisi_12_ay":0,"maksimum_gecikme_gunu":0,"son_12_ay_odeme_orani":1.08,
                "aylik_borc_odeme_orani":0.15,"banka_musterilik_suresi_ay":150,
                "aktif_urun_sayisi":5,"dijital_bankacilik_kullanim_skoru":92}
                """;

        KrediBasvuruRequest request = JsonMapper.builder().build().readValue(json, KrediBasvuruRequest.class);

        assertThat(request.musteriId()).isEqualTo("MUST-001");
        assertThat(request.gecOdemeSayisi12Ay()).isZero();
        assertThat(request.son12AyOdemeOrani()).isEqualTo(1.08);
    }
}

package com.riskora.ml;

import com.riskora.domain.CreditFeatures;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;

/**
 * Modelin eğitim ve tahmin sırasında kullandığı 25 özelliğin (20 sayısal, 5 kategorik)
 * merkezi şeması ve ön yüz seçim kutularının geçerli değer listesi.
 */
public final class CreditFeatureSchema {
    private CreditFeatureSchema() {
    }

    public static final Map<String, Function<CreditFeatures, Double>> NUMERIC_FIELDS;
    public static final Map<String, Function<CreditFeatures, String>> CATEGORICAL_FIELDS;
    public static final Map<String, List<String>> FORM_OPTIONS;

    static {
        Map<String, Function<CreditFeatures, Double>> numeric = new LinkedHashMap<>();
        numeric.put("yas", value -> (double) value.yas());
        numeric.put("aylik_gelir_tl", CreditFeatures::aylikGelirTl);
        numeric.put("calisma_suresi_yil", CreditFeatures::calismaSuresiYil);
        numeric.put("kredi_gecmisi_yil", CreditFeatures::krediGecmisiYil);
        numeric.put("kredi_skoru", value -> (double) value.krediSkoru());
        numeric.put("kredi_karti_limiti_tl", CreditFeatures::krediKartiLimitiTl);
        numeric.put("kredi_karti_kullanim_orani", CreditFeatures::krediKartiKullanimOrani);
        numeric.put("kredi_karti_borcu_tl", CreditFeatures::krediKartiBorcuTl);
        numeric.put("kredi_tutari_tl", CreditFeatures::krediTutariTl);
        numeric.put("kredi_vadesi_ay", value -> (double) value.krediVadesiAy());
        numeric.put("aylik_kredi_odemesi_tl", CreditFeatures::aylikKrediOdemesiTl);
        numeric.put("toplam_borc_tl", CreditFeatures::toplamBorcTl);
        numeric.put("borc_gelir_orani", CreditFeatures::borcGelirOrani);
        numeric.put("gec_odeme_sayisi_12_ay", value -> (double) value.gecOdemeSayisi12Ay());
        numeric.put("maksimum_gecikme_gunu", value -> (double) value.maksimumGecikmeGunu());
        numeric.put("son_12_ay_odeme_orani", CreditFeatures::son12AyOdemeOrani);
        numeric.put("aylik_borc_odeme_orani", CreditFeatures::aylikBorcOdemeOrani);
        numeric.put("banka_musterilik_suresi_ay", value -> (double) value.bankaMusterilikSuresiAy());
        numeric.put("aktif_urun_sayisi", value -> (double) value.aktifUrunSayisi());
        numeric.put("dijital_bankacilik_kullanim_skoru", value -> (double) value.dijitalBankacilikKullanimSkoru());
        NUMERIC_FIELDS = Map.copyOf(numeric);

        Map<String, Function<CreditFeatures, String>> categorical = new LinkedHashMap<>();
        categorical.put("cinsiyet", CreditFeatures::cinsiyet);
        categorical.put("sehir", CreditFeatures::sehir);
        categorical.put("egitim_durumu", CreditFeatures::egitimDurumu);
        categorical.put("calisma_durumu", CreditFeatures::calismaDurumu);
        categorical.put("sektor", CreditFeatures::sektor);
        CATEGORICAL_FIELDS = Map.copyOf(categorical);

        Map<String, List<String>> options = new LinkedHashMap<>();
        options.put("cinsiyet", List.of("E", "K"));
        options.put("egitim_durumu", List.of("İlköğretim", "Lise", "Önlisans", "Lisans", "Lisansüstü"));
        options.put("calisma_durumu", List.of("Maaşlı", "Serbest", "Ticari", "Emekli", "Pasif_Gelir"));
        options.put("sektor", List.of("Eğitim", "Finans", "Hizmet", "Kamu", "Özel_Sektör", "Sağlık", "Tarım", "Teknoloji", "Ticaret", "Üretim"));
        options.put("sehir", List.of(
                "Adana", "Ankara", "Antalya", "Aydın", "Balıkesir", "Bursa", "Çanakkale",
                "Denizli", "Diyarbakır", "Erzurum", "Eskişehir", "Gaziantep", "Hatay",
                "İstanbul", "İzmir", "Kahramanmaraş", "Kayseri", "Kocaeli", "Konya",
                "Malatya", "Manisa", "Mardin", "Mersin", "Muğla", "Ordu", "Sakarya",
                "Samsun", "Şanlıurfa", "Trabzon", "Van"
        ));
        FORM_OPTIONS = Map.copyOf(options);
    }
}

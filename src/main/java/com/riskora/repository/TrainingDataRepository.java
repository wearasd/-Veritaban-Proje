package com.riskora.repository;

import com.riskora.domain.CreditFeatures;
import com.riskora.domain.CreditRow;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Eğitim verisini CSV yerine doğrudan PostgreSQL'deki {@code raw_kredi_verileri}
 * tablosundan JDBC sorgusuyla çeken veri erişim sınıfı.
 */
@Repository
public class TrainingDataRepository {
    private static final String TRAINING_QUERY = """
            SELECT yas, cinsiyet, sehir, egitim_durumu, calisma_durumu, sektor,
                   aylik_gelir_tl, calisma_suresi_yil, kredi_gecmisi_yil, kredi_skoru,
                   kredi_karti_limiti_tl, kredi_karti_kullanim_orani, kredi_karti_borcu_tl,
                   kredi_tutari_tl, kredi_vadesi_ay, aylik_kredi_odemesi_tl, toplam_borc_tl,
                   borc_gelir_orani, gec_odeme_sayisi_12_ay, maksimum_gecikme_gunu,
                   son_12_ay_odeme_orani, aylik_borc_odeme_orani,
                   banka_musterilik_suresi_ay, aktif_urun_sayisi,
                   dijital_bankacilik_kullanim_skoru, temerrut
            FROM raw_kredi_verileri
            ORDER BY musteri_id
            """;

    private final JdbcTemplate jdbcTemplate;

    public TrainingDataRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public List<CreditRow> findAll() {
        return jdbcTemplate.query(TRAINING_QUERY, (resultSet, rowNum) -> new CreditRow(
                new CreditFeatures(
                        resultSet.getInt("yas"),
                        resultSet.getString("cinsiyet"),
                        resultSet.getString("sehir"),
                        resultSet.getString("egitim_durumu"),
                        resultSet.getString("calisma_durumu"),
                        resultSet.getString("sektor"),
                        resultSet.getDouble("aylik_gelir_tl"),
                        resultSet.getDouble("calisma_suresi_yil"),
                        resultSet.getDouble("kredi_gecmisi_yil"),
                        resultSet.getInt("kredi_skoru"),
                        resultSet.getDouble("kredi_karti_limiti_tl"),
                        resultSet.getDouble("kredi_karti_kullanim_orani"),
                        resultSet.getDouble("kredi_karti_borcu_tl"),
                        resultSet.getDouble("kredi_tutari_tl"),
                        resultSet.getInt("kredi_vadesi_ay"),
                        resultSet.getDouble("aylik_kredi_odemesi_tl"),
                        resultSet.getDouble("toplam_borc_tl"),
                        resultSet.getDouble("borc_gelir_orani"),
                        resultSet.getInt("gec_odeme_sayisi_12_ay"),
                        resultSet.getInt("maksimum_gecikme_gunu"),
                        resultSet.getDouble("son_12_ay_odeme_orani"),
                        resultSet.getDouble("aylik_borc_odeme_orani"),
                        resultSet.getInt("banka_musterilik_suresi_ay"),
                        resultSet.getInt("aktif_urun_sayisi"),
                        resultSet.getInt("dijital_bankacilik_kullanim_skoru")
                ),
                resultSet.getInt("temerrut")
        ));
    }
}

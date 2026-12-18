package com.riskora.repository;

import com.riskora.api.HistoryItem;
import com.riskora.api.KrediBasvuruRequest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.sql.Timestamp;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.List;

/**
 * Model tarafından üretilen tahminleri ve başvuru özetini PostgreSQL'deki
 * {@code tahmin_kayitlari} tablosuna kaydeden ve geçmiş kayıtları okuyan veri erişim katmanı.
 */
@Repository
public class PredictionRepository {
    private static final String INSERT_SQL = """
            INSERT INTO tahmin_kayitlari (
                musteri_id, yas, aylik_gelir_tl, kredi_skoru, kredi_tutari_tl,
                toplam_borc_tl, borc_gelir_orani, gec_odeme_sayisi_12_ay,
                tahmin_edilen_temerrut, temerrut_olasiligi, girdi_verisi
            ) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, CAST(? AS jsonb))
            RETURNING tahmin_id, tahmin_zamani
            """;

    private static final String HISTORY_SQL = """
            SELECT tahmin_id, musteri_id, kredi_skoru, kredi_tutari_tl,
                   tahmin_edilen_temerrut, temerrut_olasiligi, tahmin_zamani
            FROM tahmin_kayitlari
            ORDER BY tahmin_zamani DESC
            LIMIT ?
            """;

    private final JdbcTemplate jdbcTemplate;

    public PredictionRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    /** Tahmin sonucunu ve tam girdi JSON'unu veritabanına yazar; oluşan ID ve zamanı döner. */
    public SavedPrediction save(
            KrediBasvuruRequest request,
            int predictedClass,
            double probability,
            String inputJson
    ) {
        return jdbcTemplate.queryForObject(
                INSERT_SQL,
                (resultSet, rowNum) -> new SavedPrediction(
                        resultSet.getLong("tahmin_id"),
                        toOffsetDateTime(resultSet.getTimestamp("tahmin_zamani"))
                ),
                request.musteriId(),
                request.yas(),
                request.aylikGelirTl(),
                request.krediSkoru(),
                request.krediTutariTl(),
                request.toplamBorcTl(),
                request.borcGelirOrani(),
                request.gecOdemeSayisi12Ay(),
                predictedClass,
                probability,
                inputJson
        );
    }

    /** En son yapılan tahmin kayıtlarını özet olarak listeler. */
    public List<HistoryItem> findLatest(int limit) {
        return jdbcTemplate.query(
                HISTORY_SQL,
                (resultSet, rowNum) -> new HistoryItem(
                        resultSet.getLong("tahmin_id"),
                        resultSet.getString("musteri_id"),
                        resultSet.getInt("kredi_skoru"),
                        resultSet.getDouble("kredi_tutari_tl"),
                        resultSet.getInt("tahmin_edilen_temerrut"),
                        // Veritabanında 0-1 arasında tutulan olasılığı yüzde (0-100) biçimine çevirir.
                        roundPercent(resultSet.getDouble("temerrut_olasiligi") * 100.0),
                        toOffsetDateTime(resultSet.getTimestamp("tahmin_zamani"))
                ),
                limit
        );
    }

    private static OffsetDateTime toOffsetDateTime(Timestamp timestamp) {
        return timestamp.toInstant().atOffset(ZoneOffset.UTC);
    }

    private static double roundPercent(double value) {
        return Math.round(value * 100.0) / 100.0;
    }

    public record SavedPrediction(long id, OffsetDateTime createdAt) {
    }
}

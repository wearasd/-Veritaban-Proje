-- 1. Kaynak eğitim verisi tablosu: Docker ilk açılışında CSV bu tabloya aktarılır.
CREATE TABLE IF NOT EXISTS raw_kredi_verileri (
    musteri_id VARCHAR(32) PRIMARY KEY,
    musteri_adi VARCHAR(80) NOT NULL,
    yas SMALLINT NOT NULL,
    cinsiyet VARCHAR(10) NOT NULL,
    sehir VARCHAR(80) NOT NULL,
    egitim_durumu VARCHAR(40) NOT NULL,
    calisma_durumu VARCHAR(40) NOT NULL,
    sektor VARCHAR(60) NOT NULL,
    aylik_gelir_tl NUMERIC(14, 2) NOT NULL,
    calisma_suresi_yil NUMERIC(6, 2) NOT NULL,
    kredi_gecmisi_yil NUMERIC(6, 2) NOT NULL,
    kredi_skoru SMALLINT NOT NULL,
    kredi_karti_limiti_tl NUMERIC(14, 2) NOT NULL,
    kredi_karti_kullanim_orani NUMERIC(10, 4) NOT NULL,
    kredi_karti_borcu_tl NUMERIC(14, 2) NOT NULL,
    kredi_tutari_tl NUMERIC(14, 2) NOT NULL,
    kredi_vadesi_ay SMALLINT NOT NULL,
    aylik_kredi_odemesi_tl NUMERIC(14, 2) NOT NULL,
    toplam_borc_tl NUMERIC(14, 2) NOT NULL,
    borc_gelir_orani NUMERIC(10, 5) NOT NULL,
    gec_odeme_sayisi_12_ay SMALLINT NOT NULL,
    maksimum_gecikme_gunu SMALLINT NOT NULL,
    son_12_ay_odeme_orani NUMERIC(10, 5) NOT NULL,
    aylik_borc_odeme_orani NUMERIC(10, 5) NOT NULL,
    banka_musterilik_suresi_ay SMALLINT NOT NULL,
    aktif_urun_sayisi SMALLINT NOT NULL,
    dijital_bankacilik_kullanim_skoru SMALLINT NOT NULL,
    temerrut SMALLINT NOT NULL CHECK (temerrut IN (0, 1))
);

-- 2. Tahmin kayıtları tablosu: Model çıktıları ve tam başvuru JSON'u burada saklanır (iki yönlü akış).
CREATE TABLE IF NOT EXISTS tahmin_kayitlari (
    tahmin_id BIGSERIAL PRIMARY KEY,
    musteri_id VARCHAR(40) NOT NULL,
    yas SMALLINT NOT NULL,
    aylik_gelir_tl NUMERIC(14, 2) NOT NULL,
    kredi_skoru SMALLINT NOT NULL,
    kredi_tutari_tl NUMERIC(14, 2) NOT NULL,
    toplam_borc_tl NUMERIC(14, 2) NOT NULL,
    borc_gelir_orani NUMERIC(10, 5) NOT NULL,
    gec_odeme_sayisi_12_ay SMALLINT NOT NULL,
    tahmin_edilen_temerrut SMALLINT NOT NULL CHECK (tahmin_edilen_temerrut IN (0, 1)),
    temerrut_olasiligi NUMERIC(8, 6) NOT NULL,
    girdi_verisi JSONB NOT NULL,
    tahmin_zamani TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- Eski Docker volume'ları yeni tam-girdi kaydı şemasına güvenle yükseltir.
ALTER TABLE tahmin_kayitlari
    ADD COLUMN IF NOT EXISTS girdi_verisi JSONB;

-- Sorgu performansını artırmak için sık filtrelenen sütunlara indeks eklenir.
CREATE INDEX IF NOT EXISTS idx_kredi_temerrut ON raw_kredi_verileri (temerrut);
CREATE INDEX IF NOT EXISTS idx_kredi_skoru ON raw_kredi_verileri (kredi_skoru);
CREATE INDEX IF NOT EXISTS idx_kredi_borc_gelir ON raw_kredi_verileri (borc_gelir_orani);
CREATE INDEX IF NOT EXISTS idx_tahmin_musteri ON tahmin_kayitlari (musteri_id);
CREATE INDEX IF NOT EXISTS idx_tahmin_zamani ON tahmin_kayitlari (tahmin_zamani DESC);

COPY raw_kredi_verileri
FROM '/docker-entrypoint-initdb.d/kredi_verisi.csv'
WITH (FORMAT csv, HEADER true, ENCODING 'UTF8');

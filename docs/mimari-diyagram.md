# Sistem Mimarisi ve Veri Akışı

```mermaid
flowchart LR
    U[Kullanıcı / Banka Çalışanı]
    F[Web Arayüzü]
    A[Spring Boot REST API]
    M[Tribuo Random Forest]
    P[(PostgreSQL)]
    T[Java Trainer Profili]
    C[Kaggle CSV - İlk Yükleme]
    R[(Model Artifacts)]

    C -->|Docker init / COPY| P
    P -->|JDBC SELECT / eğitim verisi| T
    T -->|Ön işleme + eğitim + test| M
    T -->|Protobuf model + JSON metrik| R
    R -->|Model yükleme| A
    U -->|Form girişi| F
    F -->|HTTP / JSON| A
    A -->|25 özellik| M
    M -->|Sınıf + olasılık| A
    A -->|Tahmin ve girdi kaydı| P
    P -->|Son tahminler| A
    A -->|JSON sonuç| F
```

## Bileşenler

- **İstemci:** HTML, CSS ve JavaScript ile responsive tek sayfa arayüz.
- **API:** Spring Boot; doğrulama, tahmin, Swagger, sağlık kontrolü ve geçmiş sorgularını sağlar.
- **Makine öğrenmesi:** Tribuo `RandomForestTrainer`; sayısal standardizasyon, kategorik one-hot kodlama, sınıf ağırlıkları ve yüzde 80/20 test ayrımı kullanır.
- **Veritabanı:** PostgreSQL; kaynak veri `raw_kredi_verileri`, model çıktıları `tahmin_kayitlari` tablosundadır.
- **Model deposu:** Protobuf model, ön işleme JSON'u ve ölçüm sonuçlarını içerir.
- **Çalıştırma:** Docker Compose, PostgreSQL → trainer → API sırasını otomatik kurar.

## İki yönlü entegrasyon

Eğitim verisi PostgreSQL'den JDBC/SQL ile Java trainer'a akar. Modelin yeni başvurular için ürettiği sonuçlar tekrar PostgreSQL'e yazılır. Bu ödevde iki yönlü akış, tahmin kayıtlarının anında yeniden eğitime katılması değil; veritabanının hem model girdisinin kaynağı hem de model çıktısının kalıcı hedefi olmasıdır.

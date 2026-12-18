# Riskora - Kredi Temerrüt Karar Destek Sistemi

PostgreSQL'deki 100.000 kredi kaydını doğrudan SQL ile okuyan, Random Forest modelini tamamen Java ile eğiten ve Spring Boot üzerinden tahmin sunan akademik karar destek uygulaması.

## Sistem akışı

1. PostgreSQL ilk kurulumda CSV verisini `raw_kredi_verileri` tablosuna yükler.
2. Tek seferlik `trainer` servisi veriyi JDBC ile PostgreSQL'den çeker.
3. Veri sınıf dağılımı korunarak yüzde 80 eğitim / yüzde 20 test olarak ayrılır.
4. Sayısal alanlar standartlaştırılır, kategorik alanlar one-hot özelliklere dönüştürülür.
5. Tribuo ile 100 ağaçlı Random Forest eğitilir; model protobuf, ön işleme ve metrikler JSON olarak kaydedilir.
6. Spring Boot API modeli yükler; web arayüzünden gelen başvuru için temerrüt olasılığı üretir.
7. Tahmin ve tam girdi özeti `tahmin_kayitlari` tablosuna yazılır ve geçmiş ekranında gösterilir.

Mimari diyagram: [docs/mimari-diyagram.md](docs/mimari-diyagram.md)

## Doğrulanan model sonucu

100.000 PostgreSQL kaydıyla yapılan gerçek Java/Tribuo eğitiminde 80.000 eğitim ve 20.000 test satırı kullanıldı. Sonuçlar:

- Accuracy: `0.8530`
- Precision: `0.4605`
- Recall: `0.8163`
- F1-score: `0.5888`
- ROC-AUC: `0.9130`
- Confusion matrix: `[[14953, 2467], [474, 2106]]`

Bu değerler `model-artifacts/model_metrics.json` dosyasından ve `GET /api/model-info` ucundan okunabilir.

## Docker ile çalıştırma

Gereksinim: Docker Desktop ve Docker Compose.

```powershell
Copy-Item .env.example .env
docker compose up --build
```

İlk açılışta sırasıyla PostgreSQL hazırlanır, Java trainer modeli eğitir ve ardından API başlar. Sonraki açılışlarda mevcut `model-artifacts/` dosyaları kullanıldığı için eğitim atlanır.

- Web arayüzü: <http://localhost:8000>
- Swagger: <http://localhost:8000/docs>
- Sağlık kontrolü: <http://localhost:8000/api/health>

## Modeli yeniden eğitme

PowerShell:

```powershell
$env:FORCE_RETRAIN="true"
docker compose run --rm trainer
Remove-Item Env:FORCE_RETRAIN
docker compose up -d api
```

Eğitim çıktıları:

- `model-artifacts/credit-default-model.pb`
- `model-artifacts/preprocessing.json`
- `model-artifacts/model_metrics.json`

Bu dosyalar çalışma zamanında üretildiği için Git'e eklenmez.

## Yerel Java geliştirme

Java 21 kullanılır. Maven kurulumu gerekmeksizin wrapper ile:

```powershell
.\mvnw.cmd test
.\mvnw.cmd package
```

Yerel trainer çalıştırması için PostgreSQL bağlantı değişkenleri tanımlanmalı ve uygulama `trainer` profiliyle başlatılmalıdır:

```powershell
.\mvnw.cmd spring-boot:run "-Dspring-boot.run.arguments=--spring.profiles.active=trainer,--spring.main.web-application-type=none"
```

## API uçları

- `POST /api/predict`: Tahmin üretir ve sonucu PostgreSQL'e kaydeder.
- `GET /api/history`: Son tahmin kayıtlarını döndürür.
- `GET /api/form-options`: Geçerli kategorik alan değerlerini döndürür.
- `GET /api/model-info`: Algoritma ve gerçek eğitim metriklerini döndürür.
- `GET /api/health`: API, model ve veritabanı durumunu kontrol eder.
- `GET /docs`: Springdoc Swagger arayüzünü açar.

`musteri_id` kullanıcı tarafından girilen bir referanstır ve benzersiz değildir. Aynı numarayla yapılan yeni işlem aynı müşterinin başka bir değerlendirmesi olarak saklanır. Her kayıt benzersiz `tahmin_id` alır.

## Proje yapısı

```text
kredi_risk_projesi/
├── data/                         # Kaynak CSV veri seti (ilk kurulumda DB'ye aktarılır)
├── database/                     # PostgreSQL şeması ve başlangıç betiği (init.sql)
├── docs/                         # Mimari diyagram ve proje değerlendirme notları
├── model-artifacts/              # Eğitilmiş protobuf model, ön işleme ve metrik JSON'ları
├── src/
│   ├── main/java/com/riskora/    # Spring Boot katmanları (api, config, domain, ml, repository, service)
│   ├── main/resources/static/    # HTML, CSS ve JavaScript web arayüzü
│   └── test/java/com/riskora/    # Birim testleri
├── Dockerfile                    # Çok aşamalı Java 21 derleme ve çalıştırma imajı
├── docker-compose.yml            # PostgreSQL, trainer ve API servis orkestrasyonu
└── pom.xml                       # Maven bağımlılık ve derleme ayarları
```

## Teknolojiler

- Java 21, Spring Boot 4.1.2
- Tribuo 4.3.2 Random Forest
- PostgreSQL 16 ve Spring JDBC
- Springdoc OpenAPI / Swagger
- HTML, CSS ve JavaScript frontend
- Docker Compose

## Güvenlik ve kullanım notu

`.env` dosyasını ve gerçek parolaları GitHub'a göndermeyin. Bu uygulama akademik karar desteğidir; gerçek kredi kararı için mevzuat, açıklanabilirlik, ayrımcılık analizi ve insan onayı gerekir.

# Ödev Uygunluk Değerlendirmesi

Değerlendirme tarihi: 8 Kasım 2026

## Genel sonuç

Proje PostgreSQL ve makine öğrenmesi entegrasyonu şartını doğrudan karşılar. Eğitim verisi CSV'den uygulama tarafından okunmaz; PostgreSQL'e ilk yükleme yapıldıktan sonra Java trainer veriyi JDBC sorgusuyla alır. Model çıktısı yalnızca ekranda gösterilmez, tekrar PostgreSQL'e kaydedilir.

Backend Spring Boot'a, makine öğrenmesi ise Tribuo'ya taşınmıştır. Çalışma zamanında Python, FastAPI, scikit-learn veya pickle model bulunmaz.

## Tamamlanan teknik şartlar

- PostgreSQL ilişkisel şeması, veri tipleri, kontroller ve indeksler tanımlı.
- 100.000 satırlık kaynak veri Docker ilk kurulumunda PostgreSQL'e yükleniyor.
- Eğitim kodu veriyi doğrudan JDBC/SQL üzerinden çekiyor.
- Sayısal standardizasyon ve kategorik one-hot kodlama eğitim kümesinde öğreniliyor.
- Sınıf dağılımı korunarak yüzde 80 eğitim / yüzde 20 test ayrımı yapılıyor.
- Sınıf dengesizliği dengeli örnek ağırlıklarıyla ele alınıyor.
- 100 ağaçlı Tribuo Random Forest modeli tamamen Java ile eğitiliyor.
- Accuracy, precision, recall, F1-score, ROC-AUC ve confusion matrix üretiliyor.
- Model güvenli protobuf biçiminde, ön işleme ve metrikler JSON biçiminde kaydediliyor.
- Spring Boot REST API ve Springdoc Swagger mevcut.
- Responsive frontend, düşük/yüksek risk örnekleri ve tahmin geçmişi mevcut.
- Tahmin ve tam girdi özeti `tahmin_kayitlari` tablosuna yazılıyor.
- Docker Compose PostgreSQL → trainer → API sırasını otomatik kuruyor.
- Mimari ve iki yönlü veri akış diyagramı mevcut.
- Birim testleri ön işleme, ayrım, model serileştirme ve karar eşlemesini doğruluyor.

## Gerçek eğitim ve kabul sonucu

- PostgreSQL kaynak satırı: `100.000`
- Eğitim / test: `80.000 / 20.000`
- Accuracy: `0.8530`
- Precision: `0.4605`
- Recall: `0.8163`
- F1-score: `0.5888`
- ROC-AUC: `0.9130`
- Confusion matrix: `[[14953, 2467], [474, 2106]]`
- Maven testleri: `9/9 başarılı`
- Canlı API: düşük risk onay, yüksek risk red, aynı müşteri için farklı tahmin kimlikleri, history limiti, 422 doğrulama ve veritabanı kapalıyken 503 doğrulandı.
- Java 21 çok aşamalı Docker imajı başarıyla derlendi.

## Teslimden önce yapılacaklar

1. Accuracy tek başına yorumlanmamalı; dengesiz sınıf nedeniyle recall, F1 ve ROC-AUC ayrıca tartışılmalı.
2. İlişkisel tablonun tip güvenliği ve indeks avantajları ile join/şema maliyetleri raporda değerlendirilmelidir.
3. Kapak, özet, giriş, mimari, veritabanı tasarımı, kurulum, sonuç ve kaynakça bölümleri hazırlanmalıdır.
4. Rapor Medium yazısına dönüştürülmelidir.
5. Kod, Docker dosyaları ve mimari diyagram GitHub'a gönderilmelidir; `.env` gönderilmemelidir.
6. Demo videosunda PostgreSQL kaynak tablosu, trainer çıktısı, frontend tahmini, Swagger ve yeni tahmin kaydı gösterilmelidir.

## Sunumda önerilen kısa anlatım

“100 bin satırlık kredi verisini PostgreSQL'e aktardım. Spring Boot projemdeki Java trainer veriyi JDBC sorgusuyla PostgreSQL'den çekiyor; sayısal ve kategorik alanları dönüştürerek Tribuo Random Forest modelini yüzde 80/20 ayrımında eğitiyor. Accuracy, precision, recall, F1 ve ROC-AUC metriklerini üretip modeli protobuf olarak kaydediyor. Kullanıcı frontend üzerinden 25 özelliği gönderdiğinde Spring Boot modeli çalıştırıyor, temerrüt olasılığını hesaplıyor ve sonucu tekrar PostgreSQL'e yazıyor. Böylece veritabanı ile model arasında iki yönlü veri akışı kuruluyor.”

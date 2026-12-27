# Yabancı Dil Öğrenme Sistemi

Öğrencilerin kurslara kaydolup ders çözdüğü, puan ve rozet kazandığı masaüstü uygulaması. Java Swing arayüzü ve PostgreSQL veri tabanı kullanır.

Gazi Üniversitesi, BMT311 Veri Tabanı Yönetim Sistemleri dersi dönem projesi.

## Öne çıkanlar

- **Kurallar veri tabanında:** Cevap kontrolü, puan, günlük seri ve rozetler trigger ve stored procedure ile işler.
- **Üç yetki seviyesi:** yönetici, içerik editörü, öğrenci
- **Yönetim ekranı:** kurs, ünite, ders, alıştırma ve kullanıcılar için ekleme, güncelleme, silme ve arama; beş hazır rapor
- **Güvenlik:** kullanıcı şifreleri bcrypt özeti olarak saklanır, veri tabanı şifresi dosyaya yazılmaz
- **Tasarım:** 3NF'ye göre normalleştirilmiş tablolar
- **Test:** gerçek veri tabanında çalışan 58 kontrol

## Kurulum

Gerekenler: PostgreSQL (18 ile denendi) ve JDK 17 veya üstü. JDBC sürücüsü `lib/` klasöründedir.

1. `dilogrenme` adında bir veri tabanı oluşturun.
2. `sql/` klasöründeki dosyaları 01'den 05'e sırayla çalıştırın.
3. Gerekirse `ayarlar.properties` dosyasında kullanıcı adını ve portu değiştirin.
4. Windows'ta `calistir.bat`, macOS ve Linux'ta `sh calistir.sh` ile başlatın. Program PostgreSQL şifresini açılışta sorar.

Deneme hesapları, testlerin çalıştırılması ve normalizasyon açıklaması [BENIOKU.md](BENIOKU.md) dosyasındadır.

## Klasörler

- `sql/`: tablolar, prosedürler, trigger'lar, görünümler, örnek veri
- `src/dil/dao/`: SQL sorguları
- `src/dil/ui/`: ekranlar
- `test/`: testler

## Geliştiren

Kerem Aykut (iki kişilik ekip projesi). Kodun hazırlanmasında yapay zekâ desteği alınmıştır.

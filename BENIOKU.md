# Yabancı Dil Öğrenme Sistemi
BMT311 dönem projesi · Kerem Aykut (iki kişilik ekip projesi) · Java (Swing masaüstü) + PostgreSQL

## Gerekenler
- PostgreSQL (PostgreSQL 18 ile denendi) ve pgAdmin
- Java 17 ya da üstü (JDK)
- JDBC sürücüsü `lib/` içinde hazır, ayrıca indirilmez

## Kurulum (bir kez)
1. pgAdmin'de **Databases > Create > Database** ile `dilogrenme` adında bir veritabanı oluştur.
2. `dilogrenme` seçiliyken **Query Tool**'u aç.
3. `sql/` klasöründeki dosyaları **01'den 05'e sırayla** açıp çalıştır.
   - `01_tablolar.sql` tabloları silip baştan kurar. Her şeyi sıfırlamak için beş dosyayı yeniden çalıştırmak yeter.
4. Kullanıcı adın `postgres` değilse ya da port 5432 değilse `ayarlar.properties` dosyasını düzenle.

## Çalıştırma
- **IntelliJ:** Bu klasörü aç. `src` klasörüne sağ tıkla: **Mark Directory as > Sources Root**. `lib` içindeki jar'a sağ tıkla: **Add as Library**. `src/dil/Main.java` dosyasını çalıştır.
- **Windows:** `calistir.bat` dosyasına çift tıkla.
- **Mac / Linux:** Terminalde bu klasördeyken `sh calistir.sh`

Program açılırken PostgreSQL şifresini sorar; şifre hiçbir yere kaydedilmez.

## Deneme hesapları
| Tip | E-posta | Şifre |
|---|---|---|
| Yönetici (tam yetki) | admin@dil.com | admin123 |
| İçerik editörü | editor@dil.com | editor123 |
| Öğrenci | ayse@dil.com, mehmet@dil.com, john@dil.com | ogrenci123 |

## İsterler nerede karşılanıyor
| İster | Yeri |
|---|---|
| PostgreSQL, Java | `sql/`, `src/` |
| En az 3 nesnede CRUD | Yönetici ekranı: Kurs, Ünite, Ders, Alıştırma, Öğrenci, Yönetici |
| Arama | Yönetici ekranının bütün listelerinde arama kutusu; Türkçe karakter ve büyük-küçük harf önemsiz (`arama_metni`) |
| Masaüstü uygulaması | Java Swing, `src/dil/ui/` |
| Stored procedure | `ogrenci_ekle`, `yonetici_ekle`, `ders_tamamla` (`sql/02_prosedurler.sql`) |
| Trigger | `trg_cevap_kontrol`, `trg_ders_tamamlandi`, `trg_son_yonetici` (`sql/03_triggerlar.sql`) |
| Normalizasyon | Aşağıda |
| Giriş paneli, 3 yetki seviyesi | `GirisEkrani`; tam yetkili yönetici, içerik editörü (yalnızca kurs içeriği) ve öğrenci |
| Sorgulara arayüzden erişim | Yönetici ekranındaki **Raporlar** sekmesi (5 rapor), öğrencide Sıralama |

## Nasıl çalışıyor
1. Öğrenci soruyu cevaplar, uygulama yalnızca cevabı `ogrenciCevap` tablosuna yazar.
2. `trg_cevap_kontrol` (BEFORE INSERT) öğrencinin kursa kayıtlı olduğuna bakar, cevabı doğru seçenekle karşılaştırıp `dogruMu`'yu doldurur.
3. Ders bitince uygulama `CALL ders_tamamla(ogrenci, ders)` çalıştırır. Prosedür eksik soru var mı diye bakar, her sorunun son cevabını sayar, XP'yi hesaplayıp `dersTamamlama`'ya yazar.
4. `trg_ders_tamamlandi` (AFTER INSERT) kursun toplam XP'sini, günlük seriyi ve rozetleri günceller.

## Testler
`test/dil/Testler.java` arayüzün kullandığı işlemleri gerçek veritabanında dener (58 kontrol). Veriyi değiştirdiği için ayrı bir veritabanında çalıştırın: `deneme` adında veritabanı oluşturup 01-05 dosyalarını orada çalıştırın, sonra:

    javac -encoding UTF-8 -d test-out src/dil/*.java src/dil/dao/*.java src/dil/ui/*.java test/dil/*.java
    java -cp "test-out:lib/*" dil.Testler jdbc:postgresql://localhost:5432/deneme postgres SIFRE

Windows'ta `:` yerine `;` yazın.

## Normalizasyon
- **1NF:** Her hücrede tek değer var. Bir sorunun birden çok seçeneği virgülle tek sütuna yazılmaz, `alistirmaSecenek`'te ayrı satırlardır.
- **2NF:** Bileşik anahtarlı tablolarda (`kayit`, `dersTamamlama`, `ogrenciRozet`) diğer sütunlar anahtarın tamamına bağlıdır. Örneğin `kayitTarihi` tek başına öğrenciye ya da kursa değil, ikisine birden bağlıdır; kurs adı bu yüzden `kayit`'ta tutulmaz.
- **3NF:** Anahtar olmayan sütunlar birbirine bağlı değildir. Dil adı, seviye ve alıştırma tipi ayrı tablolardadır, diğer tablolar yalnızca id'yi tutar.
- **Bilinçli istisna:** `kayit.toplamXP`, `ogrenci.mevcutSeri` ve `enUzunSeri` başka tablolardan hesaplanabilir. Her açılışta yeniden hesaplamamak için saklanır, güncel kalmalarını trigger sağlar.

## İlk diyagrama göre değişenler
İlk hâli: `Fiziksel_Diyagram_ilk_hali.pdf`

| Değişiklik | Neden |
|---|---|
| `ogrenci.anaDil` yerine `anaDilId` | `dil` tablosu zaten var, aynı bilgi metin olarak tekrarlanmıyor |
| `alistirma.dogruCevap` kaldırıldı | Doğru cevap `alistirmaSecenek`'te de duruyordu, ikisi çelişebilirdi |
| `rozet.kosul` yerine `kosulTipi` + `esikDeger` | Trigger serbest metni yorumlayamaz |
| `admin.yetki` yalnızca `tam` ya da `icerik` olabilir | Uygulama ekranları bu değere göre açar |
| UNIQUE, CHECK ve ON DELETE kuralları eklendi | Hatalı veriyi veritabanı engellesin |
| `sifre` bcrypt özeti olarak saklanıyor | Açık şifre tutulmasın |

Güncel diyagram raporun 4. bölümünde (`BMT311_Proje_Raporu.docx`).

## Klasörler
- `sql/` veritabanı · `src/dil/dao/` SQL sorguları · `src/dil/ui/` ekranlar · `src/dil/Veritabani.java` bağlantı · `test/` testler

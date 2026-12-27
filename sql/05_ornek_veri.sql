-- Örnek veri (boş tablolara, 01-04'ten sonra bir kez çalıştırılır)
INSERT INTO dil (dilAdi, dilKodu) VALUES
('Türkçe','tr'), ('İngilizce','en'), ('Almanca','de'), ('İspanyolca','es');

INSERT INTO seviye (seviyeKodu, aciklama) VALUES
('A1','Başlangıç'), ('A2','Temel'), ('B1','Orta altı'), ('B2','Orta üstü'), ('C1','İleri'), ('C2','Ustalık');

INSERT INTO alistirmaTipi (tipAdi) VALUES ('Çoktan seçmeli'), ('Çeviri'), ('Boşluk doldurma');

INSERT INTO rozet (rozetAdi, kosulTipi, esikDeger) VALUES
('İlk Adım','DERS',1), ('Çalışkan','DERS',5), ('Yüzler Kulübü','XP',100), ('3 Günlük Seri','SERI',3), ('Haftalık Seri','SERI',7);

-- Deneme hesapları: şifreler BENIOKU.md'de
INSERT INTO kullanici (ad, soyad, email, sifre)
VALUES ('Sistem','Yöneticisi','admin@dil.com', crypt('admin123', gen_salt('bf')));
INSERT INTO admin (adminId, yetki) VALUES (1, 'tam');

CALL ogrenci_ekle('Ayşe','Yılmaz','ayse@dil.com','ogrenci123',1);
CALL ogrenci_ekle('Mehmet','Demir','mehmet@dil.com','ogrenci123',1);
CALL ogrenci_ekle('John','Smith','john@dil.com','ogrenci123',2);

CALL yonetici_ekle('Elif','Kaya','editor@dil.com','editor123','icerik');

INSERT INTO kurs (kursAdi, kaynakDilId, hedefDilId, adminId) VALUES
('Türkler için İngilizce',1,2,1), ('Türkler için Almanca',1,3,1), ('Turkish for Beginners',2,1,1);

INSERT INTO unite (siraNo, baslik, kursId, seviyeId) VALUES
(1,'Tanışma',1,1), (2,'Günlük Hayat',1,1), (1,'Erste Schritte',2,1), (1,'Greetings',3,1);

INSERT INTO ders (siraNo, baslik, kazanilacakPuan, uniteId) VALUES
(1,'Selamlaşma',30,1), (2,'Kendini tanıtma',30,1), (1,'Yiyecekler',45,2), (2,'Renkler',45,2),
(1,'Selamlaşma',30,3), (1,'Hello and goodbye',30,4);

INSERT INTO alistirma (siraNo, soruMetni, dersId, tipId) VALUES
(1,'"Merhaba" İngilizcede hangisidir?',1,1), (2,'Çevirin: Günaydın',1,2), (3,'Good ____ (iyi geceler)',1,3),
(1,'Çevirin: Ben bir öğrenciyim',2,2), (2,'My name ____ Ali.',2,3), (3,'"Nerelisin?" hangisidir?',2,1),
(1,'"Elma" hangisidir?',3,1), (2,'Çevirin: süt',3,2), (3,'I drink ____ (su)',3,3),
(1,'"Kırmızı" hangisidir?',4,1), (2,'Çevirin: mavi',4,2),
(1,'"Merhaba" Almancada hangisidir?',5,1), (2,'Çevirin: Teşekkürler',5,2), (3,'Guten ____ (iyi günler)',5,3),
(1,'Which one means "hello"?',6,1), (2,'Translate: Thank you',6,2);

INSERT INTO alistirmaSecenek (alistirmaId, secenekMetni, dogruMu) VALUES
(1,'Hello',TRUE),(1,'Goodbye',FALSE),(1,'Please',FALSE),(1,'Sorry',FALSE),
(2,'Good morning',TRUE), (3,'night',TRUE),
(4,'I am a student',TRUE),(4,'I''m a student',TRUE), (5,'is',TRUE),
(6,'Where are you from?',TRUE),(6,'How old are you?',FALSE),(6,'What is your name?',FALSE),
(7,'Apple',TRUE),(7,'Pear',FALSE),(7,'Cherry',FALSE), (8,'milk',TRUE), (9,'water',TRUE),
(10,'Red',TRUE),(10,'Green',FALSE),(10,'Yellow',FALSE), (11,'blue',TRUE),
(12,'Hallo',TRUE),(12,'Tschüss',FALSE),(12,'Bitte',FALSE), (13,'Danke',TRUE), (14,'Tag',TRUE),
(15,'Merhaba',TRUE),(15,'Hoşça kal',FALSE),(15,'Lütfen',FALSE), (16,'Teşekkür ederim',TRUE),(16,'Teşekkürler',TRUE);

INSERT INTO kayit (ogrenciId, kursId, kayitTarihi) VALUES
(2,1,CURRENT_DATE-5), (2,2,CURRENT_DATE-2), (3,1,CURRENT_DATE-4), (4,3,CURRENT_DATE-3);

-- dogruMu trigger tarafından doldurulur
INSERT INTO ogrenciCevap (ogrenciId, alistirmaId, verilenCevap, tarih) VALUES
(2,1,'Hello',LOCALTIMESTAMP - INTERVAL '3 days'), (2,2,'good morning',LOCALTIMESTAMP - INTERVAL '3 days'), (2,3,'night',LOCALTIMESTAMP - INTERVAL '3 days'),
(2,4,'I am a student',LOCALTIMESTAMP - INTERVAL '2 days'), (2,5,'are',LOCALTIMESTAMP - INTERVAL '2 days'), (2,6,'Where are you from?',LOCALTIMESTAMP - INTERVAL '2 days'),
(3,1,'Goodbye',LOCALTIMESTAMP - INTERVAL '3 days'), (3,2,'Good morning',LOCALTIMESTAMP - INTERVAL '3 days'), (3,3,'evening',LOCALTIMESTAMP - INTERVAL '3 days'),
(4,15,'Merhaba',LOCALTIMESTAMP - INTERVAL '1 day'), (4,16,'Teşekkürler',LOCALTIMESTAMP - INTERVAL '1 day');

-- XP, seri ve rozetler trigger ile oluşur (sıra tarih sırasıdır)
INSERT INTO dersTamamlama (ogrenciId, dersId, tarih, dogruSayisi, yanlisSayisi, kazanilanXP) VALUES
(2,1,LOCALTIMESTAMP - INTERVAL '3 days',3,0,30),
(3,1,LOCALTIMESTAMP - INTERVAL '3 days',1,2,10),
(2,2,LOCALTIMESTAMP - INTERVAL '2 days',2,1,20),
(4,6,LOCALTIMESTAMP - INTERVAL '1 day',2,0,30);

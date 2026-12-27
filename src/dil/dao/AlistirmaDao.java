package dil.dao;

import dil.Secim;
import dil.Veritabani;

import javax.swing.table.DefaultTableModel;
import java.sql.SQLException;
import java.util.List;

public class AlistirmaDao {
    public record Secenek(String metin, boolean dogru) {
    }

    /** aranan boşsa hepsi listelenir. */
    public DefaultTableModel listele(String aranan) throws SQLException {
        String kalip = "%" + aranan + "%";
        return Veritabani.tablo("""
                SELECT a.alistirmaId AS "No", d.baslik AS "Ders", a.siraNo AS "Sıra", t.tipAdi AS "Tip",
                       a.soruMetni AS "Soru",
                       (SELECT string_agg(s.secenekMetni, ' / ') FROM alistirmaSecenek s
                        WHERE s.alistirmaId = a.alistirmaId AND s.dogruMu) AS "Doğru cevap"
                FROM alistirma a
                JOIN ders d ON d.dersId = a.dersId
                JOIN alistirmaTipi t ON t.tipId = a.tipId
                WHERE arama_metni(a.soruMetni) LIKE arama_metni(?) OR arama_metni(d.baslik) LIKE arama_metni(?) OR arama_metni(t.tipAdi) LIKE arama_metni(?)
                ORDER BY a.dersId, a.siraNo""", kalip, kalip, kalip);
    }

    public List<Secim> tipler() throws SQLException {
        return Veritabani.secimler("SELECT tipId, tipAdi FROM alistirmaTipi ORDER BY tipId");
    }

    /** siraNo, soruMetni, dersId, tipId */
    public Object[] bul(int id) throws SQLException {
        return Veritabani.satirlar(
                "SELECT siraNo, soruMetni, dersId, tipId FROM alistirma WHERE alistirmaId = ?", id).get(0);
    }

    public List<Secenek> secenekler(int alistirmaId) throws SQLException {
        return Veritabani.satirlar("""
                        SELECT secenekMetni, dogruMu FROM alistirmaSecenek
                        WHERE alistirmaId = ? ORDER BY secenekId""", alistirmaId)
                .stream().map(s -> new Secenek((String) s[0], (Boolean) s[1])).toList();
    }

    /** Alıştırma ve seçenekleri tek transaction'da yazılır. */
    public void ekle(int siraNo, String soru, int dersId, int tipId, List<Secenek> secenekler) throws SQLException {
        Veritabani.islem(() -> {
            int id = (Integer) Veritabani.satirlar("""
                    INSERT INTO alistirma (siraNo, soruMetni, dersId, tipId) VALUES (?, ?, ?, ?)
                    RETURNING alistirmaId""", siraNo, soru, dersId, tipId).get(0)[0];
            secenekleriYaz(id, secenekler);
        });
    }

    public void guncelle(int id, int siraNo, String soru, int tipId, List<Secenek> secenekler) throws SQLException {
        Veritabani.islem(() -> {
            Veritabani.calistir("UPDATE alistirma SET siraNo = ?, soruMetni = ?, tipId = ? WHERE alistirmaId = ?",
                    siraNo, soru, tipId, id);
            Veritabani.calistir("DELETE FROM alistirmaSecenek WHERE alistirmaId = ?", id);
            secenekleriYaz(id, secenekler);
        });
    }

    public void sil(int id) throws SQLException {
        Veritabani.calistir("DELETE FROM alistirma WHERE alistirmaId = ?", id);
    }

    private void secenekleriYaz(int alistirmaId, List<Secenek> secenekler) throws SQLException {
        for (Secenek s : secenekler) {
            Veritabani.calistir("INSERT INTO alistirmaSecenek (secenekMetni, dogruMu, alistirmaId) VALUES (?, ?, ?)",
                    s.metin(), s.dogru(), alistirmaId);
        }
    }
}

package dil;

/** Açılır listelerde görünen ad ile veritabanı id'sini birlikte taşır. */
public record Secim(int id, String ad) {
    @Override
    public String toString() {
        return ad;
    }
}

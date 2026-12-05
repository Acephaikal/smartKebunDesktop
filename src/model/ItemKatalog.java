package model;

/** Satu entri katalog tanaman: patokan masa panen dan hasil panen per m². */
public class ItemKatalog {
    private final String nama;
    private final String jenis; // "Tanaman Sayur" atau "Tanaman Buah"
    private final int masaPanenHari;
    private final double hasilKgPerM2;

    public ItemKatalog(String nama, String jenis, int masaPanenHari, double hasilKgPerM2) {
        this.nama = nama;
        this.jenis = jenis;
        this.masaPanenHari = masaPanenHari;
        this.hasilKgPerM2 = hasilKgPerM2;
    }

    public String getNama() { return nama; }
    public String getJenis() { return jenis; }
    public int getMasaPanenHari() { return masaPanenHari; }
    public double getHasilKgPerM2() { return hasilKgPerM2; }

    @Override
    public String toString() {
        return nama;
    }
}

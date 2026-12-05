package model;

/** Cuaca terkini untuk satu lokasi. */
public class DataCuaca {
    private final double suhuUdara;             // °C
    private final double kelembapanUdara;       // %
    private final double curahHujanMm;          // mm
    private final double estimasiKelembapanTanah; // % (0-100)
    private final String kondisi;               // contoh: "Cerah berawan"
    private final String waktuPengamatan;       // contoh: "14:30"
    private final boolean simulasi;             // true bila bukan data API sungguhan

    public DataCuaca(double suhuUdara, double kelembapanUdara, double curahHujanMm,
                     double estimasiKelembapanTanah, String kondisi,
                     String waktuPengamatan, boolean simulasi) {
        this.suhuUdara = suhuUdara;
        this.kelembapanUdara = kelembapanUdara;
        this.curahHujanMm = curahHujanMm;
        this.estimasiKelembapanTanah = estimasiKelembapanTanah;
        this.kondisi = kondisi;
        this.waktuPengamatan = waktuPengamatan;
        this.simulasi = simulasi;
    }

    public double getSuhuUdara() { return suhuUdara; }
    public double getKelembapanUdara() { return kelembapanUdara; }
    public double getCurahHujanMm() { return curahHujanMm; }
    public double getEstimasiKelembapanTanah() { return estimasiKelembapanTanah; }
    public String getKondisi() { return kondisi; }
    public String getWaktuPengamatan() { return waktuPengamatan; }
    public boolean isSimulasi() { return simulasi; }
}

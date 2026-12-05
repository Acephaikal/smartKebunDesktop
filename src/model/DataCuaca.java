package model;

public class DataCuaca {
    private final double suhuUdara;
    private final double kelembapanUdara;
    private final double curahHujanMm;
    private final double estimasiKelembapanTanah; 
    private final String kondisi;               
    private final String waktuPengamatan;       
    private final boolean simulasi;             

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
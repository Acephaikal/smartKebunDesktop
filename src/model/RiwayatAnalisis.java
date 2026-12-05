package model;

public class RiwayatAnalisis {
    private final String idRiwayat;
    private final String waktuAnalisis;
    private final String idTanaman;
    private final String namaTanaman;
    private final String jenisTanaman;
    private final double kelembapanTanah;
    private final double suhuUdara;
    private final double kebutuhanAir;
    private final String jadwalPenyiraman;
    private final String pemupukan;
    private final String rekomendasi;

    public RiwayatAnalisis(String idRiwayat, String waktuAnalisis, String idTanaman,
                           String namaTanaman, String jenisTanaman, double kelembapanTanah,
                           double suhuUdara, double kebutuhanAir, String jadwalPenyiraman,
                           String pemupukan, String rekomendasi) {
        this.idRiwayat = idRiwayat;
        this.waktuAnalisis = waktuAnalisis;
        this.idTanaman = idTanaman;
        this.namaTanaman = namaTanaman;
        this.jenisTanaman = jenisTanaman;
        this.kelembapanTanah = kelembapanTanah;
        this.suhuUdara = suhuUdara;
        this.kebutuhanAir = kebutuhanAir;
        this.jadwalPenyiraman = jadwalPenyiraman;
        this.pemupukan = pemupukan;
        this.rekomendasi = rekomendasi;
    }

    public String getIdRiwayat() { return idRiwayat; }
    public String getWaktuAnalisis() { return waktuAnalisis; }
    public String getIdTanaman() { return idTanaman; }
    public String getNamaTanaman() { return namaTanaman; }
    public String getJenisTanaman() { return jenisTanaman; }
    public double getKelembapanTanah() { return kelembapanTanah; }
    public double getSuhuUdara() { return suhuUdara; }
    public double getKebutuhanAir() { return kebutuhanAir; }
    public String getJadwalPenyiraman() { return jadwalPenyiraman; }
    public String getPemupukan() { return pemupukan; }
    public String getRekomendasi() { return rekomendasi; }
}
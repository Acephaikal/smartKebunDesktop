package model;

public class KondisiLingkungan {
    private double kelembapanTanah; // Persentase (0 - 100%)
    private double suhuUdara;       // Derajat Celcius (°C)

    public KondisiLingkungan(double kelembapanTanah, double suhuUdara) {
        setKelembapanTanah(kelembapanTanah);
        setSuhuUdara(suhuUdara);
    }

    public double getKelembapanTanah() {
        return kelembapanTanah;
    }

    public final void setKelembapanTanah(double kelembapanTanah) {
        if (kelembapanTanah < 0 || kelembapanTanah > 100) {
            throw new IllegalArgumentException("Kelembapan tanah harus antara 0% hingga 100%.");
        }
        this.kelembapanTanah = kelembapanTanah;
    }

    public double getSuhuUdara() {
        return suhuUdara;
    }

    public final void setSuhuUdara(double suhuUdara) {
        if (suhuUdara < -10 || suhuUdara > 60) {
            throw new IllegalArgumentException("Suhu udara tidak valid (-10°C hingga 60°C).");
        }
        this.suhuUdara = suhuUdara;
    }
}
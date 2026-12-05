package model;

public class TanamanBuah extends Tanaman {

    public TanamanBuah(String idTanaman, String namaTanaman, int umurHari, double luasLahan, KondisiLingkungan lingkungan) {
        super(idTanaman, namaTanaman, umurHari, luasLahan, lingkungan);
    }

    @Override
    public String getJenisTanaman() {
        return "Tanaman Buah";
    }

    @Override
    public boolean isButuhTindakanSegera() {
        double lembap = getLingkungan().getKelembapanTanah();
        double suhu = getLingkungan().getSuhuUdara();
        return lembap < 45 || lembap > 80 || suhu > 35;
    }

    @Override
    public double hitungKebutuhanAir() {
        // Dasar: 5.0 liter per m2. Jika kelembapan < 45%, kebutuhan air naik 40%
        double dasar = getLuasLahan() * 5.0;
        if (getLingkungan().getKelembapanTanah() < 45) {
            return dasar * 1.4;
        }
        return dasar;
    }

    @Override
    public String hitungPemupukan() {
        double dosis = getLuasLahan() * 25.0; // 25 gram per m2
        if (getUmurHari() < 30) {
            return String.format("Pupuk NPK Seimbang (%.1f gr) - Fase Vegetatif", dosis);
        } else if (getUmurHari() < 75) {
            return String.format("Pupuk Kalium & Fosfat (%.1f gr) - Fase Berbunga/Berbuah", dosis);
        }
        return "Pupuk Organik Ringan (Siap Panen)";
    }

    @Override
    public String buatJadwalPenyiraman() {
        double lembap = getLingkungan().getKelembapanTanah();
        double suhu = getLingkungan().getSuhuUdara();
        if (lembap < 45 || suhu > 35) {
            return "2x Sehari (Pagi Pukul 06:30 & Sore Pukul 17:00)";
        }
        return "1x Sehari (Pagi Hari Pukul 07:00)";
    }

    @Override
    public String analisisRekomendasi() {
        double lembap = getLingkungan().getKelembapanTanah();
        double suhu = getLingkungan().getSuhuUdara();

        if (lembap < 45) {
            return "KRITIS AIR: Siram area perakaran secara intensif & tambahkan mulsa.";
        } else if (suhu > 35) {
            return "SUHU EKSTREM: Semprot kabut air agar bunga/bakal buah tidak rontok.";
        } else if (lembap > 80) {
            return "Kelembapan berlebih: Periksa drainase lahan untuk mencegah jamur akar.";
        } else if (getUmurHari() >= 75) {
            return "Masa panen tercapai: Lakukan pemetikan buah secara bertahap.";
        }
        return "Pertumbuhan stabil: Lanjutkan jadwal pemupukan dan penyiraman rutin.";
    }
}
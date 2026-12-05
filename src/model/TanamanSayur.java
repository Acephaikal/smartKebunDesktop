package model;

public class TanamanSayur extends Tanaman {

    public TanamanSayur(String idTanaman, String namaTanaman, int umurHari, double luasLahan, KondisiLingkungan lingkungan) {
        super(idTanaman, namaTanaman, umurHari, luasLahan, lingkungan);
    }

    @Override
    public String getJenisTanaman() {
        return "Tanaman Sayur";
    }

    @Override
    public boolean isButuhTindakanSegera() {
        double lembap = getLingkungan().getKelembapanTanah();
        double suhu = getLingkungan().getSuhuUdara();
        return lembap < 60 || lembap > 85 || suhu > 32;
    }

    @Override
    public double hitungKebutuhanAir() {
        // Dasar: 3.0 liter per m2. Jika kelembapan < 60%, kebutuhan air naik 50%
        double dasar = getLuasLahan() * 3.0;
        if (getLingkungan().getKelembapanTanah() < 60) {
            return dasar * 1.5;
        }
        return dasar;
    }

    @Override
    public String hitungPemupukan() {
        double dosis = getLuasLahan() * 15.0; // 15 gram per m2
        if (getUmurHari() < 14) {
            return String.format("Pupuk Organik Cair (%.1f gr) - Fase Awal Daun", dosis);
        } else if (getUmurHari() <= 30) {
            return String.format("Pupuk Urea/Nitrogen (%.1f gr) - Fase Pembesaran Daun", dosis);
        }
        return "Hentikan Pemupukan (Siap Panen)";
    }

    @Override
    public String buatJadwalPenyiraman() {
        double lembap = getLingkungan().getKelembapanTanah();
        double suhu = getLingkungan().getSuhuUdara();
        if (lembap < 50 || suhu > 32) {
            return "3x Sehari (Pukul 06:30, 12:00, 17:00)";
        }
        return "2x Sehari (Pukul 07:00 & 17:00)";
    }

    @Override
    public String analisisRekomendasi() {
        double lembap = getLingkungan().getKelembapanTanah();
        double suhu = getLingkungan().getSuhuUdara();

        if (lembap < 50 && suhu > 32) {
            return "DARURAT KERING & PANAS: Siram segera dan pasang paranet peneduh!";
        } else if (lembap < 60) {
            return "Tanah kurang lembap: Lakukan penyiraman tambahan segera.";
        } else if (suhu > 32) {
            return "Suhu terlalu tinggi: Lakukan pengkabutan air pada daun.";
        } else if (lembap > 85) {
            return "Terlalu basah: Kurangi penyiraman agar akar sayur tidak busuk.";
        } else if (getUmurHari() >= 30) {
            return "Umur panen tercapai & kondisi ideal: Sayuran siap dipanen.";
        }
        return "Kondisi lingkungan ideal: Pertahankan jadwal perawatan rutin.";
    }
}
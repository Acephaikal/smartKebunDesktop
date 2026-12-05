package service;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import model.RiwayatAnalisis;
import model.Tanaman;

public class AnalisisService {
    private final List<RiwayatAnalisis> daftarRiwayat = new ArrayList<>();
    private final DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm:ss");
    private int urutanRiwayat = 1;

    // Menjalankan analisis polimorfik sekaligus menyimpan hasil ke Riwayat
    public RiwayatAnalisis analisisDanSimpan(Tanaman tanaman) {
        if (tanaman == null) {
            throw new IllegalArgumentException("Pilih tanaman terlebih dahulu untuk dianalisis.");
        }

        String idRiwayat = String.format("ANL-%03d", urutanRiwayat++);
        String waktu = LocalDateTime.now().format(formatter);

        // Pemanggilan method polimorfik (hasil menyesuaikan TanamanSayur atau TanamanBuah)
        double kebutuhanAir = tanaman.hitungKebutuhanAir();
        String jadwal = tanaman.buatJadwalPenyiraman();
        String pupuk = tanaman.hitungPemupukan();
        String rekomendasi = tanaman.analisisRekomendasi();

        RiwayatAnalisis hasil = new RiwayatAnalisis(
                idRiwayat,
                waktu,
                tanaman.getIdTanaman(),
                tanaman.getNamaTanaman(),
                tanaman.getJenisTanaman(),
                tanaman.getLingkungan().getKelembapanTanah(),
                tanaman.getLingkungan().getSuhuUdara(),
                kebutuhanAir,
                jadwal,
                pupuk,
                rekomendasi
        );

        daftarRiwayat.add(hasil);
        return hasil;
    }

    // Menghasilkan teks lengkap untuk ditampilkan di panel detail hasil analisis
    public String formatHasilAnalisis(Tanaman tanaman) {
        if (tanaman == null) return "";
        return "=== HASIL ANALISIS SMARTKEBUN ===\n"
                + "ID & Nama       : " + tanaman.getIdTanaman() + " - " + tanaman.getNamaTanaman() + "\n"
                + "Jenis & Umur    : " + tanaman.getJenisTanaman() + " (" + tanaman.getUmurHari() + " hari)\n"
                + "Luas Lahan      : " + tanaman.getLuasLahan() + " m²\n"
                + "Lingkungan      : Kelembapan " + tanaman.getLingkungan().getKelembapanTanah()
                + "% | Suhu " + tanaman.getLingkungan().getSuhuUdara() + "°C\n"
                + "----------------------------------------\n"
                + "Kebutuhan Air   : " + String.format("%.1f", tanaman.hitungKebutuhanAir()) + " Liter / hari\n"
                + "Jadwal Siram    : " + tanaman.buatJadwalPenyiraman() + "\n"
                + "Pemupukan       : " + tanaman.hitungPemupukan() + "\n"
                + "REKOMENDASI     : " + tanaman.analisisRekomendasi();
    }

    public List<RiwayatAnalisis> getSemuaRiwayat() {
        return Collections.unmodifiableList(daftarRiwayat);
    }

    public boolean hapusRiwayat(int index) {
        if (index >= 0 && index < daftarRiwayat.size()) {
            daftarRiwayat.remove(index);
            return true;
        }
        return false;
    }

    public void bersihkanRiwayat() {
        daftarRiwayat.clear();
    }
}
package service;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import model.RiwayatAnalisis;
import model.Tanaman;

public class AnalisisService {
    private final DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm:ss");

    private String generateIdRiwayat() {
        String sql = "SELECT id_riwayat FROM riwayat_analisis ORDER BY id_riwayat DESC LIMIT 1";
        try (Connection conn = KoneksiDB.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            if (rs.next()) {
                String lastId = rs.getString("id_riwayat"); // Contoh: ANL-003
                int nomor = Integer.parseInt(lastId.substring(4)) + 1;
                return String.format("ANL-%03d", nomor);
            }
        } catch (SQLException | NumberFormatException e) {
            throw new RuntimeException("Gagal membuat ID riwayat dari database: " + e.getMessage(), e);
        }
        return "ANL-001";
    }

    public RiwayatAnalisis analisisDanSimpan(Tanaman tanaman) {
        if (tanaman == null) {
            throw new IllegalArgumentException("Pilih tanaman terlebih dahulu untuk dianalisis.");
        }

        String idRiwayat = generateIdRiwayat();
        String waktu = LocalDateTime.now().format(formatter);

        // Pemanggilan method polimorfik
        double kebutuhanAir = tanaman.hitungKebutuhanAir();
        String jadwal = tanaman.buatJadwalPenyiraman();
        String pupuk = tanaman.hitungPemupukan();
        String rekomendasi = tanaman.analisisRekomendasi();

        String sql = "INSERT INTO riwayat_analisis (id_riwayat, waktu_analisis, id_tanaman, nama_tanaman, "
                   + "jenis_tanaman, kelembapan_tanah, suhu_udara, kebutuhan_air, jadwal_penyiraman, pemupukan, rekomendasi) "
                   + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = KoneksiDB.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, idRiwayat);
            stmt.setString(2, waktu);
            stmt.setString(3, tanaman.getIdTanaman());
            stmt.setString(4, tanaman.getNamaTanaman());
            stmt.setString(5, tanaman.getJenisTanaman());
            stmt.setDouble(6, tanaman.getLingkungan().getKelembapanTanah());
            stmt.setDouble(7, tanaman.getLingkungan().getSuhuUdara());
            stmt.setDouble(8, kebutuhanAir);
            stmt.setString(9, jadwal);
            stmt.setString(10, pupuk);
            stmt.setString(11, rekomendasi);
            stmt.executeUpdate();

        } catch (SQLException e) {
            throw new RuntimeException("Gagal menyimpan riwayat analisis ke database: " + e.getMessage(), e);
        }

        return new RiwayatAnalisis(
                idRiwayat, waktu, tanaman.getIdTanaman(), tanaman.getNamaTanaman(),
                tanaman.getJenisTanaman(), tanaman.getLingkungan().getKelembapanTanah(),
                tanaman.getLingkungan().getSuhuUdara(), kebutuhanAir, jadwal, pupuk, rekomendasi
        );
    }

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
        List<RiwayatAnalisis> daftarRiwayat = new ArrayList<>();
        String sql = "SELECT * FROM riwayat_analisis ORDER BY id_riwayat ASC";

        try (Connection conn = KoneksiDB.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                daftarRiwayat.add(new RiwayatAnalisis(
                        rs.getString("id_riwayat"),
                        rs.getString("waktu_analisis"),
                        rs.getString("id_tanaman"),
                        rs.getString("nama_tanaman"),
                        rs.getString("jenis_tanaman"),
                        rs.getDouble("kelembapan_tanah"),
                        rs.getDouble("suhu_udara"),
                        rs.getDouble("kebutuhan_air"),
                        rs.getString("jadwal_penyiraman"),
                        rs.getString("pemupukan"),
                        rs.getString("rekomendasi")
                ));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Gagal mengambil data riwayat analisis: " + e.getMessage(), e);
        }
        return daftarRiwayat;
    }

    public boolean hapusRiwayat(int index) {
        List<RiwayatAnalisis> daftar = getSemuaRiwayat();
        if (index < 0 || index >= daftar.size()) {
            return false;
        }
        String idTarget = daftar.get(index).getIdRiwayat();
        String sql = "DELETE FROM riwayat_analisis WHERE id_riwayat = ?";

        try (Connection conn = KoneksiDB.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, idTarget);
            return stmt.executeUpdate() > 0;

        } catch (SQLException e) {
            throw new RuntimeException("Gagal menghapus riwayat analisis: " + e.getMessage(), e);
        }
    }

    public void bersihkanRiwayat() {
        String sql = "DELETE FROM riwayat_analisis";
        try (Connection conn = KoneksiDB.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.executeUpdate();

        } catch (SQLException e) {
            throw new RuntimeException("Gagal membersihkan semua riwayat: " + e.getMessage(), e);
        }
    }
}
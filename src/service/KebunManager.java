package service;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import model.KondisiLingkungan;
import model.Tanaman;
import model.TanamanBuah;
import model.TanamanSayur;

public class KebunManager {
    private int nomorTerakhir = 0;

    public String generateIdTanaman() {
        int nomorDb = 0;
        String sql = "SELECT id_tanaman FROM tanaman ORDER BY id_tanaman DESC LIMIT 1";
        try (Connection conn = KoneksiDB.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            if (rs.next()) {
                String lastId = rs.getString("id_tanaman"); // Contoh: TNM-004
                nomorDb = Integer.parseInt(lastId.substring(4));
            }
        } catch (SQLException | NumberFormatException e) {
            throw new RuntimeException("Gagal membuat ID tanaman dari database: " + e.getMessage(), e);
        }

        nomorTerakhir = Math.max(nomorDb, nomorTerakhir) + 1;
        return String.format("TNM-%03d", nomorTerakhir);
    }

    public void tambahTanaman(Tanaman t) {
        if (t == null) {
            throw new IllegalArgumentException("Objek tanaman tidak boleh null.");
        }

        String sql = "INSERT INTO tanaman (id_tanaman, nama_tanaman, jenis_tanaman, umur_hari, luas_lahan, kelembapan_tanah, suhu_udara) "
                   + "VALUES (?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = KoneksiDB.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, t.getIdTanaman());
            stmt.setString(2, t.getNamaTanaman());
            stmt.setString(3, t.getJenisTanaman());
            stmt.setInt(4, t.getUmurHari());
            stmt.setDouble(5, t.getLuasLahan());
            stmt.setDouble(6, t.getLingkungan().getKelembapanTanah());
            stmt.setDouble(7, t.getLingkungan().getSuhuUdara());
            stmt.executeUpdate();

            if (t.getIdTanaman().startsWith("TNM-")) {
                try {
                    int nomorInput = Integer.parseInt(t.getIdTanaman().substring(4));
                    nomorTerakhir = Math.max(nomorTerakhir, nomorInput);
                } catch (NumberFormatException ignored) {
                }
            }

        } catch (SQLException e) {
            throw new RuntimeException("Gagal menyimpan data tanaman ke database: " + e.getMessage(), e);
        }
    }

    public boolean updateTanaman(String idTanaman, String namaBaru, int umurBaru,
                                 double luasBaru, KondisiLingkungan lingkunganBaru) {
        Tanaman target = cariById(idTanaman);
        if (target == null) {
            return false;
        }

        target.setNamaTanaman(namaBaru);
        target.setUmurHari(umurBaru);
        target.setLuasLahan(luasBaru);
        target.setLingkungan(lingkunganBaru);

        String sql = "UPDATE tanaman SET nama_tanaman = ?, umur_hari = ?, luas_lahan = ?, "
                   + "kelembapan_tanah = ?, suhu_udara = ? WHERE id_tanaman = ?";

        try (Connection conn = KoneksiDB.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, target.getNamaTanaman());
            stmt.setInt(2, target.getUmurHari());
            stmt.setDouble(3, target.getLuasLahan());
            stmt.setDouble(4, target.getLingkungan().getKelembapanTanah());
            stmt.setDouble(5, target.getLingkungan().getSuhuUdara());
            stmt.setString(6, idTanaman);
            return stmt.executeUpdate() > 0;

        } catch (SQLException e) {
            throw new RuntimeException("Gagal memperbarui data tanaman: " + e.getMessage(), e);
        }
    }

    public boolean updateKondisiLingkungan(String idTanaman, double kelembapanBaru, double suhuBaru) {
        Tanaman target = cariById(idTanaman);
        if (target == null) {
            return false;
        }

        target.getLingkungan().setKelembapanTanah(kelembapanBaru);
        target.getLingkungan().setSuhuUdara(suhuBaru);

        String sql = "UPDATE tanaman SET kelembapan_tanah = ?, suhu_udara = ? WHERE id_tanaman = ?";

        try (Connection conn = KoneksiDB.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setDouble(1, kelembapanBaru);
            stmt.setDouble(2, suhuBaru);
            stmt.setString(3, idTanaman);
            return stmt.executeUpdate() > 0;

        } catch (SQLException e) {
            throw new RuntimeException("Gagal memperbarui kondisi lingkungan: " + e.getMessage(), e);
        }
    }

    // Hapus berdasarkan index baris tabel (untuk kebutuhan JTable di Frontend GUI)
    public boolean hapusTanaman(int index) {
        List<Tanaman> daftar = getSemuaTanaman();
        if (index < 0 || index >= daftar.size()) {
            return false;
        }
        String idTarget = daftar.get(index).getIdTanaman();
        return hapusTanaman(idTarget);
    }

    // Hapus berdasarkan ID tanaman
    public boolean hapusTanaman(String idTanaman) {
        String sql = "DELETE FROM tanaman WHERE id_tanaman = ?";
        try (Connection conn = KoneksiDB.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, idTanaman);
            return stmt.executeUpdate() > 0;

        } catch (SQLException e) {
            throw new RuntimeException("Gagal menghapus data tanaman: " + e.getMessage(), e);
        }
    }

    public Tanaman cariById(String idTanaman) {
        String sql = "SELECT * FROM tanaman WHERE id_tanaman = ?";
        try (Connection conn = KoneksiDB.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, idTanaman);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToTanaman(rs);
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Gagal mencari data tanaman: " + e.getMessage(), e);
        }
        return null;
    }

    public List<Tanaman> getSemuaTanaman() {
        List<Tanaman> daftarTanaman = new ArrayList<>();
        String sql = "SELECT * FROM tanaman ORDER BY id_tanaman ASC";

        try (Connection conn = KoneksiDB.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                daftarTanaman.add(mapResultSetToTanaman(rs));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Gagal mengambil daftar tanaman: " + e.getMessage(), e);
        }
        return daftarTanaman;
    }

    private Tanaman mapResultSetToTanaman(ResultSet rs) throws SQLException {
        String id = rs.getString("id_tanaman");
        String nama = rs.getString("nama_tanaman");
        String jenis = rs.getString("jenis_tanaman");
        int umur = rs.getInt("umur_hari");
        double luas = rs.getDouble("luas_lahan");
        double kelembapan = rs.getDouble("kelembapan_tanah");
        double suhu = rs.getDouble("suhu_udara");

        KondisiLingkungan env = new KondisiLingkungan(kelembapan, suhu);
        if ("Tanaman Sayur".equalsIgnoreCase(jenis)) {
            return new TanamanSayur(id, nama, umur, luas, env);
        } else {
            return new TanamanBuah(id, nama, umur, luas, env);
        }
    }

    public int getJumlahTanaman() {
        return getSemuaTanaman().size();
    }

    public int getJumlahSayur() {
        int count = 0;
        for (Tanaman t : getSemuaTanaman()) {
            if (t instanceof TanamanSayur) {
                count++;
            }
        }
        return count;
    }

    public int getJumlahBuah() {
        int count = 0;
        for (Tanaman t : getSemuaTanaman()) {
            if (t instanceof TanamanBuah) {
                count++;
            }
        }
        return count;
    }

    public double getRataRataSuhu() {
        List<Tanaman> list = getSemuaTanaman();
        if (list.isEmpty()) return 0.0;
        double total = 0.0;
        for (Tanaman t : list) {
            total += t.getLingkungan().getSuhuUdara();
        }
        return total / list.size();
    }

    public double getRataRataKelembapan() {
        List<Tanaman> list = getSemuaTanaman();
        if (list.isEmpty()) return 0.0;
        double total = 0.0;
        for (Tanaman t : list) {
            total += t.getLingkungan().getKelembapanTanah();
        }
        return total / list.size();
    }

    public int getJumlahPerluTindakanSegera() {
        int count = 0;
        for (Tanaman t : getSemuaTanaman()) {
            if (t.isButuhTindakanSegera()) {
                count++;
            }
        }
        return count;
    }

    public String getRingkasanRekomendasiDashboard() {
        List<Tanaman> list = getSemuaTanaman();
        if (list.isEmpty()) {
            return "Belum ada data tanaman. Tambahkan tanaman di menu Manajemen Tanaman.";
        }
        int kritis = getJumlahPerluTindakanSegera();
        if (kritis == 0) {
            return "Seluruh tanaman (" + list.size() + ") berada dalam kondisi lingkungan ideal.";
        }
        return "PERHATIAN: Terdapat " + kritis + " dari " + list.size()
                + " tanaman yang membutuhkan tindakan perawatan segera!";
    }
}
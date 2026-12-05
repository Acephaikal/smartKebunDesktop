package service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import model.KondisiLingkungan;
import model.Tanaman;
import model.TanamanBuah;
import model.TanamanSayur;

public class KebunManager {
    private final List<Tanaman> daftarTanaman = new ArrayList<>();
    private int urutanId = 1;

    public String generateIdTanaman() {
        return String.format("TNM-%03d", urutanId++);
    }

    public void tambahTanaman(Tanaman tanaman) {
        if (tanaman == null) {
            throw new IllegalArgumentException("Objek tanaman tidak boleh null.");
        }
        daftarTanaman.add(tanaman);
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
        return true;
    }

    public boolean updateKondisiLingkungan(String idTanaman, double kelembapanBaru, double suhuBaru) {
        Tanaman target = cariById(idTanaman);
        if (target == null) {
            return false;
        }
        target.getLingkungan().setKelembapanTanah(kelembapanBaru);
        target.getLingkungan().setSuhuUdara(suhuBaru);
        return true;
    }

    public boolean hapusTanaman(String idTanaman) {
        Tanaman target = cariById(idTanaman);
        if (target != null) {
            return daftarTanaman.remove(target);
        }
        return false;
    }

    public Tanaman cariById(String idTanaman) {
        for (Tanaman t : daftarTanaman) {
            if (t.getIdTanaman().equalsIgnoreCase(idTanaman)) {
                return t;
            }
        }
        return null;
    }

    public List<Tanaman> getSemuaTanaman() {
        return Collections.unmodifiableList(daftarTanaman);
    }

    // --- Method Ringkasan untuk Halaman Dashboard ---

    public int getJumlahTanaman() {
        return daftarTanaman.size();
    }

    public int getJumlahSayur() {
        int count = 0;
        for (Tanaman t : daftarTanaman) {
            if (t instanceof TanamanSayur) {
                count++;
            }
        }
        return count;
    }

    public int getJumlahBuah() {
        int count = 0;
        for (Tanaman t : daftarTanaman) {
            if (t instanceof TanamanBuah) {
                count++;
            }
        }
        return count;
    }

    public double getRataRataSuhu() {
        if (daftarTanaman.isEmpty()) return 0.0;
        double total = 0.0;
        for (Tanaman t : daftarTanaman) {
            total += t.getLingkungan().getSuhuUdara();
        }
        return total / daftarTanaman.size();
    }

    public double getRataRataKelembapan() {
        if (daftarTanaman.isEmpty()) return 0.0;
        double total = 0.0;
        for (Tanaman t : daftarTanaman) {
            total += t.getLingkungan().getKelembapanTanah();
        }
        return total / daftarTanaman.size();
    }

    public int getJumlahPerluTindakanSegera() {
        int count = 0;
        for (Tanaman t : daftarTanaman) {
            if (t.isButuhTindakanSegera()) {
                count++;
            }
        }
        return count;
    }

    public String getRingkasanRekomendasiDashboard() {
        if (daftarTanaman.isEmpty()) {
            return "Belum ada data tanaman. Tambahkan tanaman di menu Manajemen Tanaman.";
        }
        int kritis = getJumlahPerluTindakanSegera();
        if (kritis == 0) {
            return "Seluruh tanaman (" + daftarTanaman.size() + ") berada dalam kondisi lingkungan ideal.";
        }
        return "PERHATIAN: Terdapat " + kritis + " dari " + daftarTanaman.size()
                + " tanaman yang membutuhkan tindakan perawatan segera!";
    }
}
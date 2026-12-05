package service;

import java.io.File;
import java.io.IOException;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.util.List;
import model.RiwayatAnalisis;

/**
 * STUB untuk frontend: menulis berkas CSV supaya tombol Export bisa diuji.
 * Backend (teman) mengganti isinya dengan penulis .xlsx dan mengubah EKSTENSI menjadi "xlsx".
 * Nama class, EKSTENSI, dan signature method JANGAN diubah.
 */
public class ExportService {
    public static final String EKSTENSI = "csv";

    public void exportRiwayat(List<RiwayatAnalisis> data, File tujuan) throws IOException {
        try (PrintWriter out = new PrintWriter(tujuan, StandardCharsets.UTF_8)) {
            out.write('\uFEFF'); // BOM agar Excel membaca UTF-8
            out.println("ID;Waktu;ID Tanaman;Nama;Jenis;Kelembapan (%);Suhu (C);Air (L);Jadwal;Pupuk;Rekomendasi");
            for (RiwayatAnalisis r : data) {
                out.println(String.join(";",
                        r.getIdRiwayat(), r.getWaktuAnalisis(), r.getIdTanaman(), r.getNamaTanaman(),
                        r.getJenisTanaman(), String.valueOf(r.getKelembapanTanah()),
                        String.valueOf(r.getSuhuUdara()), String.valueOf(r.getKebutuhanAir()),
                        r.getJadwalPenyiraman(), r.getPemupukan(), r.getRekomendasi()));
            }
        }
    }
}

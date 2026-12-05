package service;

import java.io.BufferedWriter;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStreamWriter;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Locale;
import model.RiwayatAnalisis;

public class ExportService {

    public static final String EKSTENSI = "csv";

    public void exportRiwayat(List<RiwayatAnalisis> data, File tujuan) throws IOException {
        if (tujuan == null) {
            throw new IOException("File tujuan export tidak boleh null.");
        }

        boolean modeTxt = EKSTENSI.equalsIgnoreCase("txt")
                || tujuan.getName().toLowerCase(Locale.ROOT).endsWith(".txt");

        try (BufferedWriter writer = new BufferedWriter(
                new OutputStreamWriter(new FileOutputStream(tujuan), StandardCharsets.UTF_8))) {

            if (modeTxt) {
                tulisFormatTxt(writer, data);
            } else {
                tulisFormatCsv(writer, data);
            }
        }
    }

    private void tulisFormatCsv(BufferedWriter writer, List<RiwayatAnalisis> data) throws IOException {
        writer.write("ID,Waktu,ID Tanaman,Nama,Jenis,Kelembapan,Suhu,Air,Jadwal,Pupuk,Rekomendasi");
        writer.newLine();

        if (data == null) return;

        for (RiwayatAnalisis r : data) {
            String baris = String.join(",",
                    escapeCsv(r.getIdRiwayat()),
                    escapeCsv(r.getWaktuAnalisis()),
                    escapeCsv(r.getIdTanaman()),
                    escapeCsv(r.getNamaTanaman()),
                    escapeCsv(r.getJenisTanaman()),
                    String.format(Locale.US, "%.1f%%", r.getKelembapanTanah()),
                    String.format(Locale.US, "%.1f C", r.getSuhuUdara()),
                    String.format(Locale.US, "%.1f L", r.getKebutuhanAir()),
                    escapeCsv(r.getJadwalPenyiraman()),
                    escapeCsv(r.getPemupukan()),
                    escapeCsv(r.getRekomendasi())
            );
            writer.write(baris);
            writer.newLine();
        }
    }

    private void tulisFormatTxt(BufferedWriter writer, List<RiwayatAnalisis> data) throws IOException {
        writer.write("==========================================================================");
        writer.newLine();
        writer.write("LAPORAN RIWAYAT ANALISIS TANAMAN - SMARTKEBUN");
        writer.newLine();
        writer.write("==========================================================================");
        writer.newLine();

        if (data == null || data.isEmpty()) {
            writer.write("Belum ada data riwayat analisis.");
            writer.newLine();
            return;
        }

        for (RiwayatAnalisis r : data) {
            writer.write("ID          : " + r.getIdRiwayat());
            writer.newLine();
            writer.write("Waktu       : " + r.getWaktuAnalisis());
            writer.newLine();
            writer.write("ID Tanaman  : " + r.getIdTanaman());
            writer.newLine();
            writer.write("Nama        : " + r.getNamaTanaman());
            writer.newLine();
            writer.write("Jenis       : " + r.getJenisTanaman());
            writer.newLine();
            writer.write(String.format(Locale.US, "Kelembapan  : %.1f%%", r.getKelembapanTanah()));
            writer.newLine();
            writer.write(String.format(Locale.US, "Suhu        : %.1f C", r.getSuhuUdara()));
            writer.newLine();
            writer.write(String.format(Locale.US, "Air         : %.1f Liter/hari", r.getKebutuhanAir()));
            writer.newLine();
            writer.write("Jadwal      : " + r.getJadwalPenyiraman());
            writer.newLine();
            writer.write("Pupuk       : " + r.getPemupukan());
            writer.newLine();
            writer.write("Rekomendasi : " + r.getRekomendasi());
            writer.newLine();
            writer.write("--------------------------------------------------------------------------");
            writer.newLine();
        }
    }

    private String escapeCsv(String nilai) {
        if (nilai == null) return "";
        if (nilai.contains(",") || nilai.contains("\"") || nilai.contains("\n")) {
            return "\"" + nilai.replace("\"", "\"\"") + "\"";
        }
        return nilai;
    }
}
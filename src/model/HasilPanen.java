package model;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

/** Hasil perhitungan estimasi waktu dan jumlah panen untuk satu tanaman. */
public class HasilPanen {

    public enum Status {
        TUMBUH("Tumbuh"),
        SEGERA("Segera panen"),
        SIAP("Siap panen");

        private final String label;

        Status(String label) { this.label = label; }

        public String getLabel() { return label; }
    }

    private static final DateTimeFormatter FORMAT_TANGGAL =
            DateTimeFormatter.ofPattern("d MMM yyyy", Locale.forLanguageTag("id-ID"));

    private final LocalDate tanggalPanen;
    private final int sisaHari;
    private final Status status;
    private final double estimasiKg;

    public HasilPanen(LocalDate tanggalPanen, int sisaHari, Status status, double estimasiKg) {
        this.tanggalPanen = tanggalPanen;
        this.sisaHari = sisaHari;
        this.status = status;
        this.estimasiKg = estimasiKg;
    }

    public LocalDate getTanggalPanen() { return tanggalPanen; }
    public int getSisaHari() { return sisaHari; }
    public Status getStatus() { return status; }
    public double getEstimasiKg() { return estimasiKg; }

    public String getTanggalPanenFormatted() {
        return tanggalPanen.format(FORMAT_TANGGAL);
    }

    /** Kalimat ringkas untuk ditampilkan di hasil analisis. */
    public String ringkasan() {
        String waktu;
        if (sisaHari > 0) {
            waktu = getTanggalPanenFormatted() + " (" + sisaHari + " hari lagi)";
        } else if (sisaHari == 0) {
            waktu = "hari ini";
        } else {
            waktu = "sudah lewat " + (-sisaHari) + " hari dari perkiraan";
        }
        return String.format(Locale.forLanguageTag("id-ID"),
                "Estimasi panen  : %s | Hasil sekitar %.1f kg", waktu, estimasiKg);
    }
}

package service;

import java.time.LocalDate;
import model.HasilPanen;
import model.ItemKatalog;
import model.Tanaman;
import model.TanamanSayur;

/** Menghitung estimasi tanggal panen dan hasil panen (kg) tanpa perlu sensor IoT. */
public class PanenService {
    private static final int HARI_SEGERA_PANEN = 7;

    // Nilai cadangan bila nama tanaman tidak ada di katalog (asumsi, bukan data sumber).
    private static final int MASA_SAYUR_DEFAULT = 35;
    private static final int MASA_BUAH_DEFAULT = 90;
    private static final double HASIL_SAYUR_DEFAULT = 1.5;
    private static final double HASIL_BUAH_DEFAULT = 2.0;

    private final KatalogTanaman katalog;

    public PanenService(KatalogTanaman katalog) {
        this.katalog = katalog;
    }

    public HasilPanen hitung(Tanaman tanaman) {
        boolean sayur = tanaman instanceof TanamanSayur;
        ItemKatalog item = katalog.cari(tanaman.getNamaTanaman()).orElse(null);

        int masaPanen = item != null ? item.getMasaPanenHari()
                : (sayur ? MASA_SAYUR_DEFAULT : MASA_BUAH_DEFAULT);
        double hasilPerM2 = item != null ? item.getHasilKgPerM2()
                : (sayur ? HASIL_SAYUR_DEFAULT : HASIL_BUAH_DEFAULT);

        int sisaHari = masaPanen - tanaman.getUmurHari();
        HasilPanen.Status status;
        if (sisaHari <= 0) {
            status = HasilPanen.Status.SIAP;
        } else if (sisaHari <= HARI_SEGERA_PANEN) {
            status = HasilPanen.Status.SEGERA;
        } else {
            status = HasilPanen.Status.TUMBUH;
        }

        return new HasilPanen(LocalDate.now().plusDays(sisaHari), sisaHari,
                status, tanaman.getLuasLahan() * hasilPerM2);
    }
}

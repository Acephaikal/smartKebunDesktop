package service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import model.ItemKatalog;

/**
 * Katalog patokan masa panen dan hasil per m².
 *
 * CATATAN: angka di bawah adalah PERKIRAAN AWAL untuk keperluan prototipe.
 * Sebelum masuk laporan, cocokkan dengan sumber yang bisa dikutip
 * (mis. Kementan, BPTP, Balai Penelitian Tanaman Sayuran) lalu cantumkan di daftar pustaka.
 */
public class KatalogTanaman {
    private static final List<ItemKatalog> DAFTAR = buatDaftar();

    private static List<ItemKatalog> buatDaftar() {
        List<ItemKatalog> d = new ArrayList<>();
        d.add(new ItemKatalog("Kangkung", "Tanaman Sayur", 30, 2.0));
        d.add(new ItemKatalog("Bayam", "Tanaman Sayur", 30, 1.5));
        d.add(new ItemKatalog("Sawi Hijau", "Tanaman Sayur", 35, 2.0));
        d.add(new ItemKatalog("Selada", "Tanaman Sayur", 40, 1.5));
        d.add(new ItemKatalog("Tomat", "Tanaman Buah", 90, 3.0));
        d.add(new ItemKatalog("Cabai Rawit", "Tanaman Buah", 100, 0.8));
        d.add(new ItemKatalog("Semangka", "Tanaman Buah", 75, 2.5));
        d.add(new ItemKatalog("Melon", "Tanaman Buah", 70, 2.0));
        return Collections.unmodifiableList(d);
    }

    public List<ItemKatalog> getSemua() {
        return DAFTAR;
    }

    /** Mencari berdasarkan nama (tanpa memperhatikan huruf besar/kecil). */
    public Optional<ItemKatalog> cari(String nama) {
        if (nama == null) return Optional.empty();
        String kunci = nama.trim();
        for (ItemKatalog item : DAFTAR) {
            if (item.getNama().equalsIgnoreCase(kunci)) {
                return Optional.of(item);
            }
        }
        return Optional.empty();
    }
}

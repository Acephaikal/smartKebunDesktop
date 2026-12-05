package service;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import model.DataCuaca;
import model.Lokasi;

/**
 * STUB untuk frontend. Mengembalikan data SIMULASI supaya tampilan bisa diuji tanpa internet.
 * Backend (teman) mengganti isi class ini dengan pemanggilan Open-Meteo,
 * dan mengisi simulasi=false pada DataCuaca. Nama class dan signature method JANGAN diubah.
 */
public class CuacaService {

    public List<Lokasi> cariLokasi(String kataKunci) throws Exception {
        String q = kataKunci == null ? "" : kataKunci.trim().toLowerCase(Locale.ROOT);
        List<Lokasi> semua = new ArrayList<>();
        semua.add(new Lokasi("Tasikmalaya", "Jawa Barat", -7.3274, 108.2207));
        semua.add(new Lokasi("Bandung", "Jawa Barat", -6.9175, 107.6191));
        semua.add(new Lokasi("Garut", "Jawa Barat", -7.2279, 107.9087));
        semua.add(new Lokasi("Ciamis", "Jawa Barat", -7.3258, 108.3534));
        semua.add(new Lokasi("Jakarta", "DKI Jakarta", -6.2088, 106.8456));
        List<Lokasi> hasil = new ArrayList<>();
        for (Lokasi l : semua) {
            if (l.getNama().toLowerCase(Locale.ROOT).contains(q)) {
                hasil.add(l);
            }
        }
        return hasil;
    }

    public DataCuaca ambilCuaca(double latitude, double longitude) throws Exception {
        LocalDateTime sekarang = LocalDateTime.now();
        double jam = sekarang.getHour() + sekarang.getMinute() / 60.0;
        double suhu = 25.5 + 5.0 * Math.sin(Math.PI * (jam - 8) / 12.0);
        double lembapUdara = Math.max(45, Math.min(95, 92 - (suhu - 22) * 3.0));
        double hujan = (sekarang.getDayOfMonth() % 3 == 0) ? 2.4 : 0.0;
        double lembapTanah = Math.max(30, Math.min(85, 52 + hujan * 6 + (lembapUdara - 70) * 0.3));
        String kondisi = hujan > 0 ? "Hujan ringan" : (lembapUdara > 80 ? "Berawan" : "Cerah berawan");
        return new DataCuaca(Math.round(suhu * 10) / 10.0, Math.round(lembapUdara),
                hujan, Math.round(lembapTanah), kondisi,
                sekarang.format(DateTimeFormatter.ofPattern("HH:mm")), true);
    }
}

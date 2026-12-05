package model;

/** Hasil pencarian lokasi (kota/kabupaten) beserta koordinatnya. */
public class Lokasi {
    private final String nama;
    private final String wilayah;
    private final double latitude;
    private final double longitude;

    public Lokasi(String nama, String wilayah, double latitude, double longitude) {
        this.nama = nama;
        this.wilayah = wilayah;
        this.latitude = latitude;
        this.longitude = longitude;
    }

    public String getNama() { return nama; }
    public String getWilayah() { return wilayah; }
    public double getLatitude() { return latitude; }
    public double getLongitude() { return longitude; }

    @Override
    public String toString() {
        return (wilayah == null || wilayah.isBlank()) ? nama : nama + ", " + wilayah;
    }
}

package service;

import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import model.DataCuaca;
import model.Lokasi;

public class CuacaService {

    private static final String GEOCODING_URL = "https://geocoding-api.open-meteo.com/v1/search";
    private static final String FORECAST_URL = "https://api.open-meteo.com/v1/forecast";

    private final HttpClient httpClient;

    public CuacaService() {
        this.httpClient = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(10))
                .followRedirects(HttpClient.Redirect.NORMAL)
                .build();
    }

    public List<Lokasi> cariLokasi(String kataKunci) throws Exception {
        if (kataKunci == null || kataKunci.trim().isEmpty()) {
            return new ArrayList<>();
        }

        String encodedQuery = URLEncoder.encode(kataKunci.trim(), StandardCharsets.UTF_8);
        String url = GEOCODING_URL + "?name=" + encodedQuery + "&count=10&language=id&format=json";

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .header("Accept", "application/json")
                .timeout(Duration.ofSeconds(10))
                .GET()
                .build();

        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
        if (response.statusCode() != 200) {
            throw new Exception("Gagal mencari lokasi dari Open-Meteo (HTTP " + response.statusCode() + ")");
        }

        return parseDaftarLokasi(response.body());
    }

    public DataCuaca ambilCuaca(double latitude, double longitude) throws Exception {
        String url = String.format(
                Locale.US,
                "%s?latitude=%.6f&longitude=%.6f&current=temperature_2m,relative_humidity_2m,precipitation,weather_code,soil_moisture_0_to_1cm&timezone=auto",
                FORECAST_URL, latitude, longitude
        );

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .header("Accept", "application/json")
                .timeout(Duration.ofSeconds(10))
                .GET()
                .build();

        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
        if (response.statusCode() != 200) {
            throw new Exception("Gagal mengambil data cuaca dari Open-Meteo (HTTP " + response.statusCode() + ")");
        }

        return parseDataCuaca(response.body());
    }

    private List<Lokasi> parseDaftarLokasi(String json) {
        List<Lokasi> hasil = new ArrayList<>();
        String resultsArray = extractJsonArray(json, "results");
        if (resultsArray == null) {
            return hasil;
        }

        for (String obj : splitJsonObjects(resultsArray)) {
            String nama = extractString(obj, "name");
            String wilayah = extractString(obj, "admin1");
            String negara = extractString(obj, "country");
            Double lat = extractDouble(obj, "latitude");
            Double lon = extractDouble(obj, "longitude");

            if (nama != null && lat != null && lon != null) {
                List<String> bagianWilayah = new ArrayList<>();
                if (wilayah != null && !wilayah.isBlank()) bagianWilayah.add(wilayah);
                if (negara != null && !negara.isBlank()) bagianWilayah.add(negara);

                hasil.add(new Lokasi(nama, String.join(", ", bagianWilayah), lat, lon));
            }
        }
        return hasil;
    }

    private DataCuaca parseDataCuaca(String json) throws Exception {
        String currentObj = extractJsonObject(json, "current");
        if (currentObj == null) {
            throw new Exception("Format respons cuaca Open-Meteo tidak valid.");
        }

        Double suhu = extractDouble(currentObj, "temperature_2m");
        Double kelembapanUdara = extractDouble(currentObj, "relative_humidity_2m");
        Double curahHujan = extractDouble(currentObj, "precipitation");
        Double weatherCode = extractDouble(currentObj, "weather_code");
        Double soilMoistureM3 = extractDouble(currentObj, "soil_moisture_0_to_1cm");
        String waktuApi = extractString(currentObj, "time");

        double suhuFinal = (suhu != null) ? suhu : 28.0;
        double kelembapanUdaraFinal = (kelembapanUdara != null) ? kelembapanUdara : 70.0;
        double hujanFinal = (curahHujan != null) ? curahHujan : 0.0;
        int kodeCuaca = (weatherCode != null) ? weatherCode.intValue() : 0;

        double estimasiKelembapanTanah;
        if (soilMoistureM3 != null) {
            estimasiKelembapanTanah = (soilMoistureM3 / 0.45) * 100.0;
        } else {
            estimasiKelembapanTanah = (0.65 * kelembapanUdaraFinal) + (hujanFinal * 5.0);
        }
        estimasiKelembapanTanah = Math.max(0.0, Math.min(100.0, Math.round(estimasiKelembapanTanah * 10.0) / 10.0));

        String kondisi = terjemahkanKodeCuaca(kodeCuaca);
        String waktuPengamatan = (waktuApi != null && !waktuApi.isBlank())
                ? waktuApi.replace("T", " ")
                : LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"));
        boolean simulasi = false;

        return new DataCuaca(
                suhuFinal,
                kelembapanUdaraFinal,
                hujanFinal,
                estimasiKelembapanTanah,
                kondisi,
                waktuPengamatan,
                simulasi
        );
    }

    private String terjemahkanKodeCuaca(int code) {
        if (code == 0) return "Cerah";
        if (code <= 3) return "Cerah Berawan";
        if (code == 45 || code == 48) return "Berkabut";
        if (code >= 51 && code <= 67) return "Hujan Ringan - Sedang";
        if (code >= 71 && code <= 77) return "Hujan Es / Salju";
        if (code >= 80 && code <= 82) return "Hujan Lebat";
        if (code >= 95) return "Hujan Petir";
        return "Berawan";
    }

    private String extractJsonArray(String json, String key) {
        String token = "\"" + key + "\":";
        int idx = json.indexOf(token);
        if (idx == -1) return null;
        int start = json.indexOf('[', idx + token.length());
        if (start == -1) return null;
        int depth = 0;
        boolean inQuotes = false;
        for (int i = start; i < json.length(); i++) {
            char c = json.charAt(i);
            if (c == '"' && (i == 0 || json.charAt(i - 1) != '\\')) inQuotes = !inQuotes;
            if (!inQuotes) {
                if (c == '[') depth++;
                else if (c == ']') {
                    depth--;
                    if (depth == 0) return json.substring(start + 1, i);
                }
            }
        }
        return null;
    }

    private String extractJsonObject(String json, String key) {
        String token = "\"" + key + "\":";
        int idx = json.indexOf(token);
        if (idx == -1) return null;
        int start = json.indexOf('{', idx + token.length());
        if (start == -1) return null;
        int depth = 0;
        boolean inQuotes = false;
        for (int i = start; i < json.length(); i++) {
            char c = json.charAt(i);
            if (c == '"' && (i == 0 || json.charAt(i - 1) != '\\')) inQuotes = !inQuotes;
            if (!inQuotes) {
                if (c == '{') depth++;
                else if (c == '}') {
                    depth--;
                    if (depth == 0) return json.substring(start, i + 1);
                }
            }
        }
        return null;
    }

    private List<String> splitJsonObjects(String arrayContent) {
        List<String> objects = new ArrayList<>();
        int depth = 0;
        int start = -1;
        boolean inQuotes = false;
        for (int i = 0; i < arrayContent.length(); i++) {
            char c = arrayContent.charAt(i);
            if (c == '"' && (i == 0 || arrayContent.charAt(i - 1) != '\\')) inQuotes = !inQuotes;
            if (!inQuotes) {
                if (c == '{') {
                    if (depth == 0) start = i;
                    depth++;
                } else if (c == '}') {
                    depth--;
                    if (depth == 0 && start != -1) {
                        objects.add(arrayContent.substring(start, i + 1));
                        start = -1;
                    }
                }
            }
        }
        return objects;
    }

    private String extractString(String obj, String key) {
        Pattern p = Pattern.compile("\"" + Pattern.quote(key) + "\"\\s*:\\s*\"((?:[^\"\\\\]|\\\\.)*)\"");
        Matcher m = p.matcher(obj);
        return m.find() ? m.group(1) : null;
    }

    private Double extractDouble(String obj, String key) {
        Pattern p = Pattern.compile("\"" + Pattern.quote(key) + "\"\\s*:\\s*(-?\\d+(?:\\.\\d+)?)");
        Matcher m = p.matcher(obj);
        return m.find() ? Double.parseDouble(m.group(1)) : null;
    }
}
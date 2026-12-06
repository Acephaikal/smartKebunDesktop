# SmartKebunDesktop

Aplikasi desktop untuk mengelola kebun: mencatat tanaman, memantau cuaca,
menganalisis kebutuhan perawatan, dan menyimpan riwayat analisis.
Dibuat untuk tugas UAS Pemrograman Berorientasi Objek.

## Fitur
- Dashboard: cuaca lokasi, statistik kebun, daftar tanaman yang perlu perhatian
- Tanaman: tambah, ubah, hapus, katalog tanaman, perkiraan panen
- Analisis: kebutuhan air, jadwal siram, pemupukan, rekomendasi
- Riwayat: tabel analisis, pencarian, hapus, ekspor CSV

## Teknologi
- Java Swing, NetBeans (JDK 26)
- MySQL/MariaDB + JDBC (`mysql-connector-j` di folder `lib`)
- API Open-Meteo (cuaca dan pencarian lokasi, perlu internet)

## Struktur Project
```
src/
 â”œâ”€ Main.java
 â”œâ”€ model/     (Tanaman, TanamanSayur, TanamanBuah, KondisiLingkungan, ...)
 â”œâ”€ service/   (KebunManager, AnalisisService, CuacaService, ...)
 â””â”€ view/      (MainFrame, DashboardPanel, ManajemenPanel, RiwayatPanel, ...)
database/      (db_smartkebun.sql)
docs/          (diagram UML dalam format PlantUML)
```

## Cara Menjalankan
1. Jalankan MySQL/MariaDB (contoh: XAMPP), host `localhost:3306`, user `root`, tanpa password.
2. Buka phpMyAdmin, buat database baru bernama `db_smartkebun`
   (collation `utf8mb4_general_ci`).
3. Pilih database tersebut, lalu Import file `database/db_smartkebun.sql`.
4. Buka project di NetBeans (File > Open Project).
5. Pastikan `mysql-connector-j` dari folder `lib` ada di Libraries.
6. Jalankan `Main.java`.

## Diagram
Semua diagram ada di folder `docs/` (format `.puml`, bisa dirender di plantuml.com).

## Anggota Tim
- Anggota 1: Backend dan OOP, [ISI nama]
- Anggota 2: Frontend dan GUI, [ISI nama]
- Anggota 3: OOA/OOD, dokumentasi, dan QA, Acephaikal

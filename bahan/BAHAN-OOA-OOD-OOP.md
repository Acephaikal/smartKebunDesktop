# Bahan Laporan UAS PBO - SmartKebunDesktop (Tema D09)

Semua isi diambil dari kode di repo (branch main). Bagian [ISI] harus dilengkapi tim.

---
## A. BAHAN BAB I - PENDAHULUAN

**Latar belakang (poin):** pengelolaan kebun masih manual; keputusan siram dan pupuk sering berdasarkan perkiraan; kondisi tanah, suhu, dan cuaca perlu dipantau; riwayat perawatan jarang tercatat.

**Rumusan masalah (poin):**
1. Bagaimana mencatat dan mengelola data tanaman beserta kondisi lingkungannya?
2. Bagaimana menghitung kebutuhan air, jadwal siram, pupuk, dan rekomendasi tindakan secara otomatis?
3. Bagaimana menyimpan dan menelusuri hasil analisis?
4. Bagaimana menerapkan prinsip PBO pada aplikasi tersebut?

**Tujuan:** membangun aplikasi desktop Java Swing untuk manajemen pertanian cerdas (tema D09) dengan penerapan Encapsulation, Inheritance, Polymorphism, Abstraction lewat tahap OOA, OOD, OOP.

**Batasan:** satu pengguna tanpa login; data tanaman diinput manual; cuaca dari API Open-Meteo (butuh internet); penyimpanan MySQL/MariaDB; jenis tanaman hanya Sayur dan Buah.

**Teknologi:** Java Swing, NetBeans, JDK [ISI], MySQL/MariaDB (XAMPP), JDBC mysql-connector-j, API Open-Meteo, Git/GitHub, PlantUML.

---
## B. BAHAN BAB II - OOA

### B1. Aktor
| Aktor | Peran |
|---|---|
| Pengguna (petani/pengelola kebun) | Aktor utama. Mengelola tanaman, menjalankan analisis, melihat riwayat, mengatur lokasi cuaca. |
| API Open-Meteo | Aktor sistem eksternal. Menyediakan data lokasi dan cuaca. |
| Database MySQL | Penyimpanan (bukan aktor manusia). |

### B2. Aturan bisnis
| ID | Aturan |
|---|---|
| AB-01 | Kebutuhan air Sayur = luas x 3 L/hari; x1,5 bila kelembapan tanah < 60%. |
| AB-02 | Kebutuhan air Buah = luas x 5 L/hari; x1,4 bila kelembapan tanah < 45%. |
| AB-03 | Sayur perlu tindakan segera bila kelembapan < 60 atau > 85, atau suhu > 32 C. |
| AB-04 | Buah perlu tindakan segera bila kelembapan < 45 atau > 80, atau suhu > 35 C. |
| AB-05 | Jadwal siram Sayur: 3x sehari bila kelembapan < 50 atau suhu > 32; selain itu 2x sehari. |
| AB-06 | Jadwal siram Buah: 2x sehari bila kelembapan < 45 atau suhu > 35; selain itu 1x sehari. |
| AB-07 | Pupuk Sayur = luas x 15 gr; umur < 14 hari organik cair, 14-30 hari urea/nitrogen, lebih dari itu berhenti. |
| AB-08 | Pupuk Buah = luas x 25 gr; umur < 30 hari NPK seimbang, 30-74 hari kalium & fosfat, 75 hari ke atas organik ringan. |
| AB-09 | Sisa hari panen = masa panen (katalog) - umur. Sisa <= 0 SIAP, <= 7 SEGERA, selain itu TUMBUH. |
| AB-10 | Bila nama tanaman tidak ada di katalog: Sayur 35 hari / 1,5 kg per m2; Buah 90 hari / 2,0 kg per m2. |
| AB-11 | Validasi: nama wajib; luas > 0; kelembapan 0-100; suhu -10 sampai 60 C; tanggal tanam tidak di masa depan; umur tidak negatif. |
| AB-12 | ID tanaman otomatis TNM-001 dst; ID riwayat otomatis ANL-001 dst. |
| AB-13 | Jenis tanaman tidak dapat diubah setelah dibuat. |
| AB-14 | Riwayat disimpan sebagai salinan data (tanpa foreign key), sehingga tetap ada walau tanaman dihapus. |
| AB-15 | Aksi hapus dan terapkan cuaca wajib konfirmasi. |

### B3. Kebutuhan
Fungsional F-01 sampai F-16 dan nonfungsional N-01 sampai N-09: pakai tabel yang sudah dibuat di chat sebelumnya (soal minta min. 8 dan 3, sudah terpenuhi).

### B4. Use Case Diagram
File: `docs/usecase.puml`

### B5. Use Case Scenario

**UCS-01 Menambah Tanaman**
| | |
|---|---|
| Aktor | Pengguna |
| Prakondisi | Aplikasi berjalan, database terhubung, halaman Tanaman terbuka. |
| Pascakondisi | Tanaman baru tersimpan di tabel `tanaman` dan tampil di daftar. |
| Skenario utama | 1. Pengguna (opsional) memilih tanaman dari katalog, nama dan jenis terisi otomatis. 2. Pengguna mengisi nama, jenis, tanggal tanam, luas, kelembapan, suhu. 3. Klik "Tambah tanaman". 4. Sistem memvalidasi input. 5. Sistem membuat ID TNM-xxx. 6. Sistem menyimpan ke database. 7. Sistem menampilkan pesan sukses dan memuat ulang tabel. |
| Skenario alternatif | 4a. Input tidak valid: sistem menampilkan peringatan dan memindahkan fokus ke kolom salah, kembali ke langkah 2. 6a. Database gagal: sistem menampilkan pesan error, data tidak tersimpan. |

**UCS-02 Menganalisis Tanaman dan Menyimpan ke Riwayat**
| | |
|---|---|
| Aktor | Pengguna |
| Prakondisi | Minimal satu tanaman sudah ada. |
| Pascakondisi | Satu baris baru ANL-xxx tersimpan di `riwayat_analisis`; hasil tampil di layar. |
| Skenario utama | 1. Pengguna memilih satu baris tanaman. 2. Klik "Analisis dan simpan ke riwayat". 3. Sistem menghitung kebutuhan air, jadwal siram, pemupukan, rekomendasi (sesuai jenis tanaman). 4. Sistem membuat ID riwayat dan menyimpan ke database. 5. Sistem menghitung perkiraan panen. 6. Sistem menampilkan hasil dan pesan "tersimpan di Riwayat". |
| Skenario alternatif | 1a. Tidak ada baris dipilih: tombol Analisis nonaktif. 4a. Database gagal: tampil "Analisis gagal" dan penyebabnya. |

**UCS-03 Melihat dan Mengelola Riwayat**
| | |
|---|---|
| Aktor | Pengguna |
| Prakondisi | Aplikasi berjalan. |
| Pascakondisi | Riwayat tampil; bila dipilih, data terhapus atau terekspor. |
| Skenario utama | 1. Pengguna klik menu Riwayat. 2. Sistem memuat riwayat dari database dan menampilkannya di tabel. 3. (Opsional) Pengguna mengetik kata kunci, tabel tersaring. 4. (Opsional) Pengguna menghapus satu riwayat atau seluruhnya setelah konfirmasi. 5. (Opsional) Pengguna mengekspor ke CSV lewat dialog simpan. |
| Skenario alternatif | 2a. Belum ada riwayat: tampil pesan "Belum ada riwayat". 2b. Database gagal: tampil pesan error. 5a. File sudah ada: sistem meminta konfirmasi timpa. |

**UCS-04 Menerapkan Cuaca ke Semua Tanaman**
| | |
|---|---|
| Aktor | Pengguna, API Open-Meteo |
| Prakondisi | Cuaca lokasi sudah tampil di Dashboard. |
| Pascakondisi | Suhu (dan opsional kelembapan tanah) semua tanaman diperbarui. |
| Skenario utama | 1. Pengguna mencari kota dan memilih lokasi. 2. Sistem mengambil cuaca dari API dan menampilkannya. 3. Pengguna klik "Terapkan ke semua tanaman". 4. Sistem meminta konfirmasi. 5. Pengguna setuju. 6. Sistem memperbarui tiap tanaman di database. 7. Sistem menampilkan jumlah tanaman diperbarui dan memuat ulang Dashboard. |
| Skenario alternatif | 2a. Internet mati: tampil "Cuaca belum tersedia". 5a. Pengguna batal: tidak ada perubahan. |

### B6. Identifikasi objek dan kelas konseptual
Kata benda dari domain: Pengguna, Tanaman (Sayur, Buah), Kondisi Lingkungan, Riwayat Analisis, Perkiraan Panen, Item Katalog, Lokasi, Cuaca.
Conceptual Class Diagram: `docs/conceptual-class.puml` (hanya atribut dan relasi, tanpa method).

---
## C. BAHAN BAB III - OOD

### C1. Design Class Diagram (di folder docs/)
- `class-model.puml` (11 kelas dan 1 enum, interface + abstract class)
- `class-service-inti.puml`, `class-service-panen.puml`, `class-service-cuaca-ekspor.puml`
- `class-view.puml`

### C2. Sequence Diagram (min. 3, tersedia 4)
`sequence-tambah.puml`, `sequence-analisis.puml`, `sequence-riwayat.puml`, `sequence-cuaca.puml`

### C3. Activity Diagram (min. 2, tersedia 3)
`activity-tambah-tanaman.puml`, `activity-analisis-tanaman.puml`, `activity-terapkan-cuaca.puml`

### C4. Perancangan antarmuka
Aplikasi satu jendela (min. 1120x700), sidebar hijau di kiri dengan CardLayout di kanan.

**Sidebar (semua halaman):** nama "SmartKebun", tiga menu (Dashboard, Tanaman, Riwayat), indikator status database di bawah (titik hijau "Terhubung ke database" / merah "Offline, cek koneksi").

**Halaman Dashboard**
- Kepala: judul "Dashboard", tanggal hari ini, baris pesan.
- Baris atas: kartu cuaca hijau (lokasi, suhu besar, kondisi, kelembapan udara, curah hujan, tanah perkiraan) di kiri; panel lokasi di kanan (kolom cari kota + tombol "Cari kota", combo lokasi, tombol "Terapkan ke semua tanaman", centang "Ikut perbarui kelembapan tanah").
- Baris statistik: 4 kartu (Total tanaman, Perlu tindakan, Siap panen, Estimasi hasil).
- Tabel "Perlu perhatian": Tanaman, Kondisi (badge), Rekomendasi. Kosong: pesan "Belum ada tanaman".

**Halaman Tanaman**
- Kartu form: Katalog tanaman, Nama, Jenis, Tanggal tanam, Luas, Kelembapan, Suhu; tombol Kosongkan form, Simpan perubahan, Tambah tanaman.
- Kartu tabel "Daftar tanaman": ID, Nama, Jenis, Umur, Est. panen, Status (badge), Est. hasil, Lembap, Suhu; tombol Hapus dan "Analisis dan simpan ke riwayat".
- Kartu "Hasil analisis": kotak teks hasil analisis dan panen.

**Halaman Riwayat**
- Kepala: judul, tombol "Export ke Excel" (hasilnya CSV), baris pesan.
- Kartu: kolom cari, jumlah riwayat, tombol "Hapus terpilih" dan "Bersihkan semua".
- Tabel: ID, Waktu, Tanaman, Lembap, Suhu, Air, Rekomendasi.
- Panel detail di bawah tabel: "Jadwal siram" dan "Pemupukan", terisi saat satu baris dipilih (datanya tetap ikut pencarian dan ekspor CSV).
- Halaman dapat digulir bila jendela sempit.

**Catatan:** untuk laporan, ganti deskripsi ini dengan screenshot asli (lihat checklist di bawah).

### C5. Mekanisme penyimpanan data
- MySQL/MariaDB, database `db_smartkebun`, akses lewat JDBC (`KoneksiDB.getConnection()`), query `PreparedStatement`.
- Tabel `tanaman` (7 kolom, PK id_tanaman) dan `riwayat_analisis` (11 kolom, PK id_riwayat), tanpa foreign key (disengaja).
- ERD: `docs/erd.puml`; skrip: `database/db_smartkebun.sql`.
- Penyimpanan lain: lokasi terakhir di `java.util.prefs.Preferences`; katalog tanaman (8 item) di kode.

---
## D. BAHAN BAB IV - OOP: PEMETAAN KONSEP KE KODE

| Konsep | Penerapan | Lokasi |
|---|---|---|
| Class dan Object | `new TanamanSayur(...)`, `new RiwayatAnalisis(...)` | model, `ManajemenPanel.DataForm.buat()` |
| Constructor | Constructor `Tanaman` memanggil setter untuk validasi | `Tanaman.java` |
| Encapsulation | Atribut `private`, getter/setter, setter memvalidasi dan melempar `IllegalArgumentException`; class immutable (`DataCuaca`, `Lokasi`, `HasilPanen`, dst.) | `Tanaman`, `KondisiLingkungan` |
| Abstraction | Interface `RekomendasiTindakan` (4 method), abstract class `Tanaman` (`getJenisTanaman`, `isButuhTindakanSegera`) | model |
| Inheritance | `TanamanSayur` dan `TanamanBuah` extends `Tanaman` | model |
| Polymorphism | Override enam method dengan rumus berbeda; `AnalisisService.analisisDanSimpan(Tanaman)` memanggil method tanpa tahu subclass-nya | model, `AnalisisService` |
| Method overloading | `hapusTanaman(int)` dan `hapusTanaman(String)` | `KebunManager` |
| Composition | `Tanaman *-- KondisiLingkungan` | model |
| Aggregation | `KatalogTanaman o-- ItemKatalog` | service |
| Association | `PanenService --> KatalogTanaman`; panel `-->` service | service, view |
| Dependency Injection sederhana | `MainFrame` membuat service lalu menyuntikkan lewat constructor panel | `MainFrame` |
| Exception Handling | try-with-resources, `SQLException` dibungkus `RuntimeException`, `IllegalArgumentException`, `InputTidakValid` (custom), `Throwable` di `Tugas` | service, view |
| Collection | `List<Tanaman>`, `List<RiwayatAnalisis>`, `Optional<ItemKatalog>`, `Collections.unmodifiableList` | service |
| Enum | `HasilPanen.Status` (TUMBUH, SEGERA, SIAP) | `HasilPanen` |
| Interface (GUI) | `HalamanSegar.muatUlang()` diimplementasi tiga panel | view |
| Concurrency | `Tugas` membungkus `SwingWorker` | view |
| Logika bisnis | AB-01 sampai AB-12 | `TanamanSayur`, `TanamanBuah`, `PanenService` |
| Arsitektur | Berlapis model, service, view | semua |

---
## E. TEMUAN DAN KETERBATASAN (bahan Bab V dan VI, serta antisipasi tanya-jawab)
1. Umur 30 hari pada Sayur: pupuk (urea, umur <= 30) dan rekomendasi ("siap panen", umur >= 30) bisa bertentangan. Uji T-23.
2. Delapan method `KebunManager` tidak dipakai (`getJumlahTanaman`, `getJumlahSayur`, `getJumlahBuah`, `getRataRataSuhu`, `getRataRataKelembapan`, `getJumlahPerluTindakanSegera`, `getRingkasanRekomendasiDashboard`, `hapusTanaman(int)`).
3. Panjang nama tidak dibatasi di GUI padahal kolom `varchar(100)`.
4. Tombol bertuliskan "Export ke Excel" padahal hasilnya CSV.
5. `DataCuaca.simulasi` selalu false.
6. Kredensial database tertanam di kode (root, tanpa password).
7. ID dibuat dari urutan teks; dashboard menjalankan banyak query.
8. Waktu analisis disimpan sebagai teks (`dd-MM-yyyy HH:mm:ss`).
9. Fitur di luar rencana awal tim: cuaca, panen, katalog, ekspor, monitoring koneksi.

---
## F. CHECKLIST BAHAN YANG BELUM LENGKAP (perlu dikerjakan tim)
**Data kelompok**
- [ ] Nama dan NIM tiga anggota, kelas (XX), tema = 09 (nama file `UASPBO_KelasXX_Tema09_NIM1_NIM2_NIM3.rar`)
- [ ] Pembagian tugas final: siapa mengerjakan bagian mana

**Dari aplikasi (jalankan, lalu screenshot)**
- [ ] Dashboard (cuaca tampil, ada tanaman)
- [ ] Halaman Tanaman: form terisi, tabel, hasil analisis
- [ ] Halaman Riwayat dengan data
- [ ] Pesan error validasi (T-03/T-04)
- [ ] Dialog konfirmasi hapus
- [ ] File CSV hasil ekspor dibuka di Excel
- [ ] Sidebar status Offline (MySQL dimatikan)
- [ ] Isi kolom "Hasil aktual" di tabel pengujian (min. 10 skenario, usahakan 15)

**Dari repo**
- [ ] Pastikan `main` memuat GUI terbaru dan bisa jalan (ada `revert-3-frontend`)
- [ ] Commit README + docs + bahan (branch `docs/readme-diagram`), merge PR
- [ ] Isi versi JDK dan nama anggota di README
- [ ] Salin URL repo untuk lampiran

**Untuk video**
- [ ] Siapkan data demo; urutan: identitas, masalah dan solusi, konsep PBO, demo (tambah, analisis, riwayat), kesimpulan (maks 5 menit)

**Referensi (daftar pustaka), yang bisa dipakai**
- Dokumentasi Open-Meteo (open-meteo.com/en/docs)
- Dokumentasi Oracle Java Swing dan JDBC
- Buku/materi kuliah PBO dan UML dari dosen pengampu

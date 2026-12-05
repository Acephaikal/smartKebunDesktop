package view;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.awt.Rectangle;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.prefs.Preferences;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.Scrollable;
import javax.swing.ScrollPaneConstants;
import javax.swing.table.DefaultTableModel;
import model.DataCuaca;
import model.HasilPanen;
import model.Lokasi;
import model.Tanaman;
import service.CuacaService;
import service.KebunManager;
import service.PanenService;

/**
 *
 * @author Ilyas
 */

/** Halaman utama: cuaca terkini sebagai sorotan, lalu ringkasan kondisi kebun. */
public class DashboardPanel extends JPanel implements HalamanSegar {
    private static final Color PUTIH_REDUP = new Color(255, 255, 255, 190);
    private static final Preferences PREF = Preferences.userNodeForPackage(DashboardPanel.class);

    private final KebunManager kebunManager;
    private final CuacaService cuacaService;
    private final PanenService panenService;
    private final BarisPesan pesan = new BarisPesan();

    // Kartu cuaca
    private final JLabel lblLokasi = new JLabel("Memuat lokasi...");
    private final JLabel lblSuhu = new JLabel("--°");
    private final JLabel lblKondisi = new JLabel(" ");
    private final JLabel lblSimulasi = new JLabel(" ");
    private final JLabel lblLembapUdara = new JLabel("--");
    private final JLabel lblHujan = new JLabel("--");
    private final JLabel lblLembapTanah = new JLabel("--");
    private final JTextField txtCari = new FieldPetunjuk("Nama kota...");
    private final JComboBox<Lokasi> cmbLokasi = new JComboBox<>();
    private final JCheckBox chkTanah = new JCheckBox("Ikut perbarui kelembapan tanah", true);
    private final TombolModern btnCari = new TombolModern("Cari kota", TombolModern.Gaya.SEKUNDER);
    private final TombolModern btnTerapkan = new TombolModern("Terapkan ke semua tanaman", TombolModern.Gaya.PRIMER);
    private boolean mengisiCombo = false;
    private DataCuaca cuacaSaatIni;

    // Statistik
    private final JLabel nilaiTotal = new JLabel("0");
    private final JLabel nilaiTindakan = new JLabel("0");
    private final JLabel nilaiSiap = new JLabel("0");
    private final JLabel nilaiHasil = new JLabel("0 kg");
    private final JLabel catatanTindakan = Tema.teksRedup("Belum ada data");

    // Daftar perhatian
    private final DefaultTableModel modelPerhatian = new DefaultTableModel(
            new String[]{"Tanaman", "Kondisi", "Rekomendasi"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable tabelPerhatian = new JTable(modelPerhatian);
    private final CardLayout kartuDaftar = new CardLayout();
    private final JPanel areaDaftar = new JPanel(kartuDaftar) {
        @Override
        public Dimension getPreferredSize() {
            for (java.awt.Component c : getComponents()) {
                if (c.isVisible()) return c.getPreferredSize();
            }
            return super.getPreferredSize();
        }
    };
    private final JLabel lblJudulKosong = new JLabel("", JLabel.CENTER);
    private final JLabel lblKosong = new JLabel("", JLabel.CENTER);
    private final TombolModern btnCobaLagi = new TombolModern("Coba lagi", TombolModern.Gaya.SEKUNDER);

    public DashboardPanel(KebunManager kebunManager, CuacaService cuacaService, PanenService panenService) {
        this.kebunManager = kebunManager;
        this.cuacaService = cuacaService;
        this.panenService = panenService;
        susunTampilan();
        pulihkanLokasiTerakhir();
    }

    // ------------------------------------------------------------------ tampilan

    private void susunTampilan() {
        setLayout(new BorderLayout());
        setBackground(Tema.LATAR);

        HalamanGulir isi = new HalamanGulir(720);
        isi.setLayout(new BoxLayout(isi, BoxLayout.Y_AXIS));
        isi.setBackground(Tema.LATAR);
        isi.setBorder(BorderFactory.createEmptyBorder(22, 32, 24, 32));

        isi.add(buatKepala());
        isi.add(Box.createVerticalStrut(16));
        isi.add(buatBarisAtas());
        isi.add(Box.createVerticalStrut(16));
        isi.add(buatBarisStatistik());
        isi.add(Box.createVerticalStrut(16));
        isi.add(buatDaftarPerhatian());

        add(HalamanGulir.bungkus(isi), BorderLayout.CENTER);

        txtCari.addActionListener(e -> aksiCari());
        btnCari.addActionListener(e -> aksiCari());
        btnTerapkan.addActionListener(e -> aksiTerapkan());
        btnCobaLagi.addActionListener(e -> muatUlang());
        cmbLokasi.addActionListener(e -> {
            Object dipilih = cmbLokasi.getSelectedItem();
            if (!mengisiCombo && dipilih instanceof Lokasi) {
                pilihLokasi((Lokasi) dipilih);
            }
        });
    }

    private JPanel buatKepala() {
        JPanel p = new JPanel(new BorderLayout());
        p.setOpaque(false);
        p.setAlignmentX(LEFT_ALIGNMENT);
        JPanel kiri = new JPanel(new GridLayout(2, 1, 0, 4));
        kiri.setOpaque(false);
        kiri.add(Tema.judulHalaman("Dashboard"));
        String tanggal = LocalDate.now().format(
                DateTimeFormatter.ofPattern("EEEE, d MMMM yyyy", Tema.getLocaleIndonesia()));
        kiri.add(Tema.teksRedup(tanggal));
        p.add(kiri, BorderLayout.WEST);
        p.add(pesan, BorderLayout.EAST);
        p.setMaximumSize(new Dimension(Integer.MAX_VALUE, 64));
        return p;
    }

    /**
     * Baris sorotan: cuaca di kiri (hanya menampilkan), pengaturan lokasi dan tombol terapkan di kanan
     * (hanya untuk bertindak). Dipisah agar tiap kartu punya satu tugas.
     */
    private JPanel buatBarisAtas() {
        JPanel baris = new JPanel(new GridBagLayout()) {
            @Override
            public Dimension getMaximumSize() {
                return new Dimension(Integer.MAX_VALUE, getPreferredSize().height);
            }
        };
        baris.setOpaque(false);
        baris.setAlignmentX(LEFT_ALIGNMENT);

        final KartuPanel cuaca = buatKartuCuaca();
        final KartuPanel lokasi = buatPanelLokasi();
        final boolean[] sempit = {false};
        susunBarisAtas(baris, cuaca, lokasi, false);
        // Di jendela sempit, kartu lokasi pindah ke bawah kartu cuaca agar tidak berdesakan.
        baris.addComponentListener(new java.awt.event.ComponentAdapter() {
            @Override
            public void componentResized(java.awt.event.ComponentEvent e) {
                boolean s = baris.getWidth() < 860;
                if (s != sempit[0]) {
                    sempit[0] = s;
                    susunBarisAtas(baris, cuaca, lokasi, s);
                    baris.revalidate();
                }
            }
        });
        return baris;
    }

    private void susunBarisAtas(JPanel baris, JPanel cuaca, JPanel lokasi, boolean sempit) {
        baris.removeAll();
        GridBagConstraints c = new GridBagConstraints();
        c.fill = GridBagConstraints.BOTH;
        c.weightx = 1.0;
        if (sempit) {
            c.gridx = 0; c.gridy = 0; c.weighty = 0;
            c.insets = new Insets(0, 0, 16, 0);
            baris.add(cuaca, c);
            c.gridy = 1;
            c.insets = new Insets(0, 0, 0, 0);
            baris.add(lokasi, c);
        } else {
            c.gridy = 0; c.weighty = 1.0;
            c.gridx = 0;
            c.insets = new Insets(0, 0, 0, 20);
            baris.add(cuaca, c);
            c.gridx = 1; c.weightx = 0;
            c.insets = new Insets(0, 0, 0, 0);
            baris.add(lokasi, c);
        }
    }

    /** Sorotan halaman ini: cuaca di lokasi kebun. */
    private KartuPanel buatKartuCuaca() {
        KartuPanel kartu = new KartuPanel(new BorderLayout(0, 20), Tema.HIJAU_TUA, new Color(0x3E8E5A), 20);
        kartu.setBorder(BorderFactory.createEmptyBorder(26, 30, 24, 30));

        lblLokasi.setFont(Tema.font(Font.BOLD, 15));
        lblLokasi.setForeground(Color.WHITE);
        lblSuhu.setFont(Tema.font(Font.BOLD, 68));
        lblSuhu.setForeground(Color.WHITE);
        lblKondisi.setFont(Tema.font(Font.PLAIN, 15));
        lblKondisi.setForeground(PUTIH_REDUP);
        lblSimulasi.setFont(Tema.font(Font.BOLD, 12));
        lblSimulasi.setForeground(new Color(0xFFE6A8));
        lblSimulasi.setVisible(false);

        JPanel atas = new JPanel();
        atas.setOpaque(false);
        atas.setLayout(new BoxLayout(atas, BoxLayout.Y_AXIS));
        for (JLabel l : new JLabel[]{lblLokasi, lblSuhu, lblKondisi, lblSimulasi}) {
            l.setAlignmentX(LEFT_ALIGNMENT);
        }
        atas.add(lblLokasi);
        atas.add(Box.createVerticalStrut(6));
        atas.add(lblSuhu);
        atas.add(Box.createVerticalStrut(2));
        atas.add(lblKondisi);
        atas.add(Box.createVerticalStrut(8));
        atas.add(lblSimulasi);
        kartu.add(atas, BorderLayout.NORTH);

        // Tiga ukuran di dasar kartu, dipisah garis tipis dari suhu
        JPanel ukuran = new JPanel(new GridLayout(1, 3, 24, 0));
        ukuran.setOpaque(false);
        ukuran.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, new Color(255, 255, 255, 55)),
                BorderFactory.createEmptyBorder(16, 0, 0, 0)));
        ukuran.add(buatUkuran("Kelembapan udara", lblLembapUdara));
        ukuran.add(buatUkuran("Curah hujan", lblHujan));
        ukuran.add(buatUkuran("Tanah (perkiraan)", lblLembapTanah));
        kartu.add(ukuran, BorderLayout.SOUTH);
        return kartu;
    }

    private JPanel buatUkuran(String judul, JLabel nilai) {
        JLabel l = new JLabel(judul);
        l.setFont(Tema.font(Font.PLAIN, 12));
        l.setForeground(PUTIH_REDUP);
        nilai.setFont(Tema.font(Font.BOLD, 22));
        nilai.setForeground(Color.WHITE);
        JPanel p = new JPanel(new GridLayout(2, 1, 0, 4));
        p.setOpaque(false);
        p.add(l);
        p.add(nilai);
        return p;
    }

    /** Pengaturan lokasi cuaca dan tombol untuk menerapkannya ke kebun. */
    private KartuPanel buatPanelLokasi() {
        KartuPanel k = new KartuPanel(new GridBagLayout()) {
            @Override
            public Dimension getPreferredSize() {
                return new Dimension(340, super.getPreferredSize().height);
            }
        };
        k.setBorder(BorderFactory.createEmptyBorder(22, 22, 22, 22));

        Tema.gayaInput(txtCari);
        txtCari.setToolTipText("Ketik nama kota atau kabupaten, lalu tekan Enter");
        txtCari.setPreferredSize(new Dimension(100, 40));
        Tema.gayaCombo(cmbLokasi);
        cmbLokasi.setPreferredSize(new Dimension(100, 40));
        btnCari.setPreferredSize(new Dimension(108, 40));

        JPanel barisCari = new JPanel(new BorderLayout(8, 0));
        barisCari.setOpaque(false);
        barisCari.add(txtCari, BorderLayout.CENTER);
        barisCari.add(btnCari, BorderLayout.EAST);

        JPanel garis = new JPanel();
        garis.setBackground(Tema.GARIS);
        garis.setPreferredSize(new Dimension(1, 1));

        JLabel petunjuk = Tema.teksRedup("Samakan data tanaman dengan cuaca ini.");
        petunjuk.setFont(Tema.font(Font.PLAIN, 12));

        chkTanah.setText("Ikut perbarui kelembapan tanah");
        chkTanah.setOpaque(false);
        chkTanah.setForeground(Tema.TEKS);
        chkTanah.setFont(Tema.font(Font.PLAIN, 13));
        chkTanah.setFocusPainted(false);
        btnTerapkan.setPreferredSize(new Dimension(100, 42));

        GridBagConstraints c = new GridBagConstraints();
        c.gridx = 0;
        c.weightx = 1.0;
        c.fill = GridBagConstraints.HORIZONTAL;
        c.anchor = GridBagConstraints.NORTHWEST;
        int y = 0;
        c.gridy = y++; c.insets = new Insets(0, 0, 6, 0);  k.add(Tema.labelField("Cari kota atau kabupaten"), c);
        c.gridy = y++; c.insets = new Insets(0, 0, 16, 0); k.add(barisCari, c);
        c.gridy = y++; c.insets = new Insets(0, 0, 6, 0);  k.add(Tema.labelField("Lokasi dipilih"), c);
        c.gridy = y++; c.insets = new Insets(0, 0, 20, 0); k.add(cmbLokasi, c);
        c.gridy = y++; c.insets = new Insets(0, 0, 18, 0); k.add(garis, c);
        c.gridy = y++; c.insets = new Insets(0, 0, 10, 0); k.add(petunjuk, c);
        c.gridy = y++; c.insets = new Insets(0, 0, 10, 0); k.add(btnTerapkan, c);
        c.gridy = y++; c.insets = new Insets(0, 0, 0, 0);  k.add(chkTanah, c);
        return k;
    }

    private JPanel buatBarisStatistik() {
        JPanel baris = new JPanel(new GridLayout(1, 4, 20, 0));
        baris.setOpaque(false);
        baris.setAlignmentX(LEFT_ALIGNMENT);
        baris.setMaximumSize(new Dimension(Integer.MAX_VALUE, 104));
        baris.setPreferredSize(new Dimension(0, 104));
        baris.add(buatKartuStatistik("Total tanaman", nilaiTotal, Tema.teksRedup("Terdaftar di kebun"), Tema.TEKS));
        baris.add(buatKartuStatistik("Perlu tindakan", nilaiTindakan, catatanTindakan, Tema.MERAH));
        baris.add(buatKartuStatistik("Siap panen", nilaiSiap, Tema.teksRedup("Masa panen tercapai"), Tema.HIJAU));
        baris.add(buatKartuStatistik("Estimasi hasil", nilaiHasil, Tema.teksRedup("Jumlah seluruh tanaman"), Tema.BIRU));
        return baris;
    }

    private KartuPanel buatKartuStatistik(String judul, JLabel nilai, JLabel catatan, Color warnaNilai) {
        KartuPanel k = new KartuPanel(new BorderLayout(0, 4));
        k.setBorder(BorderFactory.createEmptyBorder(16, 20, 14, 20));
        JLabel l = Tema.teksRedup(judul);
        nilai.setFont(Tema.font(Font.BOLD, 30));
        nilai.setForeground(warnaNilai);
        catatan.setFont(Tema.font(Font.PLAIN, 12));
        k.add(l, BorderLayout.NORTH);
        k.add(nilai, BorderLayout.CENTER);
        k.add(catatan, BorderLayout.SOUTH);
        return k;
    }

    private KartuPanel buatDaftarPerhatian() {
        KartuPanel kartu = new KartuPanel(new BorderLayout(0, 14));
        kartu.setBorder(BorderFactory.createEmptyBorder(20, 22, 20, 22));
        kartu.setAlignmentX(LEFT_ALIGNMENT);
        kartu.add(Tema.judulBagian("Perlu perhatian"), BorderLayout.NORTH);

        Tema.gayaTabel(tabelPerhatian);
        tabelPerhatian.getColumnModel().getColumn(1).setCellRenderer(new BadgeRenderer());
        tabelPerhatian.getColumnModel().getColumn(0).setPreferredWidth(190);
        tabelPerhatian.getColumnModel().getColumn(1).setPreferredWidth(130);
        tabelPerhatian.getColumnModel().getColumn(2).setPreferredWidth(420);
        // Tabel ditampilkan penuh (halaman yang menggulir), bukan di dalam gulir kedua.
        JPanel wadahTabel = new JPanel(new BorderLayout());
        wadahTabel.setBackground(Color.WHITE);
        wadahTabel.setBorder(BorderFactory.createLineBorder(Tema.GARIS));
        wadahTabel.add(tabelPerhatian.getTableHeader(), BorderLayout.NORTH);
        wadahTabel.add(tabelPerhatian, BorderLayout.CENTER);

        areaDaftar.setOpaque(false);
        areaDaftar.add(wadahTabel, "tabel");
        areaDaftar.add(buatKeadaanKosong(), "kosong");
        kartu.add(areaDaftar, BorderLayout.CENTER);
        return kartu;
    }

    /** Keadaan kosong atau gagal: satu judul, satu penjelasan, dan tombol bila bisa dicoba lagi. */
    private JPanel buatKeadaanKosong() {
        lblJudulKosong.setFont(Tema.font(Font.BOLD, 16));
        lblJudulKosong.setForeground(Tema.TEKS);
        lblKosong.setFont(Tema.font(Font.PLAIN, 13));
        lblKosong.setForeground(Tema.TEKS_REDUP);
        lblJudulKosong.setAlignmentX(CENTER_ALIGNMENT);
        lblKosong.setAlignmentX(CENTER_ALIGNMENT);
        btnCobaLagi.setAlignmentX(CENTER_ALIGNMENT);
        btnCobaLagi.setVisible(false);

        JPanel kolom = new JPanel();
        kolom.setOpaque(false);
        kolom.setLayout(new BoxLayout(kolom, BoxLayout.Y_AXIS));
        kolom.add(lblJudulKosong);
        kolom.add(Box.createVerticalStrut(6));
        kolom.add(lblKosong);
        kolom.add(Box.createVerticalStrut(16));
        kolom.add(btnCobaLagi);

        JPanel p = new JPanel(new GridBagLayout());
        p.setOpaque(false);
        p.setPreferredSize(new Dimension(0, 170));
        p.add(kolom);
        return p;
    }

    // ------------------------------------------------------------------ data kebun

    @Override
    public void muatUlang() {
        Tugas.jalankan(kebunManager::getSemuaTanaman, this::tampilkanKebun, e -> {
            pesan.error(Pesan.ramah(e));
            kosongkanStatistik();
            tampilKosong("Data kebun belum bisa dimuat",
                    "Periksa koneksi database, lalu coba lagi.", true);
        });
    }

    private void tampilKosong(String judul, String teks, boolean bisaCoba) {
        lblJudulKosong.setText(judul);
        lblKosong.setText(teks);
        btnCobaLagi.setVisible(bisaCoba);
        kartuDaftar.show(areaDaftar, "kosong");
        areaDaftar.revalidate();
    }

    /** Saat data gagal dimuat, angka 0 akan menyesatkan; tampilkan tanda kosong. */
    private void kosongkanStatistik() {
        nilaiTotal.setText("–");
        nilaiTindakan.setText("–");
        nilaiTindakan.setForeground(Tema.TEKS_REDUP);
        nilaiSiap.setText("–");
        nilaiHasil.setText("–");
        catatanTindakan.setText("Data belum dimuat");
    }

    private void tampilkanKebun(List<Tanaman> daftar) {
        int perluTindakan = 0;
        int siapPanen = 0;
        double totalKg = 0;
        for (Tanaman t : daftar) {
            if (t.isButuhTindakanSegera()) perluTindakan++;
            HasilPanen h = panenService.hitung(t);
            if (h.getStatus() == HasilPanen.Status.SIAP) siapPanen++;
            totalKg += h.getEstimasiKg();
        }
        nilaiTotal.setText(String.valueOf(daftar.size()));
        nilaiTindakan.setText(String.valueOf(perluTindakan));
        nilaiTindakan.setForeground(perluTindakan > 0 ? Tema.MERAH : Tema.HIJAU);
        catatanTindakan.setText(perluTindakan > 0 ? "Cek rekomendasi di bawah" : "Semua dalam kondisi baik");
        nilaiSiap.setText(String.valueOf(siapPanen));
        nilaiHasil.setText(Tema.angka(totalKg, 1) + " kg");

        modelPerhatian.setRowCount(0);
        if (daftar.isEmpty()) {
            tampilKosong("Belum ada tanaman",
                    "Tambahkan tanaman pertama lewat menu Tanaman.", false);
            return;
        }
        List<Tanaman> urut = new ArrayList<>(daftar);
        urut.sort(Comparator.comparing((Tanaman t) -> !t.isButuhTindakanSegera())
                .thenComparing(Tanaman::getIdTanaman));
        for (Tanaman t : urut) {
            modelPerhatian.addRow(new Object[]{
                    t.getNamaTanaman() + " (" + t.getIdTanaman() + ")",
                    t.isButuhTindakanSegera() ? "Perlu tindakan" : "Normal",
                    t.analisisRekomendasi()
            });
        }
        kartuDaftar.show(areaDaftar, "tabel");
        areaDaftar.revalidate();
    }

    // ------------------------------------------------------------------ cuaca

    private void pulihkanLokasiTerakhir() {
        Lokasi awal = new Lokasi(
                PREF.get("lokasi.nama", "Tasikmalaya"),
                PREF.get("lokasi.wilayah", "Jawa Barat"),
                PREF.getDouble("lokasi.lat", -7.3274),
                PREF.getDouble("lokasi.lon", 108.2207));
        mengisiCombo = true;
        cmbLokasi.addItem(awal);
        mengisiCombo = false;
        pilihLokasi(awal);
    }

    private void aksiCari() {
        String kata = txtCari.getText().trim();
        if (kata.length() < 2) {
            pesan.peringatan("Ketik minimal 2 huruf nama kota atau kabupaten.");
            txtCari.requestFocusInWindow();
            return;
        }
        btnCari.setEnabled(false);
        btnCari.setText("Mencari...");
        Tugas.jalankan(() -> cuacaService.cariLokasi(kata), hasil -> {
            selesaiCari();
            if (hasil.isEmpty()) {
                pesan.peringatan("Lokasi \"" + kata + "\" tidak ditemukan. Coba nama kota lain.");
                return;
            }
            mengisiCombo = true;
            cmbLokasi.removeAllItems();
            for (Lokasi l : hasil) cmbLokasi.addItem(l);
            cmbLokasi.setSelectedIndex(0);
            mengisiCombo = false;
            pilihLokasi(hasil.get(0));
        }, e -> {
            selesaiCari();
            pesan.error("Pencarian lokasi gagal: " + Pesan.ramah(e));
        });
    }

    private void selesaiCari() {
        btnCari.setEnabled(true);
        btnCari.setText("Cari kota");
    }

    private void pilihLokasi(Lokasi lokasi) {
        PREF.put("lokasi.nama", lokasi.getNama());
        PREF.put("lokasi.wilayah", lokasi.getWilayah() == null ? "" : lokasi.getWilayah());
        PREF.putDouble("lokasi.lat", lokasi.getLatitude());
        PREF.putDouble("lokasi.lon", lokasi.getLongitude());
        lblLokasi.setText(lokasi.toString());
        muatCuaca(lokasi);
    }

    private void muatCuaca(Lokasi lokasi) {
        lblKondisi.setText("Memuat cuaca...");
        lblSimulasi.setVisible(false);
        cuacaSaatIni = null;
        Tugas.jalankan(() -> cuacaService.ambilCuaca(lokasi.getLatitude(), lokasi.getLongitude()),
                this::tampilkanCuaca, e -> {
                    lblSuhu.setText("--°");
                    lblKondisi.setText("Cuaca belum tersedia");
                    lblSimulasi.setVisible(false);
                    pesan.error("Cuaca belum bisa dimuat: " + Pesan.ramah(e));
                });
    }

    private void tampilkanCuaca(DataCuaca c) {
        cuacaSaatIni = c;
        lblSuhu.setText(Tema.angka(c.getSuhuUdara(), 1) + "°");
        lblKondisi.setText(c.getKondisi() + " | diperbarui " + c.getWaktuPengamatan());
        lblSimulasi.setText("Data simulasi, bukan cuaca sungguhan");
        lblSimulasi.setVisible(c.isSimulasi());
        lblLembapUdara.setText(Tema.angka(c.getKelembapanUdara(), 0) + "%");
        lblHujan.setText(Tema.angka(c.getCurahHujanMm(), 1) + " mm");
        lblLembapTanah.setText(Tema.angka(c.getEstimasiKelembapanTanah(), 0) + "%");
    }

    private void aksiTerapkan() {
        if (cuacaSaatIni == null) {
            pesan.peringatan("Tunggu sampai cuaca tampil, lalu coba lagi.");
            return;
        }
        final DataCuaca cuaca = cuacaSaatIni;
        final boolean ubahTanah = chkTanah.isSelected();
        String isi = "Suhu udara semua tanaman akan diubah menjadi " + Tema.angka(cuaca.getSuhuUdara(), 1) + "°C"
                + (ubahTanah ? " dan kelembapan tanah menjadi " + Tema.angka(cuaca.getEstimasiKelembapanTanah(), 0) + "%" : "")
                + ".\nData lama tidak dapat dikembalikan. Lanjutkan?";
        if (!Pesan.konfirmasi(this, "Terapkan cuaca ke semua tanaman", isi, "Terapkan")) {
            return;
        }
        btnTerapkan.setEnabled(false);
        Tugas.jalankan(() -> {
            int diperbarui = 0;
            for (Tanaman t : kebunManager.getSemuaTanaman()) {
                double tanah = ubahTanah ? cuaca.getEstimasiKelembapanTanah()
                        : t.getLingkungan().getKelembapanTanah();
                if (kebunManager.updateKondisiLingkungan(t.getIdTanaman(), tanah, cuaca.getSuhuUdara())) {
                    diperbarui++;
                }
            }
            return diperbarui;
        }, jumlah -> {
            btnTerapkan.setEnabled(true);
            pesan.sukses(jumlah + " tanaman diperbarui sesuai cuaca terkini.");
            muatUlang();
        }, e -> {
            btnTerapkan.setEnabled(true);
            pesan.error("Gagal menerapkan cuaca: " + Pesan.ramah(e));
        });
    }

    /** Isi halaman yang mengikuti lebar jendela, sehingga hanya gulir vertikal yang dipakai. */
}
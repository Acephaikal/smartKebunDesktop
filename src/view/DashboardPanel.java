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
- @author Ilyas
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
    private final TombolModern btnCari = new TombolModern("Cari kota", TombolModern.Gaya.TERANG);
    private final TombolModern btnTerapkan = new TombolModern("Terapkan ke semua tanaman", TombolModern.Gaya.TERANG);
    private boolean mengisiCombo = false;
    private DataCuaca cuacaSaatIni;

    // Statistik
    private final JLabel nilaiTotal = new JLabel("0");
    private final JLabel nilaiTindakan = new JLabel("0");
    private final JLabel nilaiSiap = new JLabel("0");
    private final JLabel nilaiHasil = new JLabel("0 kg");
    private final JLabel catatanTindakan = Tema.teksRedup(" ");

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
    private final JPanel areaDaftar = new JPanel(kartuDaftar);
    private final JLabel lblKosong = new JLabel("", JLabel.CENTER);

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

        JPanel isi = new IsiGulir();
        isi.setLayout(new BoxLayout(isi, BoxLayout.Y_AXIS));
        isi.setBackground(Tema.LATAR);
        isi.setBorder(BorderFactory.createEmptyBorder(24, 28, 24, 28));

        isi.add(buatKepala());
        isi.add(Box.createVerticalStrut(16));
        isi.add(buatKartuCuaca());
        isi.add(Box.createVerticalStrut(16));
        isi.add(buatBarisStatistik());
        isi.add(Box.createVerticalStrut(16));
        isi.add(buatDaftarPerhatian());

        JScrollPane gulir = new JScrollPane(isi, ScrollPaneConstants.VERTICAL_SCROLLBAR_AS_NEEDED,
                ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        gulir.setBorder(null);
        gulir.getVerticalScrollBar().setUnitIncrement(18);
        gulir.getViewport().setBackground(Tema.LATAR);
        add(gulir, BorderLayout.CENTER);
    }

    private JPanel buatKepala() {
        JPanel p = new JPanel(new BorderLayout());
        p.setOpaque(false);
        p.setAlignmentX(LEFT_ALIGNMENT);
        JPanel kiri = new JPanel(new GridLayout(2, 1, 0, 2));
        kiri.setOpaque(false);
        kiri.add(Tema.judulHalaman("Dashboard"));
        String tanggal = LocalDate.now().format(
                DateTimeFormatter.ofPattern("EEEE, d MMMM yyyy", Tema.getLocaleIndonesia()));
        kiri.add(Tema.teksRedup(tanggal));
        p.add(kiri, BorderLayout.WEST);
        p.add(pesan, BorderLayout.EAST);
        p.setMaximumSize(new Dimension(Integer.MAX_VALUE, 60));
        return p;
    }

    /** Sorotan halaman ini: cuaca di lokasi kebun. */
    private KartuPanel buatKartuCuaca() {
        KartuPanel kartu = new KartuPanel(new BorderLayout(0, 16), Tema.HIJAU_TUA, new Color(0x3E8E5A), 20);
        kartu.setBorder(BorderFactory.createEmptyBorder(22, 26, 20, 26));
        kartu.setAlignmentX(LEFT_ALIGNMENT);

        // Bagian atas: suhu besar di kiri, tiga ukuran di kanan
        JPanel atas = new JPanel(new BorderLayout(20, 0));
        atas.setOpaque(false);

        lblLokasi.setFont(Tema.font(Font.BOLD, 15));
        lblLokasi.setForeground(Color.WHITE);
        lblSuhu.setFont(Tema.font(Font.BOLD, 60));
        lblSuhu.setForeground(Color.WHITE);
        lblKondisi.setFont(Tema.font(Font.PLAIN, 15));
        lblKondisi.setForeground(PUTIH_REDUP);
        lblSimulasi.setFont(Tema.font(Font.BOLD, 11));
        lblSimulasi.setForeground(new Color(0xFFE6A8));

        JPanel kiri = new JPanel();
        kiri.setOpaque(false);
        kiri.setLayout(new BoxLayout(kiri, BoxLayout.Y_AXIS));
        kiri.add(lblLokasi);
        kiri.add(lblSuhu);
        kiri.add(lblKondisi);
        kiri.add(lblSimulasi);
        atas.add(kiri, BorderLayout.WEST);

        JPanel ukuran = new JPanel(new GridLayout(1, 3, 28, 0));
        ukuran.setOpaque(false);
        ukuran.add(buatUkuran("Kelembapan udara", lblLembapUdara));
        ukuran.add(buatUkuran("Curah hujan", lblHujan));
        ukuran.add(buatUkuran("Perkiraan kelembapan tanah", lblLembapTanah));
        JPanel kananWrap = new JPanel(new GridBagLayout());
        kananWrap.setOpaque(false);
        kananWrap.add(ukuran);
        atas.add(kananWrap, BorderLayout.EAST);
        kartu.add(atas, BorderLayout.CENTER);

        // Bagian bawah: cari lokasi dan terapkan
        JPanel kontrol = new JPanel(new GridBagLayout());
        kontrol.setOpaque(false);
        GridBagConstraints c = new GridBagConstraints();
        c.gridy = 0;
        c.insets = new Insets(0, 0, 0, 10);
        c.fill = GridBagConstraints.HORIZONTAL;

        Tema.gayaInput(txtCari);
        txtCari.setToolTipText("Ketik nama kota atau kabupaten, lalu tekan Enter");
        txtCari.setPreferredSize(new Dimension(180, 38));
        c.gridx = 0;
        c.weightx = 0;
        kontrol.add(txtCari, c);

        c.gridx = 1;
        c.weightx = 0;
        kontrol.add(btnCari, c);

        Tema.gayaCombo(cmbLokasi);
        cmbLokasi.setPreferredSize(new Dimension(230, 38));
        c.gridx = 2;
        c.weightx = 1.0;
        kontrol.add(cmbLokasi, c);

        chkTanah.setText("Termasuk kelembapan tanah");
        chkTanah.setOpaque(false);
        chkTanah.setForeground(Color.WHITE);
        chkTanah.setFont(Tema.font(Font.PLAIN, 12));
        chkTanah.setFocusPainted(false);
        chkTanah.setAlignmentX(RIGHT_ALIGNMENT);
        btnTerapkan.setAlignmentX(RIGHT_ALIGNMENT);
        JPanel grupTerapkan = new JPanel();
        grupTerapkan.setOpaque(false);
        grupTerapkan.setLayout(new BoxLayout(grupTerapkan, BoxLayout.Y_AXIS));
        grupTerapkan.add(chkTanah);
        grupTerapkan.add(Box.createVerticalStrut(4));
        grupTerapkan.add(btnTerapkan);
        c.gridx = 3;
        c.weightx = 0;
        c.insets = new Insets(0, 0, 0, 0);
        kontrol.add(grupTerapkan, c);
        kartu.add(kontrol, BorderLayout.SOUTH);

        txtCari.addActionListener(e -> aksiCari());
        btnCari.addActionListener(e -> aksiCari());
        btnTerapkan.addActionListener(e -> aksiTerapkan());
        cmbLokasi.addActionListener(e -> {
            Object dipilih = cmbLokasi.getSelectedItem();
            if (!mengisiCombo && dipilih instanceof Lokasi) {
                pilihLokasi((Lokasi) dipilih);
            }
        });
        return kartu;
    }

    private JPanel buatUkuran(String judul, JLabel nilai) {
        JLabel l = new JLabel(judul);
        l.setFont(Tema.font(Font.PLAIN, 12));
        l.setForeground(PUTIH_REDUP);
        nilai.setFont(Tema.font(Font.BOLD, 22));
        nilai.setForeground(Color.WHITE);
        JPanel p = new JPanel(new GridLayout(2, 1, 0, 2));
        p.setOpaque(false);
        p.add(l);
        p.add(nilai);
        return p;
    }

    private JPanel buatBarisStatistik() {
        JPanel baris = new JPanel(new GridLayout(1, 4, 14, 0));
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
        k.setBorder(BorderFactory.createEmptyBorder(14, 18, 12, 18));
        JLabel l = Tema.teksRedup(judul);
        nilai.setFont(Tema.font(Font.BOLD, 28));
        nilai.setForeground(warnaNilai);
        k.add(l, BorderLayout.NORTH);
        k.add(nilai, BorderLayout.CENTER);
        k.add(catatan, BorderLayout.SOUTH);
        return k;
    }

    private KartuPanel buatDaftarPerhatian() {
        KartuPanel kartu = new KartuPanel(new BorderLayout(0, 10));
        kartu.setBorder(BorderFactory.createEmptyBorder(16, 18, 16, 18));
        kartu.setAlignmentX(LEFT_ALIGNMENT);
        kartu.setPreferredSize(new Dimension(0, 300));
        kartu.setMaximumSize(new Dimension(Integer.MAX_VALUE, 420));
        kartu.add(Tema.judulBagian("Perlu perhatian"), BorderLayout.NORTH);

        Tema.gayaTabel(tabelPerhatian);
        tabelPerhatian.getColumnModel().getColumn(1).setCellRenderer(new BadgeRenderer());
        tabelPerhatian.getColumnModel().getColumn(0).setPreferredWidth(220);
        tabelPerhatian.getColumnModel().getColumn(1).setPreferredWidth(130);
        tabelPerhatian.getColumnModel().getColumn(2).setPreferredWidth(520);
        JScrollPane gulirTabel = new JScrollPane(tabelPerhatian);
        gulirTabel.setBorder(BorderFactory.createLineBorder(Tema.GARIS));
        gulirTabel.getViewport().setBackground(Color.WHITE);

        lblKosong.setFont(Tema.font(Font.PLAIN, 14));
        lblKosong.setForeground(Tema.TEKS_REDUP);
        areaDaftar.setOpaque(false);
        areaDaftar.add(gulirTabel, "tabel");
        areaDaftar.add(lblKosong, "kosong");
        kartu.add(areaDaftar, BorderLayout.CENTER);
        return kartu;
    }

    // ------------------------------------------------------------------ data kebun

    @Override
    public void muatUlang() {
        Tugas.jalankan(kebunManager::getSemuaTanaman, this::tampilkanKebun, e -> {
            pesan.error(Pesan.ramah(e));
            lblKosong.setText("Data kebun belum bisa dimuat. Periksa koneksi database.");
            kartuDaftar.show(areaDaftar, "kosong");
        });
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
            lblKosong.setText("Belum ada tanaman. Buka menu Tanaman untuk menambahkan yang pertama.");
            kartuDaftar.show(areaDaftar, "kosong");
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
        cuacaSaatIni = null;
        Tugas.jalankan(() -> cuacaService.ambilCuaca(lokasi.getLatitude(), lokasi.getLongitude()),
                this::tampilkanCuaca, e -> {
                    lblSuhu.setText("--°");
                    lblKondisi.setText("Cuaca belum tersedia");
                    lblSimulasi.setText(" ");
                    pesan.error("Cuaca belum bisa dimuat: " + Pesan.ramah(e));
                });
    }

    private void tampilkanCuaca(DataCuaca c) {
        cuacaSaatIni = c;
        lblSuhu.setText(Tema.angka(c.getSuhuUdara(), 1) + "°");
        lblKondisi.setText(c.getKondisi() + " | diperbarui " + c.getWaktuPengamatan());
        lblSimulasi.setText(c.isSimulasi() ? "DATA SIMULASI, bukan cuaca sungguhan" : " ");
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
    private static class IsiGulir extends JPanel implements Scrollable {
        @Override public Dimension getPreferredScrollableViewportSize() { return getPreferredSize(); }
        @Override public int getScrollableUnitIncrement(Rectangle area, int orientation, int direction) { return 18; }
        @Override public int getScrollableBlockIncrement(Rectangle area, int orientation, int direction) { return area.height; }
        @Override public boolean getScrollableTracksViewportWidth() { return true; }
        @Override public boolean getScrollableTracksViewportHeight() { return false; }
    }
}

package view;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Font;
import java.io.File;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;
import javax.swing.BorderFactory;
import javax.swing.JFileChooser;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.RowFilter;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableColumn;
import javax.swing.table.TableRowSorter;
import model.RiwayatAnalisis;
import service.AnalisisService;
import service.ExportService;

/**
 *
 * @author Ilyas
 */

/** Riwayat analisis. Sorotan halaman ini: tombol Export untuk laporan. */
public class RiwayatPanel extends JPanel implements HalamanSegar {
    private final AnalisisService analisisService;
    private final ExportService exportService;

    private final BarisPesan pesan = new BarisPesan();
    private final JLabel lblJumlah = Tema.teksRedup(" ");
    private final JTextField txtCari = new FieldPetunjuk("Cari tanaman atau rekomendasi...");
    private final TombolModern btnExport = new TombolModern("Export ke Excel", TombolModern.Gaya.PRIMER);
    private final TombolModern btnHapus = new TombolModern("Hapus terpilih", TombolModern.Gaya.SEKUNDER);
    private final TombolModern btnBersihkan = new TombolModern("Bersihkan semua", TombolModern.Gaya.BAHAYA);

    private final DefaultTableModel modelTabel = new DefaultTableModel(
            new String[]{"ID", "Waktu", "Tanaman", "Lembap", "Suhu", "Air", "Jadwal siram", "Pemupukan", "Rekomendasi"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable tabel = new TabelResponsif(modelTabel);
    private PembungkusKolom pembungkus;

    /** Jadwal siram dan pemupukan hanya jadi kolom bila tabel cukup lebar; selain itu tampil di panel detail. */
    private static final int LEBAR_KOLOM_PENUH = 1120;
    private TableColumn kolomJadwal;
    private TableColumn kolomPupuk;
    private boolean kolomPanjangTampil = true;
    private JPanel panelDetail;
    private final TableRowSorter<DefaultTableModel> penyaring = new TableRowSorter<>(modelTabel);
    private final CardLayout kartuIsi = new CardLayout();
    private final JPanel areaIsi = new JPanel(kartuIsi);
    private final JLabel lblKosong = new JLabel("", JLabel.CENTER);

    private List<RiwayatAnalisis> daftar = new ArrayList<>();

    public RiwayatPanel(AnalisisService analisisService, ExportService exportService) {
        this.analisisService = analisisService;
        this.exportService = exportService;
        susunTampilan();
        pasangAksi();
    }

    private void susunTampilan() {
        setLayout(new BorderLayout());
        setBackground(Tema.LATAR);
        HalamanGulir isi = new HalamanGulir(760);
        isi.setLayout(new BorderLayout(0, 16));
        isi.setBorder(BorderFactory.createEmptyBorder(24, 28, 24, 28));

        JPanel kepala = new JPanel(new BorderLayout());
        kepala.setOpaque(false);
        JPanel kiri = new JPanel(new java.awt.GridLayout(2, 1, 0, 2));
        kiri.setOpaque(false);
        kiri.add(Tema.judulHalaman("Riwayat analisis"));
        kiri.add(Tema.teksRedup("Hasil analisis yang pernah disimpan."));
        kepala.add(kiri, BorderLayout.WEST);

        JPanel kanan = new JPanel(new BorderLayout(0, 6));
        kanan.setOpaque(false);
        btnExport.setFont(Tema.font(Font.BOLD, 14));
        btnExport.setBorder(BorderFactory.createEmptyBorder(12, 24, 12, 24));
        JPanel wadahExport = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        wadahExport.setOpaque(false);
        wadahExport.add(btnExport);
        kanan.add(wadahExport, BorderLayout.NORTH);
        kanan.add(pesan, BorderLayout.SOUTH);
        pesan.setHorizontalAlignment(JLabel.RIGHT);
        kepala.add(kanan, BorderLayout.EAST);
        isi.add(kepala, BorderLayout.NORTH);

        KartuPanel kartu = new KartuPanel(new BorderLayout(0, 10));
        kartu.setBorder(BorderFactory.createEmptyBorder(16, 18, 16, 18));

        JPanel alat = new JPanel(new BorderLayout(10, 0));
        alat.setOpaque(false);
        Tema.gayaInput(txtCari);
        txtCari.setToolTipText("Cari nama tanaman, ID, atau isi rekomendasi");
        JPanel kiriAlat = new JPanel(new BorderLayout(12, 0));
        kiriAlat.setOpaque(false);
        kiriAlat.add(txtCari, BorderLayout.CENTER);
        kiriAlat.add(lblJumlah, BorderLayout.EAST);
        alat.add(kiriAlat, BorderLayout.CENTER);
        JPanel kananAlat = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        kananAlat.setOpaque(false);
        kananAlat.add(btnHapus);
        kananAlat.add(btnBersihkan);
        alat.add(kananAlat, BorderLayout.EAST);
        kartu.add(alat, BorderLayout.NORTH);

        Tema.gayaTabel(tabel);
        tabel.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabel.setRowSorter(penyaring);
        tabel.setAutoResizeMode(JTable.AUTO_RESIZE_ALL_COLUMNS);
        int[] lebar = {92, 150, 180, 86, 80, 72, 220, 260, 380};
        int[] minim = {86, 140, 120, 82, 76, 66, 100, 110, 160};
        for (int i = 0; i < lebar.length; i++) {
            tabel.getColumnModel().getColumn(i).setPreferredWidth(lebar[i]);
            tabel.getColumnModel().getColumn(i).setMinWidth(minim[i]);
        }
        // Teks panjang membungkus ke baris berikutnya, jadi terbaca penuh tanpa geser ke samping
        pembungkus = new PembungkusKolom(tabel, 2, 6, 7, 8);
        kolomJadwal = tabel.getColumnModel().getColumn(6);
        kolomPupuk = tabel.getColumnModel().getColumn(7);
        JScrollPane gulir = new JScrollPane(tabel);
        gulir.setBorder(BorderFactory.createLineBorder(Tema.GARIS));
        gulir.getViewport().setBackground(Color.WHITE);
        gulir.setPreferredSize(new java.awt.Dimension(0, 38 + 8 * 36));
        Tema.gayaGulir(gulir);
        // Semua sembilan kolom tampil di jendela lebar; di jendela sempit dua kolom terpanjang pindah ke panel detail.
        gulir.addComponentListener(new java.awt.event.ComponentAdapter() {
            @Override
            public void componentResized(java.awt.event.ComponentEvent e) {
                aturKolomPanjang(gulir.getWidth() >= LEBAR_KOLOM_PENUH);
            }
        });

        lblKosong.setFont(Tema.font(Font.PLAIN, 14));
        lblKosong.setForeground(Tema.TEKS_REDUP);
        areaIsi.setOpaque(false);
        areaIsi.add(gulir, "tabel");
        areaIsi.add(lblKosong, "kosong");
        kartu.add(areaIsi, BorderLayout.CENTER);
        kartu.add(buatPanelDetail(), BorderLayout.SOUTH);
        isi.add(kartu, BorderLayout.CENTER);
        add(HalamanGulir.bungkus(isi), BorderLayout.CENTER);

        btnHapus.setEnabled(false);
        tabel.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) tampilkanDetail();
        });
        tampilkanDetail();
    }

    // ------------------------------------------------------------------ detail baris terpilih

    private final JTextArea isiJadwal = teksDetail();
    private final JTextArea isiPupuk = teksDetail();

    private static JTextArea teksDetail() {
        JTextArea t = new JTextArea(2, 20);
        t.setEditable(false);
        t.setOpaque(false);
        t.setLineWrap(true);
        t.setWrapStyleWord(true);
        t.setFont(Tema.font(Font.PLAIN, 13));
        t.setForeground(Tema.TEKS);
        t.setBorder(BorderFactory.createEmptyBorder());
        return t;
    }

    private JPanel buatPanelDetail() {
        JPanel p = panelDetail = new JPanel(new java.awt.GridLayout(1, 2, 24, 0));
        p.setOpaque(false);
        p.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, Tema.GARIS),
                BorderFactory.createEmptyBorder(14, 2, 0, 2)));
        p.add(blokDetail("Jadwal siram", isiJadwal));
        p.add(blokDetail("Pemupukan", isiPupuk));
        p.setVisible(!kolomPanjangTampil);
        return p;
    }

    private JPanel blokDetail(String judul, JTextArea isi) {
        JPanel b = new JPanel(new BorderLayout(0, 4));
        b.setOpaque(false);
        b.add(Tema.labelField(judul), BorderLayout.NORTH);
        b.add(isi, BorderLayout.CENTER);
        return b;
    }

    /** Menampilkan atau menyembunyikan kolom Jadwal siram dan Pemupukan. Datanya tetap ada di model. */
    private void aturKolomPanjang(boolean tampil) {
        if (tampil == kolomPanjangTampil) return;
        kolomPanjangTampil = tampil;
        if (tampil) {
            tabel.addColumn(kolomJadwal);
            tabel.moveColumn(tabel.getColumnCount() - 1, 6);
            tabel.addColumn(kolomPupuk);
            tabel.moveColumn(tabel.getColumnCount() - 1, 7);
        } else {
            tabel.removeColumn(kolomPupuk);
            tabel.removeColumn(kolomJadwal);
        }
        panelDetail.setVisible(!tampil);
        panelDetail.getParent().revalidate();
    }

    private void tampilkanDetail() {
        int baris = tabel.getSelectedRow();
        if (baris < 0) {
            isiJadwal.setText("Pilih satu baris untuk melihat jadwal siram.");
            isiPupuk.setText("Pilih satu baris untuk melihat jadwal pemupukan.");
            isiJadwal.setForeground(Tema.TEKS_REDUP);
            isiPupuk.setForeground(Tema.TEKS_REDUP);
            return;
        }
        int m = tabel.convertRowIndexToModel(baris);
        isiJadwal.setText(String.valueOf(modelTabel.getValueAt(m, 6)));
        isiPupuk.setText(String.valueOf(modelTabel.getValueAt(m, 7)));
        isiJadwal.setForeground(Tema.TEKS);
        isiPupuk.setForeground(Tema.TEKS);
    }

    private void pasangAksi() {
        btnExport.addActionListener(e -> aksiExport());
        btnHapus.addActionListener(e -> aksiHapus());
        btnBersihkan.addActionListener(e -> aksiBersihkan());
        tabel.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) btnHapus.setEnabled(tabel.getSelectedRow() >= 0);
        });
        txtCari.getDocument().addDocumentListener(new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e) { terapkanFilter(); }
            @Override public void removeUpdate(DocumentEvent e) { terapkanFilter(); }
            @Override public void changedUpdate(DocumentEvent e) { terapkanFilter(); }
        });
    }


    @Override
    public void muatUlang() {
        Tugas.jalankan(analisisService::getSemuaRiwayat, hasil -> {
            daftar = hasil;
            isiTabel();
        }, e -> {
            pesan.error(Pesan.ramah(e));
            lblKosong.setText("Riwayat belum bisa dimuat. Periksa koneksi database.");
            kartuIsi.show(areaIsi, "kosong");
        });
    }

    private void isiTabel() {
        modelTabel.setRowCount(0);
        for (RiwayatAnalisis r : daftar) {
            modelTabel.addRow(new Object[]{
                    r.getIdRiwayat(),
                    r.getWaktuAnalisis(),
                    r.getNamaTanaman() + " (" + r.getIdTanaman() + ")",
                    Tema.angkaRingkas(r.getKelembapanTanah()) + "%",
                    Tema.angkaRingkas(r.getSuhuUdara()) + "°C",
                    Tema.angka(r.getKebutuhanAir(), 1) + " L",
                    r.getJadwalPenyiraman(),
                    r.getPemupukan(),
                    r.getRekomendasi()
            });
        }
        btnExport.setEnabled(!daftar.isEmpty());
        btnBersihkan.setEnabled(!daftar.isEmpty());
        btnHapus.setEnabled(false);
        if (daftar.isEmpty()) {
            lblKosong.setText("Belum ada riwayat. Buka menu Tanaman, pilih tanaman, lalu klik Analisis.");
            kartuIsi.show(areaIsi, "kosong");
        } else {
            kartuIsi.show(areaIsi, "tabel");
        }
        terapkanFilter();
    }

    private void terapkanFilter() {
        String kata = txtCari.getText().trim();
        if (kata.isEmpty()) {
            penyaring.setRowFilter(null);
        } else {
            penyaring.setRowFilter(RowFilter.regexFilter("(?i)" + Pattern.quote(kata)));
        }
        int tampil = tabel.getRowCount();
        lblJumlah.setText(kata.isEmpty() ? daftar.size() + " riwayat" : tampil + " dari " + daftar.size());
    }


    private void aksiExport() {
        if (daftar.isEmpty()) {
            pesan.peringatan("Belum ada riwayat untuk diekspor.");
            return;
        }
        String ekstensi = ExportService.EKSTENSI;
        JFileChooser pemilih = new JFileChooser();
        pemilih.setDialogTitle("Simpan laporan riwayat");
        pemilih.setFileFilter(new FileNameExtensionFilter("Berkas " + ekstensi.toUpperCase(), ekstensi));
        pemilih.setSelectedFile(new File("riwayat-smartkebun-" + LocalDate.now() + "." + ekstensi));
        if (pemilih.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) return;

        File tujuan = pemilih.getSelectedFile();
        if (!tujuan.getName().toLowerCase().endsWith("." + ekstensi)) {
            tujuan = new File(tujuan.getParentFile(), tujuan.getName() + "." + ekstensi);
        }
        if (tujuan.exists() && !Pesan.konfirmasi(this, "Timpa berkas",
                "Berkas \"" + tujuan.getName() + "\" sudah ada. Timpa dengan yang baru?", "Timpa")) {
            return;
        }
        final File berkas = tujuan;
        final List<RiwayatAnalisis> data = new ArrayList<>(daftar);
        btnExport.setEnabled(false);
        btnExport.setText("Mengekspor...");
        Tugas.jalankan(() -> {
            exportService.exportRiwayat(data, berkas);
            return berkas;
        }, hasil -> {
            selesaiExport();
            pesan.sukses(data.size() + " riwayat disimpan ke " + hasil.getName());
        }, e -> {
            selesaiExport();
            pesan.error("Export gagal: " + Pesan.ramah(e));
        });
    }

    private void selesaiExport() {
        btnExport.setText("Export ke Excel");
        btnExport.setEnabled(!daftar.isEmpty());
    }

    private void aksiHapus() {
        int baris = tabel.getSelectedRow();
        if (baris < 0) {
            pesan.peringatan("Pilih satu riwayat di tabel terlebih dahulu.");
            return;
        }
        final int indeks = tabel.convertRowIndexToModel(baris);
        final String id = daftar.get(indeks).getIdRiwayat();
        if (!Pesan.konfirmasi(this, "Hapus riwayat", "Hapus riwayat " + id + "?\nData tidak dapat dikembalikan.", "Hapus")) {
            return;
        }
        Tugas.jalankan(() -> analisisService.hapusRiwayat(indeks), berhasil -> {
            if (berhasil) {
                pesan.sukses("Riwayat " + id + " dihapus.");
            } else {
                pesan.peringatan("Riwayat sudah tidak ada. Daftar dimuat ulang.");
            }
            muatUlang();
        }, e -> pesan.error("Gagal menghapus riwayat: " + Pesan.ramah(e)));
    }

    private void aksiBersihkan() {
        if (!Pesan.konfirmasi(this, "Bersihkan riwayat",
                "Hapus seluruh " + daftar.size() + " riwayat analisis?\nData tidak dapat dikembalikan.", "Hapus semua")) {
            return;
        }
        Tugas.jalankan(() -> {
            analisisService.bersihkanRiwayat();
            return Boolean.TRUE;
        }, ok -> {
            pesan.sukses("Seluruh riwayat dibersihkan.");
            muatUlang();
        }, e -> pesan.error("Gagal membersihkan riwayat: " + Pesan.ramah(e)));
    }
}
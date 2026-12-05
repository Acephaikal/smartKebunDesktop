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
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.RowFilter;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;
import model.RiwayatAnalisis;
import service.AnalisisService;
import service.ExportService;

/**
 *
- @author Ilyas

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
    private final JTable tabel = new JTable(modelTabel);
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
        setLayout(new BorderLayout(0, 14));
        setBackground(Tema.LATAR);
        setBorder(BorderFactory.createEmptyBorder(24, 28, 24, 28));

        // Kepala: judul di kiri, tombol Export menonjol di kanan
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
        add(kepala, BorderLayout.NORTH);

        // Isi: baris alat + tabel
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
        kiriAlat.setPreferredSize(new java.awt.Dimension(420, 38));
        alat.add(kiriAlat, BorderLayout.WEST);
        JPanel kananAlat = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        kananAlat.setOpaque(false);
        kananAlat.add(btnHapus);
        kananAlat.add(btnBersihkan);
        alat.add(kananAlat, BorderLayout.EAST);
        kartu.add(alat, BorderLayout.NORTH);

        Tema.gayaTabel(tabel);
        tabel.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabel.setRowSorter(penyaring);
        tabel.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
        int[] lebar = {80, 170, 190, 80, 80, 90, 260, 280, 420};
        for (int i = 0; i < lebar.length; i++) {
            tabel.getColumnModel().getColumn(i).setPreferredWidth(lebar[i]);
        }
        JScrollPane gulir = new JScrollPane(tabel);
        gulir.setBorder(BorderFactory.createLineBorder(Tema.GARIS));
        gulir.getViewport().setBackground(Color.WHITE);

        lblKosong.setFont(Tema.font(Font.PLAIN, 14));
        lblKosong.setForeground(Tema.TEKS_REDUP);
        areaIsi.setOpaque(false);
        areaIsi.add(gulir, "tabel");
        areaIsi.add(lblKosong, "kosong");
        kartu.add(areaIsi, BorderLayout.CENTER);
        add(kartu, BorderLayout.CENTER);

        btnHapus.setEnabled(false);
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

    // ------------------------------------------------------------------ data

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

    // ------------------------------------------------------------------ aksi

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

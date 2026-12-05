package view;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.DefaultComboBoxModel;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SpinnerDateModel;
import javax.swing.table.DefaultTableModel;
import model.HasilPanen;
import model.ItemKatalog;
import model.KondisiLingkungan;
import model.Tanaman;
import model.TanamanBuah;
import model.TanamanSayur;
import service.AnalisisService;
import service.KatalogTanaman;
import service.KebunManager;
import service.PanenService;

/**
 *
 * @author Ilyas
 */

/** Kelola tanaman. Sorotan halaman ini: tabel dengan status panen berwarna. */
public class ManajemenPanel extends JPanel implements HalamanSegar {
    private static final String PILIH_KATALOG = "Pilih dari katalog (opsional)";
    private static final String JENIS_SAYUR = "Tanaman Sayur";
    private static final String JENIS_BUAH = "Tanaman Buah";
    private static final int KOLOM_STATUS = 5;

    private final KebunManager kebunManager;
    private final AnalisisService analisisService;
    private final KatalogTanaman katalog;
    private final PanenService panenService;

    private final BarisPesan pesan = new BarisPesan();
    private final JComboBox<Object> cmbKatalog = new JComboBox<>();
    private final JComboBox<String> cmbJenis = new JComboBox<>(new String[]{JENIS_SAYUR, JENIS_BUAH});
    private final JTextField txtNama = new JTextField();
    private final JTextField txtLuas = new JTextField();
    private final JTextField txtKelembapan = new JTextField();
    private final JTextField txtSuhu = new JTextField();
    private final JSpinner spnTanam;
    private final JLabel lblInfoKatalog = Tema.teksRedup(" ");
    private final JLabel lblJumlah = Tema.teksRedup(" ");

    private final TombolModern btnTambah = new TombolModern("Tambah tanaman", TombolModern.Gaya.PRIMER);
    private final TombolModern btnSimpan = new TombolModern("Simpan perubahan", TombolModern.Gaya.SEKUNDER);
    private final TombolModern btnReset = new TombolModern("Kosongkan form", TombolModern.Gaya.SEKUNDER);
    private final TombolModern btnAnalisis = new TombolModern("Analisis dan simpan ke riwayat", TombolModern.Gaya.PRIMER);
    private final TombolModern btnHapus = new TombolModern("Hapus", TombolModern.Gaya.BAHAYA);

    private final DefaultTableModel modelTabel = new DefaultTableModel(
            new String[]{"ID", "Nama", "Jenis", "Umur", "Est. panen", "Status", "Est. hasil", "Lembap", "Suhu"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable tabel = new JTable(modelTabel) {
        /** Mengikuti lebar jendela; menggulir ke samping hanya bila lebih sempit dari lebar minimum kolom. */
        @Override
        public boolean getScrollableTracksViewportWidth() {
            if (!(getParent() instanceof javax.swing.JViewport)) return super.getScrollableTracksViewportWidth();
            int minim = 0;
            for (int i = 0; i < getColumnCount(); i++) minim += getColumnModel().getColumn(i).getMinWidth();
            return getParent().getWidth() >= minim;
        }
    };
    private final JTextArea txtHasil = new JTextArea(5, 40);

    private List<Tanaman> daftar = new ArrayList<>();
    private Tanaman sedangDiedit;
    private boolean mengisiForm = false;

    public ManajemenPanel(KebunManager kebunManager, AnalisisService analisisService,
                          KatalogTanaman katalog, PanenService panenService) {
        this.kebunManager = kebunManager;
        this.analisisService = analisisService;
        this.katalog = katalog;
        this.panenService = panenService;

        Date sekarang = new Date();
        spnTanam = new JSpinner(new SpinnerDateModel(sekarang, null, sekarang, Calendar.DAY_OF_MONTH));
        spnTanam.setLocale(Tema.getLocaleIndonesia());
        spnTanam.setEditor(new JSpinner.DateEditor(spnTanam, "dd MMM yyyy"));

        susunTampilan();
        pasangAksi();
        keluarModeEdit();
    }

    // ------------------------------------------------------------------ tampilan

    private void susunTampilan() {
        setLayout(new BorderLayout());
        setBackground(Tema.LATAR);

        // Isi menggulir bila jendela pendek, dan memanjang memenuhi layar bila jendela tinggi.
        HalamanGulir isi = new HalamanGulir(760);
        isi.setLayout(new BorderLayout(0, 16));
        isi.setBorder(BorderFactory.createEmptyBorder(24, 28, 24, 28));

        JPanel atas = new JPanel();
        atas.setOpaque(false);
        atas.setLayout(new BoxLayout(atas, BoxLayout.Y_AXIS));
        atas.add(buatKepala());
        atas.add(Box.createVerticalStrut(14));
        atas.add(buatKartuForm());
        isi.add(atas, BorderLayout.NORTH);
        isi.add(buatKartuTabel(), BorderLayout.CENTER);
        isi.add(buatKartuHasil(), BorderLayout.SOUTH);
        add(HalamanGulir.bungkus(isi), BorderLayout.CENTER);
    }

    private JPanel buatKepala() {
        JPanel p = new JPanel(new BorderLayout());
        p.setOpaque(false);
        p.setAlignmentX(LEFT_ALIGNMENT);
        JPanel kiri = new JPanel(new java.awt.GridLayout(2, 1, 0, 2));
        kiri.setOpaque(false);
        kiri.add(Tema.judulHalaman("Tanaman"));
        kiri.add(Tema.teksRedup("Catat tanaman, pantau umur dan perkiraan panennya."));
        p.add(kiri, BorderLayout.WEST);
        p.add(pesan, BorderLayout.EAST);
        return p;
    }

    private KartuPanel buatKartuForm() {
        KartuPanel kartu = new KartuPanel(new BorderLayout());
        kartu.setBorder(BorderFactory.createEmptyBorder(18, 20, 16, 20));
        kartu.setAlignmentX(LEFT_ALIGNMENT);

        for (JTextField f : new JTextField[]{txtNama, txtLuas, txtKelembapan, txtSuhu}) {
            Tema.gayaInput(f);
        }
        Tema.gayaCombo(cmbKatalog);
        Tema.gayaCombo(cmbJenis);
        spnTanam.setBorder(BorderFactory.createLineBorder(Tema.GARIS));
        JTextField isiTanggal = ((JSpinner.DefaultEditor) spnTanam.getEditor()).getTextField();
        isiTanggal.setFont(Tema.font(Font.PLAIN, 14));
        isiTanggal.setBackground(Color.WHITE);
        isiTanggal.setBorder(BorderFactory.createEmptyBorder(7, 10, 7, 6));

        DefaultComboBoxModel<Object> model = new DefaultComboBoxModel<>();
        model.addElement(PILIH_KATALOG);
        for (ItemKatalog item : katalog.getSemua()) model.addElement(item);
        cmbKatalog.setModel(model);

        txtLuas.setToolTipText("Dalam meter persegi, contoh: 12,5");
        txtKelembapan.setToolTipText("0 sampai 100 persen");
        txtSuhu.setToolTipText("Dalam derajat Celsius");

        // Baris 1: yang butuh ruang (nama, katalog) melebar mengikuti jendela
        JPanel baris1 = new JPanel(new GridBagLayout());
        baris1.setOpaque(false);
        tambahField(baris1, "Katalog tanaman", cmbKatalog, 0, 1.5, 220);
        tambahField(baris1, "Nama tanaman", txtNama, 1, 1.5, 190);
        tambahField(baris1, "Jenis", cmbJenis, 2, 0.5, 170);
        tambahField(baris1, "Tanggal tanam", spnTanam, 3, 0.5, 150);

        // Baris 2: isian angka berukuran tetap
        JPanel baris2 = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        baris2.setOpaque(false);
        baris2.add(kolomTetap("Luas (m²)", txtLuas, 150, 0));
        baris2.add(kolomTetap("Kelembapan (%)", txtKelembapan, 150, 14));
        baris2.add(kolomTetap("Suhu (°C)", txtSuhu, 150, 14));

        // Baris 3: petunjuk di kiri, tombol di kanan
        JPanel bawah = new JPanel(new BorderLayout(12, 0));
        bawah.setOpaque(false);
        bawah.add(lblInfoKatalog, BorderLayout.CENTER);
        JPanel tombol = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        tombol.setOpaque(false);
        tombol.add(btnReset);
        tombol.add(btnSimpan);
        tombol.add(btnTambah);
        bawah.add(tombol, BorderLayout.EAST);

        JPanel isi = new JPanel();
        isi.setOpaque(false);
        isi.setLayout(new BoxLayout(isi, BoxLayout.Y_AXIS));
        for (JPanel p : new JPanel[]{baris1, baris2, bawah}) p.setAlignmentX(LEFT_ALIGNMENT);
        isi.add(baris1);
        isi.add(Box.createVerticalStrut(14));
        isi.add(baris2);
        isi.add(Box.createVerticalStrut(14));
        isi.add(bawah);
        kartu.add(isi, BorderLayout.CENTER);
        return kartu;
    }

    private void tambahField(JPanel panel, String label, JComponent isi, int kolom, double bobot, int lebar) {
        isi.setPreferredSize(new Dimension(lebar, 40));
        isi.setMinimumSize(new Dimension((int) (lebar * 0.88), 40));
        GridBagConstraints c = new GridBagConstraints();
        c.gridx = kolom;
        c.weightx = bobot;
        c.fill = GridBagConstraints.HORIZONTAL;
        c.anchor = GridBagConstraints.WEST;

        c.gridy = 0;
        c.insets = new Insets(0, kolom == 0 ? 0 : 14, 5, 0);
        panel.add(Tema.labelField(label), c);
        c.gridy = 1;
        c.insets = new Insets(0, kolom == 0 ? 0 : 14, 0, 0);
        panel.add(isi, c);
    }

    private JPanel kolomTetap(String label, JComponent isi, int lebar, int jarakKiri) {
        isi.setPreferredSize(new Dimension(lebar, 40));
        JPanel p = new JPanel(new BorderLayout(0, 5));
        p.setOpaque(false);
        p.setBorder(BorderFactory.createEmptyBorder(0, jarakKiri, 0, 0));
        p.add(Tema.labelField(label), BorderLayout.NORTH);
        p.add(isi, BorderLayout.CENTER);
        return p;
    }

    private KartuPanel buatKartuTabel() {
        KartuPanel kartu = new KartuPanel(new BorderLayout(0, 10));
        kartu.setBorder(BorderFactory.createEmptyBorder(16, 18, 16, 18));

        JPanel kepala = new JPanel(new BorderLayout());
        kepala.setOpaque(false);
        JPanel judul = new JPanel(new GridBagLayout());
        judul.setOpaque(false);
        GridBagConstraints cj = new GridBagConstraints();
        cj.insets = new Insets(0, 0, 0, 10);
        judul.add(Tema.judulBagian("Daftar tanaman"), cj);
        judul.add(lblJumlah, cj);
        kepala.add(judul, BorderLayout.WEST);
        JPanel aksi = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        aksi.setOpaque(false);
        aksi.add(btnHapus);
        aksi.add(btnAnalisis);
        kepala.add(aksi, BorderLayout.EAST);
        kartu.add(kepala, BorderLayout.NORTH);

        Tema.gayaTabel(tabel);
        tabel.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabel.getColumnModel().getColumn(KOLOM_STATUS).setCellRenderer(new BadgeRenderer());
        int[] lebar = {90, 200, 80, 90, 120, 140, 100, 80, 80};
        int[] minim = {82, 96, 58, 76, 100, 116, 84, 70, 74};
        for (int i = 0; i < lebar.length; i++) {
            tabel.getColumnModel().getColumn(i).setPreferredWidth(lebar[i]);
            tabel.getColumnModel().getColumn(i).setMinWidth(minim[i]);
        }
        JScrollPane gulir = new JScrollPane(tabel);
        gulir.setBorder(BorderFactory.createLineBorder(Tema.GARIS));
        gulir.getViewport().setBackground(Color.WHITE);
        gulir.setPreferredSize(new Dimension(0, 38 + 6 * 36)); // minimal 6 baris terlihat
        Tema.gayaGulir(gulir);
        kartu.add(gulir, BorderLayout.CENTER);
        return kartu;
    }

    private KartuPanel buatKartuHasil() {
        KartuPanel kartu = new KartuPanel(new BorderLayout(0, 8));
        kartu.setBorder(BorderFactory.createEmptyBorder(14, 18, 14, 18));
        kartu.add(Tema.judulBagian("Hasil analisis"), BorderLayout.NORTH);
        txtHasil.setEditable(false);
        txtHasil.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 13));
        txtHasil.setForeground(Tema.TEKS);
        txtHasil.setBackground(new Color(0xF8FAF7));
        txtHasil.setMargin(new Insets(8, 10, 8, 10));
        txtHasil.setText(TEKS_PETUNJUK);
        JScrollPane gulir = new JScrollPane(txtHasil);
        gulir.setBorder(BorderFactory.createLineBorder(Tema.GARIS));
        gulir.setPreferredSize(new Dimension(0, 130));
        Tema.gayaGulir(gulir);
        kartu.add(gulir, BorderLayout.CENTER);
        return kartu;
    }

    private static final String TEKS_PETUNJUK =
            "Pilih satu tanaman di tabel, lalu klik \"Analisis dan simpan ke riwayat\"\n"
            + "untuk melihat kebutuhan air, jadwal siram, pupuk, dan perkiraan panen.";

    // ------------------------------------------------------------------ aksi

    private void pasangAksi() {
        cmbKatalog.addActionListener(e -> {
            Object dipilih = cmbKatalog.getSelectedItem();
            if (mengisiForm) return;
            if (dipilih instanceof ItemKatalog) {
                ItemKatalog item = (ItemKatalog) dipilih;
                txtNama.setText(item.getNama());
                cmbJenis.setSelectedItem(item.getJenis());
                lblInfoKatalog.setText("Perkiraan panen " + item.getMasaPanenHari() + " hari, hasil sekitar "
                        + Tema.angkaRingkas(item.getHasilKgPerM2()) + " kg per m².");
            } else {
                lblInfoKatalog.setText("Pilih dari katalog agar nama dan jenis terisi otomatis.");
            }
        });
        btnTambah.addActionListener(e -> aksiTambah());
        btnSimpan.addActionListener(e -> aksiSimpan());
        btnReset.addActionListener(e -> keluarModeEdit());
        btnHapus.addActionListener(e -> aksiHapus());
        btnAnalisis.addActionListener(e -> aksiAnalisis());
        tabel.getSelectionModel().addListSelectionListener(e -> {
            if (e.getValueIsAdjusting()) return;
            int baris = tabel.getSelectedRow();
            boolean ada = baris >= 0 && baris < daftar.size();
            btnHapus.setEnabled(ada);
            btnAnalisis.setEnabled(ada);
            if (ada) masukModeEdit(daftar.get(baris));
        });
    }

    private void aksiTambah() {
        final DataForm data;
        try {
            data = bacaForm();
        } catch (InputTidakValid ex) {
            tampilkanSalahInput(ex);
            return;
        }
        btnTambah.setEnabled(false);
        Tugas.jalankan(() -> {
            String id = kebunManager.generateIdTanaman();
            kebunManager.tambahTanaman(data.buat(id));
            return id;
        }, id -> {
            btnTambah.setEnabled(true);
            pesan.sukses("Tanaman " + id + " berhasil ditambahkan.");
            keluarModeEdit();
            muatUlang();
        }, e -> {
            btnTambah.setEnabled(true);
            pesan.error("Gagal menambah tanaman: " + Pesan.ramah(e));
        });
    }

    private void aksiSimpan() {
        if (sedangDiedit == null) return;
        final DataForm data;
        try {
            data = bacaForm();
        } catch (InputTidakValid ex) {
            tampilkanSalahInput(ex);
            return;
        }
        final String id = sedangDiedit.getIdTanaman();
        btnSimpan.setEnabled(false);
        Tugas.jalankan(() -> kebunManager.updateTanaman(id, data.nama, data.umurHari, data.luas,
                new KondisiLingkungan(data.kelembapan, data.suhu)), berhasil -> {
            btnSimpan.setEnabled(true);
            if (berhasil) {
                pesan.sukses("Perubahan " + id + " disimpan.");
                keluarModeEdit();
                muatUlang();
            } else {
                pesan.error("Tanaman " + id + " tidak ditemukan. Mungkin sudah dihapus dari perangkat lain.");
                muatUlang();
            }
        }, e -> {
            btnSimpan.setEnabled(true);
            pesan.error("Gagal menyimpan perubahan: " + Pesan.ramah(e));
        });
    }

    private void aksiHapus() {
        Tanaman t = tanamanTerpilih();
        if (t == null) return;
        String isi = "Hapus " + t.getNamaTanaman() + " (" + t.getIdTanaman() + ")?\nData tanaman ini tidak dapat dikembalikan.";
        if (!Pesan.konfirmasi(this, "Hapus tanaman", isi, "Hapus")) return;
        final String id = t.getIdTanaman();
        btnHapus.setEnabled(false);
        Tugas.jalankan(() -> kebunManager.hapusTanaman(id), berhasil -> {
            if (berhasil) {
                pesan.sukses("Tanaman " + id + " dihapus.");
            } else {
                pesan.peringatan("Tanaman " + id + " sudah tidak ada. Daftar dimuat ulang.");
            }
            txtHasil.setText(TEKS_PETUNJUK);
            keluarModeEdit();
            muatUlang();
        }, e -> {
            btnHapus.setEnabled(true);
            pesan.error("Gagal menghapus tanaman: " + Pesan.ramah(e));
        });
    }

    private void aksiAnalisis() {
        final Tanaman t = tanamanTerpilih();
        if (t == null) return;
        btnAnalisis.setEnabled(false);
        Tugas.jalankan(() -> {
            analisisService.analisisDanSimpan(t);
            return analisisService.formatHasilAnalisis(t) + "\n"
                    + panenService.hitung(t).ringkasan();
        }, teks -> {
            btnAnalisis.setEnabled(true);
            txtHasil.setText(teks);
            txtHasil.setCaretPosition(0);
            pesan.sukses("Analisis " + t.getIdTanaman() + " tersimpan di Riwayat.");
        }, e -> {
            btnAnalisis.setEnabled(true);
            pesan.error("Analisis gagal: " + Pesan.ramah(e));
        });
    }

    // ------------------------------------------------------------------ data

    @Override
    public void muatUlang() {
        Tugas.jalankan(kebunManager::getSemuaTanaman, hasil -> {
            daftar = hasil;
            isiTabel();
        }, e -> pesan.error(Pesan.ramah(e)));
    }

    private void isiTabel() {
        modelTabel.setRowCount(0);
        for (Tanaman t : daftar) {
            HasilPanen h = panenService.hitung(t);
            modelTabel.addRow(new Object[]{
                    t.getIdTanaman(),
                    t.getNamaTanaman(),
                    t.getJenisTanaman().replace("Tanaman ", ""),
                    t.getUmurHari() + " hari",
                    h.getTanggalPanenFormatted(),
                    h.getStatus().getLabel(),
                    Tema.angka(h.getEstimasiKg(), 1) + " kg",
                    Tema.angkaRingkas(t.getLingkungan().getKelembapanTanah()) + "%",
                    Tema.angkaRingkas(t.getLingkungan().getSuhuUdara()) + "°C"
            });
        }
        lblJumlah.setText(daftar.size() + " tanaman");
        tabel.clearSelection();
        btnHapus.setEnabled(false);
        btnAnalisis.setEnabled(false);
    }

    private Tanaman tanamanTerpilih() {
        int baris = tabel.getSelectedRow();
        if (baris < 0 || baris >= daftar.size()) {
            pesan.peringatan("Pilih satu tanaman di tabel terlebih dahulu.");
            return null;
        }
        return daftar.get(baris);
    }

    // ------------------------------------------------------------------ form

    private void masukModeEdit(Tanaman t) {
        sedangDiedit = t;
        mengisiForm = true;
        cmbKatalog.setSelectedIndex(0);
        cmbJenis.setSelectedItem(t.getJenisTanaman());
        txtNama.setText(t.getNamaTanaman());
        spnTanam.setValue(toDate(LocalDate.now().minusDays(t.getUmurHari())));
        txtLuas.setText(Tema.angkaRingkas(t.getLuasLahan()));
        txtKelembapan.setText(Tema.angkaRingkas(t.getLingkungan().getKelembapanTanah()));
        txtSuhu.setText(Tema.angkaRingkas(t.getLingkungan().getSuhuUdara()));
        mengisiForm = false;
        cmbKatalog.setEnabled(false);
        cmbJenis.setEnabled(false);
        cmbJenis.setToolTipText("Jenis tidak dapat diubah. Hapus lalu tambah ulang bila salah.");
        btnSimpan.setEnabled(true);
        btnTambah.setEnabled(false);
        lblInfoKatalog.setText("Mengedit " + t.getIdTanaman() + ". Ubah isian lalu klik Simpan perubahan.");
    }

    private void keluarModeEdit() {
        sedangDiedit = null;
        mengisiForm = true;
        cmbKatalog.setSelectedIndex(0);
        cmbJenis.setSelectedIndex(0);
        txtNama.setText("");
        txtLuas.setText("");
        txtKelembapan.setText("");
        txtSuhu.setText("");
        spnTanam.setValue(new Date());
        mengisiForm = false;
        cmbKatalog.setEnabled(true);
        cmbJenis.setEnabled(true);
        cmbJenis.setToolTipText(null);
        btnSimpan.setEnabled(false);
        btnTambah.setEnabled(true);
        tabel.clearSelection();
        lblInfoKatalog.setText("Pilih dari katalog agar nama dan jenis terisi otomatis.");
    }

    private void tampilkanSalahInput(InputTidakValid ex) {
        pesan.peringatan(ex.getMessage());
        if (ex.fokus != null) ex.fokus.requestFocusInWindow();
    }

    private DataForm bacaForm() throws InputTidakValid {
        String nama = txtNama.getText().trim();
        if (nama.isEmpty()) throw new InputTidakValid("Nama tanaman belum diisi.", txtNama);

        LocalDate tanam = toLocalDate((Date) spnTanam.getValue());
        if (tanam.isAfter(LocalDate.now())) {
            throw new InputTidakValid("Tanggal tanam tidak boleh di masa depan.", spnTanam);
        }
        int umur = (int) ChronoUnit.DAYS.between(tanam, LocalDate.now());

        double luas = angka(txtLuas, "Luas lahan");
        if (luas <= 0) throw new InputTidakValid("Luas lahan harus lebih dari 0 m².", txtLuas);
        double lembap = angka(txtKelembapan, "Kelembapan tanah");
        if (lembap < 0 || lembap > 100) {
            throw new InputTidakValid("Kelembapan tanah harus antara 0 dan 100 persen.", txtKelembapan);
        }
        double suhu = angka(txtSuhu, "Suhu udara");
        if (suhu < -10 || suhu > 60) {
            throw new InputTidakValid("Suhu udara harus antara -10 dan 60 °C.", txtSuhu);
        }
        return new DataForm((String) cmbJenis.getSelectedItem(), nama, umur, luas, lembap, suhu);
    }

    private double angka(JTextField field, String namaBidang) throws InputTidakValid {
        String s = field.getText().trim().replace(',', '.');
        if (s.isEmpty()) throw new InputTidakValid(namaBidang + " belum diisi.", field);
        try {
            double v = Double.parseDouble(s);
            if (Double.isNaN(v) || Double.isInfinite(v)) throw new NumberFormatException();
            return v;
        } catch (NumberFormatException e) {
            throw new InputTidakValid(namaBidang + " harus berupa angka, contoh: 12,5.", field);
        }
    }

    private static Date toDate(LocalDate d) {
        return Date.from(d.atStartOfDay(ZoneId.systemDefault()).toInstant());
    }

    private static LocalDate toLocalDate(Date d) {
        return d.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
    }

    /** Isian form yang sudah divalidasi dan siap dijadikan objek Tanaman. */
    private static class DataForm {
        final String jenis;
        final String nama;
        final int umurHari;
        final double luas;
        final double kelembapan;
        final double suhu;

        DataForm(String jenis, String nama, int umurHari, double luas, double kelembapan, double suhu) {
            this.jenis = jenis;
            this.nama = nama;
            this.umurHari = umurHari;
            this.luas = luas;
            this.kelembapan = kelembapan;
            this.suhu = suhu;
        }

        Tanaman buat(String id) {
            KondisiLingkungan lingkungan = new KondisiLingkungan(kelembapan, suhu);
            return JENIS_SAYUR.equals(jenis)
                    ? new TanamanSayur(id, nama, umurHari, luas, lingkungan)
                    : new TanamanBuah(id, nama, umurHari, luas, lingkungan);
        }
    }

    private static class InputTidakValid extends Exception {
        final JComponent fokus;

        InputTidakValid(String pesan, JComponent fokus) {
            super(pesan);
            this.fokus = fokus;
        }
    }
}
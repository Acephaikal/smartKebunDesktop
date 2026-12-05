package view;

import model.*;
import service.AnalisisService;
import service.KebunManager;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class ManajemenPanel extends JPanel {
    private final KebunManager kebunManager;
    private final AnalisisService analisisService;
    private final RiwayatPanel riwayatPanel;

    private JComboBox<String> cmbJenis;
    private JTextField txtNama, txtUmur, txtLuas, txtKelembapan, txtSuhu;
    private JTable tabelTanaman;
    private DefaultTableModel tableModel;
    private JTextArea txtHasilAnalisis;

    public ManajemenPanel(KebunManager kebunManager, AnalisisService analisisService, RiwayatPanel riwayatPanel) {
        this.kebunManager = kebunManager;
        this.analisisService = analisisService;
        this.riwayatPanel = riwayatPanel;
        initUI();
        refreshTabel();
    }

    private void initUI() {
        setLayout(new BorderLayout(12, 12));
        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        setBackground(new Color(245, 248, 245));

        // Panel Kiri: Form Tambah / Edit
        JPanel panelForm = new JPanel(new GridLayout(7, 2, 8, 10));
        panelForm.setBackground(Color.WHITE);
        panelForm.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createTitledBorder("Form Tanaman & Kondisi Lingkungan"),
                BorderFactory.createEmptyBorder(10, 10, 10, 10)
        ));
        panelForm.setPreferredSize(new Dimension(330, 0));

        panelForm.add(new JLabel("Jenis Tanaman:"));
        cmbJenis = new JComboBox<>(new String[]{"Tanaman Sayur", "Tanaman Buah"});
        panelForm.add(cmbJenis);

        panelForm.add(new JLabel("Nama Tanaman:"));
        txtNama = new JTextField();
        panelForm.add(txtNama);

        panelForm.add(new JLabel("Umur (Hari):"));
        txtUmur = new JTextField();
        panelForm.add(txtUmur);

        panelForm.add(new JLabel("Luas Lahan (m²):"));
        txtLuas = new JTextField();
        panelForm.add(txtLuas);

        panelForm.add(new JLabel("Kelembapan Tanah (%):"));
        txtKelembapan = new JTextField();
        panelForm.add(txtKelembapan);

        panelForm.add(new JLabel("Suhu Udara (°C):"));
        txtSuhu = new JTextField();
        panelForm.add(txtSuhu);

        JButton btnTambah = new JButton("Tambah");
        JButton btnEdit = new JButton("Update Edit");
        panelForm.add(btnTambah);
        panelForm.add(btnEdit);

        add(panelForm, BorderLayout.WEST);

        // Panel Tengah: Tabel Data Tanaman
        String[] kolom = {"No", "ID Tanaman", "Jenis", "Nama", "Umur", "Luas", "Kelembapan", "Suhu"};
        tableModel = new DefaultTableModel(kolom, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tabelTanaman = new JTable(tableModel);
        tabelTanaman.setRowHeight(24);
        JScrollPane scrollTabel = new JScrollPane(tabelTanaman);
        scrollTabel.setBorder(BorderFactory.createTitledBorder("Daftar Tanaman Aktif"));
        add(scrollTabel, BorderLayout.CENTER);

        // Panel Bawah: Tombol Analisis & Hasil
        JPanel panelBawah = new JPanel(new BorderLayout(8, 8));
        panelBawah.setOpaque(false);

        JPanel panelTombol = new JPanel(new FlowLayout(FlowLayout.LEFT));
        panelTombol.setOpaque(false);
        JButton btnAnalisis = new JButton("Analisis Tanaman & Simpan ke Riwayat");
        btnAnalisis.setBackground(new Color(46, 125, 50));
        btnAnalisis.setForeground(Color.WHITE);
        JButton btnHapus = new JButton("Hapus Tanaman");
        JButton btnReset = new JButton("Reset Form");

        panelTombol.add(btnAnalisis);
        panelTombol.add(btnHapus);
        panelTombol.add(btnReset);
        panelBawah.add(panelTombol, BorderLayout.NORTH);

        txtHasilAnalisis = new JTextArea(6, 40);
        txtHasilAnalisis.setEditable(false);
        txtHasilAnalisis.setFont(new Font("Monospaced", Font.PLAIN, 13));
        txtHasilAnalisis.setMargin(new Insets(8, 8, 8, 8));
        JScrollPane scrollHasil = new JScrollPane(txtHasilAnalisis);
        scrollHasil.setBorder(BorderFactory.createTitledBorder("Hasil Analisis & Rekomendasi"));
        panelBawah.add(scrollHasil, BorderLayout.CENTER);

        add(panelBawah, BorderLayout.SOUTH);

        // Event Listeners
        btnTambah.addActionListener(e -> aksiTambah());
        btnEdit.addActionListener(e -> aksiEdit());
        btnHapus.addActionListener(e -> aksiHapus());
        btnAnalisis.addActionListener(e -> aksiAnalisis());
        btnReset.addActionListener(e -> resetForm());

        tabelTanaman.getSelectionModel().addListSelectionListener(e -> {
            int row = tabelTanaman.getSelectedRow();
            if (row >= 0 && row < kebunManager.getSemuaTanaman().size()) {
                Tanaman t = kebunManager.getSemuaTanaman().get(row);
                cmbJenis.setSelectedItem(t.getJenisTanaman());
                txtNama.setText(t.getNamaTanaman());
                txtUmur.setText(String.valueOf(t.getUmurHari()));
                txtLuas.setText(String.valueOf(t.getLuasLahan()));
                txtKelembapan.setText(String.valueOf(t.getLingkungan().getKelembapanTanah()));
                txtSuhu.setText(String.valueOf(t.getLingkungan().getSuhuUdara()));
            }
        });
    }

    private void aksiTambah() {
        try {
            String jenis = (String) cmbJenis.getSelectedItem();
            String nama = txtNama.getText().trim();
            if (nama.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Nama tanaman tidak boleh kosong!", "Validasi", JOptionPane.WARNING_MESSAGE);
                return;
            }

            int umur = Integer.parseInt(txtUmur.getText().trim());
            double luas = Double.parseDouble(txtLuas.getText().trim());
            double lembap = Double.parseDouble(txtKelembapan.getText().trim());
            double suhu = Double.parseDouble(txtSuhu.getText().trim());

            if (umur < 0 || luas <= 0 || lembap < 0 || lembap > 100) {
                JOptionPane.showMessageDialog(this, "Periksa kembali nilai input (umur/luas/kelembapan tidak valid).", "Validasi", JOptionPane.WARNING_MESSAGE);
                return;
            }

            // Memanggil method generateIdTanaman dari KebunManager buatan Anggota 1
            String idBaru = kebunManager.generateIdTanaman();
            KondisiLingkungan lingkungan = new KondisiLingkungan(lembap, suhu);
            Tanaman tanaman;

            if ("Tanaman Sayur".equals(jenis)) {
                tanaman = new TanamanSayur(idBaru, nama, umur, luas, lingkungan);
            } else {
                tanaman = new TanamanBuah(idBaru, nama, umur, luas, lingkungan);
            }

            kebunManager.tambahTanaman(tanaman);
            refreshTabel();
            resetForm();
            JOptionPane.showMessageDialog(this, "Tanaman berhasil ditambahkan ke database!");
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Umur, Luas, Kelembapan, dan Suhu harus berupa angka!", "Error Input", JOptionPane.ERROR_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Gagal menambah tanaman: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void aksiEdit() {
        int row = tabelTanaman.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Pilih baris tanaman pada tabel yang ingin diubah!", "Peringatan", JOptionPane.WARNING_MESSAGE);
            return;
        }
        try {
            Tanaman tSelected = kebunManager.getSemuaTanaman().get(row);
            String idTanaman = tSelected.getIdTanaman();

            String namaBaru = txtNama.getText().trim();
            int umurBaru = Integer.parseInt(txtUmur.getText().trim());
            double luasBaru = Double.parseDouble(txtLuas.getText().trim());
            double lembapBaru = Double.parseDouble(txtKelembapan.getText().trim());
            double suhuBaru = Double.parseDouble(txtSuhu.getText().trim());

            KondisiLingkungan envBaru = new KondisiLingkungan(lembapBaru, suhuBaru);
            
            // Memanggil updateTanaman dari KebunManager
            boolean sukses = kebunManager.updateTanaman(idTanaman, namaBaru, umurBaru, luasBaru, envBaru);
            if (sukses) {
                refreshTabel();
                JOptionPane.showMessageDialog(this, "Data tanaman berhasil diperbarui!");
            } else {
                JOptionPane.showMessageDialog(this, "Gagal memperbarui data tanaman.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Pastikan kolom angka diisi dengan benar!", "Error Input", JOptionPane.ERROR_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void aksiHapus() {
        int row = tabelTanaman.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Pilih baris tanaman yang akan dihapus!", "Peringatan", JOptionPane.WARNING_MESSAGE);
            return;
        }

        Tanaman tSelected = kebunManager.getSemuaTanaman().get(row);
        int konfirmasi = JOptionPane.showConfirmDialog(this, 
                "Hapus tanaman " + tSelected.getNamaTanaman() + " (" + tSelected.getIdTanaman() + ")?", 
                "Konfirmasi Hapus", JOptionPane.YES_NO_OPTION);

        if (konfirmasi == JOptionPane.YES_OPTION) {
            // Memanggil hapusTanaman dengan parameter String idTanaman sesuai KebunManager Anggota 1
            boolean sukses = kebunManager.hapusTanaman(tSelected.getIdTanaman());
            if (sukses) {
                refreshTabel();
                resetForm();
                txtHasilAnalisis.setText("");
                JOptionPane.showMessageDialog(this, "Tanaman berhasil dihapus.");
            } else {
                JOptionPane.showMessageDialog(this, "Gagal menghapus tanaman dari database.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void aksiAnalisis() {
        int row = tabelTanaman.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Pilih tanaman pada tabel untuk dianalisis!", "Peringatan", JOptionPane.WARNING_MESSAGE);
            return;
        }

        Tanaman t = kebunManager.getSemuaTanaman().get(row);
        analisisService.analisisDanSimpan(t);
        String hasil = analisisService.formatHasilAnalisis(t);

        txtHasilAnalisis.setText(hasil);
        riwayatPanel.refreshRiwayat();
        JOptionPane.showMessageDialog(this, "Analisis selesai & otomatis tersimpan ke halaman Riwayat!");
    }

    public void refreshTabel() {
        tableModel.setRowCount(0);
        List<Tanaman> daftar = kebunManager.getSemuaTanaman();
        int no = 1;
        for (Tanaman t : daftar) {
            tableModel.addRow(new Object[]{
                no++,
                t.getIdTanaman(),
                t.getJenisTanaman(),
                t.getNamaTanaman(),
                t.getUmurHari(),
                t.getLuasLahan(),
                t.getLingkungan().getKelembapanTanah(),
                t.getLingkungan().getSuhuUdara()
            });
        }
    }

    private void resetForm() {
        cmbJenis.setSelectedIndex(0);
        txtNama.setText("");
        txtUmur.setText("");
        txtLuas.setText("");
        txtKelembapan.setText("");
        txtSuhu.setText("");
        tabelTanaman.clearSelection();
    }
}
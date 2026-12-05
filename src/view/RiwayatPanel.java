package view;

import model.RiwayatAnalisis;
import service.AnalisisService;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class RiwayatPanel extends JPanel {
    private final AnalisisService analisisService;
    private JTable tabelRiwayat;
    private DefaultTableModel tableModel;

    public RiwayatPanel(AnalisisService analisisService) {
        this.analisisService = analisisService;
        initUI();
        refreshRiwayat();
    }

    private void initUI() {
        setLayout(new BorderLayout(15, 15));
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        setBackground(new Color(245, 248, 245));

        JLabel lblJudul = new JLabel("Riwayat Hasil Analisis Tanaman");
        lblJudul.setFont(new Font("SansSerif", Font.BOLD, 22));
        lblJudul.setForeground(new Color(27, 94, 32));
        add(lblJudul, BorderLayout.NORTH);

        String[] kolom = {
            "ID Analisis", "Waktu", "ID Tanaman", "Nama", "Jenis",
            "Kelembapan", "Suhu", "Kebutuhan Air", "Jadwal Siram", "Pupuk", "Rekomendasi"
        };

        tableModel = new DefaultTableModel(kolom, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        tabelRiwayat = new JTable(tableModel);
        tabelRiwayat.setRowHeight(24);
        add(new JScrollPane(tabelRiwayat), BorderLayout.CENTER);

        JPanel panelBawah = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        panelBawah.setOpaque(false);
        JButton btnClear = new JButton("Bersihkan Riwayat");
        btnClear.addActionListener(e -> {
            int confirm = JOptionPane.showConfirmDialog(this, "Hapus seluruh riwayat analisis?", "Konfirmasi", JOptionPane.YES_NO_OPTION);
            if (confirm == JOptionPane.YES_OPTION) {
                analisisService.bersihkanRiwayat();
                refreshRiwayat();
            }
        });
        panelBawah.add(btnClear);
        add(panelBawah, BorderLayout.SOUTH);
    }

    public void refreshRiwayat() {
        tableModel.setRowCount(0);
        List<RiwayatAnalisis> daftar = analisisService.getSemuaRiwayat();
        for (RiwayatAnalisis r : daftar) {
            tableModel.addRow(new Object[]{
                r.getIdRiwayat(),
                r.getWaktuAnalisis(), 
                r.getIdTanaman(),
                r.getNamaTanaman(),
                r.getJenisTanaman(),
                r.getKelembapanTanah() + "%",
                r.getSuhuUdara() + "°C",
                String.format("%.1f Liter", r.getKebutuhanAir()),
                r.getJadwalPenyiraman(),
                r.getPemupukan(),         
                r.getRekomendasi()
            });
        }
    }
}
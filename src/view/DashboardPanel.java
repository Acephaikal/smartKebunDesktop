package view;

import model.Tanaman;
import service.KebunManager;

import javax.swing.*;
import java.awt.*;
import java.util.List;

/**
 *
- @author Ilyas
 */

public class DashboardPanel extends JPanel {
    private final KebunManager kebunManager;
    private JLabel lblJumlahTanaman;
    private JLabel lblRataSuhu;
    private JLabel lblRataKelembapan;
    private JTextArea txtRekomendasi;

    public DashboardPanel(KebunManager kebunManager) {
        this.kebunManager = kebunManager;
        initUI();
        refreshData();
    }

    private void initUI() {
        setLayout(new BorderLayout(15, 15));
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        setBackground(new Color(245, 248, 245));

        JLabel lblJudul = new JLabel("Dashboard Kondisi Kebun");
        lblJudul.setFont(new Font("SansSerif", Font.BOLD, 22));
        lblJudul.setForeground(new Color(27, 94, 32));
        add(lblJudul, BorderLayout.NORTH);

        JPanel panelStatistik = new JPanel(new GridLayout(1, 3, 15, 0));
        panelStatistik.setOpaque(false);

        lblJumlahTanaman = buatKartu(panelStatistik, "Jumlah Tanaman", "0", new Color(46, 125, 50));
        lblRataSuhu = buatKartu(panelStatistik, "Rata-rata Suhu", "0.0 °C", new Color(216, 67, 21));
        lblRataKelembapan = buatKartu(panelStatistik, "Rata-rata Kelembapan", "0.0 %", new Color(2, 119, 189));

        txtRekomendasi = new JTextArea();
        txtRekomendasi.setEditable(false);
        txtRekomendasi.setFont(new Font("Monospaced", Font.PLAIN, 13));
        txtRekomendasi.setMargin(new Insets(10, 10, 10, 10));

        JScrollPane scrollRekomendasi = new JScrollPane(txtRekomendasi);
        scrollRekomendasi.setBorder(BorderFactory.createTitledBorder("Ringkasan Kondisi & Rekomendasi Terkini"));

        JPanel panelTengah = new JPanel(new BorderLayout(0, 15));
        panelTengah.setOpaque(false);
        panelTengah.add(panelStatistik, BorderLayout.NORTH);
        panelTengah.add(scrollRekomendasi, BorderLayout.CENTER);

        add(panelTengah, BorderLayout.CENTER);
    }

    private JLabel buatKartu(JPanel parent, String judul, String nilaiAwal, Color warna) {
        JPanel card = new JPanel(new BorderLayout(5, 8));
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(warna, 2),
                BorderFactory.createEmptyBorder(15, 15, 15, 15)
        ));

        JLabel lblTitle = new JLabel(judul);
        lblTitle.setFont(new Font("SansSerif", Font.PLAIN, 13));
        lblTitle.setForeground(Color.GRAY);

        JLabel lblVal = new JLabel(nilaiAwal);
        lblVal.setFont(new Font("SansSerif", Font.BOLD, 24));
        lblVal.setForeground(warna);

        card.add(lblTitle, BorderLayout.NORTH);
        card.add(lblVal, BorderLayout.CENTER);
        parent.add(card);
        return lblVal;
    }

    public void refreshData() {
        List<Tanaman> daftar = kebunManager.getSemuaTanaman();
        int total = daftar.size();
        lblJumlahTanaman.setText(total + " Tanaman");

        if (total == 0) {
            lblRataSuhu.setText("0.0 °C");
            lblRataKelembapan.setText("0.0 %");
            txtRekomendasi.setText("Belum ada tanaman terdaftar.\nSilakan buka menu 'Manajemen Tanaman' untuk menambahkan data.");
            return;
        }

        double sumSuhu = 0;
        double sumLembap = 0;
        StringBuilder sb = new StringBuilder();

        for (Tanaman t : daftar) {
            sumSuhu += t.getLingkungan().getSuhuUdara();
            sumLembap += t.getLingkungan().getKelembapanTanah();
            sb.append(String.format("• [%s] %s (%s) | Suhu: %.1f°C, Lembap: %.1f%%\n  Rekomendasi: %s\n\n",
                    t.getIdTanaman(),
                    t.getNamaTanaman(),
                    t.getJenisTanaman(),
                    t.getLingkungan().getSuhuUdara(),
                    t.getLingkungan().getKelembapanTanah(),
                    t.analisisRekomendasi()));
        }

        lblRataSuhu.setText(String.format("%.1f °C", sumSuhu / total));
        lblRataKelembapan.setText(String.format("%.1f %%", sumLembap / total));
        txtRekomendasi.setText(sb.toString());
    }
}
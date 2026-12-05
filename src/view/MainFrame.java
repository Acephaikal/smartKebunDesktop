package view;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.sql.Connection;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.ButtonGroup;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JToggleButton;
import javax.swing.SwingUtilities;
import javax.swing.Timer;
import javax.swing.UIManager;
import service.AnalisisService;
import service.CuacaService;
import service.ExportService;
import service.KatalogTanaman;
import service.KebunManager;
import service.KoneksiDB;
import service.PanenService;

/**
 *
 * @author Ilyas
 */

/** Jendela utama: sidebar navigasi, halaman, dan indikator koneksi database. */
public class MainFrame extends JFrame {
    private static final String HAL_DASHBOARD = "DASHBOARD";
    private static final String HAL_TANAMAN = "TANAMAN";
    private static final String HAL_RIWAYAT = "RIWAYAT";

    private final CardLayout tataHalaman = new CardLayout();
    private final JPanel areaHalaman = new JPanel(tataHalaman);
    private final TitikStatus titikStatus = new TitikStatus();
    private final JLabel lblStatus = new JLabel("Memeriksa koneksi...");
    private boolean sedangMemeriksa = false;

    private final DashboardPanel dashboardPanel;
    private final ManajemenPanel manajemenPanel;
    private final RiwayatPanel riwayatPanel;

    public MainFrame() {
        KebunManager kebunManager = new KebunManager();
        AnalisisService analisisService = new AnalisisService();
        KatalogTanaman katalog = new KatalogTanaman();
        PanenService panenService = new PanenService(katalog);
        CuacaService cuacaService = new CuacaService();
        ExportService exportService = new ExportService();

        dashboardPanel = new DashboardPanel(kebunManager, cuacaService, panenService);
        manajemenPanel = new ManajemenPanel(kebunManager, analisisService, katalog, panenService);
        riwayatPanel = new RiwayatPanel(analisisService, exportService);

        setTitle("SmartKebun");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        java.awt.Dimension layar = java.awt.Toolkit.getDefaultToolkit().getScreenSize();
        setSize(Math.min(1280, layar.width - 60), Math.min(800, layar.height - 100));
        setMinimumSize(new Dimension(960, 520));
        setLocationRelativeTo(null);
        getContentPane().setBackground(Tema.LATAR);
        setLayout(new BorderLayout());

        add(buatSidebar(), BorderLayout.WEST);
        areaHalaman.setBackground(Tema.LATAR);
        areaHalaman.add(dashboardPanel, HAL_DASHBOARD);
        areaHalaman.add(manajemenPanel, HAL_TANAMAN);
        areaHalaman.add(riwayatPanel, HAL_RIWAYAT);
        add(areaHalaman, BorderLayout.CENTER);

        buka(HAL_DASHBOARD, dashboardPanel);
        periksaKoneksi();
        Timer pewaktu = new Timer(30000, e -> periksaKoneksi());
        pewaktu.start();
    }

    private JPanel buatSidebar() {
        JPanel sisi = new JPanel();
        sisi.setLayout(new BoxLayout(sisi, BoxLayout.Y_AXIS));
        sisi.setBackground(Tema.HIJAU_TUA);
        sisi.setPreferredSize(new Dimension(236, 0));
        sisi.setBorder(BorderFactory.createEmptyBorder(26, 16, 20, 16));

        JLabel merek = new JLabel("SmartKebun");
        merek.setFont(Tema.font(Font.BOLD, 24));
        merek.setForeground(Color.WHITE);
        merek.setAlignmentX(LEFT_ALIGNMENT);
        merek.setBorder(BorderFactory.createEmptyBorder(0, 6, 0, 0));
        JLabel tagline = new JLabel("Kelola kebun lebih tenang");
        tagline.setFont(Tema.font(Font.PLAIN, 12));
        tagline.setForeground(new Color(0xA9CDB5));
        tagline.setAlignmentX(LEFT_ALIGNMENT);
        tagline.setBorder(BorderFactory.createEmptyBorder(2, 6, 0, 0));
        sisi.add(merek);
        sisi.add(tagline);
        sisi.add(Box.createVerticalStrut(32));

        ButtonGroup grup = new ButtonGroup();
        ItemNav navDashboard = buatNav("Dashboard", grup);
        ItemNav navTanaman = buatNav("Tanaman", grup);
        ItemNav navRiwayat = buatNav("Riwayat", grup);
        navDashboard.setSelected(true);
        sisi.add(navDashboard);
        sisi.add(Box.createVerticalStrut(6));
        sisi.add(navTanaman);
        sisi.add(Box.createVerticalStrut(6));
        sisi.add(navRiwayat);
        sisi.add(Box.createVerticalGlue());

        navDashboard.addActionListener(e -> buka(HAL_DASHBOARD, dashboardPanel));
        navTanaman.addActionListener(e -> buka(HAL_TANAMAN, manajemenPanel));
        navRiwayat.addActionListener(e -> buka(HAL_RIWAYAT, riwayatPanel));

        JPanel status = new JPanel();
        status.setOpaque(false);
        status.setLayout(new BoxLayout(status, BoxLayout.X_AXIS));
        status.setAlignmentX(LEFT_ALIGNMENT);
        status.setBorder(BorderFactory.createEmptyBorder(0, 6, 0, 0));
        status.setMaximumSize(new Dimension(Integer.MAX_VALUE, 24)); // tetap menempel di dasar sidebar
        lblStatus.setFont(Tema.font(Font.PLAIN, 12));
        lblStatus.setForeground(new Color(0xD3E6D9));
        status.add(titikStatus);
        status.add(Box.createHorizontalStrut(8));
        status.add(lblStatus);
        sisi.add(status);
        return sisi;
    }

    private ItemNav buatNav(String teks, ButtonGroup grup) {
        ItemNav n = new ItemNav(teks);
        grup.add(n);
        n.setAlignmentX(LEFT_ALIGNMENT);
        n.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        return n;
    }

    private void buka(String nama, HalamanSegar halaman) {
        halaman.muatUlang();
        tataHalaman.show(areaHalaman, nama);
    }

    // ------------------------------------------------------------------ koneksi

    private void periksaKoneksi() {
        if (sedangMemeriksa) return;
        sedangMemeriksa = true;
        Tugas.jalankan(() -> {
            try (Connection c = KoneksiDB.getConnection()) {
                return c.isValid(3);
            }
        }, ok -> {
            sedangMemeriksa = false;
            tampilkanStatus(ok);
        }, e -> {
            sedangMemeriksa = false;
            tampilkanStatus(false);
        });
    }

    private void tampilkanStatus(boolean tersambung) {
        titikStatus.setTersambung(tersambung);
        lblStatus.setText(tersambung ? "Terhubung ke database" : "Offline, cek koneksi");
    }

    // ------------------------------------------------------------------ komponen kecil

    /** Tombol navigasi: item aktif diberi blok terang dan garis aksen di kiri. */
    private static class ItemNav extends JToggleButton {
        ItemNav(String teks) {
            super(teks);
            setContentAreaFilled(false);
            setBorderPainted(false);
            setFocusPainted(false);
            setOpaque(false);
            setHorizontalAlignment(LEFT);
            setFont(Tema.font(Font.BOLD, 14));
            setForeground(Color.WHITE);
            setBorder(BorderFactory.createEmptyBorder(11, 18, 11, 12));
            setCursor(java.awt.Cursor.getPredefinedCursor(java.awt.Cursor.HAND_CURSOR));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            if (isSelected()) {
                g2.setColor(new Color(255, 255, 255, 38));
                g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 12, 12);
                g2.setColor(new Color(0x9BE0B0));
                g2.fillRoundRect(0, 9, 4, getHeight() - 18, 4, 4);
            } else if (getModel().isRollover()) {
                g2.setColor(new Color(255, 255, 255, 18));
                g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 12, 12);
            }
            g2.dispose();
            super.paintComponent(g);
        }
    }

    private static class TitikStatus extends JComponent {
        private boolean tersambung = false;
        private boolean diketahui = false;

        TitikStatus() {
            setPreferredSize(new Dimension(10, 10));
            setMaximumSize(new Dimension(10, 10));
        }

        void setTersambung(boolean tersambung) {
            this.tersambung = tersambung;
            this.diketahui = true;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(!diketahui ? new Color(0xA9CDB5) : tersambung ? new Color(0x6EE79A) : new Color(0xF28B7D));
            g2.fillOval(0, 0, 9, 9);
            g2.dispose();
        }
    }

    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
        } catch (Exception ignored) {
            // Tetap memakai tampilan bawaan bila gagal.
        }
        UIManager.put("OptionPane.messageFont", Tema.font(Font.PLAIN, 14));
        UIManager.put("OptionPane.buttonFont", Tema.font(Font.BOLD, 13));
        SwingUtilities.invokeLater(() -> new MainFrame().setVisible(true));
    }
}
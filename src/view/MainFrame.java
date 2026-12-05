package view;

/**
 *
- @author Ilyas
 */

import service.AnalisisService;
import service.KebunManager;

import javax.swing.*;
import java.awt.*;

public class MainFrame extends JFrame {
    private CardLayout cardLayout;
    private JPanel mainContentPanel;

    private DashboardPanel dashboardPanel;
    private ManajemenPanel manajemenPanel;
    private RiwayatPanel riwayatPanel;

    public MainFrame() {
        KebunManager kebunManager = new KebunManager();
        AnalisisService analisisService = new AnalisisService();

        setTitle("SmartKebunDesktop - Sistem Pertanian Cerdas");
        setSize(1100, 680);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        JPanel sidebar = new JPanel(new GridLayout(7, 1, 0, 10));
        sidebar.setBackground(new Color(27, 94, 32));
        sidebar.setBorder(BorderFactory.createEmptyBorder(20, 15, 20, 15));
        sidebar.setPreferredSize(new Dimension(220, 0));

        JLabel lblLogo = new JLabel("SmartKebun", SwingConstants.CENTER);
        lblLogo.setForeground(Color.WHITE);
        lblLogo.setFont(new Font("SansSerif", Font.BOLD, 22));
        sidebar.add(lblLogo);

        JButton btnDashboard = buatTombolMenu("Dashboard");
        JButton btnManajemen = buatTombolMenu("Manajemen Tanaman");
        JButton btnRiwayat = buatTombolMenu("Riwayat Analisis");

        sidebar.add(btnDashboard);
        sidebar.add(btnManajemen);
        sidebar.add(btnRiwayat);

        add(sidebar, BorderLayout.WEST);

        cardLayout = new CardLayout();
        mainContentPanel = new JPanel(cardLayout);

        dashboardPanel = new DashboardPanel(kebunManager);
        riwayatPanel = new RiwayatPanel(analisisService);
        manajemenPanel = new ManajemenPanel(kebunManager, analisisService, riwayatPanel);

        mainContentPanel.add(dashboardPanel, "DASHBOARD");
        mainContentPanel.add(manajemenPanel, "MANAJEMEN");
        mainContentPanel.add(riwayatPanel, "RIWAYAT");

        add(mainContentPanel, BorderLayout.CENTER);

        btnDashboard.addActionListener(e -> {
            dashboardPanel.refreshData();
            cardLayout.show(mainContentPanel, "DASHBOARD");
        });

        btnManajemen.addActionListener(e -> {
            manajemenPanel.refreshTabel();
            cardLayout.show(mainContentPanel, "MANAJEMEN");
        });

        btnRiwayat.addActionListener(e -> {
            riwayatPanel.refreshRiwayat();
            cardLayout.show(mainContentPanel, "RIWAYAT");
        });
    }

    private JButton buatTombolMenu(String teks) {
        JButton btn = new JButton(teks);
        btn.setFont(new Font("SansSerif", Font.BOLD, 14));
        btn.setForeground(Color.WHITE);
        btn.setBackground(new Color(56, 142, 60));
        btn.setFocusPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return btn;
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new MainFrame().setVisible(true));
    }
}
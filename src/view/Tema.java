package view;

import java.awt.Color;
import java.awt.Component;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GraphicsEnvironment;
import java.awt.RenderingHints;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.math.BigDecimal;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Locale;
import java.util.Set;
import javax.swing.BorderFactory;
import javax.swing.JComponent;
import javax.swing.DefaultListCellRenderer;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JTable;
import javax.swing.plaf.basic.BasicComboBoxUI;
import javax.swing.SwingConstants;
import javax.swing.border.Border;
import javax.swing.table.DefaultTableCellRenderer;

/**
 *
- @author Ilyas
 */

/** Pusat warna, font, dan gaya komponen agar tampilan konsisten di semua halaman. */
public final class Tema {
    private Tema() { }

    public static final Color HIJAU_TUA = new Color(0x1F3D2B);
    public static final Color HIJAU = new Color(0x2E7D4F);
    public static final Color HIJAU_MUDA = new Color(0xE3F1E7);
    public static final Color LATAR = new Color(0xF2F5F0);
    public static final Color GARIS = new Color(0xDDE5DC);
    public static final Color TEKS = new Color(0x1E2A22);
    public static final Color TEKS_REDUP = new Color(0x66756B);
    public static final Color AMBER = new Color(0x9A6410);
    public static final Color AMBER_MUDA = new Color(0xFCF1D9);
    public static final Color MERAH = new Color(0xB93A2B);
    public static final Color MERAH_MUDA = new Color(0xFBE4E0);
    public static final Color BIRU = new Color(0x2B6A94);
    public static final Color BIRU_MUDA = new Color(0xE0EEF7);

    private static final Locale INDONESIA = Locale.forLanguageTag("id-ID");
    private static final String KELUARGA_FONT = pilihKeluargaFont();

    private static String pilihKeluargaFont() {
        String[] kandidat = {"Segoe UI", "Helvetica Neue", "Noto Sans", "DejaVu Sans"};
        Set<String> tersedia = new HashSet<>(Arrays.asList(
                GraphicsEnvironment.getLocalGraphicsEnvironment().getAvailableFontFamilyNames()));
        for (String k : kandidat) {
            if (tersedia.contains(k)) return k;
        }
        return Font.SANS_SERIF;
    }

    public static Font font(int gaya, int ukuran) {
        return new Font(KELUARGA_FONT, gaya, ukuran);
    }

    public static Locale getLocaleIndonesia() {
        return INDONESIA;
    }

    /** Format angka gaya Indonesia, contoh: 12,5. */
    public static String angka(double nilai, int desimal) {
        return String.format(INDONESIA, "%." + desimal + "f", nilai);
    }

    /** Angka tanpa nol di belakang koma, contoh: 2,5 atau 10. */
    public static String angkaRingkas(double nilai) {
        BigDecimal bd = BigDecimal.valueOf(nilai).stripTrailingZeros();
        return bd.toPlainString().replace('.', ',');
    }

    public static JLabel judulHalaman(String teks) {
        JLabel l = new JLabel(teks);
        l.setFont(font(Font.BOLD, 26));
        l.setForeground(TEKS);
        return l;
    }

    public static JLabel teksRedup(String teks) {
        JLabel l = new JLabel(teks);
        l.setFont(font(Font.PLAIN, 13));
        l.setForeground(TEKS_REDUP);
        return l;
    }

    public static JLabel judulBagian(String teks) {
        JLabel l = new JLabel(teks);
        l.setFont(font(Font.BOLD, 15));
        l.setForeground(TEKS);
        return l;
    }

    public static JLabel labelField(String teks) {
        JLabel l = new JLabel(teks);
        l.setFont(font(Font.BOLD, 12));
        l.setForeground(TEKS_REDUP);
        return l;
    }

    public static void gayaInput(JComponent c) {
        c.setFont(font(Font.PLAIN, 14));
        c.setForeground(TEKS);
        c.setBackground(Color.WHITE);
        c.setBorder(borderInput(GARIS));
        // Garis hijau saat kolom dipilih, agar jelas mana yang sedang diisi.
        c.addFocusListener(new FocusAdapter() {
            @Override public void focusGained(FocusEvent e) { c.setBorder(borderInput(HIJAU)); }
            @Override public void focusLost(FocusEvent e) { c.setBorder(borderInput(GARIS)); }
        });
    }

    private static Border borderInput(Color warna) {
        return BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(warna),
                BorderFactory.createEmptyBorder(6, 10, 6, 10));
    }

    /** Combo datar: garis tipis, panah kecil, dan isi daftar yang lapang, selaras dengan kolom teks. */
    public static void gayaCombo(JComboBox<?> c) {
        c.setUI(new ComboDatar());
        c.setFont(font(Font.PLAIN, 14));
        c.setForeground(TEKS);
        c.setBackground(Color.WHITE);
        c.setBorder(BorderFactory.createLineBorder(GARIS));
        c.setCursor(java.awt.Cursor.getPredefinedCursor(java.awt.Cursor.HAND_CURSOR));
        c.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index,
                                                          boolean isSelected, boolean hasFocus) {
                super.getListCellRendererComponent(list, value, index, isSelected, false);
                setFont(font(Font.PLAIN, 14));
                setForeground(TEKS);
                setBackground(isSelected && index >= 0 ? new Color(0xD3EBDC) : Color.WHITE);
                setBorder(BorderFactory.createEmptyBorder(8, 10, 8, 10));
                return this;
            }
        });
    }

    private static class ComboDatar extends BasicComboBoxUI {
        @Override
        protected JButton createArrowButton() {
            JButton b = new JButton() {
                @Override
                protected void paintComponent(Graphics g) {
                    Graphics2D g2 = (Graphics2D) g.create();
                    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                    g2.setColor(TEKS_REDUP);
                    g2.setStroke(new java.awt.BasicStroke(1.8f, java.awt.BasicStroke.CAP_ROUND,
                            java.awt.BasicStroke.JOIN_ROUND));
                    int cx = getWidth() / 2;
                    int cy = getHeight() / 2;
                    g2.drawLine(cx - 4, cy - 2, cx, cy + 2);
                    g2.drawLine(cx, cy + 2, cx + 4, cy - 2);
                    g2.dispose();
                }
            };
            b.setContentAreaFilled(false);
            b.setBorderPainted(false);
            b.setFocusPainted(false);
            b.setOpaque(false);
            b.setBorder(BorderFactory.createEmptyBorder());
            b.setPreferredSize(new java.awt.Dimension(34, 10));
            return b;
        }

        @Override
        public void paintCurrentValueBackground(Graphics g, java.awt.Rectangle bounds, boolean hasFocus) {
            g.setColor(Color.WHITE);
            g.fillRect(bounds.x, bounds.y, bounds.width, bounds.height);
        }
    }

    public static void gayaTabel(JTable t) {
        t.setRowHeight(36);
        t.setShowGrid(false);
        t.setIntercellSpacing(new java.awt.Dimension(0, 0));
        t.setFillsViewportHeight(true);
        t.setBackground(Color.WHITE);
        t.setSelectionBackground(new Color(0xD3EBDC));
        t.setSelectionForeground(TEKS);
        t.setDefaultRenderer(Object.class, new RendererSel());
        t.getTableHeader().setReorderingAllowed(false);
        t.getTableHeader().setDefaultRenderer(new RendererHeader());
        t.getTableHeader().setPreferredSize(new java.awt.Dimension(0, 38));
    }

    /** Warna latar baris selang-seling untuk tabel. */
    public static Color warnaBaris(int baris, boolean terpilih) {
        if (terpilih) return new Color(0xD3EBDC);
        return baris % 2 == 0 ? Color.WHITE : new Color(0xF8FAF7);
    }

    private static class RendererSel extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                                                       boolean hasFocus, int row, int column) {
            super.getTableCellRendererComponent(table, value, isSelected, false, row, column);
            setFont(font(Font.PLAIN, 13));
            setForeground(TEKS);
            setBackground(warnaBaris(row, isSelected));
            setVerticalAlignment(SwingConstants.TOP);
            setBorder(BorderFactory.createEmptyBorder(9, 12, 9, 12));
            setToolTipText(value == null ? null : value.toString());
            return this;
        }
    }

    private static class RendererHeader extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                                                       boolean hasFocus, int row, int column) {
            super.getTableCellRendererComponent(table, value, false, false, row, column);
            setHorizontalAlignment(SwingConstants.LEFT);
            setFont(font(Font.BOLD, 12));
            setForeground(TEKS_REDUP);
            setBackground(new Color(0xEAF1EA));
            setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createMatteBorder(0, 0, 1, 0, GARIS),
                    BorderFactory.createEmptyBorder(0, 12, 0, 12)));
            return this;
        }
    }

    // ------------------------------------------------------------------ gulir dan tabel responsif

    /** Scrollbar tipis dan datar, selaras dengan tema (pengganti scrollbar bawaan yang tebal). */
    public static void gayaGulir(javax.swing.JScrollPane sp) {
        for (javax.swing.JScrollBar sb : new javax.swing.JScrollBar[]{sp.getVerticalScrollBar(), sp.getHorizontalScrollBar()}) {
            sb.setUI(new GulirTipis());
            sb.setOpaque(false);
        }
    }

    private static class GulirTipis extends javax.swing.plaf.basic.BasicScrollBarUI {
        @Override
        protected void configureScrollBarColors() {
            thumbColor = new Color(0xB7C6BA);
            trackColor = new Color(0, 0, 0, 0);
        }

        private JButton tombolNol() {
            JButton b = new JButton();
            b.setPreferredSize(new java.awt.Dimension(0, 0));
            b.setMinimumSize(new java.awt.Dimension(0, 0));
            b.setMaximumSize(new java.awt.Dimension(0, 0));
            return b;
        }

        @Override protected JButton createDecreaseButton(int orientation) { return tombolNol(); }
        @Override protected JButton createIncreaseButton(int orientation) { return tombolNol(); }

        @Override
        public java.awt.Dimension getPreferredSize(JComponent c) {
            return new java.awt.Dimension(12, 12);
        }

        @Override
        protected void paintTrack(Graphics g, JComponent c, java.awt.Rectangle r) { }

        @Override
        protected void paintThumb(Graphics g, JComponent c, java.awt.Rectangle r) {
            if (r.isEmpty() || !scrollbar.isEnabled()) return;
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(isDragging || isThumbRollover() ? new Color(0x8FA595) : thumbColor);
            g2.fillRoundRect(r.x + 2, r.y + 2, r.width - 4, r.height - 4, 8, 8);
            g2.dispose();
        }
    }

    /**
     * Membuat kolom teks panjang membungkus ke baris berikutnya (tinggi baris menyesuaikan),
     * sehingga isinya terbaca penuh tanpa harus menggeser tabel ke samping.
     */
    public static void bungkusKolom(JTable t, int... kolomModel) {
        RendererBungkus r = new RendererBungkus();
        for (int i = 0; i < t.getColumnModel().getColumnCount(); i++) {
            int mi = t.getColumnModel().getColumn(i).getModelIndex();
            for (int k : kolomModel) {
                if (k == mi) t.getColumnModel().getColumn(i).setCellRenderer(r);
            }
        }
        Runnable sesuaikan = () -> sesuaikanTinggiBaris(t, kolomModel);
        t.addComponentListener(new java.awt.event.ComponentAdapter() {
            @Override public void componentResized(java.awt.event.ComponentEvent e) {
                javax.swing.SwingUtilities.invokeLater(sesuaikan);
            }
        });
        t.getModel().addTableModelListener(e -> javax.swing.SwingUtilities.invokeLater(sesuaikan));
        if (t.getRowSorter() != null) {
            t.getRowSorter().addRowSorterListener(e -> javax.swing.SwingUtilities.invokeLater(sesuaikan));
        }
        t.getColumnModel().addColumnModelListener(new javax.swing.event.TableColumnModelListener() {
            @Override public void columnMarginChanged(javax.swing.event.ChangeEvent e) {
                javax.swing.SwingUtilities.invokeLater(sesuaikan);
            }
            @Override public void columnAdded(javax.swing.event.TableColumnModelEvent e) { }
            @Override public void columnRemoved(javax.swing.event.TableColumnModelEvent e) { }
            @Override public void columnMoved(javax.swing.event.TableColumnModelEvent e) { }
            @Override public void columnSelectionChanged(javax.swing.event.ListSelectionEvent e) { }
        });
    }

    private static boolean sedangMenyesuaikan = false;

    private static void sesuaikanTinggiBaris(JTable t, int[] kolom) {
        if (sedangMenyesuaikan || t.getWidth() <= 0) return;
        sedangMenyesuaikan = true;
        try {
            int dasar = 36;
            int maks = 100;
            for (int baris = 0; baris < t.getRowCount(); baris++) {
                int tinggi = dasar;
                for (int k = 0; k < t.getColumnCount(); k++) {
                    int mi = t.getColumnModel().getColumn(k).getModelIndex();
                    boolean bungkus = false;
                    for (int m : kolom) bungkus |= (m == mi);
                    if (!bungkus) continue;
                    Component c = t.prepareRenderer(t.getCellRenderer(baris, k), baris, k);
                    int lebar = t.getColumnModel().getColumn(k).getWidth();
                    c.setSize(new java.awt.Dimension(lebar, 1));
                    tinggi = Math.max(tinggi, c.getPreferredSize().height);
                }
                tinggi = Math.min(tinggi, maks);
                if (t.getRowHeight(baris) != tinggi) t.setRowHeight(baris, tinggi);
            }
        } finally {
            sedangMenyesuaikan = false;
        }
    }

    private static class RendererBungkus extends javax.swing.JTextArea implements javax.swing.table.TableCellRenderer {
        RendererBungkus() {
            setLineWrap(true);
            setWrapStyleWord(true);
            setOpaque(true);
            setFont(font(Font.PLAIN, 13));
            setBorder(BorderFactory.createEmptyBorder(9, 12, 9, 12));
        }

        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                                                       boolean hasFocus, int row, int column) {
            setText(value == null ? "" : value.toString());
            setForeground(TEKS);
            setBackground(warnaBaris(row, isSelected));
            return this;
        }
    }
}
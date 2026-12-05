package view;

import java.awt.Color;
import java.awt.Component;
import java.awt.Font;
import java.awt.GraphicsEnvironment;
import java.math.BigDecimal;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Locale;
import java.util.Set;
import javax.swing.BorderFactory;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JTable;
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
        Border garis = BorderFactory.createLineBorder(GARIS);
        c.setBorder(BorderFactory.createCompoundBorder(garis, BorderFactory.createEmptyBorder(6, 10, 6, 10)));
    }

    /** Combo tetap memakai bentuk bawaan agar tombol panahnya rapi; hanya font dan warna yang disamakan. */
    public static void gayaCombo(javax.swing.JComboBox<?> c) {
        c.setFont(font(Font.PLAIN, 14));
        c.setForeground(TEKS);
        c.setBackground(Color.WHITE);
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
            setBorder(BorderFactory.createEmptyBorder(0, 12, 0, 12));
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
}

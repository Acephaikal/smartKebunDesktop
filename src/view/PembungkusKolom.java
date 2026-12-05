package view;

import java.awt.Component;
import java.awt.Dimension;
import java.util.HashSet;
import java.util.Set;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.SwingUtilities;
import javax.swing.border.EmptyBorder;
import javax.swing.event.ChangeEvent;
import javax.swing.event.ListSelectionEvent;
import javax.swing.event.TableColumnModelEvent;
import javax.swing.event.TableColumnModelListener;
import javax.swing.table.TableCellRenderer;

/**
 * Membuat kolom teks panjang membungkus ke baris berikutnya, lalu menyesuaikan tinggi tiap baris.
 * Dengan begitu isi sel terbaca penuh tanpa harus menggeser tabel ke samping.
 *
 * Satu objek mengurus satu tabel; status penyesuaian disimpan di objek ini (bukan variabel static)
 * supaya beberapa tabel tidak saling mengganggu.
 */
public class PembungkusKolom {
    private static final int TINGGI_DASAR = 36;
    private static final int TINGGI_MAKS = 100;

    private final JTable tabel;
    private final Set<Integer> kolomModel = new HashSet<>();
    private boolean sedangMenyesuaikan = false;

    /** @param kolomModel nomor kolom pada model (bukan urutan tampil) yang teksnya boleh membungkus */
    public PembungkusKolom(JTable tabel, int... kolomModel) {
        this.tabel = tabel;
        for (int k : kolomModel) this.kolomModel.add(k);
        pasangRenderer();
        pasangPendengar();
    }

    private void pasangRenderer() {
        RendererBungkus renderer = new RendererBungkus();
        for (int i = 0; i < tabel.getColumnModel().getColumnCount(); i++) {
            if (kolomModel.contains(tabel.getColumnModel().getColumn(i).getModelIndex())) {
                tabel.getColumnModel().getColumn(i).setCellRenderer(renderer);
            }
        }
    }

    private void pasangPendengar() {
        Runnable tunda = () -> SwingUtilities.invokeLater(this::sesuaikan);
        tabel.addComponentListener(new java.awt.event.ComponentAdapter() {
            @Override
            public void componentResized(java.awt.event.ComponentEvent e) {
                tunda.run();
            }
        });
        tabel.getModel().addTableModelListener(e -> tunda.run());
        if (tabel.getRowSorter() != null) {
            tabel.getRowSorter().addRowSorterListener(e -> tunda.run());
        }
        tabel.getColumnModel().addColumnModelListener(new TableColumnModelListener() {
            @Override public void columnMarginChanged(ChangeEvent e) { tunda.run(); }
            @Override public void columnAdded(TableColumnModelEvent e) { tunda.run(); }
            @Override public void columnRemoved(TableColumnModelEvent e) { tunda.run(); }
            @Override public void columnMoved(TableColumnModelEvent e) { }
            @Override public void columnSelectionChanged(ListSelectionEvent e) { }
        });
    }

    /** Menghitung ulang tinggi setiap baris menurut lebar kolom saat ini. */
    public void sesuaikan() {
        if (sedangMenyesuaikan || tabel.getWidth() <= 0) return;
        sedangMenyesuaikan = true;
        try {
            for (int baris = 0; baris < tabel.getRowCount(); baris++) {
                int tinggi = tinggiYangDibutuhkan(baris);
                if (tabel.getRowHeight(baris) != tinggi) tabel.setRowHeight(baris, tinggi);
            }
        } finally {
            sedangMenyesuaikan = false;
        }
    }

    private int tinggiYangDibutuhkan(int baris) {
        int tinggi = TINGGI_DASAR;
        for (int kolom = 0; kolom < tabel.getColumnCount(); kolom++) {
            if (!kolomModel.contains(tabel.getColumnModel().getColumn(kolom).getModelIndex())) continue;
            Component sel = tabel.prepareRenderer(tabel.getCellRenderer(baris, kolom), baris, kolom);
            sel.setSize(new Dimension(tabel.getColumnModel().getColumn(kolom).getWidth(), 1));
            tinggi = Math.max(tinggi, sel.getPreferredSize().height);
        }
        return Math.min(tinggi, TINGGI_MAKS);
    }

    /** Sel teks panjang: JTextArea yang membungkus kata. */
    private static class RendererBungkus extends JTextArea implements TableCellRenderer {
        RendererBungkus() {
            setLineWrap(true);
            setWrapStyleWord(true);
            setOpaque(true);
            setFont(Tema.font(java.awt.Font.PLAIN, 13));
            setBorder(new EmptyBorder(9, 12, 9, 12));
        }

        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                                                       boolean hasFocus, int row, int column) {
            setText(value == null ? "" : value.toString());
            setForeground(Tema.TEKS);
            setBackground(Tema.warnaBaris(row, isSelected));
            return this;
        }
    }
}

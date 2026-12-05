package view;

import java.awt.Color;
import java.awt.Component;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import javax.swing.JLabel;
import javax.swing.JTable;
import javax.swing.table.TableCellRenderer;

/**
 *
 * @author Ilyas
 */


/** Menampilkan status di sel tabel sebagai lencana berwarna. */
public class BadgeRenderer extends JLabel implements TableCellRenderer {
    private Color latarBaris = Color.WHITE;
    private Color latarLencana = Tema.BIRU_MUDA;
    private Color teksLencana = Tema.BIRU;

    public BadgeRenderer() {
        setOpaque(false);
        setFont(Tema.font(java.awt.Font.BOLD, 12));
    }

    @Override
    public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                                                   boolean hasFocus, int row, int column) {
        String teks = value == null ? "" : value.toString();
        setText(teks);
        latarBaris = Tema.warnaBaris(row, isSelected);
        switch (teks) {
            case "Siap panen":
            case "Normal":
                latarLencana = Tema.HIJAU_MUDA;
                teksLencana = Tema.HIJAU;
                break;
            case "Segera panen":
                latarLencana = Tema.AMBER_MUDA;
                teksLencana = Tema.AMBER;
                break;
            case "Perlu tindakan":
                latarLencana = Tema.MERAH_MUDA;
                teksLencana = Tema.MERAH;
                break;
            default:
                latarLencana = Tema.BIRU_MUDA;
                teksLencana = Tema.BIRU;
        }
        return this;
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g2.setColor(latarBaris);
        g2.fillRect(0, 0, getWidth(), getHeight());
        FontMetrics fm = g2.getFontMetrics(getFont());
        int lebar = fm.stringWidth(getText()) + 20;
        int tinggi = fm.getHeight() + 6;
        int x = 12;
        int y = (getHeight() - tinggi) / 2;
        g2.setColor(latarLencana);
        g2.fillRoundRect(x, y, lebar, tinggi, tinggi, tinggi);
        g2.setColor(teksLencana);
        g2.setFont(getFont());
        g2.drawString(getText(), x + 10, y + (tinggi - fm.getHeight()) / 2 + fm.getAscent());
        g2.dispose();
    }
}

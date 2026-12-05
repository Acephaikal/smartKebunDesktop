package view;

import java.awt.Color;
import java.awt.Cursor;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import javax.swing.BorderFactory;
import javax.swing.JButton;

/**
 *
- @author Ilyas
 */

/** Tombol dengan sudut membulat. Gaya menentukan warna dan tingkat penekanan. */
public class TombolModern extends JButton {

    public enum Gaya { PRIMER, SEKUNDER, BAHAYA, TERANG }

    private final Gaya gaya;

    public TombolModern(String teks, Gaya gaya) {
        super(teks);
        this.gaya = gaya;
        setContentAreaFilled(false);
        setBorderPainted(false);
        setFocusPainted(false);
        setOpaque(false);
        setFont(Tema.font(Font.BOLD, 13));
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        setBorder(BorderFactory.createEmptyBorder(10, 18, 10, 18));
        setForeground(gaya == Gaya.SEKUNDER || gaya == Gaya.TERANG ? Tema.HIJAU_TUA : Color.WHITE);
    }

    private Color warnaLatar() {
        if (!isEnabled()) return new Color(0xD5DDD6);
        boolean tekan = getModel().isPressed();
        boolean sorot = getModel().isRollover();
        switch (gaya) {
            case PRIMER:
                return tekan ? new Color(0x1C5E39) : sorot ? new Color(0x286E45) : Tema.HIJAU;
            case BAHAYA:
                return tekan ? new Color(0x8F2C20) : sorot ? new Color(0xA33427) : Tema.MERAH;
            case TERANG:
                return tekan ? new Color(0xDCE8DF) : sorot ? new Color(0xF0F6F1) : Color.WHITE;
            default:
                return tekan ? new Color(0xDCE8DF) : sorot ? new Color(0xEDF4EE) : Color.WHITE;
        }
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(warnaLatar());
        g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 12, 12);
        if (gaya == Gaya.SEKUNDER && isEnabled()) {
            g2.setColor(Tema.GARIS);
            g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 12, 12);
        }
        g2.dispose();
        super.paintComponent(g);
    }
}

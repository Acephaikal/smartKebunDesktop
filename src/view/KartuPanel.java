package view;

import java.awt.Color;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.LayoutManager;
import java.awt.RenderingHints;
import javax.swing.JPanel;

/**
 *
 * @author Ilyas
 */

/** Panel dengan sudut membulat; dapat berlatar polos atau gradien. */
public class KartuPanel extends JPanel {
    private final Color warnaAtas;
    private final Color warnaBawah;
    private final int radius;

    public KartuPanel(LayoutManager layout) {
        this(layout, Color.WHITE, null, 16);
    }

    public KartuPanel(LayoutManager layout, Color warnaAtas, Color warnaBawah, int radius) {
        super(layout);
        this.warnaAtas = warnaAtas;
        this.warnaBawah = warnaBawah;
        this.radius = radius;
        setOpaque(false);
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        if (warnaBawah != null) {
            g2.setPaint(new GradientPaint(0, 0, warnaAtas, getWidth(), getHeight(), warnaBawah));
        } else {
            g2.setColor(warnaAtas);
        }
        g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, radius, radius);
        if (warnaBawah == null) {
            g2.setColor(Tema.GARIS);
            g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, radius, radius);
        }
        g2.dispose();
        super.paintComponent(g);
    }
}

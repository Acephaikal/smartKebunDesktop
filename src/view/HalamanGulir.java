package view;

import java.awt.Container;
import java.awt.Dimension;
import java.awt.Rectangle;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JViewport;
import javax.swing.ScrollPaneConstants;
import javax.swing.Scrollable;

/**
 *
- @author Ilyas
 */

/**
 * Isi halaman yang menyesuaikan diri dengan jendela:
 * - lebar: mengikuti jendela, tetapi tidak lebih sempit dari lebar minimum (di bawah itu muncul gulir samping);
 * - tinggi: bila jendela lebih tinggi dari isi, isi dilebarkan memenuhi layar (tabel ikut memanjang);
 *   bila lebih pendek, halaman bisa digulir ke bawah, bukan memampatkan isinya.
 */
public class HalamanGulir extends JPanel implements Scrollable {
    private final int lebarMin;

    public HalamanGulir(int lebarMin) {
        this.lebarMin = lebarMin;
        setBackground(Tema.LATAR);
    }

    public static JScrollPane bungkus(HalamanGulir isi) {
        JScrollPane g = new JScrollPane(isi, ScrollPaneConstants.VERTICAL_SCROLLBAR_AS_NEEDED,
                ScrollPaneConstants.HORIZONTAL_SCROLLBAR_AS_NEEDED);
        g.setBorder(null);
        g.getViewport().setBackground(Tema.LATAR);
        g.getVerticalScrollBar().setUnitIncrement(18);
        g.getHorizontalScrollBar().setUnitIncrement(18);
        Tema.gayaGulir(g);
        return g;
    }

    @Override
    public Dimension getPreferredSize() {
        Dimension d = super.getPreferredSize();
        return new Dimension(Math.max(d.width, lebarMin), d.height);
    }

    @Override public Dimension getPreferredScrollableViewportSize() { return getPreferredSize(); }
    @Override public int getScrollableUnitIncrement(Rectangle area, int orientation, int direction) { return 18; }
    @Override public int getScrollableBlockIncrement(Rectangle area, int orientation, int direction) {
        return orientation == javax.swing.SwingConstants.VERTICAL ? area.height : area.width;
    }

    @Override
    public boolean getScrollableTracksViewportWidth() {
        Container p = getParent();
        return !(p instanceof JViewport) || p.getWidth() >= lebarMin;
    }

    @Override
    public boolean getScrollableTracksViewportHeight() {
        Container p = getParent();
        return p instanceof JViewport && p.getHeight() >= getPreferredSize().height;
    }
}
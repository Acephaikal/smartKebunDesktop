package view;

import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Insets;
import java.awt.RenderingHints;
import javax.swing.JTextField;

/**
 *
 * @author Ilyas
 */


/** Kolom teks yang menampilkan petunjuk redup selama masih kosong. */
public class FieldPetunjuk extends JTextField {
    private final String petunjuk;

    public FieldPetunjuk(String petunjuk) {
        this.petunjuk = petunjuk;
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        if (getText().isEmpty()) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            g2.setColor(Tema.TEKS_REDUP);
            g2.setFont(getFont());
            Insets in = getInsets();
            int y = (getHeight() - g2.getFontMetrics().getHeight()) / 2 + g2.getFontMetrics().getAscent();
            g2.drawString(petunjuk, in.left, y);
            g2.dispose();
        }
    }
}

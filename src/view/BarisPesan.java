package view;

import java.awt.Font;
import javax.swing.JLabel;
import javax.swing.Timer;


/**
 *
 * @author Ilyas
 */

/** Pesan satu baris yang hilang sendiri; menggantikan dialog untuk pemberitahuan ringan. */
public class BarisPesan extends JLabel {
    private final Timer pewaktu;

    public BarisPesan() {
        super(" ");
        setFont(Tema.font(Font.BOLD, 13));
        pewaktu = new Timer(6000, e -> bersihkan());
        pewaktu.setRepeats(false);
    }

    public void sukses(String teks) {
        tampil(teks, Tema.HIJAU, 5000);
    }

    public void info(String teks) {
        tampil(teks, Tema.BIRU, 5000);
    }

    public void peringatan(String teks) {
        tampil(teks, Tema.AMBER, 8000);
    }

    public void error(String teks) {
        tampil(teks, Tema.MERAH, 10000);
    }

    public void bersihkan() {
        pewaktu.stop();
        setText(" ");
    }

    private void tampil(String teks, java.awt.Color warna, int lamaMs) {
        setForeground(warna);
        setText(teks);
        pewaktu.setInitialDelay(lamaMs);
        pewaktu.restart();
    }
}

package view;

import java.awt.Container;
import javax.swing.JTable;
import javax.swing.JViewport;
import javax.swing.table.TableModel;

/**
 * Tabel yang mengikuti lebar jendela. Kolom mengecil sampai lebar minimumnya;
 * baru bila jendela lebih sempit dari jumlah lebar minimum itu, tabel menggulir ke samping.
 * Dipakai oleh ManajemenPanel dan RiwayatPanel (turunan JTable, jadi tidak ditulis dua kali).
 */
public class TabelResponsif extends JTable {

    public TabelResponsif(TableModel model) {
        super(model);
    }

    @Override
    public boolean getScrollableTracksViewportWidth() {
        Container induk = getParent();
        if (!(induk instanceof JViewport)) {
            return super.getScrollableTracksViewportWidth();
        }
        return induk.getWidth() >= jumlahLebarMinimum();
    }

    private int jumlahLebarMinimum() {
        int jumlah = 0;
        for (int i = 0; i < getColumnCount(); i++) {
            jumlah += getColumnModel().getColumn(i).getMinWidth();
        }
        return jumlah;
    }
}

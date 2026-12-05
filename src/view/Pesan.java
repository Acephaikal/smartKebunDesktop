package view;

import java.awt.Component;
import java.sql.SQLException;
import javax.swing.JOptionPane;

/**
 *
- @author Ilyas
 */

/** Dialog konfirmasi dan penerjemah pesan error menjadi bahasa yang mudah dipahami. */
public final class Pesan {
    private Pesan() { }

    public static String ramah(Throwable t) {
        for (Throwable c = t; c != null; c = c.getCause()) {
            if (c instanceof SQLException) {
                String state = ((SQLException) c).getSQLState();
                if (state != null && state.startsWith("08")) {
                    return "Tidak dapat terhubung ke database. Periksa koneksi internet atau pengaturan database, lalu coba lagi.";
                }
            }
        }
        String m = t.getMessage();
        return (m == null || m.isBlank()) ? "Terjadi kesalahan yang tidak diketahui." : m;
    }

    /** Konfirmasi dengan tombol aksi bernama jelas; pilihan bawaan adalah Batal. */
    public static boolean konfirmasi(Component induk, String judul, String isi, String labelAksi) {
        Object[] pilihan = {labelAksi, "Batal"};
        int hasil = JOptionPane.showOptionDialog(induk, isi, judul, JOptionPane.DEFAULT_OPTION,
                JOptionPane.WARNING_MESSAGE, null, pilihan, pilihan[1]);
        return hasil == 0;
    }
}

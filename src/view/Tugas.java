package view;

import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.function.Consumer;
import javax.swing.SwingWorker;

/**
 *
- @author Ilyas
 */

/**
 * Menjalankan pekerjaan lambat (database, jaringan) di thread latar
 * lalu mengembalikan hasilnya ke thread tampilan, supaya jendela tidak membeku.
 */
public final class Tugas {
    private Tugas() { }

    public static <T> void jalankan(Callable<T> kerja, Consumer<T> berhasil, Consumer<Throwable> gagal) {
        new SwingWorker<T, Void>() {
            @Override
            protected T doInBackground() throws Exception {
                return kerja.call();
            }

            @Override
            protected void done() {
                try {
                    berhasil.accept(get());
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                } catch (ExecutionException e) {
                    gagal.accept(e.getCause() != null ? e.getCause() : e);
                }
            }
        }.execute();
    }
}

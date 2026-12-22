package thread;

import database.GameSessionDAO;
import database.PropertiDAO;
import java.util.Collections;
import java.util.List;
import java.util.function.BiConsumer;
import javax.swing.SwingUtilities;

/**
 * Worker Thread untuk memuat riwayat sesi & data properti dari Database.
 */
public class MuatRiwayatThread extends Thread {
    private final int idSessionAktif;
    private final BiConsumer<List<Object[]>, List<Object[]>> onSelesai;

    public MuatRiwayatThread(int idSessionAktif, BiConsumer<List<Object[]>, List<Object[]>> onSelesai) {
        super("MuatRiwayatThread");
        this.idSessionAktif = idSessionAktif;
        this.onSelesai = onSelesai;
    }

    @Override
    public void run() {
        GameSessionDAO sessionDAO = new GameSessionDAO();
        PropertiDAO propertiDAO = new PropertiDAO();

        List<Object[]> daftarSesi = sessionDAO.daftarRiwayatSesi();
        List<Object[]> daftarProperti = (idSessionAktif > 0)
            ? propertiDAO.daftarPropertiSesi(idSessionAktif)
            : Collections.emptyList();

        SwingUtilities.invokeLater(() -> onSelesai.accept(daftarSesi, daftarProperti));
    }
}

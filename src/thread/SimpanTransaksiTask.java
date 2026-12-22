package thread;

import database.PropertiDAO;
import java.util.function.Consumer;
import javax.swing.SwingUtilities;
import model.PetakAset;
import model.PetakNegara;

/**
 * Task Runnable untuk menyimpan transaksi properti (beli, bangun rumah/hotel, hipotek)
 * ke Database MySQL di worker thread.
 */
public class SimpanTransaksiTask implements Runnable {
    private final int idSession;
    private final PetakAset aset;
    private final Consumer<Boolean> onSelesai;

    public SimpanTransaksiTask(int idSession, PetakAset aset, Consumer<Boolean> onSelesai) {
        this.idSession = idSession;
        this.aset = aset;
        this.onSelesai = onSelesai;
    }

    @Override
    public void run() {
        PropertiDAO dao = new PropertiDAO();
        int jumlahRumah = (aset instanceof PetakNegara) ? ((PetakNegara) aset).getJumlahRumah() : 0;
        boolean adaHotel = (aset instanceof PetakNegara) && ((PetakNegara) aset).isAdaHotel();
        String namaPemilik = (aset.getOwner() != null) ? aset.getOwner().getNama() : "Bank";

        boolean ok = dao.simpanAtauUpdateProperti(
            idSession,
            aset.getNomorPetak(),
            aset.getJenisProperti(),
            aset.getNama(),
            namaPemilik,
            aset.getHarga(),
            jumlahRumah,
            adaHotel,
            aset.isTerhipotek()
        );

        if (onSelesai != null) {
            SwingUtilities.invokeLater(() -> onSelesai.accept(ok));
        }
    }
}

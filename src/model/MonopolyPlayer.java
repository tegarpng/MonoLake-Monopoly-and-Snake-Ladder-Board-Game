package model;

import java.awt.Color;
import java.util.*;


public class MonopolyPlayer extends Player {
    public static final int JUMLAH_PETAK = 40;
    public static final int POSISI_START = 0;
    public static final int POSISI_PENJARA = 10;
    public static final int MODAL_AWAL = 15000;
    public static final int GAJI_START = 2000;
    public static final int DENDA_PENJARA = 500;

    private int uang;
    private boolean diPenjara;
    private int giliranDiPenjara;
    private int jumlahDoublesBerturut;
    private boolean punyaKartuBebasPenjara;
    private boolean bangkrut;
    private final List<PetakAset> daftarAset;

    public MonopolyPlayer(String nama, String warnaBidak, Color warnaUi) {
        this(nama, warnaBidak, warnaUi, MODAL_AWAL);
    }

    public MonopolyPlayer(String nama, String warnaBidak, Color warnaUi, int uangAwal) {
        super(nama, warnaBidak, warnaUi, POSISI_START);
        this.uang = uangAwal;
        this.diPenjara = false;
        this.giliranDiPenjara = 0;
        this.jumlahDoublesBerturut = 0;
        this.punyaKartuBebasPenjara = false;
        this.bangkrut = false;
        this.daftarAset = new ArrayList<>();
    }

    public int getUang() {
        return uang;
    }

    public void tambahUang(int jumlah) {
        if (jumlah > 0) {
            this.uang += jumlah;
        }
    }

    /**
     * Mengurangi uang pemain. Mengembalikan false jika uang tidak cukup (bangkrut/defisit).
     */
    public boolean kurangiUang(int jumlah) {
        if (jumlah <= 0) {
            return true;
        }
        this.uang -= jumlah;
        if (this.uang < 0) {
            this.uang = 0;
            return false;
        }
        return true;
    }

    public void setBangkrut(boolean bangkrut) {
        this.bangkrut = bangkrut;
    }

    public boolean isBangkrut() {
        return bangkrut;
    }

    public boolean isDiPenjara() {
        return diPenjara;
    }

    public void masukPenjara() {
        setPosisi(POSISI_PENJARA);
        this.diPenjara = true;
        this.giliranDiPenjara = 0;
        this.jumlahDoublesBerturut = 0;
    }

    public void keluarPenjara() {
        this.diPenjara = false;
        this.giliranDiPenjara = 0;
    }

    /** Memakai kartu bebas penjara. False jika tidak di penjara atau tidak punya kartu. */
    public boolean gunakanKartuBebasPenjara() {
        if (!diPenjara || !punyaKartuBebasPenjara) {
            return false;
        }
        punyaKartuBebasPenjara = false;
        keluarPenjara();
        return true;
    }

    public int getGiliranDiPenjara() {
        return giliranDiPenjara;
    }

    public void tambahGiliranDiPenjara() {
        this.giliranDiPenjara++;
    }

    public int getJumlahDoublesBerturut() {
        return jumlahDoublesBerturut;
    }

    public void tambahDoubles() {
        this.jumlahDoublesBerturut++;
    }

    public void resetDoubles() {
        this.jumlahDoublesBerturut = 0;
    }

    public boolean isPunyaKartuBebasPenjara() {
        return punyaKartuBebasPenjara;
    }

    public void setPunyaKartuBebasPenjara(boolean punyaKartuBebasPenjara) {
        this.punyaKartuBebasPenjara = punyaKartuBebasPenjara;
    }

    public void tambahAset(PetakAset aset) {
        if (aset != null && !daftarAset.contains(aset)) {
            daftarAset.add(aset);
        }
    }

    public void hapusAset(PetakAset aset) {
        daftarAset.remove(aset);
    }

    public List<PetakAset> getDaftarAset() {
        return Collections.unmodifiableList(daftarAset);
    }

    public int hitungJumlahTransportasi() {
        int count = 0;
        for (PetakAset a : daftarAset) {
            if (a instanceof PetakTransportasi && !a.isTerhipotek()) {
                count++;
            }
        }
        return count;
    }

    public int hitungJumlahUtilitas() {
        int count = 0;
        for (PetakAset a : daftarAset) {
            if (a instanceof PetakUtilitas && !a.isTerhipotek()) {
                count++;
            }
        }
        return count;
    }

    public int hitungTotalKekayaan() {
        int total = uang;
        for (PetakAset a : daftarAset) {
            total += a.isTerhipotek() ? 0 : a.getNilaiHipotek();
            if (a instanceof PetakNegara) {
                PetakNegara pn = (PetakNegara) a;
                total += pn.getNilaiJualSemuaBangunan();
            }
        }
        return total;
    }

    public void pindahKe(int petakTujuan, boolean cekGajiStart) {
        int posisiLama = getPosisi();
        int tujuanValid = ((petakTujuan % JUMLAH_PETAK) + JUMLAH_PETAK) % JUMLAH_PETAK;
        if (cekGajiStart && (tujuanValid < posisiLama || tujuanValid == POSISI_START)) {
            tambahUang(GAJI_START);
        }
        setPosisi(tujuanValid);
    }

    public void pindahMundur(int langkah) {
        int posisiBaru = (getPosisi() - langkah) % JUMLAH_PETAK;
        if (posisiBaru < 0) {
            posisiBaru += JUMLAH_PETAK;
        }
        setPosisi(posisiBaru);
    }

    @Override
    public String getInfoPlayer() {
        return String.format(
            "%s [%s] | Uang: $%,d | Petak: %d | Aset: %d%s",
            getNama(),
            getWarnaBidak(),
            uang,
            getPosisi(),
            daftarAset.size(),
            bangkrut ? " (BANGKRUT)" : (diPenjara ? " (PENJARA)" : "")
        );
    }
}

package model;

import java.awt.Color;

public class SnakePlayer extends Player {
    public static final int POSISI_START = 0;
    public static final int POSISI_FINISH = 100;

    private int jumlahLempar;
    private boolean menang;

    public SnakePlayer(String nama, String warnaBidak, Color warnaUi) {
        super(nama, warnaBidak, warnaUi, POSISI_START);
        this.jumlahLempar = 0;
        this.menang = false;
    }

    /** true jika posisi sekarang + dadu melebihi petak finish */
    public boolean melebihiFinish(int dadu) {
        return getPosisi() + dadu > POSISI_FINISH;
    }

    /** Kembali ke awal (dipakai saat dadu melebihi finish) */
    public void kembaliKeAwal() {
        setPosisi(POSISI_START);
    }

    public void tambahLempar() {
        jumlahLempar++;
    }

    public int getJumlahLempar() {
        return jumlahLempar;
    }

    public boolean isMenang() {
        return menang;
    }

    public void setMenang(boolean menang) {
        this.menang = menang;
    }

    @Override
    public String getInfoPlayer() {
        return String.format("%s [%s] | Petak: %d | Lempar: %d%s",
            getNama(), getWarnaBidak(), getPosisi(), jumlahLempar,
            menang ? " (MENANG)" : "");
    }
}

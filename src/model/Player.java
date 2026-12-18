package model;

import java.awt.Color;


public abstract class Player {
    private String nama;
    private int posisi;
    private String warnaBidak;
    private Color warnaUi;

    public Player(String nama, String warnaBidak, Color warnaUi, int posisiAwal) {
        this.nama = nama;
        this.warnaBidak = warnaBidak;
        this.warnaUi = warnaUi;
        this.posisi = posisiAwal;
    }

    public String getNama() {
        return nama;
    }

    public void setNama(String nama) {
        this.nama = nama;
    }

    public int getPosisi() {
        return posisi;
    }

    public void setPosisi(int posisi) {
        this.posisi = posisi;
    }

    public String getWarnaBidak() {
        return warnaBidak;
    }

    public Color getWarnaUi() {
        return warnaUi;
    }

    public abstract String getInfoPlayer();
}
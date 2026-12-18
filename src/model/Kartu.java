package model;

public abstract class Kartu {
    protected int id;
    protected String judul;
    protected String deskripsi;
    protected int tipeEfek;
    protected int nilai;

    public Kartu(int id, String judul, String deskripsi, int tipeEfek, int nilai) {
        this.id = id;
        this.judul = judul;
        this.deskripsi = deskripsi;
        this.tipeEfek = tipeEfek;
        this.nilai = nilai;
    }

    public abstract String getKategori();

    public abstract String efekKartu(MonopolyPlayer p);

    protected String jalankanEfekDasar(MonopolyPlayer p);
}

package model;

public class KartuDanaUmum extends Kartu {

    public KartuDanaUmum(int id, String judul, String deskripsi, int tipeEfek, int nilai) {
        super(id, judul, deskripsi, tipeEfek, nilai);
    }

    @Override
    public String getKategori() {
        return "Dana Umum";
    }

    @Override
    public String efekKartu(MonopolyPlayer p) {
        String hasil = jalankanEfekDasar(p);
        return "[Dana Umum] " + hasil;
    }
}
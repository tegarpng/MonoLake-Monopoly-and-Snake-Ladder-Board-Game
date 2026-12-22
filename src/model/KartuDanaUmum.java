package model;

public class KartuDanaUmum extends Kartu {

    public KartuDanaUmum(int id, String judul, String tipeEfek, int nilai, String deskripsi) {
        super(id, judul, tipeEfek, nilai, deskripsi);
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
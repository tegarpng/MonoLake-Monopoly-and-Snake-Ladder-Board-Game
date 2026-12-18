package model;

public class KartuKesempatan extends Kartu {
	public KartuKesempatan(int id, String judul, String deskripsi, int tipeEfek, int nilai) {
        super(id, judul, deskripsi, tipeEfek, nilai);
    }

	@Override
    public String getKategori() {
        return "Kesempatan";
    }

    @Override
    public String efekKartu(MonopolyPlayer p) {
        String hasil = jalankanEfekDasar(p);
        return "[Kesempatan] " + hasil;
    }
}

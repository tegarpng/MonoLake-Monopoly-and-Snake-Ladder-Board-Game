package model;

public class KartuKesempatan extends Kartu {
	public KartuKesempatan(int id, String judul, String tipeEfek, int nilai, String deskripsi) {
        super(id, judul, tipeEfek, nilai, deskripsi);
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

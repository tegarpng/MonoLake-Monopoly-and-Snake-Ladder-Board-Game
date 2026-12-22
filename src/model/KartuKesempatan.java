package model;

public class KartuKesempatan extends Kartu {
	public KartuKesempatan(int id, String judul, String deskripsi, int tipeEfek, int nilai) {
        super(id, judul, konversiTipeEfek(tipeEfek), deskripsi, nilai);
    }

	@Override
    public String getKategori() {
        return "Kesempatan";
    }

    @Override
    public String efekKartu(MonopolyPlayer p) {
        String hasil = jalankanEfekDasar(p);
        return "[Kesempatan] " + judul + "\n" + deskripsi + hasil;
    }

    public static KartuKesempatan[] buatKartuDanaUmum(){
        return new KartuKesempatan[]{
            new KartuKesempatan(1, "Maju ke START", "Maju ke petak START dan ambil gaji $2.000.", 3, 0),
            new KartuKesempatan(2, "Dividen Bank", "Bank membayarkan dividen $500 kepadamu.", 1, 500),
            new KartuKesempatan(3, "Bebas dari Penjara", "Simpan kartu ini untuk keluar dari penjara gratis.", 6, 1),
            new KartuKesempatan(4, "Mundur 3 Petak", "Mundur 3 petak dari posisi saat ini.", 4, 3),
            new KartuKesempatan(5, "Masuk Penjara", "Langsung masuk penjara (tidak melewati START / tidak dapat gaji).", 5, 10),
            new KartuKesempatan(6, "Renovasi Properti", "Bayar $400 per bangunan yang kamu miliki.", 7, 400),
            new KartuKesempatan(7, "Tilang Kecepatan", "Bayar denda tilang $250 ke kas permainan.", 2, 250),
            new KartuKesempatan(8, "Maju ke Petak 39", "Maju langsung ke petak properti terakhir (indeks 39).", 3, 39),
            new KartuKesempatan(9, "Maju ke Petak 24", "Maju ke petak 24. Jika melewati START, ambil gaji $2.000.", 3, 24),
            new KartuKesempatan(10, "Maju ke Petak 11", "Maju ke petak 11. Jika melewati START, ambil gaji $2.000.", 3, 11),
            new KartuKesempatan(11, "Maju ke Stasiun Pertama", "Maju ke Stasiun/Bandara pertama (petak 5). Jika melewati START, ambil gaji $2.000.", 3, 5),
            new KartuKesempatan(12, "Pinjaman Bangunan Cair", "Pinjaman bangunan dan properti jatuh tempo, terima $1.500.", 1, 1500),
            new KartuKesempatan(13, "Menang Lomba Teka-Teki", "Kamu memenangkan kompetisi teka-teki silang, terima $1.000.", 1, 1000),
            new KartuKesempatan(14, "Sumbangan Sosial", "Bayar sumbangan kegiatan sosial sebesar $500.", 2, 500),
            new KartuKesempatan(15, "Biaya Perbaikan Kendaraan", "Bayar biaya servis dan perbaikan kendaraan $350.", 2, 350),
            new KartuKesempatan(16, "Bonus Investasi Saham", "Keuntungan investasi saham cair, terima $750.", 1, 750),
        };
    }
}
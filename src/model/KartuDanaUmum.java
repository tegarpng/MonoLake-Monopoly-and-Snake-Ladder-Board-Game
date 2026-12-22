package model;

public class KartuDanaUmum extends Kartu {

    public KartuDanaUmum(int id, String judul, String deskripsi, int tipeEfek, int nilai) {
        super(id, judul, konversiTipeEfek(tipeEfek), deskripsi, nilai);
    }

    @Override
    public String getKategori() {
        return "Dana Umum";
    }

    @Override
    public String efekKartu(MonopolyPlayer p) {
        String hasil = jalankanEfekDasar(p);
        return "[Dana Umum] " + judul + "\n" + deskripsi + hasil;
    }

    public static KartuDanaUmum[] buatKartuDanaUmum(){
        return new KartuDanaUmum[]{
            new KartuDanaUmum(1, "Maju ke START", "Maju ke petak START dan ambil gaji $2.000.", 3, 0),
            new KartuDanaUmum(2, "Kesalahan Bank", "Kesalahan bank menguntungkanmu, terima $2.000.", 1, 2000),
            new KartuDanaUmum(3, "Biaya Rumah Sakit", "Bayar biaya rumah sakit $1.000.", 2, 1000),
            new KartuDanaUmum(4, "Konsultasi Ahli", "Terima honor konsultasi $250.", 1, 250),
            new KartuDanaUmum(5, "Bebas dari Penjara", "Simpan kartu ini untuk keluar dari penjara gratis.", 6, 1),
            new KartuDanaUmum(6, "Masuk Penjara", "Langsung masuk penjara (tidak melewati START / tidak dapat gaji).", 5, 10),
            new KartuDanaUmum(7, "Dana Festival", "Dana cair, terima $1.000.", 1, 1000),
            new KartuDanaUmum(8, "Pengembalian Pajak", "Terima pengembalian pajak penghasilan $500.", 1, 500),
            new KartuDanaUmum(9, "Asuransi Jiwa", "Klaim asuransi jatuh tempo, terima $1.000.", 1, 1000),
            new KartuDanaUmum(10, "Biaya Pendidikan", "Bayar biaya pendidikan/pelatihan $1.000.", 2, 1000),
            new KartuDanaUmum(11, "Jasa Layanan", "Terima bayaran jasa $500.", 1, 500),
            new KartuDanaUmum(12, "Perbaikan Jalan", "Bayar $500 per bangunan yang kamu miliki.", 7, 500),
            new KartuDanaUmum(13, "Biaya Dokter", "Bayar biaya pemeriksaan dokter $500.", 2, 500),
            new KartuDanaUmum(14, "Penjualan Saham", "Dari penjualan saham, kamu mendapatkan $500.", 1, 500),
            new KartuDanaUmum(15, "Juara 2 Kontes Kecantikan", "Kamu meraih juara kedua kontes kecantikan, terima $100.", 1, 100),
            new KartuDanaUmum(16, "Warisan Keluarga", "Kamu menerima dana warisan sebesar $1.000.", 1, 1000),
        };
    }
}
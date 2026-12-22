package model;

public abstract class Kartu {
    protected final int id;
    protected final String judul;
    protected final String deskripsi;
    protected final String tipeEfek;
    protected final int nilai;

    protected Kartu(int id, String judul, String tipeEfek, String deskripsi, int nilai) {
        this.id = id;
        this.judul = judul;
        this.tipeEfek = tipeEfek;
        this.nilai = nilai;
        this.deskripsi = deskripsi;
    }

    public abstract String getKategori();

    public String efekKartu(MonopolyPlayer p) {
        String hasil = jalankanEfekDasar(p);
        return "[" + getKategori() + "] " + judul + ": " + deskripsi + hasil;
    }

    protected String jalankanEfekDasar(MonopolyPlayer p) {
        switch (tipeEfek) {
            case "TAMBAH_UANG":
                p.tambahUang(nilai);
                break;
            case "KURANG_UANG":
                return bayar(p, nilai);
            case "MAJU_KE_PETAK":
                p.pindahKe(nilai, true);
                break;
            case "MUNDUR_PETAK":
                p.pindahMundur(nilai);
                break;
            case "MASUK_PENJARA":
                p.masukPenjara();
                break;
            case "KELUAR_PENJARA":
                p.setPunyaKartuBebasPenjara(true);
                break;
            case "BAYAR_PER_BANGUNAN":
                return bayar(p, nilai * hitungBangunan(p));
            default:
                throw new IllegalStateException("Tipe efek tidak dikenal: " + tipeEfek);
        }
        return "";
    }

    private String bayar(MonopolyPlayer p, int jumlah) {
        return p.kurangiUang(jumlah) ? "" : " (Uang tidak cukup!)";
    }

    private int hitungBangunan(MonopolyPlayer p) {
        int total = 0;
        for (PetakAset a : p.getDaftarAset()) {
            if (a instanceof PetakNegara) {
                total += ((PetakNegara) a).getJumlahRumah();
            }
        }
        return total;
    }

    public int getId() { return id; }
    public String getJudul() { return judul; }
    public String getDeskripsi() { return deskripsi; }
    public String getTipeEfek() { return tipeEfek; }
    public int getNilai() { return nilai; }
}
package model;

public abstract class Petak {
    private final int nomorPetak;
    private final String nama;

    public Petak(int nomorPetak, String nama) {
        this.nomorPetak = nomorPetak;
        this.nama = nama;
    }

    public int getNomorPetak() {
        return nomorPetak;
    }

    public String getNama() {
        return nama;
    }


    public abstract String onInjak(Player player);
}

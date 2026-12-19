package model;

import java.awt.Color;

/**
 * Data satu map Ular Tangga (papan 10 x 10 = 100 petak).
 * Tangga: {bawah, atas}. Ular: {kepala, ekor}.
 */
public class SnakeMap {
    public static final int UKURAN = 10;
    public static final int JUMLAH_PETAK = UKURAN * UKURAN;

    private final String nama;
    private final String tingkat;
    private final String deskripsi;
    private final Color warnaPetakA;
    private final Color warnaPetakB;
    private final int[][] tangga;
    private final int[][] ular;

    public SnakeMap(String nama, String tingkat, String deskripsi,
                    Color warnaPetakA, Color warnaPetakB,
                    int[][] tangga, int[][] ular) {
        this.nama = nama;
        this.tingkat = tingkat;
        this.deskripsi = deskripsi;
        this.warnaPetakA = warnaPetakA;
        this.warnaPetakB = warnaPetakB;
        this.tangga = tangga;
        this.ular = ular;
        validasi();
    }

    public String getNama() { return nama; }
    public String getTingkat() { return tingkat; }
    public String getDeskripsi() { return deskripsi; }
    public Color getWarnaPetakA() { return warnaPetakA; }
    public Color getWarnaPetakB() { return warnaPetakB; }
    public int[][] getTangga() { return tangga; }
    public int[][] getUlar() { return ular; }

    /** Jika petak berisi kaki tangga / kepala ular, kembalikan petak tujuan. Jika tidak, -1. */
    public int cariTujuan(int petak) {
        for (int[] t : tangga) {
            if (t[0] == petak) return t[1];
        }
        for (int[] u : ular) {
            if (u[0] == petak) return u[1];
        }
        return -1;
    }

    public boolean isTangga(int petak) {
        for (int[] t : tangga) {
            if (t[0] == petak) return true;
        }
        return false;
    }

    public boolean isUlar(int petak) {
        for (int[] u : ular) {
            if (u[0] == petak) return true;
        }
        return false;
    }

    /** Pastikan data map tidak salah (tidak ada petak yang dipakai dua kali, arah benar). */
    private void validasi() {
        boolean[] dipakai = new boolean[JUMLAH_PETAK + 1];
        for (int[] t : tangga) {
            if (t[0] >= t[1]) throw new IllegalArgumentException("Tangga harus naik: " + t[0] + "->" + t[1]);
            tandai(dipakai, t[0]);
            tandai(dipakai, t[1]);
        }
        for (int[] u : ular) {
            if (u[0] <= u[1]) throw new IllegalArgumentException("Ular harus turun: " + u[0] + "->" + u[1]);
            tandai(dipakai, u[0]);
            tandai(dipakai, u[1]);
        }
    }

    private void tandai(boolean[] dipakai, int petak) {
        if (petak < 2 || petak > JUMLAH_PETAK) {
            throw new IllegalArgumentException("Petak di luar papan: " + petak);
        }
        if (dipakai[petak]) {
            throw new IllegalArgumentException("Petak dipakai dua kali: " + petak);
        }
        dipakai[petak] = true;
    }
}

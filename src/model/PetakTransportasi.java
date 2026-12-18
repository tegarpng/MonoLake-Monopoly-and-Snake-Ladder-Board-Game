package model;

import java.awt.Color;

public class PetakTransportasi extends PetakAset {
    private static final int[] TARIF_SEWA = {0, 250, 500, 1000, 2000};

    public PetakTransportasi(int nomorPetak, String nama) {
        super(nomorPetak, nama, nomorPetak, nomorPetak, nomorPetak, Color.WHITE);
    }

    @Override
    public String getJenisProperti() {
        return "Transportasi";
    }

    @Override
    public int hitungSewa(int totalDadu, Petak[] semuaPetak) {
        if (getOwner() == null || isTerhipotek()) {
            return 0;
        }
        int jumlah = Math.min(4, getOwner().hitungJumlahTransportasi());
        return TARIF_SEWA[jumlah];
    }
}

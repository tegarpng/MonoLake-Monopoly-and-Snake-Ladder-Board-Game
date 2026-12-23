package model;

import java.awt.Color;

public class PetakTransportasi extends PetakAset {
    private static final int[] TARIF_SEWA = {0, 250, 500, 1000, 2000};

    public PetakTransportasi(int nomorPetak, String nama, int HargaBeli, int Hipotek, int Tebus) {
        super(nomorPetak, nama, HargaBeli, Hipotek, Tebus, Color.WHITE);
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
    public static PetakTransportasi[] buatDaftarPetakTransportasi() {
        return new PetakTransportasi[]{
            new PetakTransportasi(5, "Changi Air", 2000, 1000, 1100),
            new PetakTransportasi(15, "Tr Bis Tokyo", 2000, 1000, 1100),
            new PetakTransportasi(25, "St London", 2000, 1000, 1100),
            new PetakTransportasi(35, "Pl Sydney", 2000, 1000, 1100),
        };
    }
}
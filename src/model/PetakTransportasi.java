package model;

import java.awt.Color;

public class PetakTransportasi extends PetakAset {
    private static final int[] TARIF_SEWA = {0, 250, 500, 1000, 2000};
    private int sewa1kartu;
    private int sewa2kartu;
    private int sewa3kartu;
    private int sewa4kartu;

    public PetakTransportasi(int nomorPetak, String nama, int HargaBeli, int Hipotek, int Tebus, int sewa1, int sewa2, int sewa3, int sewa4) {
        super(nomorPetak, nama, HargaBeli, Hipotek, Tebus, Color.WHITE);
        this.sewa1kartu = sewa1;
        this.sewa2kartu = sewa2;
        this.sewa3kartu = sewa3;
        this.sewa4kartu = sewa4;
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
            new PetakTransportasi(5, "Changi Air", 2000, 1000, 1100, 250, 500, 1000, 2000),
            new PetakTransportasi(15, "Tr Bis Tokyo", 2000, 1000, 1100, 250, 500, 1000, 2000),
            new PetakTransportasi(25, "St London", 2000, 1000, 1100, 250, 500, 1000, 2000),
            new PetakTransportasi(35, "Pl Sydney", 2000, 1000, 1100, 250, 500, 1000, 2000),
        };
    }
}
package model;

import java.awt.Color;

public class PetakUtilitas extends PetakAset {

    public PetakUtilitas(int nomorPetak, String nama) {
        super(nomorPetak, nama, 1500, 750, 825, new Color(0, 131, 143));
    }

    @Override
    public String getJenisProperti() {
        return "Utilitas";
    }

    @Override
    public int hitungSewa(int totalDadu, Petak[] semuaPetak) {
        if (getOwner() == null || isTerhipotek()) {
            return 0;
        }
        int jumlah = getOwner().hitungJumlahUtilitas();
        int pengali = (jumlah >= 2) ? 100 : 40;
        return pengali * Math.max(2, totalDadu);
    }

    public static PetakUtilitas[] buatPetakUtilitas(){
        return new PetakUtilitas[]{
            new PetakUtilitas(12, "Listrik"),
            new PetakUtilitas(28, "Air"),
        };
    }
}
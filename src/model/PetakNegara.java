package model;

import java.awt.Color;


public class PetakNegara extends PetakAset {
    private final String komplekWarna;
    private final int biayaBangun;
    private final int sewaTanah;
    private final int sewaMonopoli;
    private final int[] sewaRumah; // indeks 0=1 rumah, 1=2 rumah, 2=3 rumah, 3=4 rumah
    private final int sewaHotel;

    private int jumlahRumah; // 0..4
    private boolean adaHotel;

    public PetakNegara(int nomorPetak, String komplekWarna, String nama, Color warnaHeader,
        int hargaTanah, int hipotek, int tebus, int biayaBangun,
        int sewaTanah, int sewaMonopoli,
        int sewa1, int sewa2, int sewa3, int sewa4, int sewaHotel) {
        super(nomorPetak, nama, hargaTanah, hipotek, tebus, warnaHeader);
        this.komplekWarna = komplekWarna;
        this.biayaBangun = biayaBangun;
        this.sewaTanah = sewaTanah;
        this.sewaMonopoli = sewaMonopoli;
        this.sewaRumah = new int[]{sewa1, sewa2, sewa3, sewa4};
        this.sewaHotel = sewaHotel;
        this.jumlahRumah = 0;
        this.adaHotel = false;
    }

    @Override
    public String getJenisProperti() {
        return "Properti Negara (" + komplekWarna + ")";
    }

    public String getKomplekWarna() {
        return komplekWarna;
    }

    public int getBiayaBangun() {
        return biayaBangun;
    }

    public int getHargaJualRumah() {
        return biayaBangun / 2;
    }

    public int getTotalModalHotel() {
        return biayaBangun * 5;
    }

    public int getSewaTanah() {
        return sewaTanah;
    }

    public int getSewaMonopoli() {
        return sewaMonopoli;
    }

    public int getSewaRumah(int jumlah) {
        if (jumlah < 1 || jumlah > 4) {
            return sewaTanah;
        }
        return sewaRumah[jumlah - 1];
    }

    public int getSewaHotel() {
        return sewaHotel;
    }

    public int getJumlahRumah() {
        return jumlahRumah;
    }

    public boolean isAdaHotel() {
        return adaHotel;
    }

    public boolean punyaBangunan() {
        return jumlahRumah > 0 || adaHotel;
    }

    public int getLevelBangunan() {
        return adaHotel ? 5 : jumlahRumah;
    }

    public int getNilaiJualSemuaBangunan() {
        if (adaHotel) {
            return (biayaBangun * 5) / 2;
        }
        return jumlahRumah * getHargaJualRumah();
    }

    public boolean apakahKomplekMonopoli(Petak[] semuaPetak) {
        if (getOwner() == null || semuaPetak == null) {
            return false;
        }
        for (Petak p : semuaPetak) {
            if (p instanceof PetakNegara) {
                PetakNegara pn = (PetakNegara) p;
                if (pn.komplekWarna.equals(this.komplekWarna)) {
                    if (pn.getOwner() != this.getOwner() || pn.isTerhipotek()) {
                        return false;
                    }
                }
            }
        }
        return true;
    }

    public boolean bolehBangunMerata(Petak[] semuaPetak) {
        if (!apakahKomplekMonopoli(semuaPetak) || adaHotel) {
            return false;
        }
        int levelIni = getLevelBangunan();
        for (Petak p : semuaPetak) {
            if (p instanceof PetakNegara) {
                PetakNegara pn = (PetakNegara) p;
                if (pn.komplekWarna.equals(this.komplekWarna) && pn.getLevelBangunan() < levelIni) {
                    return false;
                }
            }
        }
        return true;
    }

    public boolean bangunUnit(BankMonopoli bank, Petak[] semuaPetak) {
        if (getOwner() == null || !bolehBangunMerata(semuaPetak)) {
            return false;
        }
        if (getOwner().getUang() < biayaBangun) {
            return false;
        }
        if (jumlahRumah < 4) {
            if (!bank.ambilRumah()) {
                return false;
            }
            getOwner().kurangiUang(biayaBangun);
            jumlahRumah++;
            return true;
        } else if (!adaHotel) {
            if (!bank.ambilHotel()) {
                return false;
            }
            getOwner().kurangiUang(biayaBangun);
            bank.kembalikanRumah(4);
            jumlahRumah = 0;
            adaHotel = true;
            return true;
        }
        return false;
    }

    public boolean jualSatuUnit(BankMonopoli bank) {
        if (getOwner() == null || !punyaBangunan()) {
            return false;
        }
        if (adaHotel) {
            adaHotel = false;
            bank.kembalikanHotel();
            int rumahKembali = Math.min(4, bank.getStokRumah());
            for (int i = 0; i < rumahKembali; i++) {
                bank.ambilRumah();
            }
            jumlahRumah = rumahKembali;
            getOwner().tambahUang(getHargaJualRumah());
            return true;
        } else if (jumlahRumah > 0) {
            jumlahRumah--;
            bank.kembalikanRumah(1);
            getOwner().tambahUang(getHargaJualRumah());
            return true;
        }
        return false;
    }

    public void resetBangunan(BankMonopoli bank) {
        if (adaHotel) {
            bank.kembalikanHotel();
            adaHotel = false;
        }
        if (jumlahRumah > 0) {
            bank.kembalikanRumah(jumlahRumah);
            jumlahRumah = 0;
        }
    }

    @Override
    public int hitungSewa(int totalDadu, Petak[] semuaPetak) {
        if (getOwner() == null || isTerhipotek()) {
            return 0;
        }
        if (adaHotel) {
            return sewaHotel;
        }
        if (jumlahRumah > 0) {
            return sewaRumah[jumlahRumah - 1];
        }
        if (apakahKomplekMonopoli(semuaPetak)) {
            return sewaMonopoli;
        }
        return sewaTanah;
    }
}

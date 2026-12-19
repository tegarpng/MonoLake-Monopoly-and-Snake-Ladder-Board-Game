package model;

public class BankMonopoli {
    public static final int STOK_RUMAH_AWAL = 32;
    public static final int STOK_HOTEL_AWAL = 12;

    private int stokRumah;
    private int stokHotel;

    public BankMonopoli() {
        resetStok();
    }

    public void resetStok() {
        this.stokRumah = STOK_RUMAH_AWAL;
        this.stokHotel = STOK_HOTEL_AWAL;
    }

    public int getStokRumah() {
        return stokRumah;
    }

    public int getStokHotel() {
        return stokHotel;
    }

    public boolean ambilRumah() {
        if (stokRumah <= 0) {
            return false;
        }
        stokRumah--;
        return true;
    }

    public void kembalikanRumah(int jumlah) {
        stokRumah = Math.min(STOK_RUMAH_AWAL, stokRumah + Math.max(0, jumlah));
    }

    public boolean ambilHotel() {
        if (stokHotel <= 0) {
            return false;
        }
        stokHotel--;
        return true;
    }

    public void kembalikanHotel() {
        stokHotel = Math.min(STOK_HOTEL_AWAL, stokHotel + 1);
    }
}

package model;

import java.awt.Color;


public abstract class PetakAset extends Petak implements BisaDibeli {
    private final int harga;
    private final int nilaiHipotek;
    private final int nilaiTebus;
    private final Color warnaHeader;
    private MonopolyPlayer owner;
    private boolean terhipotek;

    protected PetakAset(int nomorPetak, String nama, int harga, int nilaiHipotek, int nilaiTebus, Color warnaHeader) {
        super(nomorPetak, nama);
        this.harga = harga;
        this.nilaiHipotek = nilaiHipotek;
        this.nilaiTebus = nilaiTebus;
        this.warnaHeader = warnaHeader;
        this.owner = null;
        this.terhipotek = false;
    }

    @Override
    public int getHarga() {
        return harga;
    }

    @Override
    public int getNilaiHipotek() {
        return nilaiHipotek;
    }

    @Override
    public int getNilaiTebus() {
        return nilaiTebus;
    }

    public Color getWarnaHeader() {
        return warnaHeader;
    }

    @Override
    public MonopolyPlayer getOwner() {
        return owner;
    }

    public void setOwner(MonopolyPlayer owner) {
        this.owner = owner;
    }

    @Override
    public boolean isTerhipotek() {
        return terhipotek;
    }

    public void setTerhipotek(boolean terhipotek) {
        this.terhipotek = terhipotek;
    }

    @Override
    public boolean bisaDibeli() {
        return owner == null;
    }

    @Override
    public boolean beliProperti(MonopolyPlayer player) {
        return beliDenganHarga(player, this.harga);
    }

    public boolean beliDenganHarga(MonopolyPlayer player, int hargaBayar) {
        if (owner != null || player == null || player.getUang() < hargaBayar) {
            return false;
        }
        player.kurangiUang(hargaBayar);
        this.owner = player;
        this.terhipotek = false;
        player.tambahAset(this);
        return true;
    }

    @Override
    public boolean hipotekkan() {
        if (owner == null || terhipotek) {
            return false;
        }
        if (this instanceof PetakNegara && ((PetakNegara) this).punyaBangunan()) {
            return false; // Aturan resmi: bangunan harus dijual dulu sebelum hipotek
        }
        this.terhipotek = true;
        owner.tambahUang(nilaiHipotek);
        return true;
    }

    @Override
    public boolean tebusHipotek() {
        if (owner == null || !terhipotek || owner.getUang() < nilaiTebus) {
            return false;
        }
        owner.kurangiUang(nilaiTebus);
        this.terhipotek = false;
        return true;
    }

    public void lepasKepemilikan() {
        if (owner != null) {
            owner.hapusAset(this);
        }
        this.owner = null;
        this.terhipotek = false;
    }

    @Override
    public String onInjak(Player player) {
        if (!(player instanceof MonopolyPlayer)) {
            return player.getNama() + " berhenti di " + getNama() + ".";
        }
        MonopolyPlayer mp = (MonopolyPlayer) player;
        if (owner == null) {
            return mp.getNama() + " menginjak " + getNama() + " (Kosong, Harga $" + harga + ").";
        }
        if (owner == mp) {
            return mp.getNama() + " berhenti di " + getNama() + " miliknya sendiri.";
        }
        if (terhipotek) {
            return getNama() + " milik " + owner.getNama() + " sedang DIHIPOTEK (bebas sewa).";
        }
        return mp.getNama() + " menginjak " + getNama() + " milik " + owner.getNama() + ".";
    }
}

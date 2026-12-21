package model;

public class PetakUjung extends Petak {
    private String efek;

    public PetakUjung(int nomorPetak, String nama, String efek) {
        super(nomorPetak, nama);
        this.efek = efek;
    }

    @Override
    public String onInjak(Player player) {
        if (!(player instanceof MonopolyPlayer)) {
            return player.getNama() + " berhenti di " + getNama() + ".";
        }
        MonopolyPlayer mp = (MonopolyPlayer) player;

        switch (efek) {
            case "GO":
                return mp.getNama() + " berhenti di " + getNama() + ".";
            case "PENJARA LEWAT":
                if (mp.isDiPenjara()) {
					return mp.getNama() + " sedang berada di penjara.";
				}
                return mp.getNama() + " hanya lewat penjara.";
            case "PARKIR BEBAS":
                return mp.getNama() + " beristirahat di Parkir Bebas.";
            case "MASUK PENJARA":
                mp.masukPenjara();
                return mp.getNama() + " masuk penjara!";
            default:
                return mp.getNama() + " menginjak " + getNama() + ".";
        }
    }

    public static final PetakUjung[] buatPetakUjung() {
        return new PetakUjung[]{
            new PetakUjung(0, "GO", "GO"),
            new PetakUjung(10, "PENJARA LEWAT", "PENJARA LEWAT"),
            new PetakUjung(20, "PARKIR BEBAS", "PARKIR BEBAS"),
            new PetakUjung(30, "MASUK PENJARA", "MASUK PENJARA"),
        };
    }
}
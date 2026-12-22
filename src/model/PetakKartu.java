package model;

public class PetakKartu extends Petak {
	public PetakKartu(int nomorPetak, String nama){
		super(nomorPetak, nama);
	}
	@Override
	public String onInjak(Player player){
		if (!(player instanceof MonopolyPlayer)) {
            return player.getNama() + " berhenti di " + getNama() + ".";
        }
        MonopolyPlayer mp = (MonopolyPlayer) player;
        return mp.getNama() + " menginjak " + getNama();
	}

	public static PetakKartu[] buatPetakKartu(){
		return new PetakKartu[]{
			new PetakKartu(7, "Kesempatan"),
			new PetakKartu(22, "Kesempatan"),
			new PetakKartu(36, "Kesempatan"),
			new PetakKartu(2, "Dana Umum"),
			new PetakKartu(17, "Dana Umum"),
			new PetakKartu(33, "Dana Umum")
		};
	}
}
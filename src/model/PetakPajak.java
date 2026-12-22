package model;

public class PetakPajak extends Petak{
	private int pajak;
	public PetakPajak(int nomorPetak, String nama, int pajak){
		super(nomorPetak, nama);
		this.pajak = pajak;
	}

	public int getPajak(){
		return pajak;
	}

	@Override
	public String onInjak(Player player){
		if (!(player instanceof MonopolyPlayer)) {
            return player.getNama() + " berhenti di " + getNama() + ".";
        }
        MonopolyPlayer mp = (MonopolyPlayer) player;
        return mp.getNama() + " menginjak " + getNama() + "dan membayar " + getPajak();
	}

	public static PetakPajak[] buatPetakPajak(){
		return new PetakPajak[]{
			new PetakPajak(4, "Pajak Jalan", 20000),
			new PetakPajak(38, "Pajak Istimewa", 10000)
		};
	}
}
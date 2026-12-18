package model;

import java.awt.Color;

public class PetakNegaraData extends PetakNegara {
    public PetakNegaraData(
        int nomorPetak,
        String komplekWarna,
        String nama,
        Color warnaHeader,
        int hargaTanah, int hipotek, int tebus, int biayaBangun,
        int sewaTanah, int sewaMonopoli,
        int sewa1, int sewa2, int sewa3, int sewa4, int sewaHotel
    ) {
        super(
            nomorPetak, komplekWarna, nama, warnaHeader,
            hargaTanah, hipotek, tebus, biayaBangun,
            sewaTanah, sewaMonopoli, sewa1, sewa2, sewa3, sewa4, sewaHotel
        );
    }

    public static PetakNegara[] buatDaftarPetakNegara() {
        Color cokelat = new Color(139, 69, 19);
        Color biruMuda = new Color(135, 206, 235);
        Color merahMuda = new Color(216, 27, 96);
        Color oranye = new Color(237, 125, 49);
        Color merah = new Color(229, 57, 53);
        Color kuning = new Color(253, 216, 53);
        Color hijau = new Color(67, 160, 71);
        Color biruTua = new Color(30, 58, 138);

        return new PetakNegara[] {
            new PetakNegaraData(1, "A (Cokelat)", "Indonesia", cokelat, 600, 300, 330, 500, 20, 40, 100, 300, 900, 1600, 2500),
            new PetakNegaraData(3, "A (Cokelat)", "Malaysia", cokelat, 600, 300, 330, 500, 40, 80, 200, 600, 1800, 3200, 4500),

            new PetakNegaraData(6, "B (Biru Muda)", "Singapura", biruMuda, 1000, 500, 550, 500, 60, 120, 300, 900, 2700, 4000, 5500),
            new PetakNegaraData(8, "B (Biru Muda)", "Hong Kong", biruMuda, 1000, 500, 550, 500, 60, 120, 300, 900, 2700, 4000, 5500),
            new PetakNegaraData(9, "B (Biru Muda)", "Taiwan", biruMuda, 1200, 600, 660, 500, 80, 160, 400, 1000, 3000, 4500, 6000),

            new PetakNegaraData(11, "C (Merah Muda)", "Filipina", merahMuda, 1400, 700, 770, 1000, 100, 200, 500, 1500, 4500, 6250, 7500),
            new PetakNegaraData(13, "C (Merah Muda)", "Thailand", merahMuda, 1400, 700, 770, 1000, 100, 200, 500, 1500, 4500, 6250, 7500),
            new PetakNegaraData(14, "C (Merah Muda)", "Vietnam", merahMuda, 1600, 800, 880, 1000, 120, 240, 600, 1800, 5000, 7000, 9000),

            new PetakNegaraData(16, "D (Jingga)", "Jepang", oranye, 1800, 900, 990, 1000, 140, 280, 700, 2000, 5500, 7500, 9500),
            new PetakNegaraData(18, "D (Jingga)", "Korea", oranye, 1800, 900, 990, 1000, 140, 280, 700, 2000, 5500, 7500, 9500),
            new PetakNegaraData(19, "D (Jingga)", "India", oranye, 2000, 1000, 1100, 1000, 160, 320, 800, 2200, 6000, 8000, 10000),

            new PetakNegaraData(21, "E (Merah)", "Cina", merah, 2200, 1100, 1210, 1500, 180, 360, 900, 2500, 7000, 8750, 10500),
            new PetakNegaraData(23, "E (Merah)", "Rusia", merah, 2200, 1100, 1210, 1500, 180, 360, 900, 2500, 7000, 8750, 10500),
            new PetakNegaraData(24, "E (Merah)", "Italia", merah, 2400, 1200, 1320, 1500, 200, 400, 1000, 3000, 7500, 9250, 11000),

            new PetakNegaraData(26, "F (Kuning)", "Inggris", kuning, 2600, 1300, 1430, 1500, 220, 440, 1100, 3300, 8000, 9750, 11500),
            new PetakNegaraData(27, "F (Kuning)", "Prancis", kuning, 2600, 1300, 1430, 1500, 220, 440, 1100, 3300, 8000, 9750, 11500),
            new PetakNegaraData(29, "F (Kuning)", "Belanda", kuning, 2800, 1400, 1540, 1500, 240, 480, 1200, 3600, 8500, 10250, 12000),

            new PetakNegaraData(31, "G (Hijau)", "Kanada", hijau, 3000, 1500, 1650, 2000, 260, 520, 1300, 3900, 9000, 11000, 12750),
            new PetakNegaraData(32, "G (Hijau)", "USA", hijau, 3000, 1500, 1650, 2000, 260, 520, 1300, 3900, 9000, 11000, 12750),
            new PetakNegaraData(34, "G (Hijau)", "Brasil", hijau, 3200, 1600, 1760, 2000, 280, 560, 1500, 4500, 10000, 12000, 14000),

            new PetakNegaraData(37, "H (Biru Tua)", "Australia", biruTua, 3500, 1750, 1925, 2000, 350, 700, 1750, 5000, 11000, 13000, 15000),
            new PetakNegaraData(39, "H (Biru Tua)", "Afrika", biruTua, 4000, 2000, 2200, 2000, 500, 1000, 2000, 6000, 14000, 17000, 20000)
        };
    }
}

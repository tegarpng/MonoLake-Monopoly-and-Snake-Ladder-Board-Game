package model;

import java.awt.Color;

/** Daftar 3 map Ular Tangga (polosan, belum pakai asset gambar). */
public class SnakeMapData {

    public static SnakeMap[] buatDaftarMap() {
        SnakeMap map1 = new SnakeMap(
            "Map 1 - Padang Rumput", "Mudah",
            "Banyak tangga, sedikit ular.",
            Color.WHITE, Color.WHITE,
            new int[][] {
                {3, 22}, {8, 30}, {15, 37}, {28, 55},
                {36, 67}, {51, 72}, {71, 91}, {80, 99}
            },
            new int[][] {
                {95, 75}, {87, 57}, {62, 19}, {54, 34}, {47, 26}
            });

        SnakeMap map2 = new SnakeMap(
            "Map 2 - Pantai", "Sedang",
            "Jumlah ular dan tangga seimbang.",
            Color.WHITE, Color.WHITE,
            new int[][] {
                {4, 14}, {9, 31}, {21, 42}, {28, 84},
                {36, 44}, {51, 67}, {71, 91}
            },
            new int[][] {
                {98, 78}, {93, 73}, {87, 24}, {64, 60},
                {62, 19}, {54, 34}, {17, 7}
            });

        SnakeMap map3 = new SnakeMap(
            "Map 3 - Gua Gelap", "Sulit",
            "Sedikit tangga, banyak ular.",
            Color.WHITE, Color.WHITE,
            new int[][] {
                {6, 27}, {19, 38}, {33, 52}, {46, 65}, {70, 88}
            },
            new int[][] {
                {99, 21}, {97, 58}, {92, 53}, {89, 49}, {84, 45},
                {76, 36}, {68, 30}, {59, 17}, {50, 12}, {43, 24}
            });

        return new SnakeMap[] { map1, map2, map3 };
    }
}

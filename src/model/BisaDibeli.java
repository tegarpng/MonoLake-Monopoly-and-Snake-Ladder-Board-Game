package model;


public interface BisaDibeli {
    String getJenisProperti();
    int getHarga();
    int getNilaiHipotek();
    int getNilaiTebus();
    MonopolyPlayer getOwner();
    boolean isTerhipotek();
    boolean bisaDibeli();
    boolean beliProperti(MonopolyPlayer player);
    boolean hipotekkan();
    boolean tebusHipotek();
    int hitungSewa(int totalDadu, Petak[] semuaPetak);
}

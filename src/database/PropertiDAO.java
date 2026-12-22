package database;

import java.sql.*;
import java.util.*;


public class PropertiDAO {
    private static final Map<Integer, List<Object[]>> fallbackData = new LinkedHashMap<>();

    public String pesanError;

    public boolean simpanAtauUpdateProperti(int idSession, int nomorPetak, String jenisProperti,
                                            String namaProperti, String namaPemilik, int hargaBeli,
                                            int jumlahRumah, boolean adaHotel, boolean terhipotek) {
        if (DatabaseHelper.isMysqlTersedia()) {
            try (Connection conn = DatabaseHelper.getConnection()) {
                conn.setAutoCommit(false);
                try {
                    String cekSql = "SELECT id_kepemilikan FROM kepemilikan_properti WHERE id_session = ? AND nomor_petak = ?";
                    Integer existingId = null;
                    try (PreparedStatement cek = conn.prepareStatement(cekSql)) {
                        cek.setInt(1, idSession);
                        cek.setInt(2, nomorPetak);
                        try (ResultSet rs = cek.executeQuery()) {
                            if (rs.next()) {
                                existingId = rs.getInt(1);
                            }
                        }
                    }

                    if (existingId == null) {
                        String ins = "INSERT INTO kepemilikan_properti " +
                                    "(id_session, nomor_petak, jenis_properti, nama_properti, nama_pemilik, harga_beli, jumlah_rumah, ada_hotel, terhipotek) " +
                                    "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
                        try (PreparedStatement ps = conn.prepareStatement(ins)) {
                            ps.setInt(1, idSession);
                            ps.setInt(2, nomorPetak);
                            ps.setString(3, jenisProperti);
                            ps.setString(4, namaProperti);
                            ps.setString(5, namaPemilik);
                            ps.setInt(6, hargaBeli);
                            ps.setInt(7, jumlahRumah);
                            ps.setBoolean(8, adaHotel);
                            ps.setBoolean(9, terhipotek);
                            ps.executeUpdate();
                        }
                    } else {
                        String upd = "UPDATE kepemilikan_properti " +
                                    "SET nama_pemilik = ?, jumlah_rumah = ?, ada_hotel = ?, terhipotek = ? " +
                                    "WHERE id_kepemilikan = ?";
                        try (PreparedStatement ps = conn.prepareStatement(upd)) {
                            ps.setString(1, namaPemilik);
                            ps.setInt(2, jumlahRumah);
                            ps.setBoolean(3, adaHotel);
                            ps.setBoolean(4, terhipotek);
                            ps.setInt(5, existingId);
                            ps.executeUpdate();
                        }
                    }
                    conn.commit();
                    return true;
                } catch (SQLException e) {
                    conn.rollback();
                    throw e;
                }
            } catch (SQLException e) {
                pesanError = e.getMessage();
            }
        }

        // Fallback lokal in-memory
        synchronized (fallbackData) {
            List<Object[]> list = fallbackData.computeIfAbsent(idSession, k -> new ArrayList<>());
            String bangunan = adaHotel ? "1 Hotel" : (jumlahRumah > 0 ? jumlahRumah + " Rumah" : "Tanah");
            String status = terhipotek ? "Hipotek" : "Aktif";
            Object[] barisBaru = new Object[]{
                nomorPetak, jenisProperti, namaProperti, namaPemilik, "$" + hargaBeli, bangunan, status
            };
            for (int i = 0; i < list.size(); i++) {
                if ((Integer) list.get(i)[0] == nomorPetak) {
                    list.set(i, barisBaru);
                    return true;
                }
            }
            list.add(barisBaru);
        }
        return true;
    }

    public List<Object[]> daftarPropertiSesi(int idSession) {
        List<Object[]> daftar = new ArrayList<>();
        if (DatabaseHelper.isMysqlTersedia()) {
            String sql = "SELECT nomor_petak, jenis_properti, nama_properti, nama_pemilik, harga_beli, jumlah_rumah, ada_hotel, terhipotek " +
                         "FROM kepemilikan_properti WHERE id_session = ? ORDER BY nomor_petak ASC";
            try (Connection conn = DatabaseHelper.getConnection();
                 PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setInt(1, idSession);
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        boolean hotel = rs.getBoolean("ada_hotel");
                        int rumah = rs.getInt("jumlah_rumah");
                        boolean hipotek = rs.getBoolean("terhipotek");
                        String bangunan = hotel ? "1 Hotel" : (rumah > 0 ? rumah + " Rumah" : "Tanah");
                        daftar.add(new Object[]{
                            rs.getInt("nomor_petak"),
                            rs.getString("jenis_properti"),
                            rs.getString("nama_properti"),
                            rs.getString("nama_pemilik"),
                            "$" + rs.getInt("harga_beli"),
                            bangunan,
                            hipotek ? "Hipotek" : "Aktif"
                        });
                    }
                }
                return daftar;
            } catch (SQLException e) {
                pesanError = e.getMessage();
            }
        }
        synchronized (fallbackData) {
            List<Object[]> lokal = fallbackData.get(idSession);
            if (lokal != null) {
                daftar.addAll(lokal);
            }
        }
        return daftar;
    }
}

package database;

import java.sql.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

public class GameSessionDAO {

    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    private static int fallbackId = 1;
    private static final List<Object[]> fallbackRiwayat = new ArrayList<>();

    public String pesanError;

    public int buatSesi(String jenisGame, Integer idMap, int jumlahPemain) {
        if (DatabaseHelper.isMysqlTersedia()) {
            String sql = "INSERT INTO game_session (jenis_game, id_map, jumlah_pemain) VALUES (?, ?, ?)";
            try (Connection conn = DatabaseHelper.getConnection(); PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                ps.setString(1, jenisGame);
                if (idMap == null) {
                    ps.setNull(2, java.sql.Types.INTEGER);
                } else {
                    ps.setInt(2, idMap);
                }
                ps.setInt(3, jumlahPemain);
                ps.executeUpdate();
                try (ResultSet rs = ps.getGeneratedKeys()) {
                    if (rs.next()) {
                        return rs.getInt(1);
                    }
                }
            } catch (SQLException e) {
                pesanError = e.getMessage();
            }
        }
        int id = fallbackId++;
        synchronized (fallbackRiwayat) {
            fallbackRiwayat.add(0, new Object[]{
                id,
                LocalDateTime.now().format(FMT),
                jenisGame,
                idMap == null ? "-" : ("Map " + idMap),
                jumlahPemain + " Pemain",
                "Berjalan"
            });
        }
        return id;
    }

    public void updatePemenang(int idSession, String namaPemenang) {
        if (DatabaseHelper.isMysqlTersedia()) {
            String sql = "UPDATE game_session SET pemenang = ? WHERE id_session = ?";
            try (Connection conn = DatabaseHelper.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, namaPemenang);
                ps.setInt(2, idSession);
                ps.executeUpdate();
                return;
            } catch (SQLException e) {
                pesanError = e.getMessage();
            }
        }
        synchronized (fallbackRiwayat) {
            for (Object[] row : fallbackRiwayat) {
                if ((Integer) row[0] == idSession) {
                    row[5] = namaPemenang;
                    break;
                }
            }
        }
    }

    public List<Object[]> daftarRiwayatSesi() {
        List<Object[]> daftar = new ArrayList<>();
        if (DatabaseHelper.isMysqlTersedia()) {
            String sql = "SELECT id_session, tanggal_mulai, jenis_game, id_map, jumlah_pemain, pemenang "
                    + "FROM game_session ORDER BY id_session DESC LIMIT 30";
            try (Connection conn = DatabaseHelper.getConnection(); PreparedStatement ps = conn.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    int idMap = rs.getInt("id_map");
                    String mapStr = rs.wasNull() ? "-" : ("Map " + idMap);
                    String pemenang = rs.getString("pemenang");
                    daftar.add(new Object[]{
                        rs.getInt("id_session"),
                        rs.getString("tanggal_mulai"),
                        rs.getString("jenis_game"),
                        mapStr,
                        rs.getInt("jumlah_pemain") + " Pemain",
                        pemenang == null ? "Berjalan" : pemenang
                    });
                }
                return daftar;
            } catch (SQLException e) {
                pesanError = e.getMessage();
            }
        }
        synchronized (fallbackRiwayat) {
            daftar.addAll(fallbackRiwayat);
        }
        return daftar;
    }
}

package database;

import java.sql.*;

public class DatabaseHelper {

    private static final String HOST_URL = "jdbc:mysql://localhost:3306/";
    private static final String NAMA_DB = "monolake_db";
    private static final String PARAMS = "?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=Asia/Makassar&connectTimeout=1500";
    private static final String FULL_URL = HOST_URL + NAMA_DB + PARAMS;
    private static final String USER = "root";
    private static final String PASSWORD = "";

    private static boolean mysqlTersedia = false;
    private static boolean sudahDicek = false;

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(FULL_URL, USER, PASSWORD);
    }

    public static synchronized boolean isMysqlTersedia() {
        if (!sudahDicek) {
            siapkanDatabase();
        }
        return mysqlTersedia;
    }

    public static String getStatusMode() {
        return isMysqlTersedia()
                ? "MySQL Aktif (jdbc:mysql://localhost:3306/" + NAMA_DB + ")"
                : "Mode Lokal In-Memory (Nyalakan MySQL XAMPP untuk simpan ke " + NAMA_DB + ")";
    }

    public static synchronized void siapkanDatabase() {
        sudahDicek = true;
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            try (Connection conn = DriverManager.getConnection(HOST_URL + PARAMS, USER, PASSWORD); Statement stmt = conn.createStatement()) {
                stmt.executeUpdate("CREATE DATABASE IF NOT EXISTS " + NAMA_DB);
            }
            try (Connection conn = getConnection(); Statement stmt = conn.createStatement()) {
                stmt.executeUpdate(
                        "CREATE TABLE IF NOT EXISTS map_ular_tangga ("
                        + "id_map INT PRIMARY KEY,"
                        + "nama_map VARCHAR(100) NOT NULL,"
                        + "deskripsi VARCHAR(255))"
                );
                stmt.executeUpdate(
                        "CREATE TABLE IF NOT EXISTS detail_ular_tangga ("
                        + "id_detail INT AUTO_INCREMENT PRIMARY KEY,"
                        + "id_map INT NOT NULL,"
                        + "petak_asal INT NOT NULL,"
                        + "petak_tujuan INT NOT NULL,"
                        + "tipe VARCHAR(10) NOT NULL,"
                        + "FOREIGN KEY (id_map) REFERENCES map_ular_tangga(id_map) ON DELETE CASCADE)"
                );
                stmt.executeUpdate(
                        "CREATE TABLE IF NOT EXISTS game_session ("
                        + "id_session INT AUTO_INCREMENT PRIMARY KEY,"
                        + "jenis_game VARCHAR(20) NOT NULL,"
                        + "id_map INT NULL,"
                        + "jumlah_pemain INT NOT NULL DEFAULT 4,"
                        + "tanggal_mulai DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,"
                        + "pemenang VARCHAR(100) NULL,"
                        + "FOREIGN KEY (id_map) REFERENCES map_ular_tangga(id_map) ON DELETE SET NULL)"
                );
                stmt.executeUpdate(
                        "CREATE TABLE IF NOT EXISTS kepemilikan_properti ("
                        + "id_kepemilikan INT AUTO_INCREMENT PRIMARY KEY,"
                        + "id_session INT NOT NULL,"
                        + "nomor_petak INT NOT NULL,"
                        + "jenis_properti VARCHAR(30) NOT NULL,"
                        + "nama_properti VARCHAR(100) NOT NULL,"
                        + "nama_pemilik VARCHAR(100) NOT NULL,"
                        + "harga_beli INT NOT NULL,"
                        + "jumlah_rumah INT NOT NULL DEFAULT 0,"
                        + "ada_hotel TINYINT(1) NOT NULL DEFAULT 0,"
                        + "terhipotek TINYINT(1) NOT NULL DEFAULT 0,"
                        + "waktu_transaksi DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,"
                        + "FOREIGN KEY (id_session) REFERENCES game_session(id_session) ON DELETE CASCADE)"
                );
            }
            mysqlTersedia = true;
        } catch (ClassNotFoundException | SQLException e) {
            mysqlTersedia = false;
        }
    }
}

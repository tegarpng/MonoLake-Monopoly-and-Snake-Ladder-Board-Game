CREATE DATABASE IF NOT EXISTS monolake_db;
USE monolake_db;

CREATE TABLE IF NOT EXISTS map_ular_tangga (
    id_map INT PRIMARY KEY,
    nama_map VARCHAR(100) NOT NULL,
    deskripsi VARCHAR(255)
);

CREATE TABLE IF NOT EXISTS detail_ular_tangga (
    id_detail INT AUTO_INCREMENT PRIMARY KEY,
    id_map INT NOT NULL,
    petak_asal INT NOT NULL,
    petak_tujuan INT NOT NULL,
    tipe VARCHAR(10) NOT NULL,
    FOREIGN KEY (id_map) REFERENCES map_ular_tangga(id_map) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS game_session (
    id_session INT AUTO_INCREMENT PRIMARY KEY,
    jenis_game VARCHAR(20) NOT NULL,
    id_map INT NULL,
    jumlah_pemain INT NOT NULL DEFAULT 4,
    tanggal_mulai DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    pemenang VARCHAR(100) NULL,
    FOREIGN KEY (id_map) REFERENCES map_ular_tangga(id_map) ON DELETE SET NULL
);

CREATE TABLE IF NOT EXISTS kepemilikan_properti (
    id_kepemilikan INT AUTO_INCREMENT PRIMARY KEY,
    id_session INT NOT NULL,
    nomor_petak INT NOT NULL,
    jenis_properti VARCHAR(30) NOT NULL,
    nama_properti VARCHAR(100) NOT NULL,
    nama_pemilik VARCHAR(100) NOT NULL,
    harga_beli INT NOT NULL,
    jumlah_rumah INT NOT NULL DEFAULT 0,
    ada_hotel TINYINT(1) NOT NULL DEFAULT 0,
    terhipotek TINYINT(1) NOT NULL DEFAULT 0,
    waktu_transaksi DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (id_session) REFERENCES game_session(id_session) ON DELETE CASCADE
);

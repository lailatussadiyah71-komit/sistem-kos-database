CREATE DATABASE IF NOT EXISTS db_kos;
USE db_kos;

CREATE TABLE IF NOT EXISTS penghuni (
    id            INT AUTO_INCREMENT PRIMARY KEY,
    kamar         INT NOT NULL UNIQUE,
    nama          VARCHAR(100) NOT NULL,
    tanggal_masuk DATE NOT NULL,
    jatuh_tempo   DATE NOT NULL,
    harga         INT NOT NULL,
    status        VARCHAR(20) NOT NULL DEFAULT 'Belum Bayar'
);

CREATE TABLE IF NOT EXISTS pembayaran (
    id            INT AUTO_INCREMENT PRIMARY KEY,
    penghuni_id   INT NOT NULL,
    tanggal_bayar DATE NOT NULL,
    jumlah        INT NOT NULL,
    FOREIGN KEY (penghuni_id) REFERENCES penghuni(id) ON DELETE CASCADE
);

INSERT IGNORE INTO penghuni (kamar, nama, tanggal_masuk, jatuh_tempo, harga, status) VALUES
    (1, 'Aulia', '2026-09-05', '2027-01-05', 600000, 'Lunas'),
    (2, 'Bunga', '2026-10-15', '2026-12-15', 600000, 'Belum Bayar'),
    (3, 'Citra', '2026-11-20', '2026-12-20', 750000, 'Belum Bayar');

# Sistem Kos (Pemilik): Thread dan Database pada Java

Aplikasi Java Swing bertema pink untuk pemilik kos: mencatat penghuni, jatuh tempo, harga sewa, dan pembayaran. Data disimpan di MySQL.

## Struktur Kode

| File | Isi |
|------|-----|
| `Koneksi.java` | Koneksi ke database (JDBC) |
| `Penghuni.java` | Model data penghuni |
| `PenghuniDAO.java` | DAO: CRUD, PreparedStatement, ResultSet, transaction |
| `SistemKosDB.java` | GUI, event, dan thread |
| `database.sql` | Membuat database, tabel, dan data contoh |

## Cara Menjalankan
1. Jalankan **MySQL** di XAMPP Control Panel.
2. Buka `http://localhost/phpmyadmin`, pilih tab **Import**, lalu import `database.sql`.
3. Unduh MySQL Connector/J (`.jar`) dan taruh di folder `lib`.
4. Compile dan jalankan (Windows):

```
javac -cp "lib/*" *.java
java -cp ".;lib/*" SistemKosDB
```

## CRUD

| Operasi | Tombol | Method DAO | SQL |
|---------|--------|------------|-----|
| Create | Tambah | `tambah` | `INSERT` |
| Read | Refresh (juga saat aplikasi dibuka) | `ambilSemua` | `SELECT` |
| Update | Ubah | `ubah` | `UPDATE` |
| Delete | Hapus | `hapus` | `DELETE` |

## Transaction
Tombol **Tandai Lunas** memanggil `bayar`: status penghuni diubah menjadi Lunas **dan** pembayaran dicatat di tabel `pembayaran`. `commit` dilakukan jika keduanya berhasil; jika salah satu gagal, `rollback`.

## Thread dan GUI

```
Klik tombol -> tombol dinonaktifkan -> label "Saving..."
            -> database dikerjakan di Thread baru
            -> SwingUtilities.invokeLater
            -> tabel diperbarui, tombol aktif lagi
```

Jeda 1 detik (`Thread.sleep`) sengaja ditambahkan sebagai simulasi agar proses "Saving..." terlihat.

## Screenshot

### Tampilan awal
![Tampilan awal](screenshot%20db/1.%20tampilan%20awal.png)

### Proses Saving (tombol nonaktif)
![Saving](screenshot%20db/2.%20tampilan%20saving.png)

### Data berhasil ditambahkan
![Data ditambah](screenshot%20db/3.%20tampilan%20tambah.png)

### Pembayaran tersimpan
![Lunas](screenshot%20db/tampilan%20lunas.png)

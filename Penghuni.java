import java.time.LocalDate;

// Model: satu baris data pada tabel penghuni
public class Penghuni {
    final int id;
    final int kamar;
    final String nama;
    final LocalDate tanggalMasuk;
    final LocalDate jatuhTempo;
    final int harga;
    final String status;

    public Penghuni(int id, int kamar, String nama, LocalDate tanggalMasuk,
            LocalDate jatuhTempo, int harga, String status) {
        this.id = id;
        this.kamar = kamar;
        this.nama = nama;
        this.tanggalMasuk = tanggalMasuk;
        this.jatuhTempo = jatuhTempo;
        this.harga = harga;
        this.status = status;
    }
}

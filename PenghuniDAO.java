import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

// DAO: semua perintah SQL dikumpulkan di sini
public class PenghuniDAO {

    // CREATE
    public void tambah(Penghuni p) throws SQLException {
        String sql = "INSERT INTO penghuni (kamar, nama, tanggal_masuk, jatuh_tempo, harga) "
                + "VALUES (?, ?, ?, ?, ?)";
        try (Connection con = Koneksi.buka(); PreparedStatement ps = con.prepareStatement(sql)) {
            isiParameter(ps, p);
            ps.executeUpdate();
        }
    }

    // READ
    public List<Penghuni> ambilSemua() throws SQLException {
        List<Penghuni> daftar = new ArrayList<>();
        String sql = "SELECT * FROM penghuni ORDER BY kamar";
        try (Connection con = Koneksi.buka();
                PreparedStatement ps = con.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                daftar.add(new Penghuni(
                        rs.getInt("id"),
                        rs.getInt("kamar"),
                        rs.getString("nama"),
                        rs.getDate("tanggal_masuk").toLocalDate(),
                        rs.getDate("jatuh_tempo").toLocalDate(),
                        rs.getInt("harga"),
                        rs.getString("status")));
            }
        }
        return daftar;
    }

    // UPDATE
    public void ubah(Penghuni p) throws SQLException {
        String sql = "UPDATE penghuni SET kamar=?, nama=?, tanggal_masuk=?, jatuh_tempo=?, "
                + "harga=? WHERE id=?";
        try (Connection con = Koneksi.buka(); PreparedStatement ps = con.prepareStatement(sql)) {
            isiParameter(ps, p);
            ps.setInt(6, p.id);
            ps.executeUpdate();
        }
    }

    // DELETE
    public void hapus(int id) throws SQLException {
        try (Connection con = Koneksi.buka();
                PreparedStatement ps = con.prepareStatement("DELETE FROM penghuni WHERE id=?")) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    // TRANSACTION: ubah status dan catat pembayaran harus berhasil dua-duanya
    public void bayar(Penghuni p) throws SQLException {
        String sqlStatus = "UPDATE penghuni SET status='Lunas' WHERE id=? AND status<>'Lunas'";
        String sqlBayar = "INSERT INTO pembayaran (penghuni_id, tanggal_bayar, jumlah) "
                + "VALUES (?, ?, ?)";
        try (Connection con = Koneksi.buka()) {
            con.setAutoCommit(false);
            try (PreparedStatement ubahStatus = con.prepareStatement(sqlStatus);
                    PreparedStatement catat = con.prepareStatement(sqlBayar)) {
                ubahStatus.setInt(1, p.id);
                if (ubahStatus.executeUpdate() == 0) {
                    throw new SQLException("Penghuni ini sudah lunas.");
                }
                catat.setInt(1, p.id);
                catat.setDate(2, Date.valueOf(LocalDate.now()));
                catat.setInt(3, p.harga);
                catat.executeUpdate();
                con.commit();
            } catch (SQLException e) {
                con.rollback();
                throw e;
            }
        }
    }

    private void isiParameter(PreparedStatement ps, Penghuni p) throws SQLException {
        ps.setInt(1, p.kamar);
        ps.setString(2, p.nama);
        ps.setDate(3, Date.valueOf(p.tanggalMasuk));
        ps.setDate(4, Date.valueOf(p.jatuhTempo));
        ps.setInt(5, p.harga);
    }
}

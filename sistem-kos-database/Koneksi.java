import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

// Pengaturan koneksi database (bawaan XAMPP: user root, tanpa password)
public class Koneksi {
    private static final String URL = "jdbc:mysql://localhost:3306/db_kos";
    private static final String USER = "root";
    private static final String PASSWORD = "";

    public static Connection buka() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }
}

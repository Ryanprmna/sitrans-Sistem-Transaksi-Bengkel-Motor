package Config;

import java.io.FileInputStream;
import java.io.IOException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

public class Koneksi {

    private static final String BERKAS = "config.properties";
    private static Properties prop;

    private static Properties muatKonfigurasi() throws SQLException {
        if (prop == null) {
            Properties p = new Properties();
            try (FileInputStream in = new FileInputStream(BERKAS)) {
                p.load(in);
            } catch (IOException e) {
                throw new SQLException("Berkas " + BERKAS
                        + " tidak ditemukan atau tidak dapat dibaca.", e);
            }
            prop = p;
        }
        return prop;
    }

    public static Connection getConnection() throws SQLException {
        Properties p = muatKonfigurasi();
        return DriverManager.getConnection(
                p.getProperty("db.url"),
                p.getProperty("db.user"),
                p.getProperty("db.password", ""));
    }
}
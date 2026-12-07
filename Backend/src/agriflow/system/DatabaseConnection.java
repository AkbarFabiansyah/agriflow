
package agriflow.system;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DatabaseConnection {

    private static DatabaseConnection instance;
    private Connection connection;

    private DatabaseConnection() {}

    public static synchronized DatabaseConnection getInstance() {
        if (instance == null) {
            instance = new DatabaseConnection();
        }
        return instance;
    }

    // Menentukan lokasi database SQLite.
    private String getDatabaseUrl() throws SQLException {

        String configuredPath = System.getenv("AGRIFLOW_DB_PATH");

        Path databasePath;

        if (configuredPath != null && !configuredPath.isBlank()) {
            databasePath = Paths.get(configuredPath);
        } else {
            databasePath = Paths.get("database", "agriflow.db");

            // Jika database aktif belum ada, buat salinan dari backup
            // proyek yang kompatibel. File backup asli tidak diubah.
            if (!Files.exists(databasePath)) {
                Path backupPath = Paths.get(
                    "database", "agriflow-backup-sebelum-upload-foto.db"
                );
                if (Files.exists(backupPath)) {
                    try {
                        Path parent = databasePath.toAbsolutePath().getParent();
                        if (parent != null) Files.createDirectories(parent);
                        Files.copy(backupPath, databasePath);
                        System.out.println(
                            "Database aktif dibuat dari salinan backup proyek."
                        );
                    } catch (java.io.IOException e) {
                        throw new SQLException(
                            "Gagal menyiapkan salinan database dari backup.", e
                        );
                    }
                } else {
                    Path alternatePath = Paths.get(
                        "Backend", "data", "agriflow.db"
                    );
                    if (Files.exists(alternatePath)) {
                        databasePath = alternatePath;
                    } else {
                        throw new SQLException(
                            "Database AgriFlow tidak ditemukan. "
                            + "Atur AGRIFLOW_DB_PATH atau siapkan database/agriflow.db."
                        );
                    }
                }
            }
        }

        try {
            Path parent = databasePath.toAbsolutePath().getParent();

            if (parent != null) {
                Files.createDirectories(parent);
            }
        } catch (Exception e) {
            throw new SQLException(
                "Gagal membuat folder database.",
                e
            );
        }

        return "jdbc:sqlite:"
            + databasePath.toAbsolutePath().normalize();
    }

    // Membuka koneksi SQLite.
    public synchronized Connection getConnection()
            throws SQLException {

        if (connection == null || connection.isClosed()) {

            try {
                Class.forName("org.sqlite.JDBC");
            } catch (ClassNotFoundException e) {
                throw new SQLException(
                    "Driver SQLite tidak ditemukan. "
                    + "Periksa library JDBC.",
                    e
                );
            }

            connection = DriverManager.getConnection(
                getDatabaseUrl()
            );

            try (var statement = connection.createStatement()) {
                statement.execute("PRAGMA foreign_keys = ON");
                statement.execute("PRAGMA busy_timeout = 5000");
            }
        }

        return connection;
    }

    // Kompatibilitas dengan kode lama.
    public synchronized Connection getConnection(
            String url,
            String username,
            String password
    ) throws SQLException {

        if (connection == null || connection.isClosed()) {
            connection = DriverManager.getConnection(
                url,
                username,
                password
            );
        }

        return connection;
    }

    // Menutup koneksi.
    public synchronized void closeConnection() {

        if (connection != null) {
            try {
                connection.close();
                connection = null;
            } catch (SQLException e) {
                System.err.println(
                    "Gagal menutup koneksi database: "
                    + e.getMessage()
                );
            }
        }
    }
}

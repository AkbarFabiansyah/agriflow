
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

    // Lokasi database lokal atau lokasi persistent disk di Render.
    private String getDatabaseUrl() throws SQLException {
        String configuredPath = System.getenv("AGRIFLOW_DB_PATH");

        Path databasePath = (configuredPath != null && !configuredPath.isBlank())
                ? Paths.get(configuredPath)
                : Paths.get("Backend", "data", "agriflow.db");

        try {
            Path parent = databasePath.toAbsolutePath().getParent();

            if (parent != null) {
                Files.createDirectories(parent);
            }
        } catch (Exception e) {
            throw new SQLException("Gagal membuat folder database.", e);
        }

        return "jdbc:sqlite:" + databasePath.toAbsolutePath();
    }

    // Koneksi SQLite utama.
    public synchronized Connection getConnection() throws SQLException {
        if (connection == null || connection.isClosed()) {
            try {
                Class.forName("org.sqlite.JDBC");
            } catch (ClassNotFoundException e) {
                throw new SQLException(
                        "Driver SQLite tidak ditemukan. Periksa library JDBC.",
                        e
                );
            }

            connection = DriverManager.getConnection(getDatabaseUrl());

            try (var statement = connection.createStatement()) {
                statement.execute("PRAGMA foreign_keys = ON");
                statement.execute("PRAGMA busy_timeout = 5000");
            }
        }

        return connection;
    }

    // Mempertahankan kompatibilitas dengan kode lama.
    public synchronized Connection getConnection(
            String url,
            String username,
            String password
    ) throws SQLException {

        if (connection == null || connection.isClosed()) {
            connection = DriverManager.getConnection(url, username, password);
        }

        return connection;
    }

    public synchronized void closeConnection() {
        if (connection != null) {
            try {
                connection.close();
                connection = null;
            } catch (SQLException e) {
                System.err.println(
                        "Gagal menutup koneksi database: " + e.getMessage()
                );
            }
        }
    }
}


package agriflow.system;

import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;

public class DatabaseInitializer {

    public static void initialize() {
        String sqlUsers = """
            CREATE TABLE IF NOT EXISTS users (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                nama TEXT NOT NULL,
                email TEXT NOT NULL COLLATE NOCASE UNIQUE,
                password_hash TEXT NOT NULL,
                role TEXT NOT NULL CHECK (
                    role IN ('ADMIN', 'PETANI', 'DISTRIBUTOR', 'KONSUMEN')
                ),
                alamat TEXT,
                nomor_telepon TEXT,
                nama_perusahaan TEXT,
                created_at TEXT DEFAULT CURRENT_TIMESTAMP
            )
        """;

        try {
            Connection connection =
                    DatabaseConnection.getInstance().getConnection();

            try (Statement statement = connection.createStatement()) {
                statement.execute(sqlUsers);
            }

            System.out.println("Database AgriFlow berhasil disiapkan.");

        } catch (SQLException e) {
            System.err.println(
                    "Gagal menyiapkan database: " + e.getMessage()
            );
            throw new RuntimeException(e);
        }
    }
}

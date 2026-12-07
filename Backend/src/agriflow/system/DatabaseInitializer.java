
package agriflow.system;

import agriflow.auth.PasswordUtil;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class DatabaseInitializer {

    private record LegacyAccount(long id, String password) {}

    public static void initialize() {

        try {
            Connection connection =
                DatabaseConnection.getInstance().getConnection();

            if (!tabelAda(connection, "users")) {
                throw new SQLException(
                    "Tabel users tidak ditemukan."
                );
            }

            try (Statement statement = connection.createStatement()) {

    statement.execute("""
        CREATE TABLE IF NOT EXISTS pembeli (
            id INTEGER PRIMARY KEY AUTOINCREMENT,
            user_id INTEGER NOT NULL UNIQUE,
            alamat TEXT NOT NULL,
            kontak TEXT NOT NULL,
            FOREIGN KEY (user_id)
                REFERENCES users(id)
                ON DELETE CASCADE
        )
    """);
}

System.out.println(
    "Tabel profil pembeli berhasil diperiksa."
);

            tambahKolomJikaBelumAda(
                connection,
                "users",
                "password_salt",
                "ALTER TABLE users ADD COLUMN password_salt BLOB"
            );

            if (!tabelAda(connection, "petani")) {
                throw new SQLException(
                    "Tabel petani tidak ditemukan."
                );
            }

            if (!tabelAda(connection, "distributor")) {
                throw new SQLException(
                    "Tabel distributor tidak ditemukan."
                );
            }

            // Migrasi atribut katalog produk agar mendukung foto produk.
            tambahKolomJikaBelumAda(
                connection, "produk", "kualitas",
                "ALTER TABLE produk ADD COLUMN kualitas TEXT DEFAULT 'Grade A'"
            );
            tambahKolomJikaBelumAda(
                connection, "produk", "satuan",
                "ALTER TABLE produk ADD COLUMN satuan TEXT DEFAULT 'kg'"
            );
            tambahKolomJikaBelumAda(
                connection, "produk", "foto_path",
                "ALTER TABLE produk ADD COLUMN foto_path TEXT"
            );

            migrasiPasswordLama(connection);

            System.out.println(
                "Database AgriFlow berhasil diperiksa."
            );

            System.out.println(
                "Migrasi autentikasi berhasil disiapkan."
            );

        } catch (Exception e) {

            System.err.println(
                "Gagal menyiapkan database: " + e.getMessage()
            );

            throw new RuntimeException(
                "Inisialisasi database gagal.", e
            );
        }
    }

    private static void migrasiPasswordLama(
        Connection connection
    ) throws SQLException {

        boolean autoCommitAwal = connection.getAutoCommit();

        connection.setAutoCommit(false);

        try {
            List<LegacyAccount> accounts =
                new ArrayList<>();

            String selectSql = """
                SELECT id, password
                FROM users
                WHERE password_salt IS NULL
            """;

            try (
                PreparedStatement statement =
                    connection.prepareStatement(selectSql);
                ResultSet result = statement.executeQuery()
            ) {
                while (result.next()) {
                    accounts.add(
                        new LegacyAccount(
                            result.getLong("id"),
                            result.getString("password")
                        )
                    );
                }
            }

            String updateSql = """
                UPDATE users
                SET password = ?, password_salt = ?
                WHERE id = ?
                AND password_salt IS NULL
            """;

            int berhasil = 0;

            try (
                PreparedStatement statement =
                    connection.prepareStatement(updateSql)
            ) {
                for (LegacyAccount account : accounts) {

                    byte[] salt = PasswordUtil.generateSalt();

                    String hash = PasswordUtil.hashPassword(
                        account.password(),
                        salt
                    );

                    statement.setString(1, hash);
                    statement.setBytes(2, salt);
                    statement.setLong(3, account.id());

                    berhasil += statement.executeUpdate();
                }
            }

            connection.commit();

            System.out.println(
                "Password lama berhasil dimigrasikan: "
                + berhasil + " akun."
            );

        } catch (Exception e) {

            connection.rollback();

            if (e instanceof SQLException sqlException) {
                throw sqlException;
            }

            throw new SQLException(
                "Migrasi password gagal. Transaksi dibatalkan.",
                e
            );

        } finally {
            connection.setAutoCommit(autoCommitAwal);
        }
    }

    private static boolean tabelAda(
        Connection connection,
        String namaTabel
    ) throws SQLException {

        String sql = """
            SELECT COUNT(*)
            FROM sqlite_master
            WHERE type = 'table'
            AND name = ?
        """;

        try (
            PreparedStatement statement =
                connection.prepareStatement(sql)
        ) {
            statement.setString(1, namaTabel);

            try (ResultSet result = statement.executeQuery()) {
                return result.next() && result.getInt(1) > 0;
            }
        }
    }

    private static void tambahKolomJikaBelumAda(
        Connection connection,
        String namaTabel,
        String namaKolom,
        String sql
    ) throws SQLException {

        boolean ditemukan = false;

        try (
            Statement statement = connection.createStatement();
            ResultSet result = statement.executeQuery(
                "PRAGMA table_info(" + namaTabel + ")"
            )
        ) {
            while (result.next()) {
                if (namaKolom.equalsIgnoreCase(
                    result.getString("name")
                )) {
                    ditemukan = true;
                    break;
                }
            }
        }

        if (!ditemukan) {
            try (Statement statement =
                    connection.createStatement()) {

                statement.execute(sql);

                System.out.println(
                    "Kolom berhasil ditambahkan: " + namaKolom
                );
            }
        } else {
            System.out.println(
                "Kolom sudah tersedia: " + namaKolom
            );
        }
    }
}

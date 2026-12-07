
package agriflow.auth;

import agriflow.model.*;
import agriflow.system.DatabaseConnection;
import agriflow.system.DatabaseInitializer;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Locale;

public class UserRepository {

    public static class Account {

        private final User user;
        private final byte[] salt;
        private final String passwordHash;

        public Account(User user, byte[] salt, String passwordHash) {
            this.user = user;
            this.salt = salt.clone();
            this.passwordHash = passwordHash;
        }

        public User getUser() {
            return user;
        }

        public byte[] getSalt() {
            return salt.clone();
        }

        public String getPasswordHash() {
            return passwordHash;
        }
    }

    public UserRepository() {
        DatabaseInitializer.initialize();
        buatAdminAwal();
    }

    // =========================================
    // ADMIN AWAL
    // =========================================

    private void buatAdminAwal() {

        String adminEmail = System.getenv("AGRIFLOW_ADMIN_EMAIL");
        String adminPassword = System.getenv("AGRIFLOW_ADMIN_PASSWORD");

        if (adminEmail == null || adminEmail.isBlank()) {
            adminEmail = "admin@agriflow.local";
        }

        if (adminPassword == null || adminPassword.isBlank()) {
            adminPassword = "Admin123!";
        }

        if (findByEmail(adminEmail) == null) {
            createUser(
                "Administrator AgriFlow",
                adminEmail,
                adminPassword,
                Role.ADMIN,
                null,
                null,
                null,
                "all"
            );

            System.out.println("Akun Admin awal berhasil dibuat.");
        }
    }

    // =========================================
    // CREATE USER
    // =========================================

    public synchronized Account createUser(
        String nama,
        String email,
        String password,
        Role role,
        String alamat,
        String kontak,
        String namaPerusahaan,
        String hakAkses
    ) {

        if (nama == null || nama.isBlank()) {
            throw new IllegalArgumentException("Nama wajib diisi.");
        }

        if (email == null || email.isBlank()) {
            throw new IllegalArgumentException("Email wajib diisi.");
        }

        if (role == null) {
            throw new IllegalArgumentException("Role wajib dipilih.");
        }

        String normalizedEmail =
            email.trim().toLowerCase(Locale.ROOT);

        String normalizedNama = nama.trim();

        String normalizedAlamat =
            alamat == null ? null : alamat.trim();

        String normalizedKontak =
            kontak == null ? null : kontak.trim();

        // Konsumen boleh mendaftar tanpa alamat dan nomor telepon.
        // Data pengiriman diminta ketika checkout.
        if (role == Role.PETANI ||
            role == Role.DISTRIBUTOR) {

            if (normalizedAlamat == null ||
                normalizedAlamat.isBlank()) {
                throw new IllegalArgumentException(
                    "Alamat wajib diisi."
                );
            }

            if (normalizedKontak == null ||
                normalizedKontak.isBlank()) {
                throw new IllegalArgumentException(
                    "Kontak wajib diisi."
                );
            }
        }

        if (role == Role.DISTRIBUTOR &&
            (namaPerusahaan == null ||
             namaPerusahaan.isBlank())) {
            throw new IllegalArgumentException(
                "Nama perusahaan wajib diisi."
            );
        }

        byte[] salt = PasswordUtil.generateSalt();
        String hash = PasswordUtil.hashPassword(password, salt);

        Connection connection = null;
        boolean autoCommitAwal = true;

        try {
            connection =
                DatabaseConnection.getInstance().getConnection();

            synchronized (connection) {

                autoCommitAwal = connection.getAutoCommit();
                connection.setAutoCommit(false);

                try {

                    // Simpan akun utama.
                    String sqlUser = """
                        INSERT INTO users (
                            nama,
                            email,
                            password,
                            password_salt,
                            role
                        ) VALUES (?, ?, ?, ?, ?)
                    """;

                    try (PreparedStatement statement =
                        connection.prepareStatement(sqlUser)) {

                        statement.setString(1, normalizedNama);
                        statement.setString(2, normalizedEmail);
                        statement.setString(3, hash);
                        statement.setBytes(4, salt);
                        statement.setString(5, roleToDatabase(role));

                        statement.executeUpdate();
                    }

                    // Ambil ID akun yang baru dibuat.
                    long id;

                    try (PreparedStatement statement =
                        connection.prepareStatement(
                            "SELECT last_insert_rowid()"
                        );
                         ResultSet result = statement.executeQuery()) {

                        if (!result.next()) {
                            throw new SQLException(
                                "ID pengguna gagal diperoleh."
                            );
                        }

                        id = result.getLong(1);
                    }

                    // Simpan profil sesuai role.
                    simpanProfil(
                        connection,
                        id,
                        role,
                        normalizedAlamat,
                        normalizedKontak,
                        namaPerusahaan
                    );

                    connection.commit();

                    User user = buatObjekUser(
                        id,
                        normalizedNama,
                        normalizedEmail,
                        hash,
                        salt,
                        role,
                        normalizedAlamat,
                        normalizedKontak,
                        namaPerusahaan,
                        hakAkses
                    );

                    return new Account(user, salt, hash);

                } catch (SQLException | RuntimeException e) {

                    connection.rollback();

                    if (e.getMessage() != null &&
                        e.getMessage().toLowerCase(Locale.ROOT)
                            .contains("unique")) {
                        throw new IllegalArgumentException(
                            "Email sudah terdaftar.", e
                        );
                    }

                    throw e;

                } finally {
                    connection.setAutoCommit(autoCommitAwal);
                }
            }

        } catch (SQLException e) {

            throw new RuntimeException(
                "Gagal menyimpan pengguna: " + e.getMessage(),
                e
            );
        }
    }

    // =========================================
    // SIMPAN PROFIL
    // =========================================

    private void simpanProfil(
        Connection connection,
        long userId,
        Role role,
        String alamat,
        String kontak,
        String namaPerusahaan
    ) throws SQLException {

        String sql;

        switch (role) {

            case PETANI:
                sql = """
                    INSERT INTO petani (user_id, alamat, kontak)
                    VALUES (?, ?, ?)
                """;
                break;

            case DISTRIBUTOR:
                sql = """
                    INSERT INTO distributor (
                        user_id,
                        nama_perusahaan,
                        alamat,
                        kontak
                    ) VALUES (?, ?, ?, ?)
                """;
                break;

            case KONSUMEN:
                sql = """
                    INSERT INTO pembeli (user_id, alamat, kontak)
                    VALUES (?, ?, ?)
                """;
                break;

            case ADMIN:
                return;

            default:
                throw new IllegalArgumentException(
                    "Role pengguna tidak valid."
                );
        }

        try (PreparedStatement statement =
            connection.prepareStatement(sql)) {

            statement.setLong(1, userId);

            if (role == Role.DISTRIBUTOR) {
                statement.setString(2, namaPerusahaan.trim());
                statement.setString(3, alamat);
                statement.setString(4, kontak);
            } else {
                statement.setString(2, alamat);
                statement.setString(3, kontak);
            }

            statement.executeUpdate();
        }
    }

    // =========================================
    // FIND USER BY EMAIL
    // =========================================

    public synchronized Account findByEmail(String email) {

        if (email == null || email.isBlank()) {
            return null;
        }

        String normalizedEmail =
            email.trim().toLowerCase(Locale.ROOT);

        String sql = """
            SELECT
                u.id,
                u.nama,
                u.email,
                u.password,
                u.password_salt,
                u.role,

                p.alamat AS alamat_petani,
                p.kontak AS kontak_petani,

                d.nama_perusahaan,
                d.alamat AS alamat_distributor,
                d.kontak AS kontak_distributor,

                b.alamat AS alamat_pembeli,
                b.kontak AS kontak_pembeli

            FROM users u

            LEFT JOIN petani p
                ON p.user_id = u.id

            LEFT JOIN distributor d
                ON d.user_id = u.id

            LEFT JOIN pembeli b
                ON b.user_id = u.id

            WHERE u.email = ?
        """;

        try {
            Connection connection =
                DatabaseConnection.getInstance().getConnection();

            synchronized (connection) {

                try (PreparedStatement statement =
                    connection.prepareStatement(sql)) {

                    statement.setString(1, normalizedEmail);

                    try (ResultSet result = statement.executeQuery()) {

                        if (!result.next()) {
                            return null;
                        }

                        long id = result.getLong("id");
                        String nama = result.getString("nama");
                        String storedEmail = result.getString("email");
                        String hash = result.getString("password");

                        byte[] salt =
                            result.getBytes("password_salt");

                        if (salt == null) {
                            throw new SQLException(
                                "Salt akun belum tersedia."
                            );
                        }

                        Role role = roleFromDatabase(
                            result.getString("role")
                        );

                        String alamat = null;
                        String kontak = null;
                        String perusahaan = null;

                        switch (role) {

                            case ADMIN:
                                break;

                            case PETANI:
                                alamat = result.getString(
                                    "alamat_petani"
                                );
                                kontak = result.getString(
                                    "kontak_petani"
                                );
                                break;

                            case DISTRIBUTOR:
                                perusahaan = result.getString(
                                    "nama_perusahaan"
                                );
                                alamat = result.getString(
                                    "alamat_distributor"
                                );
                                kontak = result.getString(
                                    "kontak_distributor"
                                );
                                break;

                            case KONSUMEN:
                                alamat = result.getString(
                                    "alamat_pembeli"
                                );
                                kontak = result.getString(
                                    "kontak_pembeli"
                                );
                                break;
                        }

                        User user = buatObjekUser(
                            id,
                            nama,
                            storedEmail,
                            hash,
                            salt,
                            role,
                            alamat,
                            kontak,
                            perusahaan,
                            "all"
                        );

                        return new Account(user, salt, hash);
                    }
                }
            }

        } catch (SQLException | IllegalArgumentException e) {

            throw new RuntimeException(
                "Gagal membaca pengguna: " + e.getMessage(),
                e
            );
        }
    }

    // =========================================
    // ROLE DATABASE
    // =========================================

    private String roleToDatabase(Role role) {

        return switch (role) {
            case ADMIN -> "admin";
            case PETANI -> "petani";
            case DISTRIBUTOR -> "distributor";
            case KONSUMEN -> "pembeli";
        };
    }

    private Role roleFromDatabase(String role) {

        return switch (role.toLowerCase(Locale.ROOT)) {
            case "admin" -> Role.ADMIN;
            case "petani" -> Role.PETANI;
            case "distributor" -> Role.DISTRIBUTOR;
            case "pembeli" -> Role.KONSUMEN;

            default -> throw new IllegalArgumentException(
                "Role database tidak dikenal: " + role
            );
        };
    }

    // =========================================
    // MEMBUAT OBJEK USER
    // =========================================

    private User buatObjekUser(
        long id,
        String nama,
        String email,
        String hash,
        byte[] salt,
        Role role,
        String alamat,
        String kontak,
        String perusahaan,
        String hakAkses
    ) {

        switch (role) {

            case ADMIN:
                return new Admin(
                    id, nama, email, hash, salt,
                    hakAkses == null ? "all" : hakAkses
                );

            case PETANI:
                return new Petani(
                    id, nama, email, hash, salt,
                    alamat, kontak
                );

            case DISTRIBUTOR:
                return new Distributor(
                    id, nama, email, hash, salt,
                    perusahaan, alamat
                );

            case KONSUMEN:
                return new Konsumen(
                    id, nama, email, hash, salt, alamat
                );

            default:
                throw new IllegalArgumentException(
                    "Role pengguna tidak valid."
                );
        }
    }
}

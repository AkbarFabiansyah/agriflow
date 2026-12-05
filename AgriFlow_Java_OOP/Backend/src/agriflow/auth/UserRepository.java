package agriflow.auth;

import agriflow.model.*;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class UserRepository {

    private final Map<String, Account> users =
        new ConcurrentHashMap<>();

    public static class Account {
        private final User user;
        private final byte[] salt;
        private final String passwordHash;

        public Account(User user, byte[] salt, String passwordHash) {
            this.user = user;
            this.salt = salt;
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
        // Akun demo lokal. Ganti sebelum aplikasi dipublikasikan.
        String adminEmail = System.getenv("AGRIFLOW_ADMIN_EMAIL");
        String adminPassword = System.getenv("AGRIFLOW_ADMIN_PASSWORD");

        if (adminEmail == null || adminEmail.isBlank()) {
            adminEmail = "admin@agriflow.local";
        }

        if (adminPassword == null || adminPassword.isBlank()) {
            adminPassword = "Admin123!";
        }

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
    }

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
        String normalizedEmail = email.trim().toLowerCase();

        if (users.containsKey(normalizedEmail)) {
            throw new IllegalArgumentException(
                "Email sudah terdaftar"
            );
        }

        byte[] salt = PasswordUtil.generateSalt();

        String hash = PasswordUtil.hashPassword(password, salt);

        long id = System.currentTimeMillis();

        User user;

        switch (role) {
            case ADMIN:
                user = new Admin(
                    id, nama, normalizedEmail, hash,
                    hakAkses == null ? "all" : hakAkses
                );
                break;

            case PETANI:
                user = new Petani(
                    id, nama, normalizedEmail, hash,
                    alamat, kontak
                );
                break;

            case DISTRIBUTOR:
                user = new Distributor(
                    id, nama, normalizedEmail, hash,
                    namaPerusahaan, alamat
                );
                break;

            case KONSUMEN:
                user = new Konsumen(
                    id, nama, normalizedEmail, hash, alamat
                );
                break;

            default:
                throw new IllegalArgumentException(
                    "Role tidak valid"
                );
        }

        Account account = new Account(user, salt, hash);

        users.put(normalizedEmail, account);

        return account;
    }

    public Account findByEmail(String email) {
        if (email == null) {
            return null;
        }

        return users.get(email.trim().toLowerCase());
    }
}

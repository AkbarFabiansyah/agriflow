
package agriflow.auth;

import agriflow.model.Role;

import java.security.SecureRandom;
import java.util.Base64;
import java.util.concurrent.ConcurrentHashMap;

public class AuthService {

    private static final long SESSION_DURATION =
            12 * 60 * 60 * 1000L; // 12 jam

    private final UserRepository repository;

    private final ConcurrentHashMap<String, Session> sessions =
            new ConcurrentHashMap<>();

    private final SecureRandom secureRandom = new SecureRandom();

    private static class Session {
        private final UserRepository.Account account;
        private final long expiresAt;

        private Session(UserRepository.Account account, long expiresAt) {
            this.account = account;
            this.expiresAt = expiresAt;
        }
    }

    public AuthService(UserRepository repository) {
        if (repository == null) {
            throw new IllegalArgumentException(
                    "UserRepository tidak boleh kosong."
            );
        }

        this.repository = repository;
    }

    // =========================================
    // REGISTER PETANI DAN KONSUMEN
    // =========================================

    public UserRepository.Account registerPublic(
            String nama,
            String email,
            String password,
            Role role,
            String alamat,
            String kontak
    ) {
        if (role != Role.PETANI && role != Role.KONSUMEN) {
            throw new SecurityException(
                    "Pendaftaran hanya tersedia untuk Petani dan Konsumen."
            );
        }

        return repository.createUser(
                nama,
                email,
                password,
                role,
                alamat,
                kontak,
                null,
                null
        );
    }

    // =========================================
    // LOGIN
    // =========================================

    public String login(String email, String password) {

        if (email == null || email.isBlank()
                || password == null || password.isBlank()) {
            return null;
        }

        UserRepository.Account account =
                repository.findByEmail(email);

        if (account == null) {
            return null;
        }

        boolean valid = account.getUser().login(email, password);

        if (!valid) {
            return null;
        }

        String token = generateToken();

        long expiresAt = System.currentTimeMillis()
                + SESSION_DURATION;

        sessions.put(
                token,
                new Session(account, expiresAt)
        );

        return token;
    }

    // =========================================
    // VALIDASI SESSION
    // =========================================

    public UserRepository.Account getAuthenticatedAccount(
            String token
    ) {
        if (token == null || token.isBlank()) {
            return null;
        }

        Session session = sessions.get(token);

        if (session == null) {
            return null;
        }

        if (System.currentTimeMillis() >= session.expiresAt) {
            sessions.remove(token);
            return null;
        }

        return session.account;
    }

    // =========================================
    // MEMBUAT AKUN DISTRIBUTOR
    // KHUSUS ADMIN YANG SUDAH LOGIN
    // =========================================

    public UserRepository.Account createDistributor(
            String adminToken,
            String nama,
            String email,
            String password,
            String namaPerusahaan,
            String alamat,
            String kontak
    ) {

        UserRepository.Account actor =
                getAuthenticatedAccount(adminToken);

        if (actor == null
                || actor.getUser().getPeran() != Role.ADMIN) {
            throw new SecurityException(
                    "Hanya Admin yang sudah login yang boleh membuat akun Distributor."
            );
        }

        if (namaPerusahaan == null || namaPerusahaan.isBlank()) {
            throw new IllegalArgumentException(
                    "Nama perusahaan wajib diisi."
            );
        }

        return repository.createUser(
                nama,
                email,
                password,
                Role.DISTRIBUTOR,
                alamat,
                kontak,
                namaPerusahaan,
                null
        );
    }

    // =========================================
    // LOGOUT
    // =========================================

    public void logout(String token) {
        if (token != null) {
            sessions.remove(token);
        }
    }

    // =========================================
    // MEMBUAT TOKEN ACAK
    // =========================================

    private String generateToken() {
        byte[] bytes = new byte[32];
        secureRandom.nextBytes(bytes);

        return Base64.getUrlEncoder()
                .withoutPadding()
                .encodeToString(bytes);
    }
}

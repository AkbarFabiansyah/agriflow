
package agriflow.auth;

import agriflow.model.Role;
import agriflow.model.User;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.LinkedHashMap;

public class AuthService {

    private final UserRepository repository;
    private final Map<String, UserRepository.Account> sessions =
        new ConcurrentHashMap<>();

    public AuthService() {
        this.repository = new UserRepository();
    }

    public Map<String, Object> registerPetani(
        String nama,
        String email,
        String password,
        String alamat,
        String kontak
    ) {
        validateRegistration(nama, email, password);

        UserRepository.Account account =
            repository.createUser(
                nama, email, password,
                Role.PETANI, alamat, kontak, null, null
            );

        return userResponse(account.getUser());
    }

    public Map<String, Object> registerKonsumen(
        String nama,
        String email,
        String password,
        String alamat
    ) {
        validateRegistration(nama, email, password);

        UserRepository.Account account =
            repository.createUser(
                nama, email, password,
                Role.KONSUMEN, alamat, null, null, null
            );

        return userResponse(account.getUser());
    }

    public Map<String, Object> createDistributor(
        String adminToken,
        String nama,
        String email,
        String password,
        String namaPerusahaan,
        String alamat
    ) {
        UserRepository.Account admin = getSession(adminToken);

        if (admin == null ||
            admin.getUser().getPeran() != Role.ADMIN) {
            throw new SecurityException(
                "Hanya Admin yang dapat membuat akun Distributor"
            );
        }

        validateRegistration(nama, email, password);

        UserRepository.Account account =
            repository.createUser(
                nama, email, password,
                Role.DISTRIBUTOR, alamat, null,
                namaPerusahaan, null
            );

        return userResponse(account.getUser());
    }

    public Map<String, Object> login(
        String email,
        String password
    ) {
        UserRepository.Account account =
            repository.findByEmail(email);

        if (account == null ||
            !PasswordUtil.verifyPassword(
                password,
                account.getSalt(),
                account.getPasswordHash()
            )) {
            throw new SecurityException(
                "Email atau password salah"
            );
        }

        String token = UUID.randomUUID().toString();

        sessions.put(token, account);

        Map<String, Object> response =
            userResponse(account.getUser());

        response.put("token", token);
        response.put("message", "Login berhasil");

        return response;
    }

    public Map<String, Object> me(String token) {
        UserRepository.Account account = getSession(token);

        if (account == null) {
            throw new SecurityException(
                "Sesi tidak valid atau sudah berakhir"
            );
        }

        return userResponse(account.getUser());
    }

    public void logout(String token) {
        if (token != null) {
            sessions.remove(token);
        }
    }

    private UserRepository.Account getSession(String token) {
        if (token == null || token.isBlank()) {
            return null;
        }

        return sessions.get(token);
    }

    private Map<String, Object> userResponse(User user) {
        Map<String, Object> data = new LinkedHashMap<>();

        data.put("id", user.getId());
        data.put("nama", user.getNama());
        data.put("email", user.getEmail());
        data.put("role", user.getPeran().name());

        return data;
    }

    private void validateRegistration(
        String nama,
        String email,
        String password
    ) {
        if (nama == null || nama.isBlank()) {
            throw new IllegalArgumentException(
                "Nama wajib diisi"
            );
        }

        if (email == null ||
            !email.matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$")) {
            throw new IllegalArgumentException(
                "Format email tidak valid"
            );
        }

        if (password == null || password.length() < 8) {
            throw new IllegalArgumentException(
                "Password minimal 8 karakter"
            );
        }
    }
}

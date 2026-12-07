
package agriflow.auth;

import agriflow.model.Role;

public class TestUserRepository {

    public static void main(String[] args) {

        UserRepository repository = new UserRepository();

        String email = "petani.test@agriflow.local";

        // Buat akun hanya jika belum ada.
        if (repository.findByEmail(email) == null) {
            repository.createUser(
                "Petani Pengujian",
                email,
                "Petani123!",
                Role.PETANI,
                "Cirebon",
                "08123456789",
                null,
                null
            );
        }

        // Baca kembali akun dari SQLite.
        UserRepository.Account account =
            repository.findByEmail(email);

        if (account == null) {
            System.out.println("Akun tidak ditemukan.");
            return;
        }

        boolean login = account.getUser().login(
            email,
            "Petani123!"
        );

        System.out.println("Nama: " + account.getUser().getNama());
        System.out.println("Role: " + account.getUser().getPeran());
        System.out.println(
            "Login: " + (login ? "BERHASIL" : "GAGAL")
        );
    }
}

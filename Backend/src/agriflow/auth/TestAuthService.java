
package agriflow.auth;

import agriflow.model.Role;

public class TestAuthService {

    public static void main(String[] args) {

        UserRepository repository = new UserRepository();
        AuthService auth = new AuthService(repository);

        try {

            // =====================================
            // 1. TES LOGIN ADMIN
            // =====================================

            String adminToken = auth.login(
                "admin@agriflow.local",
                "Admin123!"
            );

            System.out.println(
                "Login Admin: " +
                (adminToken != null ? "BERHASIL" : "GAGAL")
            );

            if (adminToken == null) {
                throw new RuntimeException("Admin gagal login.");
            }


            // =====================================
            // 2. TES REGISTRASI DAN LOGIN KONSUMEN
            // =====================================

            String emailKonsumen =
                "konsumen.test@agriflow.local";

            if (repository.findByEmail(emailKonsumen) == null) {

                auth.registerPublic(
                    "Konsumen Pengujian",
                    emailKonsumen,
                    "Konsumen123!",
                    Role.KONSUMEN,
                    "Cirebon",
                    "08123456789"
                );
            }

            String konsumenToken = auth.login(
                emailKonsumen,
                "Konsumen123!"
            );

            System.out.println(
                "Login Konsumen: " +
                (konsumenToken != null ? "BERHASIL" : "GAGAL")
            );

            if (konsumenToken == null) {
                throw new RuntimeException("Konsumen gagal login.");
            }


            // =====================================
            // 3. TES REGISTRASI DAN LOGIN PETANI
            // =====================================

            String emailPetani =
                "petani.test@agriflow.local";

            if (repository.findByEmail(emailPetani) == null) {

                auth.registerPublic(
                    "Petani Pengujian",
                    emailPetani,
                    "Petani123!",
                    Role.PETANI,
                    "Cirebon",
                    "08123456789"
                );
            }

            String petaniToken = auth.login(
                emailPetani,
                "Petani123!"
            );

            System.out.println(
                "Login Petani: " +
                (petaniToken != null ? "BERHASIL" : "GAGAL")
            );

            if (petaniToken == null) {
                throw new RuntimeException("Petani gagal login.");
            }


            // =====================================
            // 4. TES LOGIN DENGAN PASSWORD SALAH
            // =====================================

            String wrongPasswordToken = auth.login(
                emailKonsumen,
                "PasswordSalah123!"
            );

            System.out.println(
                "Penolakan Password Salah: " +
                (wrongPasswordToken == null
                    ? "BERHASIL" : "GAGAL")
            );

            if (wrongPasswordToken != null) {
                throw new RuntimeException(
                    "Sistem menerima password yang salah."
                );
            }


            // =====================================
            // 5. TES PEMBATASAN REGISTRASI ADMIN
            // =====================================

            try {

                auth.registerPublic(
                    "Admin Palsu",
                    "admin.palsu@agriflow.local",
                    "Password123!",
                    Role.ADMIN,
                    null,
                    null
                );

                throw new RuntimeException(
                    "Pengamanan registrasi Admin gagal."
                );

            } catch (SecurityException e) {

                System.out.println(
                    "Pengamanan Admin: BERHASIL"
                );
            }


            // =====================================
            // 6. TES PEMBUATAN DISTRIBUTOR OLEH ADMIN
            // =====================================

            String emailDistributor =
                "distributor.test@agriflow.local";

            if (repository.findByEmail(emailDistributor) == null) {

                auth.createDistributor(
                    adminToken,
                    "Distributor Pengujian",
                    emailDistributor,
                    "Distributor123!",
                    "PT Distributor AgriFlow",
                    "Cirebon",
                    "08123456789"
                );
            }

            System.out.println(
                "Pembuatan Distributor oleh Admin: " +
                (repository.findByEmail(emailDistributor) != null
                    ? "BERHASIL" : "GAGAL")
            );


            // =====================================
            // 7. TES LOGOUT ADMIN
            // =====================================

            auth.logout(adminToken);

            System.out.println(
                "Logout Admin: " +
                (auth.getAuthenticatedAccount(adminToken) == null
                    ? "BERHASIL" : "GAGAL")
            );

            System.out.println(
                "\nSEMUA PENGUJIAN SELESAI."
            );


        } catch (Exception e) {

            System.out.println("\nPENGUJIAN GAGAL:");
            System.out.println(e.getMessage());
            e.printStackTrace();

        }
    }
}


package agriflow.auth;

import agriflow.model.Role;

public class AuthTest {

    public static void main(String[] args) {

        UserRepository repository = new UserRepository();
        AuthService auth = new AuthService(repository);

        try {

            // =====================================
            // LOGIN ADMIN
            // =====================================

            String adminToken = auth.login(
                "admin@agriflow.local",
                "Admin123!"
            );

            if (adminToken == null) {
                throw new RuntimeException("Login Admin gagal.");
            }

            UserRepository.Account admin =
                auth.getAuthenticatedAccount(adminToken);

            System.out.println("LOGIN ADMIN:");
            System.out.println("Nama: " + admin.getUser().getNama());
            System.out.println("Role: " + admin.getUser().getPeran());
            System.out.println("Token: BERHASIL DIBUAT");


            // =====================================
            // REGISTRASI PETANI
            // =====================================

            String emailPetani = "andi@gmail.com";

            UserRepository.Account petani =
                repository.findByEmail(emailPetani);

            if (petani == null) {
                petani = auth.registerPublic(
                    "Andi",
                    emailPetani,
                    "password123",
                    Role.PETANI,
                    "Cirebon",
                    "08123456789"
                );
            }

            System.out.println("\nREGISTRASI PETANI:");
            System.out.println("Nama: " + petani.getUser().getNama());
            System.out.println("Role: " + petani.getUser().getPeran());


            // =====================================
            // LOGIN PETANI
            // =====================================

            String petaniToken = auth.login(
                emailPetani,
                "password123"
            );

            System.out.println("\nLOGIN PETANI:");

            if (petaniToken != null) {
                System.out.println("BERHASIL");
            } else {
                System.out.println("GAGAL");
            }


            // =====================================
            // REGISTRASI KONSUMEN
            // =====================================

            String emailKonsumen = "siti@gmail.com";

            UserRepository.Account konsumen =
                repository.findByEmail(emailKonsumen);

            if (konsumen == null) {
                konsumen = auth.registerPublic(
                    "Siti",
                    emailKonsumen,
                    "password123",
                    Role.KONSUMEN,
                    "Cirebon",
                    null
                );
            }

            System.out.println("\nREGISTRASI KONSUMEN:");
            System.out.println("Nama: " + konsumen.getUser().getNama());
            System.out.println("Role: " + konsumen.getUser().getPeran());


            // =====================================
            // ADMIN MEMBUAT DISTRIBUTOR
            // =====================================

            String emailDistributor = "budi@gmail.com";

            UserRepository.Account distributor =
                repository.findByEmail(emailDistributor);

            if (distributor == null) {
                distributor = auth.createDistributor(
                    adminToken,
                    "Budi",
                    emailDistributor,
                    "password123",
                    "PT Pangan Sejahtera",
                    "Cirebon",
                    "08123456789"
                );
            }

            System.out.println("\nREGISTRASI DISTRIBUTOR:");
            System.out.println("Nama: " + distributor.getUser().getNama());
            System.out.println("Role: " + distributor.getUser().getPeran());


            // =====================================
            // TES PEMBATASAN ROLE
            // =====================================

            try {
                auth.registerPublic(
                    "Distributor Ilegal",
                    "ilegal@gmail.com",
                    "password123",
                    Role.DISTRIBUTOR,
                    "Cirebon",
                    "08111111111"
                );

                throw new RuntimeException(
                    "Pembatasan role tidak bekerja!"
                );

            } catch (SecurityException e) {
                System.out.println("\nPEMBATASAN ROLE: BERHASIL");
                System.out.println(e.getMessage());
            }


            // =====================================
            // TES PETANI TIDAK BISA MEMBUAT DISTRIBUTOR
            // =====================================

            try {
                auth.createDistributor(
                    petaniToken,
                    "Distributor Ilegal",
                    "ilegal2@gmail.com",
                    "password123",
                    "PT Ilegal",
                    "Cirebon",
                    "08111111111"
                );

                throw new RuntimeException(
                    "Petani seharusnya tidak bisa membuat Distributor!"
                );

            } catch (SecurityException e) {
                System.out.println(
                    "\nAKSES DISTRIBUTOR OLEH PETANI: DITOLAK"
                );
            }


            // =====================================
            // LOGOUT ADMIN
            // =====================================

            auth.logout(adminToken);

            System.out.println("\nLOGOUT ADMIN: BERHASIL");

            // Pastikan token sudah tidak berlaku
            if (auth.getAuthenticatedAccount(adminToken) == null) {
                System.out.println("VALIDASI TOKEN SETELAH LOGOUT: BERHASIL");
            } else {
                throw new RuntimeException(
                    "Token Admin masih aktif setelah logout!"
                );
            }

        } catch (Exception e) {

            System.out.println("\nPENGUJIAN GAGAL:");
            System.out.println(e.getMessage());
            e.printStackTrace();

        }
    }
}

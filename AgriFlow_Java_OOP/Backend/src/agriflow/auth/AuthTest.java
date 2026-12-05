
package agriflow.auth;

import java.util.Map;

public class AuthTest {

    public static void main(String[] args) {

        AuthService auth = new AuthService();

        try {
            // Login Admin demo
            Map<String, Object> admin = auth.login(
                "admin@agriflow.local",
                "Admin123!"
            );

            System.out.println("LOGIN ADMIN:");
            System.out.println(admin);

            String adminToken = (String) admin.get("token");

            // Registrasi Petani
            Map<String, Object> petani = auth.registerPetani(
                "Andi",
                "andi@gmail.com",
                "password123",
                "Cirebon",
                "08123456789"
            );

            System.out.println("\nREGISTRASI PETANI:");
            System.out.println(petani);

            // Login Petani
            Map<String, Object> loginPetani = auth.login(
                "andi@gmail.com",
                "password123"
            );

            System.out.println("\nLOGIN PETANI:");
            System.out.println(loginPetani);

            // Registrasi Konsumen
            Map<String, Object> konsumen =
                auth.registerKonsumen(
                    "Siti",
                    "siti@gmail.com",
                    "password123",
                    "Cirebon"
                );

            System.out.println("\nREGISTRASI KONSUMEN:");
            System.out.println(konsumen);

            // Admin membuat Distributor
            Map<String, Object> distributor =
                auth.createDistributor(
                    adminToken,
                    "Budi",
                    "budi@gmail.com",
                    "password123",
                    "PT Pangan Sejahtera",
                    "Cirebon"
                );

            System.out.println("\nREGISTRASI DISTRIBUTOR:");
            System.out.println(distributor);

            // Logout Admin
            auth.logout(adminToken);

            System.out.println("\nADMIN BERHASIL LOGOUT");

        } catch (Exception e) {
            System.out.println("PENGUJIAN GAGAL:");
            System.out.println(e.getMessage());
            e.printStackTrace();
        }
    }
}

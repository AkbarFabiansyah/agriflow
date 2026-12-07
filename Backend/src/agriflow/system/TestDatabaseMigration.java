
package agriflow.system;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.Statement;

public class TestDatabaseMigration {

    public static void main(String[] args) {

        try {
            System.out.println("================================");
            System.out.println("   MIGRASI DATABASE AGRIFLOW");
            System.out.println("================================");

            // Menjalankan migrasi.
            DatabaseInitializer.initialize();

            Connection connection =
                DatabaseConnection.getInstance().getConnection();

            // Memeriksa kolom users.
            try (
                Statement statement = connection.createStatement();
                ResultSet result = statement.executeQuery(
                    "PRAGMA table_info(users)"
                )
            ) {

                System.out.println("\nSTRUKTUR TABEL USERS:");

                boolean saltDitemukan = false;

                while (result.next()) {

                    String namaKolom =
                        result.getString("name");

                    System.out.println(
                        namaKolom + " | " +
                        result.getString("type")
                    );

                    if (namaKolom.equalsIgnoreCase(
                        "password_salt"
                    )) {
                        saltDitemukan = true;
                    }
                }

                System.out.println("--------------------------------");

                System.out.println(
                    "STATUS MIGRASI: " +
                    (saltDitemukan
                        ? "BERHASIL"
                        : "BELUM BERHASIL")
                );
            }

            DatabaseConnection.getInstance().closeConnection();

        } catch (Exception e) {

            System.err.println(
                "MIGRASI GAGAL: " + e.getMessage()
            );

            e.printStackTrace();
        }
    }
}

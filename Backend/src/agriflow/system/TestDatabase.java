
package agriflow.system;

import java.sql.Connection;

public class TestDatabase {

    public static void main(String[] args) {
        try {
            DatabaseInitializer.initialize();

            Connection connection =
                    DatabaseConnection.getInstance().getConnection();

            if (connection != null && !connection.isClosed()) {
                System.out.println("Koneksi SQLite berhasil!");
                System.out.println("Database: AgriFlow");
                System.out.println("Status: CONNECTED");
            }

        } catch (Exception e) {
            System.err.println("Koneksi database gagal!");
            e.printStackTrace();
        } finally {
            DatabaseConnection.getInstance().closeConnection();
        }
    }
}

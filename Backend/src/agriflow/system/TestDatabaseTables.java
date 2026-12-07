
package agriflow.system;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.Statement;

public class TestDatabaseTables {

    public static void main(String[] args) {

        try {
            Connection connection =
                DatabaseConnection.getInstance().getConnection();

            System.out.println("================================");
            System.out.println("     TEST DATABASE AGRIFLOW");
            System.out.println("================================");

            try (Statement statement = connection.createStatement();
                 ResultSet result = statement.executeQuery(
                     "SELECT name FROM sqlite_master "
                     + "WHERE type = 'table' "
                     + "AND name NOT LIKE 'sqlite_%' "
                     + "ORDER BY name"
                 )) {

                int jumlah = 0;

                while (result.next()) {
                    jumlah++;

                    System.out.println(
                        jumlah + ". " + result.getString("name")
                    );
                }

                System.out.println("--------------------------------");
                System.out.println(
                    "Total tabel: " + jumlah
                );

                if (jumlah == 15) {
                    System.out.println(
                        "STATUS: 15 TABEL BERHASIL DIBACA"
                    );
                } else {
                    System.out.println(
                        "STATUS: JUMLAH TABEL BELUM SESUAI"
                    );
                }
            }

            try (Statement statement = connection.createStatement();
                 ResultSet result = statement.executeQuery(
                     "PRAGMA foreign_keys"
                 )) {

                if (result.next()) {
                    System.out.println(
                        "Foreign Key: " +
                        (result.getInt(1) == 1 ? "AKTIF" : "NONAKTIF")
                    );
                }
            }

            DatabaseConnection.getInstance().closeConnection();

        } catch (Exception e) {
            System.err.println(
                "DATABASE ERROR: " + e.getMessage()
            );
            e.printStackTrace();
        }
    }
}

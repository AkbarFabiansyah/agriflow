
package agriflow.repository;

import agriflow.model.Produk;
import agriflow.system.DatabaseConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class ProdukRepository {

    private final DatabaseConnection database =
        DatabaseConnection.getInstance();

    // =========================================
    // MENCARI ID PROFIL PETANI DARI ID USERS
    // =========================================

    public long ambilPetaniId(long userId) {

        String sql = """
            SELECT id
            FROM petani
            WHERE user_id = ?
        """;

        try {
            Connection connection = database.getConnection();

            synchronized (connection) {
                try (PreparedStatement statement =
                    connection.prepareStatement(sql)) {

                    statement.setLong(1, userId);

                    try (ResultSet result =
                        statement.executeQuery()) {

                        if (!result.next()) {
                            throw new IllegalArgumentException(
                                "Profil petani tidak ditemukan."
                            );
                        }

                        return result.getLong("id");
                    }
                }
            }

        } catch (SQLException e) {
            throw new RuntimeException(
                "Gagal mencari profil petani: " + e.getMessage(), e
            );
        }
    }

    // =========================================
    // MENAMBAHKAN PRODUK
    // =========================================

    public Produk tambahProduk(Produk produk) {

        validasiProduk(produk);

        String sql = """
            INSERT INTO produk (
                petani_id,
                nama_produk,
                kategori,
                harga_jual,
                kualitas,
                satuan,
                foto_path
            ) VALUES (?, ?, ?, ?, ?, ?, ?)
        """;

        try {
            Connection connection = database.getConnection();

            synchronized (connection) {

                try (PreparedStatement statement =
                    connection.prepareStatement(sql)) {

                    statement.setLong(1, produk.getPetaniId());
                    statement.setString(2, produk.getNamaProduk());
                    statement.setString(3, produk.getKategori());
                    statement.setBigDecimal(4, produk.getHargaJual());
                    statement.setString(5, produk.getKualitas());
                    statement.setString(6, produk.getSatuan());
                    statement.setString(7, produk.getFotoPath());

                    statement.executeUpdate();

                    long id;

                    try (PreparedStatement idStatement =
                        connection.prepareStatement(
                            "SELECT last_insert_rowid()"
                        );
                         ResultSet result =
                            idStatement.executeQuery()) {

                        if (!result.next()) {
                            throw new SQLException(
                                "ID produk gagal diperoleh."
                            );
                        }

                        id = result.getLong(1);
                    }

                    return new Produk(
                        id,
                        produk.getPetaniId(),
                        produk.getNamaProduk(),
                        produk.getKategori(),
                        produk.getHargaJual(),
                        produk.getKualitas(),
                        produk.getSatuan(),
                        produk.getFotoPath()
                    );
                }
            }

        } catch (SQLException e) {
            throw new RuntimeException(
                "Gagal menambahkan produk: " + e.getMessage(), e
            );
        }
    }

    // =========================================
    // MENGAMBIL SEMUA PRODUK
    // =========================================

    public List<Produk> ambilSemuaProduk() {

        String sql = """
            SELECT *
            FROM produk
            ORDER BY id DESC
        """;

        List<Produk> daftar = new ArrayList<>();

        try {
            Connection connection = database.getConnection();

            synchronized (connection) {
                try (PreparedStatement statement =
                    connection.prepareStatement(sql);
                     ResultSet result = statement.executeQuery()) {

                    while (result.next()) {
                        daftar.add(buatProduk(result));
                    }
                }
            }

            return daftar;

        } catch (SQLException e) {
            throw new RuntimeException(
                "Gagal mengambil produk: " + e.getMessage(), e
            );
        }
    }

    // =========================================
    // MENGAMBIL PRODUK BERDASARKAN ID
    // =========================================

    public Produk ambilProdukById(long id) {

        String sql = """
            SELECT *
            FROM produk
            WHERE id = ?
        """;

        try {
            Connection connection = database.getConnection();

            synchronized (connection) {
                try (PreparedStatement statement =
                    connection.prepareStatement(sql)) {

                    statement.setLong(1, id);

                    try (ResultSet result =
                        statement.executeQuery()) {

                        if (result.next()) {
                            return buatProduk(result);
                        }

                        return null;
                    }
                }
            }

        } catch (SQLException e) {
            throw new RuntimeException(
                "Gagal mencari produk: " + e.getMessage(), e
            );
        }
    }

    // =========================================
    // MENGAMBIL PRODUK MILIK PETANI
    // =========================================

    public List<Produk> ambilProdukByPetani(long petaniId) {

        String sql = """
            SELECT *
            FROM produk
            WHERE petani_id = ?
            ORDER BY id DESC
        """;

        List<Produk> daftar = new ArrayList<>();

        try {
            Connection connection = database.getConnection();

            synchronized (connection) {
                try (PreparedStatement statement =
                    connection.prepareStatement(sql)) {

                    statement.setLong(1, petaniId);

                    try (ResultSet result =
                        statement.executeQuery()) {

                        while (result.next()) {
                            daftar.add(buatProduk(result));
                        }
                    }
                }
            }

            return daftar;

        } catch (SQLException e) {
            throw new RuntimeException(
                "Gagal mengambil produk petani: " + e.getMessage(), e
            );
        }
    }

    // =========================================
    // MENGUBAH PRODUK MILIK PETANI
    // =========================================

    public boolean ubahProduk(
        long produkId,
        long petaniId,
        Produk produk
    ) {

        validasiProduk(produk);

        String sql = """
            UPDATE produk
            SET
                nama_produk = ?,
                kategori = ?,
                harga_jual = ?,
                kualitas = ?,
                satuan = ?,
                foto_path = ?
            WHERE id = ?
              AND petani_id = ?
        """;

        try {
            Connection connection = database.getConnection();

            synchronized (connection) {
                try (PreparedStatement statement =
                    connection.prepareStatement(sql)) {

                    statement.setString(1, produk.getNamaProduk());
                    statement.setString(2, produk.getKategori());
                    statement.setBigDecimal(3, produk.getHargaJual());
                    statement.setString(4, produk.getKualitas());
                    statement.setString(5, produk.getSatuan());
                    statement.setString(6, produk.getFotoPath());
                    statement.setLong(7, produkId);
                    statement.setLong(8, petaniId);

                    return statement.executeUpdate() > 0;
                }
            }

        } catch (SQLException e) {
            throw new RuntimeException(
                "Gagal mengubah produk: " + e.getMessage(), e
            );
        }
    }

    // =========================================
    // MENGHAPUS PRODUK MILIK PETANI
    // =========================================

    public boolean hapusProduk(long produkId, long petaniId) {

        String sql = """
            DELETE FROM produk
            WHERE id = ?
              AND petani_id = ?
        """;

        try {
            Connection connection = database.getConnection();

            synchronized (connection) {
                try (PreparedStatement statement =
                    connection.prepareStatement(sql)) {

                    statement.setLong(1, produkId);
                    statement.setLong(2, petaniId);

                    return statement.executeUpdate() > 0;
                }
            }

        } catch (SQLException e) {
            throw new RuntimeException(
                "Gagal menghapus produk: " + e.getMessage(), e
            );
        }
    }

    // =========================================
    // MEMBUAT OBJEK PRODUK DARI DATABASE
    // =========================================

    private Produk buatProduk(ResultSet result)
            throws SQLException {

        return new Produk(
            result.getLong("id"),
            result.getLong("petani_id"),
            result.getString("nama_produk"),
            result.getString("kategori"),
            result.getBigDecimal("harga_jual"),
            result.getString("kualitas"),
            result.getString("satuan"),
            result.getString("foto_path")
        );
    }

    // =========================================
    // VALIDASI PRODUK
    // =========================================

    private void validasiProduk(Produk produk) {

        if (produk == null) {
            throw new IllegalArgumentException(
                "Produk tidak boleh kosong."
            );
        }

        if (produk.getNamaProduk() == null ||
            produk.getNamaProduk().isBlank()) {
            throw new IllegalArgumentException(
                "Nama produk wajib diisi."
            );
        }

        if (produk.getKategori() == null ||
            produk.getKategori().isBlank()) {
            throw new IllegalArgumentException(
                "Kategori produk wajib diisi."
            );
        }

        if (produk.getHargaJual() == null ||
            produk.getHargaJual().signum() <= 0) {
            throw new IllegalArgumentException(
                "Harga produk harus lebih dari nol."
            );
        }

        if (produk.getPetaniId() <= 0) {
            throw new IllegalArgumentException(
                "ID petani tidak valid."
            );
        }
    }
}

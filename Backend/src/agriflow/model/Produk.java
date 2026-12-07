
package agriflow.model;

import java.math.BigDecimal;

public class Produk {

    private long id;
    private long petaniId;
    private String namaProduk;
    private String kategori;
    private BigDecimal hargaJual;
    private String kualitas;
    private String satuan;
    private String fotoPath;

    // Constructor lama, tetap dipertahankan
    public Produk(
        String namaProduk,
        String kategori,
        BigDecimal hargaJual
    ) {
        this(0, 0, namaProduk, kategori, hargaJual,
             null, null, null);
    }

    // Constructor lengkap untuk data dari SQLite
    public Produk(
        long id,
        long petaniId,
        String namaProduk,
        String kategori,
        BigDecimal hargaJual,
        String kualitas,
        String satuan,
        String fotoPath
    ) {
        this.id = id;
        this.petaniId = petaniId;
        this.namaProduk = namaProduk;
        this.kategori = kategori;
        this.hargaJual = hargaJual;
        this.kualitas = kualitas;
        this.satuan = satuan;
        this.fotoPath = fotoPath;
    }

    public void tambahProduk() {
        System.out.println(
            "Produk ditambahkan: " + namaProduk
        );
    }

    // Update data produk
    public void ubahProduk(
        String nama,
        String kategori,
        BigDecimal harga
    ) {
        this.namaProduk = nama;
        this.kategori = kategori;
        this.hargaJual = harga;
    }

    // Update seluruh informasi produk
    public void ubahProduk(
        String nama,
        String kategori,
        BigDecimal harga,
        String kualitas,
        String satuan,
        String fotoPath
    ) {
        this.namaProduk = nama;
        this.kategori = kategori;
        this.hargaJual = harga;
        this.kualitas = kualitas;
        this.satuan = satuan;
        this.fotoPath = fotoPath;
    }

    public long getId() {
        return id;
    }

    public long getPetaniId() {
        return petaniId;
    }

    public String getNamaProduk() {
        return namaProduk;
    }

    public String getKategori() {
        return kategori;
    }

    public BigDecimal getHargaJual() {
        return hargaJual;
    }

    public String getKualitas() {
        return kualitas;
    }

    public String getSatuan() {
        return satuan;
    }

    public String getFotoPath() {
        return fotoPath;
    }

    @Override
    public String toString() {
        return namaProduk
            + " (" + kategori + ") - Rp" + hargaJual;
    }
}

package agriflow.model;

import java.math.BigDecimal;

public class Produk {
    private String namaProduk;
    private String kategori;
    private BigDecimal hargaJual;
    public Produk(String namaProduk, String kategori, BigDecimal hargaJual) {
        this.namaProduk = namaProduk; this.kategori = kategori; this.hargaJual = hargaJual;
    }
    public void tambahProduk() { System.out.println("Produk ditambahkan: " + namaProduk); }
    public void ubahProduk(String nama, String kategori, BigDecimal harga) {
        this.namaProduk = nama; this.kategori = kategori; this.hargaJual = harga;
    }
    public String getNamaProduk() { return namaProduk; }
    public String getKategori() { return kategori; }
    public BigDecimal getHargaJual() { return hargaJual; }
    @Override public String toString() { return namaProduk + " (" + kategori + ") - Rp" + hargaJual; }
}

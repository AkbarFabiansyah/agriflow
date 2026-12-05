package agriflow.model;

import java.math.BigDecimal;

public class DetailPesanan {
    private Produk produk;
    private BigDecimal hargaSatuan;
    private BigDecimal jumlah;
    private BigDecimal subtotal;
    public DetailPesanan(Produk produk, BigDecimal hargaSatuan, BigDecimal jumlah) {
        this.produk = produk; this.hargaSatuan = hargaSatuan; this.jumlah = jumlah;
        hitungSubtotal();
    }
    public BigDecimal hitungSubtotal() {
        subtotal = hargaSatuan.multiply(jumlah); return subtotal;
    }
    public Produk getProduk() { return produk; }
    public BigDecimal getHargaSatuan() { return hargaSatuan; }
    public BigDecimal getJumlah() { return jumlah; }
    public BigDecimal getSubtotal() { return subtotal; }
}

package agriflow;

import agriflow.ai.*;
import agriflow.model.*;
import agriflow.system.Dashboard;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.LocalDate;
import java.util.List;

public class Main {
    public static void main(String[] args) {
        // Membuat pengguna sesuai pewarisan dari class User
        Petani petani = new Petani(1, "Andi", "andi@email.com", "123", "Cirebon", "081234");
        Konsumen konsumen = new Konsumen(2, "Siti", "siti@email.com", "123", "Cirebon");
        Distributor distributor = new Distributor(3, "Budi", "budi@email.com", "123",
                "PT Pangan Sejahtera", "Cirebon");

        System.out.println("Login petani: " + petani.login("andi@email.com", "123"));

        // Produk, panen, gudang, dan stok
        Produk beras = new Produk("Beras Premium", "Pangan", new BigDecimal("15000"));
        petani.kelolaProduk(beras);
        petani.catatPanen(new Panen(LocalDate.now(), new BigDecimal("100"), "Grade A"));

        Gudang gudang = new Gudang("Gudang Cirebon", "Cirebon");
        gudang.simpanStok(beras, new Stok(new BigDecimal("100"), BigDecimal.ZERO,
                new BigDecimal("10")));
        distributor.tambahGudang(gudang);

        // Konsumen membuat pesanan berisi detail pesanan
        Pesanan pesanan = new Pesanan(LocalDateTime.now(), LocalDateTime.now().plusHours(24));
        pesanan.tambahDetail(new DetailPesanan(beras, beras.getHargaJual(), new BigDecimal("2")));
        konsumen.buatPesanan(pesanan);
        pesanan.buatPesanan();

        // Pembayaran
        Pembayaran pembayaran = new Pembayaran(MetodePembayaran.QRIS, pesanan.getTotalHarga());
        boolean berhasil = pembayaran.prosesPembayaran(pesanan.getTotalHarga());
        if (berhasil) pesanan.ubahStatus(StatusPesanan.DIPROSES);
        System.out.println("Pembayaran: " + pembayaran.getStatusPembayaran());

        // Distribusi
        Distribusi distribusi = new Distribusi(konsumen.getAlamat(), LocalDate.now().plusDays(1), "Dipersiapkan");
        distributor.kelolaDistribusi(distribusi);
        distribusi.buatDistribusi();

        // Polymorphism: satu tipe AIService, implementasi berbeda
        List<AIService> layananAI = List.of(
                new PrediksiPermintaan("demo-key"),
                new RekomendasiDistribusi("demo-key"),
                new AnalisisHarga("demo-key")
        );
        for (AIService layanan : layananAI) {
            System.out.println(layanan.analisis("data penjualan beras"));
        }

        // Dashboard
        Dashboard dashboard = new Dashboard();
        dashboard.tampilkanStok(gudang);
        dashboard.tampilkanPesanan(konsumen.getDaftarPesanan());
        dashboard.tampilkanStatistik(konsumen.getDaftarPesanan());
    }
}

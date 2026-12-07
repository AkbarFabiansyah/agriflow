package agriflow.system;

import agriflow.model.*;
import java.util.List;

public class Dashboard {
    public void tampilkanStok(Gudang gudang) {
        System.out.println("=== STOK GUDANG " + gudang.getNamaGudang() + " ===");
        gudang.lihatStok().forEach((produk, stok) ->
                System.out.println(produk.getNamaProduk() + ": " + stok.getJumlahTersedia()));
    }
    public void tampilkanPesanan(List<Pesanan> pesanan) {
        System.out.println("=== DAFTAR PESANAN ===");
        for (Pesanan p : pesanan)
            System.out.println(p.getTanggalPesanan() + " | " + p.getTotalHarga() + " | " + p.getStatusPesanan());
    }
    public void tampilkanStatistik(List<Pesanan> pesanan) {
        System.out.println("Jumlah pesanan: " + pesanan.size());
    }
}

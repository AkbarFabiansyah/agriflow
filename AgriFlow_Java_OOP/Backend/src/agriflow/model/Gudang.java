package agriflow.model;

import java.util.LinkedHashMap;
import java.util.Map;

public class Gudang {
    private String namaGudang;
    private String lokasi;
    private final Map<Produk, Stok> daftarStok = new LinkedHashMap<>();
    public Gudang(String namaGudang, String lokasi) {
        this.namaGudang = namaGudang; this.lokasi = lokasi;
    }
    public void tambahGudang() { System.out.println("Gudang dibuat: " + namaGudang); }
    public void simpanStok(Produk produk, Stok stok) { daftarStok.put(produk, stok); }
    public Map<Produk, Stok> lihatStok() { return new LinkedHashMap<>(daftarStok); }
    public String getNamaGudang() { return namaGudang; }
    public String getLokasi() { return lokasi; }
}

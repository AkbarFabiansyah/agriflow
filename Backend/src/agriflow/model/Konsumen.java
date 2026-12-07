
package agriflow.model;

import java.util.ArrayList;
import java.util.List;

public class Konsumen extends User {

    private String alamat;
    private final List<Pesanan> daftarPesanan = new ArrayList<>();

    public Konsumen(
        long id, String nama, String email,
        String passwordHash, String alamat
    ) {
        super(id, nama, email, passwordHash, Role.KONSUMEN);
        this.alamat = alamat;
    }

    public Konsumen(
        long id, String nama, String email,
        String passwordHash, byte[] salt, String alamat
    ) {
        super(id, nama, email, passwordHash, salt, Role.KONSUMEN);
        this.alamat = alamat;
    }

    public List<Produk> lihatProduk(List<Produk> produkTersedia) {
        return new ArrayList<>(produkTersedia);
    }

    public void buatPesanan(Pesanan pesanan) {
        daftarPesanan.add(pesanan);
    }

    public List<Pesanan> getDaftarPesanan() {
        return new ArrayList<>(daftarPesanan);
    }

    public String getAlamat() {
        return alamat;
    }
}

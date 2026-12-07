
package agriflow.model;

import java.util.ArrayList;
import java.util.List;

public class Petani extends User {

    private String alamat;
    private String kontak;
    private final List<Produk> produkDihasilkan = new ArrayList<>();

    public Petani(
        long id, String nama, String email,
        String passwordHash, String alamat, String kontak
    ) {
        super(id, nama, email, passwordHash, Role.PETANI);
        this.alamat = alamat;
        this.kontak = kontak;
    }

    public Petani(
        long id, String nama, String email,
        String passwordHash, byte[] salt,
        String alamat, String kontak
    ) {
        super(id, nama, email, passwordHash, salt, Role.PETANI);
        this.alamat = alamat;
        this.kontak = kontak;
    }

    public void catatPanen(Panen panen) {
        System.out.println("Panen dicatat: " + panen.getKualitas());
    }

    public void kelolaProduk(Produk produk) {
        if (!produkDihasilkan.contains(produk)) {
            produkDihasilkan.add(produk);
        }
    }

    public List<Produk> getProdukDihasilkan() {
        return new ArrayList<>(produkDihasilkan);
    }

    public String getAlamat() {
        return alamat;
    }

    public String getKontak() {
        return kontak;
    }
}

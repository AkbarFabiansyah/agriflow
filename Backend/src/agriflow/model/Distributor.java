
package agriflow.model;

import java.util.ArrayList;
import java.util.List;

public class Distributor extends User {

    private String namaPerusahaan;
    private String alamat;
    private final List<Gudang> daftarGudang = new ArrayList<>();

    public Distributor(
        long id, String nama, String email,
        String passwordHash, String namaPerusahaan, String alamat
    ) {
        super(id, nama, email, passwordHash, Role.DISTRIBUTOR);
        this.namaPerusahaan = namaPerusahaan;
        this.alamat = alamat;
    }

    public Distributor(
        long id, String nama, String email,
        String passwordHash, byte[] salt,
        String namaPerusahaan, String alamat
    ) {
        super(id, nama, email, passwordHash, salt, Role.DISTRIBUTOR);
        this.namaPerusahaan = namaPerusahaan;
        this.alamat = alamat;
    }

    public void lihatPesanan() {
        System.out.println("Menampilkan pesanan distributor.");
    }

    public void kelolaDistribusi(Distribusi distribusi) {
        System.out.println(
            "Distribusi dikelola: " + distribusi.getAlamatTujuan()
        );
    }

    public void tambahGudang(Gudang gudang) {
        if (!daftarGudang.contains(gudang)) {
            daftarGudang.add(gudang);
        }
    }

    public List<Gudang> getDaftarGudang() {
        return new ArrayList<>(daftarGudang);
    }

    public String getNamaPerusahaan() {
        return namaPerusahaan;
    }

    public String getAlamat() {
        return alamat;
    }
}

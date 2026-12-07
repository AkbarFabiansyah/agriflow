
package agriflow.model;

public class Admin extends User {

    private String hakAkses;

    public Admin(
        long id, String nama, String email,
        String passwordHash, String hakAkses
    ) {
        super(id, nama, email, passwordHash, Role.ADMIN);
        this.hakAkses = hakAkses;
    }

    public Admin(
        long id, String nama, String email,
        String passwordHash, byte[] salt, String hakAkses
    ) {
        super(id, nama, email, passwordHash, salt, Role.ADMIN);
        this.hakAkses = hakAkses;
    }

    public void kelolaPengguna() {
        System.out.println("Admin mengelola pengguna.");
    }

    public void lihatLaporan() {
        System.out.println("Admin melihat laporan AgriFlow.");
    }

    public String getHakAkses() {
        return hakAkses;
    }
}

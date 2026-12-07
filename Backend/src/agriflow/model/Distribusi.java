package agriflow.model;

import java.time.LocalDate;

public class Distribusi {
    private String alamatTujuan;
    private LocalDate tanggalKirim;
    private String status;
    public Distribusi(String alamatTujuan, LocalDate tanggalKirim, String status) {
        this.alamatTujuan = alamatTujuan; this.tanggalKirim = tanggalKirim; this.status = status;
    }
    public void buatDistribusi() { System.out.println("Distribusi dibuat ke " + alamatTujuan); }
    public void updateStatus(String status) { this.status = status; }
    public String getAlamatTujuan() { return alamatTujuan; }
    public LocalDate getTanggalKirim() { return tanggalKirim; }
    public String getStatus() { return status; }
}

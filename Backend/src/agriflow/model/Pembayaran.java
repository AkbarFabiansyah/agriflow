package agriflow.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class Pembayaran {
    private MetodePembayaran metodePembayaran;
    private BigDecimal jumlahBayar;
    private StatusPembayaran statusPembayaran;
    private LocalDateTime tanggalBayar;

    public Pembayaran(MetodePembayaran metode, BigDecimal jumlahBayar) {
        this.metodePembayaran = metode; this.jumlahBayar = jumlahBayar;
        this.statusPembayaran = StatusPembayaran.PENDING;
    }
    public void pilihMetode(MetodePembayaran metode) { this.metodePembayaran = metode; }
    public boolean prosesPembayaran(BigDecimal totalTagihan) {
        if (jumlahBayar.compareTo(totalTagihan) < 0) {
            statusPembayaran = StatusPembayaran.GAGAL; return false;
        }
        statusPembayaran = StatusPembayaran.LUNAS;
        tanggalBayar = LocalDateTime.now();
        return true;
    }
    public boolean cekLunas() { return statusPembayaran == StatusPembayaran.LUNAS; }
    public boolean cekKadaluwarsa(LocalDateTime batasWaktu) {
        return !cekLunas() && LocalDateTime.now().isAfter(batasWaktu);
    }
    public MetodePembayaran getMetodePembayaran() { return metodePembayaran; }
    public BigDecimal getJumlahBayar() { return jumlahBayar; }
    public StatusPembayaran getStatusPembayaran() { return statusPembayaran; }
    public LocalDateTime getTanggalBayar() { return tanggalBayar; }
}

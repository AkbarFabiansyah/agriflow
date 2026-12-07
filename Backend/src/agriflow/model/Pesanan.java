package agriflow.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class Pesanan {
    private LocalDateTime tanggalPesanan;
    private BigDecimal totalHarga = BigDecimal.ZERO;
    private StatusPesanan statusPesanan = StatusPesanan.MENUNGGU;
    private LocalDateTime batasWaktu;
    private final List<DetailPesanan> detailPesanan = new ArrayList<>();

    public Pesanan(LocalDateTime tanggalPesanan, LocalDateTime batasWaktu) {
        this.tanggalPesanan = tanggalPesanan; this.batasWaktu = batasWaktu;
    }
    public void buatPesanan() { hitungTotal(); }
    public BigDecimal hitungTotal() {
        totalHarga = detailPesanan.stream().map(DetailPesanan::hitungSubtotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        return totalHarga;
    }
    public void tambahDetail(DetailPesanan detail) {
        detailPesanan.add(detail); hitungTotal();
    }
    public void ubahStatus(StatusPesanan status) { this.statusPesanan = status; }
    public List<DetailPesanan> getDetailPesanan() { return new ArrayList<>(detailPesanan); }
    public LocalDateTime getTanggalPesanan() { return tanggalPesanan; }
    public BigDecimal getTotalHarga() { return totalHarga; }
    public StatusPesanan getStatusPesanan() { return statusPesanan; }
    public LocalDateTime getBatasWaktu() { return batasWaktu; }
}

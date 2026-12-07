package agriflow.model;

import java.math.BigDecimal;
import java.time.LocalDate;

public class Panen {
    private LocalDate tanggalPanen;
    private BigDecimal jumlah;
    private String kualitas;
    public Panen(LocalDate tanggalPanen, BigDecimal jumlah, String kualitas) {
        this.tanggalPanen = tanggalPanen; this.jumlah = jumlah; this.kualitas = kualitas;
    }
    public void catatPanen() { System.out.println("Data panen tersimpan."); }
    public LocalDate getTanggalPanen() { return tanggalPanen; }
    public BigDecimal getJumlah() { return jumlah; }
    public String getKualitas() { return kualitas; }
}

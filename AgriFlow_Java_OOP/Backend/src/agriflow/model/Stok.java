package agriflow.model;

import java.math.BigDecimal;

public class Stok {
    private BigDecimal jumlahFisik;
    private BigDecimal jumlahDipesan;
    private BigDecimal stokMinimum;
    public Stok(BigDecimal jumlahFisik, BigDecimal jumlahDipesan, BigDecimal stokMinimum) {
        this.jumlahFisik = jumlahFisik; this.jumlahDipesan = jumlahDipesan;
        this.stokMinimum = stokMinimum;
    }
    public BigDecimal getJumlahTersedia() { return jumlahFisik.subtract(jumlahDipesan); }
    public void updateStok(BigDecimal jumlah, boolean tambah) {
        jumlahFisik = tambah ? jumlahFisik.add(jumlah) : jumlahFisik.subtract(jumlah);
        if (jumlahFisik.signum() < 0) throw new IllegalArgumentException("Stok tidak boleh negatif.");
    }
    public boolean isDiBawahMinimum() { return getJumlahTersedia().compareTo(stokMinimum) < 0; }
    public BigDecimal getJumlahFisik() { return jumlahFisik; }
    public BigDecimal getJumlahDipesan() { return jumlahDipesan; }
    public BigDecimal getStokMinimum() { return stokMinimum; }
}

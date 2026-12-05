package agriflow.ai;

import java.math.BigDecimal;

public class PrediksiPermintaan extends AIService {
    public PrediksiPermintaan(String apiKey) { super(apiKey); }
    @Override public String analisis(String data) {
        return "Hasil prediksi permintaan berdasarkan data: " + data;
    }
    public BigDecimal prediksi(String produk) {
        return new BigDecimal("100"); // nilai contoh untuk simulasi
    }
}

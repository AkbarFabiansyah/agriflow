package agriflow.ai;

import java.math.BigDecimal;

public class AnalisisHarga extends AIService {
    public AnalisisHarga(String apiKey) { super(apiKey); }
    @Override public String analisis(String data) {
        return "Analisis harga berdasarkan data: " + data;
    }
    public String analisisTren(String produk) { return "Tren harga " + produk + " stabil (simulasi)."; }
}

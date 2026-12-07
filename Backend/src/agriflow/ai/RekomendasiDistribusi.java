package agriflow.ai;

public class RekomendasiDistribusi extends AIService {
    public RekomendasiDistribusi(String apiKey) { super(apiKey); }
    @Override public String analisis(String data) {
        return "Rekomendasi distribusi berdasarkan data: " + data;
    }
    public String rekomendasi(String pesanan) { return "Rute distribusi terbaik untuk " + pesanan; }
}

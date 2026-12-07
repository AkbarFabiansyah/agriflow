package agriflow.ai;

public class AnalisisHarga extends AIService {

    public AnalisisHarga(String apiKey) {
        super(apiKey);
    }

    @Override
    public String analisis(String data) {
        return analisisDenganGemini(
                "Analisis data harga hasil pertanian berikut. "
                + "Jelaskan faktor yang perlu dipertimbangkan dan keterbatasan datanya:\n"
                + data
        );
    }

    public String analisisTren(String produk) {
        return analisisDenganGemini(
                "Bantu analisis tren harga untuk produk pertanian "
                + produk
                + ". Jangan mengarang harga terkini; jelaskan data yang dibutuhkan."
        );
    }
}

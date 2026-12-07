package agriflow.ai;

public class RekomendasiDistribusi extends AIService {

    public RekomendasiDistribusi(String apiKey) {
        super(apiKey);
    }

    @Override
    public String analisis(String data) {
        return analisisDenganGemini(
                "Berikan analisis distribusi hasil pertanian berdasarkan data berikut. "
                + "Perhatikan kesegaran produk, kapasitas, jarak, dan keterbatasan data:\n"
                + data
        );
    }

    public String rekomendasi(String pesanan) {
        return analisisDenganGemini(
                "Berikan rekomendasi perencanaan distribusi untuk pesanan berikut. "
                + "Jangan mengklaim rute tercepat tanpa data peta atau lalu lintas:\n"
                + pesanan
        );
    }
}

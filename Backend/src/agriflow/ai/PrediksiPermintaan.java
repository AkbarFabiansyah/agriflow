package agriflow.ai;

import java.math.BigDecimal;

public class PrediksiPermintaan extends AIService {

    public PrediksiPermintaan(String apiKey) {
        super(apiKey);
    }

    @Override
    public String analisis(String data) {
        return analisisDenganGemini(
                "Analisis data permintaan produk pertanian berikut. "
                + "Jelaskan pola, faktor, dan data tambahan yang dibutuhkan "
                + "sebelum membuat prediksi:\n" + data
        );
    }

    /**
     * Nilai numerik contoh lama dipertahankan untuk kompatibilitas kode.
     * Gunakan analisis(String) untuk analisis berbasis Gemini.
     */
    public BigDecimal prediksi(String produk) {
        return new BigDecimal("100");
    }
}

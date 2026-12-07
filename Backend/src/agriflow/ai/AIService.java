package agriflow.ai;

public abstract class AIService {
    private final String apiKey;

    public AIService(String apiKey) {
        this.apiKey = apiKey;
    }

    public abstract String analisis(String data);

    public String getApiKey() {
        return apiKey;
    }

    protected String analisisDenganGemini(String prompt) {
        try {
            return GeminiService.generate(prompt, apiKey);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException(
                    "Permintaan AI dihentikan. Silakan coba lagi.", e
            );
        } catch (Exception e) {
            throw new IllegalStateException(
                    "Analisis Gemini gagal: " + e.getMessage(), e
            );
        }
    }
}

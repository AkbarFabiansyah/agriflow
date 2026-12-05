package agriflow.ai;

public abstract class AIService {
    private String apiKey;
    public AIService(String apiKey) { this.apiKey = apiKey; }
    public abstract String analisis(String data);
    public String getApiKey() { return apiKey; }
}

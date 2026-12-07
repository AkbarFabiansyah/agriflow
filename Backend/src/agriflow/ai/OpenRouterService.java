
package agriflow.ai;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class OpenRouterService {

    private static final String API_URL =
        "https://openrouter.ai/api/v1/chat/completions";

    private final HttpClient client;

    public OpenRouterService() {
        this.client = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(20))
            .build();
    }

    public String chat(String message) throws Exception {

        String apiKey = System.getenv("OPENROUTER_API_KEY");

        if (apiKey == null || apiKey.isBlank()) {
            throw new IllegalStateException(
                "OPENROUTER_API_KEY belum diatur."
            );
        }

        if (message == null || message.isBlank()) {
            throw new IllegalArgumentException(
                "Pesan tidak boleh kosong."
            );
        }

        String safeMessage = message
            .replace("\\", "\\\\")
            .replace("\"", "\\\"")
            .replace("\n", "\\n")
            .replace("\r", "\\r")
            .replace("\t", "\\t");

        String model = System.getenv("OPENROUTER_MODEL");

        if (model == null || model.isBlank()) {
            model = "openrouter/free";
        }

        String body = """
            {
              "model": "%s",
              "messages": [
                {
                  "role": "system",
                  "content": "Kamu adalah AgriFlow AI, asisten pertanian yang ramah dan membantu pengguna memahami pertanian, produk, dan marketplace AgriFlow. Jawab dalam Bahasa Indonesia."
                },
                {
                  "role": "user",
                  "content": "%s"
                }
              ]
            }
            """.formatted(model, safeMessage);

        HttpRequest request = HttpRequest.newBuilder()
            .uri(URI.create(API_URL))
            .timeout(Duration.ofSeconds(60))
            .header("Authorization", "Bearer " + apiKey)
            .header("Content-Type", "application/json")
            .POST(HttpRequest.BodyPublishers.ofString(body))
            .build();

        HttpResponse<String> response = client.send(
            request,
            HttpResponse.BodyHandlers.ofString()
        );

        if (response.statusCode() < 200 ||
            response.statusCode() >= 300) {
            throw new RuntimeException(
                "OpenRouter error HTTP " + response.statusCode()
            );
        }

        Matcher matcher = Pattern.compile(
            "\"content\"\\s*:\\s*\"((?:\\\\.|[^\"\\\\])*)\""
        ).matcher(response.body());

        if (!matcher.find()) {
            throw new RuntimeException(
                "Jawaban AI tidak ditemukan."
            );
        }

        return matcher.group(1)
            .replace("\\n", "\n")
            .replace("\\r", "\r")
            .replace("\\\"", "\"")
            .replace("\\\\", "\\");
    }
}

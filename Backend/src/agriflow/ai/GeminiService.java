package agriflow.ai;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Integrasi Gemini API untuk asisten pertanian AgriFlow.
 * API key hanya dibaca dari environment backend, tidak pernah dari frontend.
 */
public final class GeminiService {

    private static final HttpClient HTTP = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(15))
            .build();

    private static final String SYSTEM_PROMPT = """
        Kamu adalah Asisten AI AgriFlow, asisten berbahasa Indonesia untuk
        membantu pengelolaan pertanian, budidaya, hasil panen, kualitas produk,
        stok, harga, pemasaran, dan distribusi.
        Jawab dengan bahasa yang jelas, praktis, sopan, dan terstruktur.
        Gunakan poin-poin jika membantu. Jangan mengarang data pasar, cuaca,
        harga terkini, atau informasi yang tidak diberikan pengguna.
        Jika pertanyaan membutuhkan data aktual yang tidak tersedia, jelaskan
        keterbatasan tersebut dan minta data yang relevan.
        Untuk keputusan penting terkait tanaman atau penggunaan bahan pertanian,
        sarankan pengguna memverifikasi dengan penyuluh atau ahli setempat.
        """;

    private GeminiService() {}

    public static boolean isConfigured() {
        String key = System.getenv("GEMINI_API_KEY");
        return key != null && !key.isBlank();
    }

    public static String generate(String prompt)
            throws IOException, InterruptedException {
        return generate(prompt, System.getenv("GEMINI_API_KEY"));
    }

    public static String generate(String prompt, String suppliedApiKey)
            throws IOException, InterruptedException {

        String apiKey = suppliedApiKey;
        if (apiKey == null || apiKey.isBlank()) {
            apiKey = System.getenv("GEMINI_API_KEY");
        }
        if (apiKey == null || apiKey.isBlank()) {
            throw new IllegalStateException(
                    "Environment variable GEMINI_API_KEY belum diatur."
            );
        }

        String model = System.getenv().getOrDefault(
                "GEMINI_MODEL", "gemini-3.8-flash"
        ).trim();

        if (!model.matches("[A-Za-z0-9._-]+")) {
            throw new IllegalStateException(
                    "Nama model Gemini tidak valid."
            );
        }

        String requestBody = "{"
                + "\"systemInstruction\":{\"parts\":[{\"text\":\""
                + jsonEscape(SYSTEM_PROMPT) + "\"}]},"
                + "\"contents\":[{\"role\":\"user\",\"parts\":[{\"text\":\""
                + jsonEscape(prompt) + "\"}]}],"
                + "\"generationConfig\":{\"temperature\":0.6,"
                + "\"maxOutputTokens\":1200}"
                + "}";

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(
                        "https://generativelanguage.googleapis.com/v1beta/models/"
                        + model + ":generateContent"
                ))
                .timeout(Duration.ofSeconds(70))
                .header("Content-Type", "application/json")
                .header("x-goog-api-key", apiKey)
                .POST(HttpRequest.BodyPublishers.ofString(requestBody))
                .build();

        HttpResponse<String> response = HTTP.send(
                request,
                HttpResponse.BodyHandlers.ofString()
        );

        String body = response.body() == null ? "" : response.body();

        if (response.statusCode() < 200 || response.statusCode() >= 300) {
            String message = extractJsonString(body, "message");
            if (message.isBlank()) {
                message = "Tidak ada detail dari layanan Gemini.";
            }
            throw new IOException(
                    "Gemini API HTTP " + response.statusCode() + ": " + message
            );
        }

        String answer = extractCandidateText(body);
        if (answer.isBlank()) {
            throw new IOException(
                    "Gemini tidak mengembalikan teks. Periksa respons atau filter keamanan model."
            );
        }

        return answer.trim();
    }

    private static String extractCandidateText(String json) {
        Pattern pattern = Pattern.compile(
                "\"candidates\"\\s*:\\s*\\[\\s*\\{.*?"
                + "\"parts\"\\s*:\\s*\\[\\s*\\{.*?"
                + "\"text\"\\s*:\\s*\"((?:\\\\.|[^\"\\\\])*)\"",
                Pattern.DOTALL
        );
        Matcher matcher = pattern.matcher(json);
        return matcher.find() ? decodeJsonString(matcher.group(1)) : "";
    }

    private static String extractJsonString(String json, String key) {
        String patternText = "\"" + Pattern.quote(key)
                + "\"\\s*:\\s*\"((?:\\\\.|[^\"\\\\])*)\"";
        Matcher matcher = Pattern.compile(patternText, Pattern.DOTALL)
                .matcher(json);
        return matcher.find() ? decodeJsonString(matcher.group(1)) : "";
    }

    private static String decodeJsonString(String value) {
        StringBuilder result = new StringBuilder();
        for (int i = 0; i < value.length(); i++) {
            char ch = value.charAt(i);
            if (ch != '\\' || i + 1 >= value.length()) {
                result.append(ch);
                continue;
            }

            char escaped = value.charAt(++i);
            switch (escaped) {
                case '"' -> result.append('"');
                case '\\' -> result.append('\\');
                case '/' -> result.append('/');
                case 'b' -> result.append('\b');
                case 'f' -> result.append('\f');
                case 'n' -> result.append('\n');
                case 'r' -> result.append('\r');
                case 't' -> result.append('\t');
                case 'u' -> {
                    if (i + 4 < value.length()) {
                        String hex = value.substring(i + 1, i + 5);
                        try {
                            result.append((char) Integer.parseInt(hex, 16));
                            i += 4;
                        } catch (NumberFormatException ex) {
                            result.append("\\u").append(hex);
                            i += 4;
                        }
                    }
                }
                default -> result.append(escaped);
            }
        }
        return result.toString();
    }

    private static String jsonEscape(String value) {
        return value
                .replace("\\", "\\\\")
                .replace("\"", "\\\"")
                .replace("\b", "\\b")
                .replace("\f", "\\f")
                .replace("\n", "\\n")
                .replace("\r", "\\r")
                .replace("\t", "\\t");
    }
}

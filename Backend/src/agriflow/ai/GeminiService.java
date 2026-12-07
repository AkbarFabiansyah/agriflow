
package agriflow.ai;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class GeminiService {

    private static final String API_URL =
            "https://generativelanguage.googleapis.com/v1beta/models/";

    private final HttpClient client;

    public GeminiService() {
        client = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(20))
                .build();
    }

    public String chat(String pesan) throws Exception {

        String apiKey = System.getenv("GEMINI_API_KEY");

        if (apiKey == null || apiKey.isBlank()) {
            throw new IllegalStateException(
                    "GEMINI_API_KEY belum diatur."
            );
        }

        if (pesan == null || pesan.isBlank()) {
            throw new IllegalArgumentException(
                    "Pesan tidak boleh kosong."
            );
        }

        if (pesan.length() > 4000) {
            throw new IllegalArgumentException(
                    "Pesan maksimal 4000 karakter."
            );
        }

        String model = System.getenv("GEMINI_MODEL");

        if (model == null || model.isBlank()) {
            model = "gemini-3.8-flash";
        }

        if (!model.matches("[a-zA-Z0-9._-]+")) {
            throw new IllegalArgumentException(
                    "Nama model Gemini tidak valid."
            );
        }

        String safeMessage = escapeJson(pesan);

        String body = """
                {
                  "system_instruction": {
                    "parts": [{
                      "text": "Kamu adalah AgriFlow AI, asisten pertanian yang ramah dan informatif. Bantu pengguna memahami pertanian, budidaya tanaman, produk pertanian, dan penggunaan marketplace AgriFlow. Jawab menggunakan Bahasa Indonesia yang mudah dipahami."
                    }]
                  },
                  "contents": [{
                    "role": "user",
                    "parts": [{
                      "text": "%s"
                    }]
                  }],
                  "generationConfig": {
                    "temperature": 0.7,
                    "maxOutputTokens": 1024
                  }
                }
                """.formatted(safeMessage);

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(
                        API_URL + model + ":generateContent"
                ))
                .timeout(Duration.ofSeconds(120))
                .header("x-goog-api-key", apiKey)
                .header(
                        "Content-Type",
                        "application/json; charset=UTF-8"
                )
                .POST(HttpRequest.BodyPublishers.ofString(
                        body,
                        StandardCharsets.UTF_8
                ))
                .build();

        HttpResponse<String> response = client.send(
                request,
                HttpResponse.BodyHandlers.ofString(
                        StandardCharsets.UTF_8
                )
        );

        if (response.statusCode() < 200
                || response.statusCode() >= 300) {

            throw new RuntimeException(
                    "Gemini API gagal. HTTP "
                    + response.statusCode()
                    + ". Periksa API Key, model, atau kuota."
            );
        }

        return ambilJawaban(response.body());
    }

    private static String escapeJson(String value) {

        StringBuilder result = new StringBuilder();

        for (char c : value.toCharArray()) {

            switch (c) {
                case '"':
                    result.append("\\\"");
                    break;

                case '\\':
                    result.append("\\\\");
                    break;

                case '\b':
                    result.append("\\b");
                    break;

                case '\f':
                    result.append("\\f");
                    break;

                case '\n':
                    result.append("\\n");
                    break;

                case '\r':
                    result.append("\\r");
                    break;

                case '\t':
                    result.append("\\t");
                    break;

                default:
                    if (c < 0x20) {
                        result.append(String.format(
                                "\\u%04x", (int) c
                        ));
                    } else {
                        result.append(c);
                    }
            }
        }

        return result.toString();
    }

    private static String ambilJawaban(String json) {

        Pattern pattern = Pattern.compile(
                "\"text\"\\s*:\\s*\"((?:\\\\.|[^\"\\\\])*)\""
        );

        Matcher matcher = pattern.matcher(json);

        if (!matcher.find()) {
            throw new RuntimeException(
                    "Jawaban Gemini tidak ditemukan."
            );
        }

        return decodeJsonString(matcher.group(1));
    }

    private static String decodeJsonString(String value) {

        StringBuilder result = new StringBuilder();

        for (int i = 0; i < value.length(); i++) {

            char c = value.charAt(i);

            if (c != '\\') {
                result.append(c);
                continue;
            }

            if (++i >= value.length()) {
                throw new IllegalArgumentException(
                        "Format respons JSON tidak valid."
                );
            }

            char escaped = value.charAt(i);

            switch (escaped) {
                case '"':
                    result.append('"');
                    break;
                case '\\':
                    result.append('\\');
                    break;
                case '/':
                    result.append('/');
                    break;
                case 'b':
                    result.append('\b');
                    break;
                case 'f':
                    result.append('\f');
                    break;
                case 'n':
                    result.append('\n');
                    break;
                case 'r':
                    result.append('\r');
                    break;
                case 't':
                    result.append('\t');
                    break;
                case 'u':
                    if (i + 4 >= value.length()) {
                        throw new IllegalArgumentException(
                                "Unicode JSON tidak valid."
                        );
                    }

                    String hex = value.substring(i + 1, i + 5);
                    result.append((char) Integer.parseInt(hex, 16));
                    i += 4;
                    break;
                default:
                    throw new IllegalArgumentException(
                            "Escape JSON tidak dikenal."
                    );
            }
        }

        return result.toString();
    }
}

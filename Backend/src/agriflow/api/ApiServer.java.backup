package agriflow.api;

import agriflow.model.Produk;

import com.sun.net.httpserver.Headers;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.math.BigDecimal;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class ApiServer {

    private static final List<ItemProduk> daftarProduk = new ArrayList<>();
    private static int nextId = 5;

    private static class ItemProduk {
        int id;
        Produk produk;
        String kualitas;
        String satuan;

        ItemProduk(int id, Produk produk, String kualitas, String satuan) {
            this.id = id;
            this.produk = produk;
            this.kualitas = kualitas;
            this.satuan = satuan;
        }
    }

    public static void main(String[] args) throws IOException {

        // Data awal
        daftarProduk.add(new ItemProduk(
                1,
                new Produk("Beras Premium", "Pangan", new BigDecimal("14500")),
                "Grade A",
                "kg"
        ));

        daftarProduk.add(new ItemProduk(
                2,
                new Produk("Cabai Merah", "Sayuran", new BigDecimal("32000")),
                "Grade A",
                "kg"
        ));

        daftarProduk.add(new ItemProduk(
                3,
                new Produk("Tomat Segar", "Sayuran", new BigDecimal("12000")),
                "Grade B",
                "kg"
        ));

        daftarProduk.add(new ItemProduk(
                4,
                new Produk("Jagung Manis", "Pangan", new BigDecimal("9500")),
                "Grade A",
                "kg"
        ));

        HttpServer server = HttpServer.create(
                new InetSocketAddress("127.0.0.1", 8090),
                0
        );

        server.createContext("/api/health", exchange -> {
            addCors(exchange);

            if (handleOptions(exchange)) return;

            sendJson(exchange, 200,
                    "{\"status\":\"ok\",\"message\":\"AgriFlow API aktif\"}"
            );
        });

        server.createContext("/api/produk", exchange -> {
            addCors(exchange);

            if (handleOptions(exchange)) return;

            String method = exchange.getRequestMethod();

            try {
                switch (method) {
                    case "GET":
                        getProduk(exchange);
                        break;

                    case "POST":
                        tambahProduk(exchange);
                        break;

                    case "PUT":
                        ubahProduk(exchange);
                        break;

                    case "DELETE":
                        hapusProduk(exchange);
                        break;

                    default:
                        sendJson(exchange, 405,
                                "{\"error\":\"Method tidak didukung\"}"
                        );
                }
            } catch (Exception e) {
                sendJson(exchange, 400,
                        "{\"error\":\"" + escape(e.getMessage()) + "\"}"
                );
            }
        });

        server.setExecutor(null);
        server.start();

        System.out.println("==================================");
        System.out.println("       AGRIFLOW JAVA API");
        System.out.println("==================================");
        System.out.println("Server : http://127.0.0.1:8090");
        System.out.println("Health : http://127.0.0.1:8090/api/health");
        System.out.println("Produk : http://127.0.0.1:8090/api/produk");
        System.out.println("==================================");
    }

    // GET: Menampilkan seluruh produk
    private static void getProduk(HttpExchange exchange) throws IOException {
        StringBuilder json = new StringBuilder("[");

        for (int i = 0; i < daftarProduk.size(); i++) {
            ItemProduk item = daftarProduk.get(i);

            if (i > 0) {
                json.append(",");
            }

            json.append("{")
                    .append("\"id\":").append(item.id).append(",")
                    .append("\"namaProduk\":\"")
                    .append(escape(item.produk.getNamaProduk())).append("\",")
                    .append("\"kategori\":\"")
                    .append(escape(item.produk.getKategori())).append("\",")
                    .append("\"harga\":")
                    .append(item.produk.getHargaJual().toPlainString()).append(",")
                    .append("\"kualitas\":\"")
                    .append(escape(item.kualitas)).append("\",")
                    .append("\"satuan\":\"")
                    .append(escape(item.satuan)).append("\"")
                    .append("}");
        }

        json.append("]");

        sendJson(exchange, 200, json.toString());
    }

    // POST: Menambahkan produk
    private static void tambahProduk(HttpExchange exchange) throws IOException {
        String body = bacaRequest(exchange);

        String nama = ambilString(body, "namaProduk");
        String kategori = ambilString(body, "kategori");
        String kualitas = ambilString(body, "kualitas");
        String satuan = ambilString(body, "satuan");
        BigDecimal harga = new BigDecimal(ambilAngka(body, "harga"));

        if (nama.isBlank() || kategori.isBlank()) {
            throw new IllegalArgumentException("Nama dan kategori wajib diisi");
        }

        ItemProduk item = new ItemProduk(
                nextId++,
                new Produk(nama, kategori, harga),
                kualitas,
                satuan
        );

        daftarProduk.add(item);

        sendJson(exchange, 201,
                "{\"message\":\"Produk berhasil ditambahkan\",\"id\":"
                        + item.id + "}"
        );
    }

    // PUT: Mengubah produk
    private static void ubahProduk(HttpExchange exchange) throws IOException {
        int id = ambilId(exchange);

        ItemProduk item = cariProduk(id);

        if (item == null) {
            sendJson(exchange, 404,
                    "{\"error\":\"Produk tidak ditemukan\"}"
            );
            return;
        }

        String body = bacaRequest(exchange);

        String nama = ambilString(body, "namaProduk");
        String kategori = ambilString(body, "kategori");
        String kualitas = ambilString(body, "kualitas");
        String satuan = ambilString(body, "satuan");
        BigDecimal harga = new BigDecimal(ambilAngka(body, "harga"));

        item.produk.ubahProduk(nama, kategori, harga);
        item.kualitas = kualitas;
        item.satuan = satuan;

        sendJson(exchange, 200,
                "{\"message\":\"Produk berhasil diubah\"}"
        );
    }

    // DELETE: Menghapus produk
    private static void hapusProduk(HttpExchange exchange) throws IOException {
        int id = ambilId(exchange);

        ItemProduk item = cariProduk(id);

        if (item == null) {
            sendJson(exchange, 404,
                    "{\"error\":\"Produk tidak ditemukan\"}"
            );
            return;
        }

        daftarProduk.remove(item);

        sendJson(exchange, 200,
                "{\"message\":\"Produk berhasil dihapus\"}"
        );
    }

    private static ItemProduk cariProduk(int id) {
        for (ItemProduk item : daftarProduk) {
            if (item.id == id) {
                return item;
            }
        }

        return null;
    }

    private static int ambilId(HttpExchange exchange) {
        String path = exchange.getRequestURI().getPath();
        String[] bagian = path.split("/");

        if (bagian.length < 4) {
            throw new IllegalArgumentException("ID produk tidak ditemukan");
        }

        return Integer.parseInt(bagian[3]);
    }

    private static String bacaRequest(HttpExchange exchange) throws IOException {
        return new String(
                exchange.getRequestBody().readAllBytes(),
                StandardCharsets.UTF_8
        );
    }

    private static String ambilString(String json, String key) {
        Pattern pattern = Pattern.compile(
                "\"" + Pattern.quote(key) + "\"\\s*:\\s*\"((?:\\\\.|[^\"\\\\])*)\""
        );

        Matcher matcher = pattern.matcher(json);

        if (!matcher.find()) {
            return "";
        }

        return matcher.group(1)
                .replace("\\\"", "\"")
                .replace("\\\\", "\\")
                .replace("\\n", "\n");
    }

    private static String ambilAngka(String json, String key) {
        Pattern pattern = Pattern.compile(
                "\"" + Pattern.quote(key) + "\"\\s*:\\s*(-?\\d+(?:\\.\\d+)?)"
        );

        Matcher matcher = pattern.matcher(json);

        if (!matcher.find()) {
            throw new IllegalArgumentException("Field angka tidak ditemukan: " + key);
        }

        return matcher.group(1);
    }

    private static String escape(String value) {
        if (value == null) return "";

        return value
                .replace("\\", "\\\\")
                .replace("\"", "\\\"")
                .replace("\n", "\\n")
                .replace("\r", "\\r");
    }

    private static void addCors(HttpExchange exchange) {
        Headers headers = exchange.getResponseHeaders();

        headers.set("Access-Control-Allow-Origin", "*");
        headers.set(
                "Access-Control-Allow-Methods",
                "GET, POST, PUT, DELETE, OPTIONS"
        );
        headers.set("Access-Control-Allow-Headers", "Content-Type");
        headers.set("Content-Type", "application/json; charset=UTF-8");
    }

    private static boolean handleOptions(HttpExchange exchange) throws IOException {
        if ("OPTIONS".equalsIgnoreCase(exchange.getRequestMethod())) {
            exchange.sendResponseHeaders(204, -1);
            exchange.close();
            return true;
        }

        return false;
    }

    private static void sendJson(
            HttpExchange exchange,
            int status,
            String body
    ) throws IOException {

        byte[] bytes = body.getBytes(StandardCharsets.UTF_8);

        exchange.sendResponseHeaders(status, bytes.length);
        exchange.getResponseBody().write(bytes);
        exchange.close();
    }
}
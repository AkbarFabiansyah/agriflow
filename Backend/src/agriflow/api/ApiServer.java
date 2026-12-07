
package agriflow.api;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.UUID;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import agriflow.auth.AuthService;
import agriflow.ai.GeminiService;
import agriflow.auth.UserRepository;
import agriflow.model.Role;
import agriflow.model.User;
import agriflow.model.Produk;
import agriflow.repository.ProdukRepository;

import com.sun.net.httpserver.Headers;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.math.BigDecimal;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;

public class ApiServer {

    // =========================================
    // DATA UPLOAD FOTO
    // =========================================

    private static class UploadProduk {

        String namaProduk;
        String kategori;
        String kualitas;
        String satuan;
        String harga;
        byte[] foto;
        String ekstensi;
    }

    // =========================================
    // AUTENTIKASI DAN REPOSITORY
    // =========================================

    private static final UserRepository userRepository =
            new UserRepository();

    private static final AuthService authService =
            new AuthService(userRepository);

    private static final GeminiService geminiService =
            new GeminiService();

    private static final ProdukRepository produkRepository =
            new ProdukRepository();

    // =========================================
    // KONFIGURASI UPLOAD FOTO PRODUK
    // =========================================

    private static final long MAX_FOTO_SIZE =
            5 * 1024 * 1024;

    private static final long MAX_REQUEST_SIZE =
            MAX_FOTO_SIZE + 128 * 1024;

    private static final Path UPLOAD_DIR = Paths.get(
            System.getenv().getOrDefault(
                    "AGRIFLOW_UPLOAD_DIR",
                    "uploads/produk"
            )
    ).toAbsolutePath().normalize();

    // =========================================
    // VALIDASI FOTO
    // =========================================

    private static String validasiFoto(byte[] data) {

        if (data == null || data.length == 0) {
            throw new IllegalArgumentException(
                    "Foto produk wajib diunggah."
            );
        }

        if (data.length > MAX_FOTO_SIZE) {
            throw new IllegalArgumentException(
                    "Ukuran foto maksimal 5 MB."
            );
        }

        // Validasi JPEG
        if (data.length >= 3
                && (data[0] & 0xFF) == 0xFF
                && (data[1] & 0xFF) == 0xD8
                && (data[2] & 0xFF) == 0xFF) {
            return "jpg";
        }

        // Validasi PNG
        if (data.length >= 8
                && (data[0] & 0xFF) == 0x89
                && data[1] == 0x50
                && data[2] == 0x4E
                && data[3] == 0x47
                && data[4] == 0x0D
                && data[5] == 0x0A
                && data[6] == 0x1A
                && data[7] == 0x0A) {
            return "png";
        }

        // Validasi WEBP
        if (data.length >= 12
                && new String(
                        data, 0, 4,
                        StandardCharsets.US_ASCII
                ).equals("RIFF")
                && new String(
                        data, 8, 4,
                        StandardCharsets.US_ASCII
                ).equals("WEBP")) {
            return "webp";
        }

        throw new IllegalArgumentException(
                "Format foto harus JPG, PNG, atau WEBP."
        );
    }

    // =========================================
    // PEMBACA MULTIPART FORM-DATA
    // =========================================

    private static UploadProduk bacaMultipartProduk(
            HttpExchange exchange,
            boolean fotoWajib
    ) throws IOException {

        String contentType = exchange.getRequestHeaders()
                .getFirst("Content-Type");

        if (contentType == null
                || !contentType.toLowerCase(Locale.ROOT)
                        .startsWith("multipart/form-data")) {
            throw new IllegalArgumentException(
                    "Request harus menggunakan multipart/form-data."
            );
        }

        Matcher boundaryMatcher = Pattern.compile(
                "boundary=(?:\"([^\"]+)\"|([^;]+))",
                Pattern.CASE_INSENSITIVE
        ).matcher(contentType);

        if (!boundaryMatcher.find()) {
            throw new IllegalArgumentException(
                    "Boundary multipart tidak ditemukan."
            );
        }

        String boundary = boundaryMatcher.group(1) != null
                ? boundaryMatcher.group(1)
                : boundaryMatcher.group(2).trim();

        byte[] requestBytes =
                bacaRequestBytesTerbatas(exchange);

        String request = new String(
                requestBytes,
                StandardCharsets.ISO_8859_1
        );

        String delimiter = "--" + boundary;

        UploadProduk hasil = new UploadProduk();

        boolean fotoDitemukan = false;

        int posisi = request.indexOf(delimiter);

        if (posisi < 0) {
            throw new IllegalArgumentException(
                    "Format multipart tidak valid."
            );
        }

        while (posisi >= 0) {

            posisi += delimiter.length();

            if (request.startsWith("--", posisi)) {
                break;
            }

            if (!request.startsWith("\r\n", posisi)) {
                throw new IllegalArgumentException(
                        "Pemisah multipart tidak valid."
                );
            }

            posisi += 2;

            int akhirHeader =
                    request.indexOf("\r\n\r\n", posisi);

            if (akhirHeader < 0) {
                throw new IllegalArgumentException(
                        "Header multipart tidak lengkap."
                );
            }

            String headerPart =
                    request.substring(posisi, akhirHeader);

            int awalIsi = akhirHeader + 4;

            int akhirIsi =
                    request.indexOf(
                            "\r\n" + delimiter,
                            awalIsi
                    );

            if (akhirIsi < 0) {
                throw new IllegalArgumentException(
                        "Isi multipart tidak lengkap."
                );
            }

            String isiPart =
                    request.substring(awalIsi, akhirIsi);

            Matcher nameMatcher = Pattern.compile(
                    "name=\"([^\"]+)\"",
                    Pattern.CASE_INSENSITIVE
            ).matcher(headerPart);

            if (!nameMatcher.find()) {
                throw new IllegalArgumentException(
                        "Nama field multipart tidak ditemukan."
                );
            }

            String namaField = nameMatcher.group(1);

            Matcher filenameMatcher = Pattern.compile(
                    "filename=\"([^\"]*)\"",
                    Pattern.CASE_INSENSITIVE
            ).matcher(headerPart);

            if (filenameMatcher.find()) {

                String namaFileAsli =
                        filenameMatcher.group(1);

                if (!namaFileAsli.isBlank()
                        && ("fotoProduk".equals(namaField)
                        || "foto".equals(namaField))) {

                    if (fotoDitemukan) {
                        throw new IllegalArgumentException(
                                "Hanya satu foto produk yang boleh diunggah."
                        );
                    }

                    hasil.foto = isiPart.getBytes(
                            StandardCharsets.ISO_8859_1
                    );

                    hasil.ekstensi =
                            validasiFoto(hasil.foto);

                    fotoDitemukan = true;
                }

            } else {

                String nilai = new String(
                        isiPart.getBytes(
                                StandardCharsets.ISO_8859_1
                        ),
                        StandardCharsets.UTF_8
                );

                switch (namaField) {

                    case "namaProduk":
                        hasil.namaProduk = nilai.trim();
                        break;

                    case "kategori":
                        hasil.kategori = nilai.trim();
                        break;

                    case "kualitas":
                        hasil.kualitas = nilai.trim();
                        break;

                    case "satuan":
                        hasil.satuan = nilai.trim();
                        break;

                    case "harga":
                        hasil.harga = nilai.trim();
                        break;

                    default:
                        break;
                }
            }

            posisi = akhirIsi + 2;
        }

        if (hasil.namaProduk == null
                || hasil.namaProduk.isBlank()
                || hasil.kategori == null
                || hasil.kategori.isBlank()
                || hasil.kualitas == null
                || hasil.kualitas.isBlank()
                || hasil.satuan == null
                || hasil.satuan.isBlank()
                || hasil.harga == null
                || hasil.harga.isBlank()) {

            throw new IllegalArgumentException(
                    "Data produk belum lengkap."
            );
        }

        try {
            new BigDecimal(hasil.harga);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(
                    "Harga produk harus berupa angka yang valid."
            );
        }

        if (fotoWajib && !fotoDitemukan) {
            throw new IllegalArgumentException(
                    "Foto produk wajib diunggah."
            );
        }

        return hasil;
    }

    // =========================================
    // BACA REQUEST DENGAN BATAS UKURAN
    // =========================================

    private static byte[] bacaRequestBytesTerbatas(
            HttpExchange exchange
    ) throws IOException {

        ByteArrayOutputStream output =
                new ByteArrayOutputStream();

        InputStream input =
                exchange.getRequestBody();

        byte[] buffer = new byte[8192];

        int jumlah;
        long total = 0;

        while ((jumlah = input.read(buffer)) != -1) {

            total += jumlah;

            if (total > MAX_REQUEST_SIZE) {
                throw new IllegalArgumentException(
                        "Ukuran request terlalu besar. Maksimal foto 5 MB."
                );
            }

            output.write(buffer, 0, jumlah);
        }

        return output.toByteArray();
    }

    // =========================================
    // SIMPAN FOTO PRODUK
    // =========================================

    private static String simpanFotoProduk(
            byte[] data,
            String ekstensi
    ) throws IOException {

        Files.createDirectories(UPLOAD_DIR);

        String namaFile =
                UUID.randomUUID() + "." + ekstensi;

        Path tujuan =
                UPLOAD_DIR.resolve(namaFile).normalize();

        if (!tujuan.startsWith(UPLOAD_DIR)) {
            throw new IOException(
                    "Lokasi penyimpanan foto tidak valid."
            );
        }

        Files.write(tujuan, data);

        return "/api/uploads/produk/" + namaFile;
    }

    // =========================================
    // MENAMPILKAN FOTO PRODUK
    // =========================================

    private static void tampilkanFotoProduk(
            HttpExchange exchange
    ) throws IOException {

        addCors(exchange);

        if (handleOptions(exchange)) {
            return;
        }

        if (!"GET".equalsIgnoreCase(
                exchange.getRequestMethod()
        )) {
            sendJson(
                    exchange,
                    405,
                    "{\"error\":\"Method tidak didukung\"}"
            );
            return;
        }

        String prefix = "/api/uploads/produk/";

        String path =
                exchange.getRequestURI().getPath();

        String namaFile = path.startsWith(prefix)
                ? path.substring(prefix.length())
                : "";

        if (!namaFile.matches(
                "[0-9a-fA-F-]{36}\\.(jpg|png|webp)")) {

            sendJson(
                    exchange,
                    404,
                    "{\"error\":\"Foto tidak ditemukan\"}"
            );
            return;
        }

        Path file =
                UPLOAD_DIR.resolve(namaFile).normalize();

        if (!file.startsWith(UPLOAD_DIR)
                || !Files.isRegularFile(file)) {

            sendJson(
                    exchange,
                    404,
                    "{\"error\":\"Foto tidak ditemukan\"}"
            );
            return;
        }

        String ekstensi = namaFile.substring(
                namaFile.lastIndexOf('.') + 1
        ).toLowerCase(Locale.ROOT);

        String mimeType;

        switch (ekstensi) {

            case "jpg":
                mimeType = "image/jpeg";
                break;

            case "png":
                mimeType = "image/png";
                break;

            case "webp":
                mimeType = "image/webp";
                break;

            default:
                sendJson(
                        exchange,
                        404,
                        "{\"error\":\"Foto tidak ditemukan\"}"
                );
                return;
        }

        byte[] bytes = Files.readAllBytes(file);

        Headers headers =
                exchange.getResponseHeaders();

        headers.set("Content-Type", mimeType);
        headers.set("X-Content-Type-Options", "nosniff");
        headers.set("Cache-Control", "public, max-age=86400");

        exchange.sendResponseHeaders(200, bytes.length);

        exchange.getResponseBody().write(bytes);

        exchange.close();
    }

    // =========================================
    // MAIN SERVER
    // =========================================

    public static void main(String[] args) throws IOException {

        // Buat server terlebih dahulu.
        HttpServer server = HttpServer.create(
                new InetSocketAddress("127.0.0.1", 8090),
                0
        );

        // =====================================
        // HEALTH CHECK
        // =====================================

        server.createContext("/api/health", exchange -> {

            addCors(exchange);

            if (handleOptions(exchange)) return;

            sendJson(
                    exchange,
                    200,
                    "{\"status\":\"ok\",\"message\":\"AgriFlow API aktif\"}"
            );
        });

        // =====================================
        // AGRIFLOW AI - GEMINI CHAT
        // =====================================

        server.createContext("/api/ai/chat", exchange -> {

            addCors(exchange);

            if (handleOptions(exchange)) return;

            if (!"POST".equalsIgnoreCase(
                    exchange.getRequestMethod()
            )) {

                sendJson(
                        exchange,
                        405,
                        "{\"error\":\"Method tidak didukung\"}"
                );
                return;
            }

            try {

                // Validasi token login
                String token = ambilToken(exchange);

                UserRepository.Account account =
                        authService.getAuthenticatedAccount(token);

                if (account == null) {

                    sendJson(
                            exchange,
                            401,
                            "{\"error\":\"Silakan login terlebih dahulu\"}"
                    );
                    return;
                }

                // Baca pesan pengguna
                String body = bacaRequest(exchange);

                String pesan =
                        ambilString(body, "pesan");

                if (pesan == null || pesan.isBlank()) {

                    sendJson(
                            exchange,
                            400,
                            "{\"error\":\"Pesan tidak boleh kosong\"}"
                    );
                    return;
                }

                // Kirim pertanyaan ke Gemini
                String jawaban =
                        geminiService.chat(pesan);

                sendJson(
                        exchange,
                        200,
                        "{"
                        + "\"success\":true,"
                        + "\"jawaban\":\""
                        + escape(jawaban)
                        + "\""
                        + "}"
                );

            } catch (IllegalArgumentException e) {

                sendJson(
                        exchange,
                        400,
                        "{\"error\":\"Pesan tidak valid\"}"
                );

            } catch (IllegalStateException e) {

                sendJson(
                        exchange,
                        500,
                        "{\"error\":\"Konfigurasi AI belum tersedia\"}"
                );

            } catch (Exception e) {

                e.printStackTrace();

                sendJson(
                        exchange,
                        502,
                        "{\"error\":\"Layanan AI sedang mengalami gangguan\"}"
                );
            }
        });

        // =====================================
        // LOGIN
        // =====================================

        server.createContext("/api/auth/login", exchange -> {

            addCors(exchange);

            if (handleOptions(exchange)) return;

            if (!"POST".equalsIgnoreCase(
                    exchange.getRequestMethod()
            )) {

                sendJson(
                        exchange,
                        405,
                        "{\"error\":\"Method tidak didukung\"}"
                );
                return;
            }

            try {

                String body = bacaRequest(exchange);

                String email =
                        ambilString(body, "email");

                String password =
                        ambilString(body, "password");

                String token =
                        authService.login(email, password);

                if (token == null) {

                    sendJson(
                            exchange,
                            401,
                            "{\"error\":\"Email atau password salah\"}"
                    );
                    return;
                }

                UserRepository.Account account =
                        authService.getAuthenticatedAccount(token);

                sendJson(
                        exchange,
                        200,
                        "{"
                        + "\"message\":\"Login berhasil\","
                        + "\"token\":\"" + escape(token) + "\","
                        + "\"user\":" + jsonUser(account)
                        + "}"
                );

            } catch (Exception e) {

                sendJson(
                        exchange,
                        400,
                        "{\"error\":\"Permintaan login tidak valid\"}"
                );
            }
        });

        // =====================================
        // REGISTRASI
        // =====================================

        server.createContext("/api/auth/register", exchange -> {

            addCors(exchange);

            if (handleOptions(exchange)) return;

            if (!"POST".equalsIgnoreCase(
                    exchange.getRequestMethod()
            )) {

                sendJson(
                        exchange,
                        405,
                        "{\"error\":\"Method tidak didukung\"}"
                );
                return;
            }

            try {

                String body = bacaRequest(exchange);

                String nama =
                        ambilString(body, "nama");

                String email =
                        ambilString(body, "email");

                String password =
                        ambilString(body, "password");

                String roleText =
                        ambilString(body, "role")
                                .trim()
                                .toUpperCase();

                String alamat =
                        ambilString(body, "alamat");

                String kontak =
                        ambilString(body, "kontak");

                Role role;

                if ("PETANI".equals(roleText)) {

                    role = Role.PETANI;

                } else if (
                        "KONSUMEN".equals(roleText)
                        || "PEMBELI".equals(roleText)
                ) {

                    role = Role.KONSUMEN;

                } else {

                    sendJson(
                            exchange,
                            403,
                            "{\"error\":\"Role tidak diizinkan untuk registrasi publik\"}"
                    );
                    return;
                }

                authService.registerPublic(
                        nama,
                        email,
                        password,
                        role,
                        alamat,
                        kontak
                );

                String token =
                        authService.login(email, password);

                if (token == null) {

                    sendJson(
                            exchange,
                            500,
                            "{\"error\":\"Registrasi berhasil, tetapi login otomatis gagal\"}"
                    );
                    return;
                }

                UserRepository.Account account =
                        authService.getAuthenticatedAccount(token);

                sendJson(
                        exchange,
                        201,
                        "{"
                        + "\"message\":\"Registrasi berhasil\","
                        + "\"token\":\"" + escape(token) + "\","
                        + "\"user\":" + jsonUser(account)
                        + "}"
                );

            } catch (IllegalArgumentException e) {

                sendJson(
                        exchange,
                        400,
                        "{\"error\":\"" + escape(e.getMessage()) + "\"}"
                );

            } catch (SecurityException e) {

                sendJson(
                        exchange,
                        403,
                        "{\"error\":\"Registrasi tidak diizinkan\"}"
                );

            } catch (Exception e) {

                sendJson(
                        exchange,
                        400,
                        "{\"error\":\"Registrasi gagal. Periksa data yang dikirim.\"}"
                );
            }
        });

        // =====================================
        // CEK SESI LOGIN
        // =====================================

        server.createContext("/api/auth/me", exchange -> {

            addCors(exchange);

            if (handleOptions(exchange)) return;

            if (!"GET".equalsIgnoreCase(
                    exchange.getRequestMethod()
            )) {

                sendJson(
                        exchange,
                        405,
                        "{\"error\":\"Method tidak didukung\"}"
                );
                return;
            }

            String token = ambilToken(exchange);

            UserRepository.Account account =
                    authService.getAuthenticatedAccount(token);

            if (account == null) {

                sendJson(
                        exchange,
                        401,
                        "{\"error\":\"Sesi tidak valid atau sudah berakhir\"}"
                );
                return;
            }

            sendJson(
                    exchange,
                    200,
                    "{\"user\":" + jsonUser(account) + "}"
            );
        });

        // =====================================
        // LOGOUT
        // =====================================

        server.createContext("/api/auth/logout", exchange -> {

            addCors(exchange);

            if (handleOptions(exchange)) return;

            if (!"POST".equalsIgnoreCase(
                    exchange.getRequestMethod()
            )) {

                sendJson(
                        exchange,
                        405,
                        "{\"error\":\"Method tidak didukung\"}"
                );
                return;
            }

            String token = ambilToken(exchange);

            if (token.isBlank()) {

                sendJson(
                        exchange,
                        401,
                        "{\"error\":\"Token tidak ditemukan\"}"
                );
                return;
            }

            authService.logout(token);

            sendJson(
                    exchange,
                    200,
                    "{\"message\":\"Logout berhasil\"}"
            );
        });

        // =====================================
        // FOTO PRODUK
        // =====================================

        server.createContext(
                "/api/uploads/produk/",
                ApiServer::tampilkanFotoProduk
        );

        // =====================================
        // PRODUK
        // =====================================

        server.createContext("/api/produk", exchange -> {

            addCors(exchange);

            if (handleOptions(exchange)) return;

            try {

                String method =
                        exchange.getRequestMethod();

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
                        sendJson(
                                exchange,
                                405,
                                "{\"error\":\"Method tidak didukung\"}"
                        );
                }

            } catch (SecurityException e) {

                sendJson(
                        exchange,
                        403,
                        "{\"error\":\"Akses ditolak\"}"
                );

            } catch (IllegalArgumentException e) {

                sendJson(
                        exchange,
                        400,
                        "{\"error\":\"" + escape(e.getMessage()) + "\"}"
                );

            } catch (Exception e) {

                e.printStackTrace();

                sendJson(
                        exchange,
                        500,
                        "{\"error\":\"Terjadi kesalahan pada server produk\"}"
                );
            }
        });

        // =====================================
        // START SERVER
        // =====================================

        server.setExecutor(null);

        server.start();

        System.out.println("==================================");
        System.out.println("         AGRIFLOW JAVA API");
        System.out.println("==================================");
        System.out.println("Server : http://127.0.0.1:8090");
        System.out.println("Health : http://127.0.0.1:8090/api/health");
        System.out.println("Produk : http://127.0.0.1:8090/api/produk");
        System.out.println("Login  : http://127.0.0.1:8090/api/auth/login");
        System.out.println("AI     : http://127.0.0.1:8090/api/ai/chat");
        System.out.println("==================================");
    }

    // =========================================
    // AUTENTIKASI PETANI
    // =========================================

    private static UserRepository.Account wajibPetani(
            HttpExchange exchange
    ) {

        String token = ambilToken(exchange);

        UserRepository.Account account =
                authService.getAuthenticatedAccount(token);

        if (account == null) {
            throw new SecurityException(
                    "Silakan login terlebih dahulu."
            );
        }

        if (account.getUser().getPeran() != Role.PETANI) {
            throw new SecurityException(
                    "Hanya petani yang dapat mengelola produk."
            );
        }

        return account;
    }

    // =========================================
    // GET PRODUK
    // =========================================

    private static void getProduk(
            HttpExchange exchange
    ) throws IOException {

        if (!"GET".equalsIgnoreCase(
                exchange.getRequestMethod()
        )) {

            sendJson(
                    exchange,
                    405,
                    "{\"error\":\"Method tidak didukung\"}"
            );
            return;
        }

        StringBuilder json =
                new StringBuilder("[");

        var daftarProduk =
                produkRepository.ambilSemuaProduk();

        String token =
                ambilTokenOpsional(exchange);

        if (token != null) {

            UserRepository.Account account =
                    authService.getAuthenticatedAccount(token);

            if (account != null
                    && account.getUser().getPeran() == Role.PETANI) {

                long petaniId =
                        produkRepository.ambilPetaniId(
                                account.getUser().getId()
                        );

                daftarProduk =
                        produkRepository.ambilProdukByPetani(petaniId);
            }
        }

        for (int i = 0; i < daftarProduk.size(); i++) {

            Produk produk = daftarProduk.get(i);

            if (i > 0) {
                json.append(",");
            }

            json.append(jsonProduk(produk));
        }

        json.append("]");

        sendJson(
                exchange,
                200,
                json.toString()
        );
    }

    // =========================================
    // TAMBAH PRODUK
    // =========================================

    private static void tambahProduk(
            HttpExchange exchange
    ) throws IOException {

        UserRepository.Account account =
                wajibPetani(exchange);

        UploadProduk data =
                bacaMultipartProduk(exchange, true);

        BigDecimal harga =
                new BigDecimal(data.harga);

        long petaniId =
                produkRepository.ambilPetaniId(
                        account.getUser().getId()
                );

        String fotoPath =
                simpanFotoProduk(data.foto, data.ekstensi);

        try {

            Produk produk = new Produk(
                    0,
                    petaniId,
                    data.namaProduk,
                    data.kategori,
                    harga,
                    data.kualitas,
                    data.satuan,
                    fotoPath
            );

            Produk produkTersimpan =
                    produkRepository.tambahProduk(produk);

            sendJson(
                    exchange,
                    201,
                    "{"
                    + "\"message\":\"Produk berhasil ditambahkan\","
                    + "\"id\":" + produkTersimpan.getId() + ","
                    + "\"fotoPath\":\"" + escape(fotoPath) + "\""
                    + "}"
            );

        } catch (Exception e) {

            Files.deleteIfExists(
                    UPLOAD_DIR.resolve(
                            fotoPath.substring(
                                    fotoPath.lastIndexOf('/') + 1
                            )
                    )
            );

            throw e;
        }
    }

    // =========================================
    // EDIT PRODUK
    // =========================================

    private static void ubahProduk(
            HttpExchange exchange
    ) throws IOException {

        UserRepository.Account account =
                wajibPetani(exchange);

        long id = ambilId(exchange);

        long petaniId =
                produkRepository.ambilPetaniId(
                        account.getUser().getId()
                );

        Produk produkLama = null;

        for (Produk item :
                produkRepository.ambilSemuaProduk()) {

            if (item.getId() == id) {
                produkLama = item;
                break;
            }
        }

        if (produkLama == null
                || produkLama.getPetaniId() != petaniId) {

            sendJson(
                    exchange,
                    404,
                    "{\"error\":\"Produk tidak ditemukan atau bukan milik Anda\"}"
            );
            return;
        }

        String nama;
        String kategori;
        String kualitas;
        String satuan;

        BigDecimal harga;

        String fotoPath =
                produkLama.getFotoPath();

        byte[] fotoBaru = null;
        String ekstensiBaru = null;

        String contentType =
                exchange.getRequestHeaders()
                        .getFirst("Content-Type");

        if (contentType != null
                && contentType.toLowerCase(Locale.ROOT)
                        .startsWith("multipart/form-data")) {

            UploadProduk data =
                    bacaMultipartProduk(exchange, false);

            nama = data.namaProduk;
            kategori = data.kategori;
            kualitas = data.kualitas;
            satuan = data.satuan;

            harga = new BigDecimal(data.harga);

            fotoBaru = data.foto;
            ekstensiBaru = data.ekstensi;

        } else {

            String body =
                    bacaRequest(exchange);

            nama =
                    ambilString(body, "namaProduk");

            kategori =
                    ambilString(body, "kategori");

            kualitas =
                    ambilString(body, "kualitas");

            satuan =
                    ambilString(body, "satuan");

            harga =
                    new BigDecimal(
                            ambilAngka(body, "harga")
                    );
        }

        String fotoPathBaru = null;

        if (fotoBaru != null) {

            fotoPathBaru =
                    simpanFotoProduk(
                            fotoBaru,
                            ekstensiBaru
                    );

            fotoPath = fotoPathBaru;
        }

        Produk produk = new Produk(
                id,
                petaniId,
                nama,
                kategori,
                harga,
                kualitas,
                satuan,
                fotoPath
        );

        boolean berhasil;

        try {

            berhasil =
                    produkRepository.ubahProduk(
                            id,
                            petaniId,
                            produk
                    );

        } catch (Exception e) {

            if (fotoPathBaru != null) {

                Files.deleteIfExists(
                        UPLOAD_DIR.resolve(
                                fotoPathBaru.substring(
                                        fotoPathBaru.lastIndexOf('/') + 1
                                )
                        )
                );
            }

            throw e;
        }

        if (!berhasil) {

            if (fotoPathBaru != null) {

                Files.deleteIfExists(
                        UPLOAD_DIR.resolve(
                                fotoPathBaru.substring(
                                        fotoPathBaru.lastIndexOf('/') + 1
                                )
                        )
                );
            }

            sendJson(
                    exchange,
                    404,
                    "{\"error\":\"Produk tidak ditemukan atau bukan milik Anda\"}"
            );
            return;
        }

        sendJson(
                exchange,
                200,
                "{\"message\":\"Produk berhasil diubah\","
                + "\"fotoPath\":\"" + escape(fotoPath) + "\"}"
        );
    }

    // =========================================
    // HAPUS PRODUK
    // =========================================

    private static void hapusProduk(
            HttpExchange exchange
    ) throws IOException {

        UserRepository.Account account =
                wajibPetani(exchange);

        long id = ambilId(exchange);

        long petaniId =
                produkRepository.ambilPetaniId(
                        account.getUser().getId()
                );

        boolean berhasil =
                produkRepository.hapusProduk(
                        id,
                        petaniId
                );

        if (!berhasil) {

            sendJson(
                    exchange,
                    404,
                    "{\"error\":\"Produk tidak ditemukan atau bukan milik Anda\"}"
            );
            return;
        }

        sendJson(
                exchange,
                200,
                "{\"message\":\"Produk berhasil dihapus\"}"
        );
    }

    // =========================================
    // SERIALISASI PRODUK
    // =========================================

    private static String jsonProduk(
            Produk produk
    ) {

        return "{"
                + "\"id\":" + produk.getId() + ","
                + "\"namaProduk\":\""
                + escape(produk.getNamaProduk()) + "\","
                + "\"kategori\":\""
                + escape(produk.getKategori()) + "\","
                + "\"harga\":"
                + produk.getHargaJual().toPlainString() + ","
                + "\"kualitas\":\""
                + escape(produk.getKualitas()) + "\","
                + "\"satuan\":\""
                + escape(produk.getSatuan()) + "\","
                + "\"fotoPath\":\""
                + escape(produk.getFotoPath()) + "\""
                + "}";
    }

    // =========================================
    // AMBIL ID PRODUK
    // =========================================

    private static long ambilId(
            HttpExchange exchange
    ) {

        String path =
                exchange.getRequestURI().getPath();

        String[] bagian =
                path.split("/");

        if (bagian.length < 4) {
            throw new IllegalArgumentException(
                    "ID produk tidak ditemukan."
            );
        }

        try {

            return Long.parseLong(bagian[3]);

        } catch (NumberFormatException e) {

            throw new IllegalArgumentException(
                    "ID produk tidak valid."
            );
        }
    }

    // =========================================
    // BACA REQUEST BODY
    // =========================================

    private static String bacaRequest(
            HttpExchange exchange
    ) throws IOException {

        return new String(
                exchange.getRequestBody().readAllBytes(),
                StandardCharsets.UTF_8
        );
    }

    // =========================================
    // AMBIL STRING JSON
    // =========================================

    private static String ambilString(
            String json,
            String key
    ) {

        String pola =
                "\"" + Pattern.quote(key)
                + "\"\\s*:\\s*\"((?:\\\\.|[^\"\\\\])*)\"";

        Pattern pattern =
                Pattern.compile(pola);

        Matcher matcher =
                pattern.matcher(json);

        if (!matcher.find()) {
            return "";
        }

        return matcher.group(1)
                .replace("\\\"", "\"")
                .replace("\\\\", "\\")
                .replace("\\n", "\n")
                .replace("\\r", "\r")
                .replace("\\t", "\t");
    }

    // =========================================
    // AMBIL ANGKA JSON
    // =========================================

    private static String ambilAngka(
            String json,
            String key
    ) {

        String pola =
                "\"" + Pattern.quote(key)
                + "\"\\s*:\\s*(-?\\d+(?:\\.\\d+)?)";

        Pattern pattern =
                Pattern.compile(pola);

        Matcher matcher =
                pattern.matcher(json);

        if (!matcher.find()) {

            throw new IllegalArgumentException(
                    "Field angka tidak ditemukan: " + key
            );
        }

        return matcher.group(1);
    }

    // =========================================
    // ESCAPE JSON
    // =========================================

    private static String escape(String value) {

        if (value == null) {
            return "";
        }

        return value
                .replace("\\", "\\\\")
                .replace("\"", "\\\"")
                .replace("\n", "\\n")
                .replace("\r", "\\r")
                .replace("\t", "\\t");
    }

    // =========================================
    // SERIALISASI USER
    // =========================================

    private static String jsonUser(
            UserRepository.Account account
    ) {

        User user = account.getUser();

        return "{"
                + "\"id\":" + user.getId() + ","
                + "\"nama\":\"" + escape(user.getNama()) + "\","
                + "\"email\":\"" + escape(user.getEmail()) + "\","
                + "\"role\":\"" + user.getPeran().name() + "\""
                + "}";
    }

    // =========================================
    // AMBIL TOKEN OPSIONAL
    // =========================================

    private static String ambilTokenOpsional(
            HttpExchange exchange
    ) {

        String authorization =
                exchange.getRequestHeaders()
                        .getFirst("Authorization");

        if (authorization == null
                || !authorization.startsWith("Bearer ")) {
            return null;
        }

        String token =
                authorization.substring(7).trim();

        return token.isEmpty() ? null : token;
    }

    // =========================================
    // AMBIL TOKEN
    // =========================================

    private static String ambilToken(
            HttpExchange exchange
    ) {

        String authorization =
                exchange.getRequestHeaders()
                        .getFirst("Authorization");

        if (authorization == null
                || !authorization.startsWith("Bearer ")) {
            return "";
        }

        return authorization.substring(7).trim();
    }

    // =========================================
    // CORS
    // =========================================

    private static void addCors(
            HttpExchange exchange
    ) {

        Headers headers =
                exchange.getResponseHeaders();

        headers.set(
                "Access-Control-Allow-Origin",
                "*"
        );

        headers.set(
                "Access-Control-Allow-Methods",
                "GET, POST, PUT, DELETE, OPTIONS"
        );

        headers.set(
                "Access-Control-Allow-Headers",
                "Content-Type, Authorization"
        );

        headers.set(
                "Content-Type",
                "application/json; charset=UTF-8"
        );
    }

    // =========================================
    // HANDLE OPTIONS
    // =========================================

    private static boolean handleOptions(
            HttpExchange exchange
    ) throws IOException {

        if ("OPTIONS".equalsIgnoreCase(
                exchange.getRequestMethod()
        )) {

            exchange.sendResponseHeaders(204, -1);

            exchange.close();

            return true;
        }

        return false;
    }

    // =========================================
    // KIRIM JSON
    // =========================================

    private static void sendJson(
            HttpExchange exchange,
            int status,
            String body
    ) throws IOException {

        byte[] bytes =
                body.getBytes(StandardCharsets.UTF_8);

        exchange.sendResponseHeaders(
                status,
                bytes.length
        );

        exchange.getResponseBody().write(bytes);

        exchange.close();
    }
}

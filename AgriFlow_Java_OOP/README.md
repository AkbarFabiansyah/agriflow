# AgriFlow - Java OOP

Implementasi awal class diagram AgriFlow menggunakan Java (tanpa framework).

## Struktur
- `agriflow.model`: User, Petani, Distributor, Konsumen, Admin, Produk, Panen, Gudang, Stok, Pesanan, DetailPesanan, Distribusi, Pembayaran, dan enum.
- `agriflow.ai`: abstract `AIService` dan tiga implementasinya.
- `agriflow.system`: Dashboard dan Singleton DatabaseConnection.
- `agriflow.Main`: contoh penggunaan seluruh bagian.

## Cara menjalankan
Pastikan JDK 17 atau lebih baru sudah terpasang. Dari folder proyek:

```bash
javac -d Backend/out Backend/src/agriflow/model/*.java Backend/src/agriflow/ai/*.java Backend/src/agriflow/system/*.java Backend/src/agriflow/Main.java
java -cp Backend/out agriflow.Main
```

## Menjalankan Frontend
Frontend memakai JavaScript ES modules. `Frontend/index.html` memuat `js/app.js`, yang mengimpor model dari `js/models/`. Jalankan `Frontend/index.html` melalui server HTTP lokal (misalnya ekstensi Live Server di VS Code), bukan dengan membuka file HTML langsung, agar browser tidak memblokir import modul.

## Catatan penting
1. Ini merupakan implementasi logika OOP awal, belum aplikasi web/desktop dan belum terhubung ke database.
2. `DatabaseConnection` sudah disiapkan dengan pola Singleton dan JDBC. Untuk benar-benar terhubung, perlu driver database (misalnya MySQL Connector/J) serta URL, username, dan password database.
3. Fungsi AI masih simulasi. Integrasi AI sungguhan memerlukan API dan implementasi request ke layanan AI.
4. Diagram tidak menampilkan seluruh detail aturan bisnis, sehingga beberapa detail teknis (misalnya enum status pesanan dan validasi jumlah stok) ditambahkan sebagai pelengkap agar contoh dapat dijalankan.
5. Password hanya contoh untuk pembelajaran. Aplikasi nyata harus menyimpan password dalam bentuk hash, bukan teks biasa.


## Menghubungkan Frontend dan Backend (REST API)

1. Buka terminal di folder `Backend`.
2. Kompilasi: `javac -d out -sourcepath src src/agriflow/api/ApiServer.java`
3. Jalankan API: `java -cp out agriflow.api.ApiServer`
4. Tes `http://127.0.0.1:8090/api/health` dan `http://127.0.0.1:8090/api/produk`.
5. Biarkan terminal API tetap berjalan. Buka `Frontend/index.html` dengan Live Server.
6. Frontend mengambil daftar produk dari endpoint Java `/api/produk`.

Tahap integrasi ini menghubungkan pembacaan data produk (GET). Data awal produk dikelola oleh proses Java dan masih berada di memori, sehingga akan kembali ke data awal ketika API dimatikan. Fitur tambah/hapus produk, modul lain, dan database belum dihubungkan; itu menjadi tahap berikutnya.

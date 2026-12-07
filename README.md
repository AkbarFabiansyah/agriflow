# AgriFlow — Smart Agriculture Management

AgriFlow adalah proyek manajemen pertanian berbasis **Java OOP + SQLite** untuk backend dan **HTML, CSS, JavaScript ES Modules** untuk frontend.

## Struktur class berdasarkan role

### Backend Java
- `agriflow.model.User` — abstract parent class untuk seluruh akun.
- `agriflow.model.Admin` — turunan User untuk administrator.
- `agriflow.model.Petani` — turunan User untuk petani.
- `agriflow.model.Konsumen` — turunan User untuk pembeli/konsumen.
- `agriflow.model.Distributor` — turunan User untuk distributor.
- `agriflow.model.Role` — enum role: `ADMIN`, `PETANI`, `KONSUMEN`, `DISTRIBUTOR`.

### Frontend JavaScript
Setiap role juga memiliki file model terpisah di `Frontend/js/models/`: `User.js`, `Admin.js`, `Petani.js`, `Konsumen.js`, dan `Distributor.js`.

## Fitur yang sudah terhubung

- Registrasi publik Petani dan Konsumen.
- Login, logout, pemeriksaan sesi, dan token autentikasi.
- Katalog produk dari SQLite.
- Petani dapat menambah, mengubah, dan menghapus produk miliknya.
- Upload foto JPG, PNG, dan WEBP maksimal 5 MB.
- Foto produk disimpan di folder `uploads/produk` (atau lokasi dari `AGRIFLOW_UPLOAD_DIR`).
- Halaman katalog memakai tampilan kartu marketplace, pencarian, dan filter kategori.
- Navigasi frontend disesuaikan berdasarkan role.

**Catatan status:** modul pesanan, pembayaran, distribusi, stok, panen, dan laporan selain katalog produk masih berupa data demo/frontend. Menu role bukan pengganti otorisasi backend. Endpoint yang sudah memiliki pemeriksaan akses server saat ini adalah autentikasi dan pengelolaan produk; endpoint transaksi perlu dikembangkan sebelum dipakai untuk transaksi sungguhan.

## Menjalankan backend (PowerShell)

Jalankan perintah dari folder utama `AgriFlow_Java_OOP`:

```powershell
$files = Get-ChildItem Backend/src -Recurse -Filter *.java |
    ForEach-Object { $_.FullName }

javac -cp "Backend/lib/sqlite-jdbc-3.54.1.0.jar" `
    -d Backend/out $files

java --enable-native-access=ALL-UNNAMED `
    -cp "Backend/out;Backend/lib/sqlite-jdbc-3.54.1.0.jar" `
    agriflow.api.ApiServer
```

Backend berjalan di `http://127.0.0.1:8090`.

- Health: `http://127.0.0.1:8090/api/health`
- Katalog: `http://127.0.0.1:8090/api/produk`

Biarkan terminal backend tetap berjalan.

## Menjalankan frontend

Buka folder `Frontend` di VS Code, lalu jalankan `index.html` menggunakan Live Server. Frontend development saat ini mengarah ke `http://127.0.0.1:8090/api`.

## Database dan foto

- Lokasi database default: `database/agriflow.db`.
- Jika file database aktif belum ada dan backup proyek tersedia, backend membuat **salinan** dari `database/agriflow-backup-sebelum-upload-foto.db`; file backup asli tidak diubah.
- Saat startup, `DatabaseInitializer` menambahkan kolom produk `kualitas`, `satuan`, dan `foto_path` bila belum tersedia.
- Untuk memilih database lain, atur environment variable `AGRIFLOW_DB_PATH`.
- Untuk menentukan folder upload, atur `AGRIFLOW_UPLOAD_DIR`.
- Jangan menghapus atau menimpa database aktif tanpa membuat backup terlebih dahulu.

## Akun Admin awal (pengembangan lokal)

Secara default backend menyiapkan:

- Email: `admin@agriflow.local`
- Password: `Admin123!`

Ganti kredensial ini sebelum deployment dengan environment variables `AGRIFLOW_ADMIN_EMAIL` dan `AGRIFLOW_ADMIN_PASSWORD`. Jangan memakai password default untuk server publik.

Registrasi publik saat ini hanya mengizinkan role Petani dan Konsumen. Akun Distributor perlu dibuat melalui proses admin/backend yang akan dikembangkan. Admin tidak dapat dibuat melalui form registrasi publik.

## Deployment

Untuk Netlify + Render, ubah `API_URL` frontend menjadi URL backend Render. Database SQLite dan folder `uploads` harus berada pada persistent disk Render; filesystem sementara dapat hilang saat redeploy/restart. Satu instance SQLite cocok untuk tahap awal dengan trafik terbatas, tetapi bukan pilihan ideal untuk banyak instance atau konkurensi tinggi.

## Pembaruan Konsumen: Keranjang dan Checkout

- Registrasi Konsumen hanya membutuhkan nama, email, dan password.
- Alamat dan nomor telepon tetap diminta pada tahap checkout.
- Konsumen dapat menambah produk ke keranjang, mengubah jumlah, dan menghapus item.
- Checkout menyediakan pilihan COD, Transfer Bank, dan QRIS.
- Riwayat pesanan prototipe tersimpan di localStorage browser berdasarkan ID akun.

**Catatan:** Keranjang dan riwayat pesanan pada pembaruan ini masih tersimpan di browser (localStorage), belum menjadi transaksi persisten di database/server. Untuk penggunaan multi-perangkat dan agar Admin/Petani dapat melihat pesanan Konsumen, tahap berikutnya adalah membuat API pesanan, detail pesanan, pembayaran, dan migrasi tabel SQLite.


---

## Deploy AgriFlow (Frontend Netlify + Backend Render)

This project keeps the existing Java backend, SQLite database, and static HTML/CSS/JavaScript frontend.

### 1. Deploy backend to Render

1. Push the project repository to GitHub, including `Dockerfile`, `render.yaml`, and `database/agriflow-demo.db`.
2. In Render, create a **Blueprint** from the repository, or create a Docker Web Service using the repository's root `Dockerfile`.
3. Use the **Free** plan for a coursework demo.
4. Add these Environment variables in the Render service:
   - `GEMINI_API_KEY`: your Gemini API key (secret; do not commit it to GitHub).
   - `GEMINI_MODEL`: `gemini-3.8-flash`.
   - `AGRIFLOW_ADMIN_EMAIL`: the admin email you choose.
   - `AGRIFLOW_ADMIN_PASSWORD`: a strong admin password you choose.
5. Wait for the service to deploy. Test `https://YOUR-RENDER-SERVICE.onrender.com/api/health`.
   The response should include `"status":"ok"` and `"aiConfigured":true`.

The backend uses `PORT` supplied by Render and binds to `0.0.0.0`.

### 2. Connect the frontend to Render

After Render gives you the backend URL, open `Frontend/js/app.js` and replace:

`https://URL-BACKEND-RENDER-KAMU.onrender.com/api`

with:

`https://YOUR-RENDER-SERVICE.onrender.com/api`

Commit and push the change to GitHub.

### 3. Deploy frontend to Netlify

1. Create a new Netlify site from the same GitHub repository.
2. Netlify reads `netlify.toml`; the site root is `Frontend`.
3. Deploy the site and open its `netlify.app` URL.
4. Log in and open **Asisten AI** to test the Gemini integration.

### Demo database and free-tier notes

- `database/agriflow-demo.db` is a clean database seed containing the existing table structure but no copied user accounts or personal records. The backend creates the initial admin account from the Render environment variables.
- The original local database and backup databases remain excluded from Git.
- Render Free uses an ephemeral filesystem and can spin down after 15 minutes without traffic. Changes to SQLite data and uploaded product photos can be lost after a restart, spin-down, or redeploy. This setup is for a coursework demo, not durable production data.
- The Gemini API key stays on the backend in Render Environment variables; it is never placed in frontend JavaScript.

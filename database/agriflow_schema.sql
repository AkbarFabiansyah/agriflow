CREATE INDEX idx_ai_analisis_tipe_referensi
ON ai_analisis(tipe_referensi, referensi_id);

CREATE INDEX idx_ai_analisis_user_id
ON ai_analisis(user_id);

CREATE INDEX idx_detail_pesanan_distribusi_pesanan
ON detail_pesanan(distribusi_id, pesanan_id);

CREATE INDEX idx_detail_pesanan_gudang_produk
ON detail_pesanan(gudang_id, produk_id);

CREATE INDEX idx_detail_pesanan_pesanan_id
ON detail_pesanan(pesanan_id);

CREATE INDEX idx_distribusi_kurir_id
ON distribusi(kurir_id);

CREATE INDEX idx_distribusi_pesanan_id
ON distribusi(pesanan_id);

CREATE INDEX idx_gudang_distributor_id
ON gudang(distributor_id);

CREATE INDEX idx_panen_produk_id
ON panen(produk_id);

CREATE INDEX idx_pesanan_pembeli_id
ON pesanan(pembeli_id);

CREATE INDEX idx_produk_petani_id
ON produk(petani_id);

CREATE INDEX idx_reservasi_stok_pesanan_id
ON reservasi_stok(pesanan_id);

CREATE INDEX idx_reservasi_stok_stok_id
ON reservasi_stok(stok_id);

CREATE INDEX idx_riwayat_stok_stok_id
ON riwayat_stok(stok_id);

CREATE INDEX idx_riwayat_stok_user_id
ON riwayat_stok(user_id);

CREATE INDEX idx_stok_produk_id
ON stok(produk_id);

CREATE TABLE ai_analisis (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    user_id INTEGER NOT NULL,
    tipe_referensi TEXT NOT NULL,
    referensi_id INTEGER NOT NULL,
    jenis_analisis TEXT NOT NULL,
    hasil_analisis TEXT DEFAULT NULL,
    status TEXT DEFAULT 'diproses'
        CHECK (status IN ('diproses','selesai','gagal')),
    tanggal_analisis TEXT DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id)
        REFERENCES users(id) ON DELETE CASCADE
);

CREATE TABLE detail_pesanan (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    pesanan_id INTEGER NOT NULL,
    produk_id INTEGER NOT NULL,
    gudang_id INTEGER NOT NULL,
    distribusi_id INTEGER DEFAULT NULL,
    jumlah NUMERIC NOT NULL,
    harga_satuan NUMERIC NOT NULL,
    subtotal NUMERIC NOT NULL,
    FOREIGN KEY (gudang_id, produk_id)
        REFERENCES stok(gudang_id, produk_id),
    FOREIGN KEY (distribusi_id, pesanan_id)
        REFERENCES distribusi(id, pesanan_id),
    FOREIGN KEY (pesanan_id)
        REFERENCES pesanan(id) ON DELETE CASCADE
);

CREATE TABLE distribusi (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    pesanan_id INTEGER NOT NULL,
    kurir_id INTEGER DEFAULT NULL,
    alamat_tujuan TEXT NOT NULL,
    status TEXT DEFAULT 'disiapkan'
        CHECK (status IN ('disiapkan','dikirim','tiba')),
    estimasi_tiba TEXT DEFAULT NULL,
    tanggal_dikirim TEXT DEFAULT NULL,
    tanggal_diterima TEXT DEFAULT NULL,
    UNIQUE (id, pesanan_id),
    FOREIGN KEY (pesanan_id) REFERENCES pesanan(id),
    FOREIGN KEY (kurir_id) REFERENCES kurir(id)
);

CREATE TABLE distributor (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    user_id INTEGER NOT NULL UNIQUE,
    nama_perusahaan TEXT NOT NULL,
    alamat TEXT NOT NULL,
    kontak TEXT NOT NULL,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
);

CREATE TABLE gudang (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    distributor_id INTEGER NOT NULL,
    nama_gudang TEXT NOT NULL,
    lokasi TEXT NOT NULL,
    FOREIGN KEY (distributor_id) REFERENCES distributor(id)
);

CREATE TABLE kurir (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    user_id INTEGER NOT NULL UNIQUE,
    kendaraan TEXT NOT NULL,
    plat_nomor TEXT NOT NULL,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
);

CREATE TABLE panen (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    produk_id INTEGER NOT NULL,
    tanggal_panen TEXT NOT NULL,
    jumlah NUMERIC NOT NULL,
    satuan TEXT NOT NULL,
    kualitas TEXT DEFAULT NULL,
    FOREIGN KEY (produk_id) REFERENCES produk(id)
);

CREATE TABLE pembayaran (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    pesanan_id INTEGER NOT NULL UNIQUE,
    metode_pembayaran TEXT NOT NULL,
    jumlah_bayar NUMERIC NOT NULL,
    status TEXT DEFAULT 'pending'
        CHECK (status IN ('pending','lunas','gagal')),
    tanggal_bayar TEXT DEFAULT NULL,
    FOREIGN KEY (pesanan_id) REFERENCES pesanan(id)
);

CREATE TABLE pembeli (
        id INTEGER PRIMARY KEY AUTOINCREMENT,
        user_id INTEGER NOT NULL UNIQUE,
        alamat TEXT NOT NULL,
        kontak TEXT NOT NULL,
        FOREIGN KEY (user_id)
            REFERENCES users(id)
            ON DELETE CASCADE
    );

CREATE TABLE pesanan (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    pembeli_id INTEGER NOT NULL,
    tanggal_pesanan TEXT DEFAULT CURRENT_TIMESTAMP,
    total_harga NUMERIC NOT NULL,
    status TEXT DEFAULT 'menunggu_pembayaran'
        CHECK (
            status IN (
                'menunggu_pembayaran',
                'diproses',
                'dikirim',
                'selesai',
                'dibatalkan',
                'kadaluarsa'
            )
        ),
    FOREIGN KEY (pembeli_id) REFERENCES users(id)
);

CREATE TABLE petani (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    user_id INTEGER NOT NULL UNIQUE,
    alamat TEXT NOT NULL,
    kontak TEXT NOT NULL,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
);

CREATE TABLE produk (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    petani_id INTEGER NOT NULL,
    nama_produk TEXT NOT NULL,
    kategori TEXT NOT NULL,
    harga_jual NUMERIC NOT NULL, kualitas TEXT DEFAULT 'Grade A', satuan TEXT DEFAULT 'kg', foto_path TEXT,
    FOREIGN KEY (petani_id) REFERENCES petani(id)
);

CREATE TABLE reservasi_stok (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    pesanan_id INTEGER NOT NULL,
    stok_id INTEGER NOT NULL,
    jumlah_reservasi NUMERIC NOT NULL,
    batas_waktu TEXT NOT NULL,
    status TEXT DEFAULT 'aktif'
        CHECK (
            status IN (
                'aktif',
                'dikonfirmasi',
                'dibatalkan',
                'kadaluarsa'
            )
        ),
    FOREIGN KEY (pesanan_id)
        REFERENCES pesanan(id) ON DELETE CASCADE,
    FOREIGN KEY (stok_id) REFERENCES stok(id)
);

CREATE TABLE riwayat_stok (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    stok_id INTEGER NOT NULL,
    user_id INTEGER NOT NULL,
    jenis_mutasi TEXT NOT NULL
        CHECK (
            jenis_mutasi IN (
                'masuk',
                'keluar',
                'penyesuaian',
                'reservasi',
                'batal_reservasi'
            )
        ),
    stok_fisik_sebelum NUMERIC NOT NULL,
    jumlah_mutasi NUMERIC NOT NULL,
    stok_fisik_sesudah NUMERIC NOT NULL,
    keterangan_mutasi TEXT DEFAULT NULL,
    tanggal TEXT DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (stok_id) REFERENCES stok(id),
    FOREIGN KEY (user_id) REFERENCES users(id)
);

CREATE TABLE sqlite_sequence(name,seq);

CREATE TABLE stok (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    gudang_id INTEGER NOT NULL,
    produk_id INTEGER NOT NULL,
    jumlah_fisik NUMERIC NOT NULL DEFAULT 0,
    jumlah_dipesan NUMERIC NOT NULL DEFAULT 0,
    stok_minimum NUMERIC NOT NULL DEFAULT 0,
    UNIQUE (gudang_id, produk_id),
    FOREIGN KEY (gudang_id) REFERENCES gudang(id),
    FOREIGN KEY (produk_id) REFERENCES produk(id)
);

CREATE TABLE users (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    nama TEXT NOT NULL,
    email TEXT NOT NULL COLLATE NOCASE UNIQUE,
    password TEXT NOT NULL,
    role TEXT NOT NULL CHECK (
        role IN ('admin','petani','distributor','kurir','pembeli')
    ),
    created_at TEXT DEFAULT CURRENT_TIMESTAMP
, password_salt BLOB);
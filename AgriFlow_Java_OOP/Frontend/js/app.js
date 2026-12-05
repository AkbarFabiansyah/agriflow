import { Admin, Petani, Distributor, Konsumen } from "./models/User.js";
import { Produk } from "./models/Produk.js";
import {
  Panen,
  Gudang,
  Stok,
  Pesanan,
  Distribusi,
  Pembayaran
} from "./models/Transaksi.js";

const API_URL = "http://127.0.0.1:8090/api";

class AgriFlowApp {

  constructor() {
    this.user = new Admin(
      1,
      "Admin AgriFlow",
      "admin@agriflow.id",
      "admin123",
      "08123456789"
    );

    this.data = {
      produk: [],
      panen: [
        new Panen(1, "2026-12-02", 250, "Grade A"),
        new Panen(2, "2026-12-01", 180, "Grade B")
      ],
      gudang: [
        new Gudang(1, "Gudang Utama", "Cirebon"),
        new Gudang(2, "Gudang Timur", "Indramayu")
      ],
      stok: [
        new Stok(1, 850, "Tersedia", "2026-12-03"),
        new Stok(2, 120, "Menipis", "2026-12-03"),
        new Stok(3, 430, "Tersedia", "2026-12-02")
      ],
      pesanan: [
        new Pesanan(1001, "2026-12-03", 275000, "Diproses"),
        new Pesanan(1002, "2026-12-02", 145000, "Menunggu"),
        new Pesanan(1003, "2026-12-01", 320000, "Selesai")
      ],
      distribusi: [
        new Distribusi(501, "Kejaksan, Cirebon", "2026-12-03", "Dalam Perjalanan"),
        new Distribusi(502, "Sumber, Cirebon", "2026-12-02", "Selesai")
      ],
      pembayaran: [
        new Pembayaran(701, "2026-12-03", 275000, "Transfer", "Terverifikasi"),
        new Pembayaran(702, "2026-12-02", 145000, "QRIS", "Menunggu")
      ],
      pengguna: [
        this.user,
        new Petani(2, "Budi Santoso", "budi@mail.com", "", "0812"),
        new Distributor(3, "Mitra Tani", "mitra@mail.com", "", "0813"),
        new Konsumen(4, "Siti Aminah", "siti@mail.com", "", "0814")
      ]
    };

    this.page = "dashboard";
    this.search = "";
    this.content = document.querySelector("#content");

    this.init();
  }

  // =========================================
  // INISIALISASI APLIKASI
  // =========================================

  async init() {
    try {
      await this.loadProduk();
      console.info("Produk berhasil dimuat dari Backend Java.");
    } catch (error) {
      console.error("Koneksi backend gagal:", error);

      alert(
        "Backend Java belum terhubung. " +
        "Pastikan ApiServer berjalan di port 8090."
      );
    }

    this.bindEvents();
    this.render();
  }

  // =========================================
  // KONEKSI BACKEND
  // =========================================

  async loadProduk() {
    const response = await fetch(`${API_URL}/produk`);

    if (!response.ok) {
      throw new Error("Gagal mengambil data produk dari server.");
    }

    const data = await response.json();

    this.data.produk = data.map(p =>
      new Produk(
        p.id,
        p.namaProduk,
        p.kategori,
        Number(p.harga),
        p.kualitas,
        p.satuan
      )
    );
  }

  async tambahProdukAPI(dataProduk) {
    const response = await fetch(`${API_URL}/produk`, {
      method: "POST",
      headers: {
        "Content-Type": "application/json"
      },
      body: JSON.stringify(dataProduk)
    });

    const result = await response.json();

    if (!response.ok) {
      throw new Error(result.error || "Gagal menambahkan produk.");
    }

    await this.loadProduk();

    return result;
  }

  async editProdukAPI(id, dataProduk) {
    const response = await fetch(`${API_URL}/produk/${id}`, {
        method: "PUT",
        headers: {
            "Content-Type": "application/json"
        },
        body: JSON.stringify(dataProduk)
    });

    const result = await response.json();

    if (!response.ok) {
        throw new Error(result.error || "Gagal mengubah produk.");
    }

    await this.loadProduk();

    return result;
}

  // =========================================
  // EVENT LISTENER
  // =========================================

  bindEvents() {
    document.querySelectorAll(".nav-link").forEach(btn => {
      btn.addEventListener("click", () => {
        this.navigate(btn.dataset.page);
      });
    });

    document.querySelector("#mobileMenu").addEventListener("click", () => {
      document.querySelector("#sidebar").classList.toggle("open");
    });

    document.querySelector("#logoutBtn").addEventListener("click", () => {
      alert("Sesi demo berhasil diakhiri.");
    });

    document.querySelector("#closeModal").addEventListener("click", () => {
      this.closeModal();
    });

    document.querySelector("#cancelModal").addEventListener("click", () => {
      this.closeModal();
    });

    document.querySelector("#modalBackdrop").addEventListener("click", e => {
      if (e.target.id === "modalBackdrop") {
        this.closeModal();
      }
    });

    document.querySelector("#dataForm").addEventListener("submit", e => {
      this.saveForm(e);
    });

    document.querySelector("#todayDate").textContent =
      new Intl.DateTimeFormat("id-ID", {
        day: "numeric",
        month: "long",
        year: "numeric"
      }).format(new Date());
  }

  // =========================================
  // NAVIGASI
  // =========================================

  navigate(page) {
    this.page = page;
    this.search = "";

    document.querySelectorAll(".nav-link").forEach(btn => {
      btn.classList.toggle("active", btn.dataset.page === page);
    });

    document.querySelector("#sidebar").classList.remove("open");

    this.render();
  }

  pageName() {
    return {
      dashboard: "Dashboard",
      produk: "Produk",
      panen: "Data Panen",
      gudang: "Gudang & Stok",
      pesanan: "Pesanan",
      distribusi: "Distribusi",
      pembayaran: "Pembayaran",
      pengguna: "Pengguna",
      laporan: "Laporan"
    }[this.page];
  }

  // =========================================
  // RENDER HALAMAN
  // =========================================

  render() {
    document.querySelector("#breadcrumb").textContent =
      this.pageName();

    document.querySelector("#pageHeading").textContent =
      this.page === "dashboard"
        ? "Dashboard Overview"
        : this.pageName();

    const views = {
      dashboard: () => this.dashboard(),

      produk: () => this.tablePage(
        "produk",
        "Daftar Produk",
        ["ID", "Nama Produk", "Kategori", "Harga", "Kualitas", "Satuan"],
        ["id", "namaProduk", "kategori", "harga", "kualitas", "satuan"],
        ["namaProduk", "kategori", "harga", "kualitas", "satuan"]
      ),

      panen: () => this.tablePage(
        "panen",
        "Riwayat Panen",
        ["ID", "Tanggal Panen", "Jumlah (kg)", "Kualitas"],
        ["idPanen", "tanggalPanen", "jumlahPanen", "kualitas"],
        ["tanggalPanen", "jumlahPanen", "kualitas"]
      ),

      gudang: () => this.tablePage(
        "stok",
        "Ringkasan Stok",
        ["ID", "Jumlah", "Status", "Terakhir Update"],
        ["idStok", "jumlah", "status", "tanggalUpdate"],
        ["jumlah", "status", "tanggalUpdate"]
      ),

      pesanan: () => this.tablePage(
        "pesanan",
        "Daftar Pesanan",
        ["ID Pesanan", "Tanggal", "Total Harga", "Status"],
        ["idPesanan", "tanggalPesanan", "totalHarga", "status"],
        ["tanggalPesanan", "totalHarga", "status"]
      ),

      distribusi: () => this.tablePage(
        "distribusi",
        "Data Distribusi",
        ["ID", "Alamat Tujuan", "Tanggal Kirim", "Status"],
        ["idDistribusi", "alamatTujuan", "tanggalKirim", "status"],
        ["alamatTujuan", "tanggalKirim", "status"]
      ),

      pembayaran: () => this.tablePage(
        "pembayaran",
        "Riwayat Pembayaran",
        ["ID", "Tanggal", "Jumlah Bayar", "Metode", "Status"],
        ["idPembayaran", "tanggalPembayaran", "jumlahBayar", "metode", "status"],
        ["tanggalPembayaran", "jumlahBayar", "metode", "status"]
      ),

      pengguna: () => this.tablePage(
        "pengguna",
        "Daftar Pengguna",
        ["ID", "Nama", "Email", "Role"],
        ["id", "nama", "email", "role"],
        ["nama", "email", "role"]
      ),

      laporan: () => this.reports()
    };

    this.content.innerHTML = views[this.page]();

    const search = document.querySelector("#tableSearch");

    if (search) {
      search.addEventListener("input", e => {
        this.search = e.target.value.toLowerCase();
        this.renderTableRows();
      });
    }

    const add = document.querySelector("#addButton");

    if (add) {
      add.addEventListener("click", () => this.openForm());
    }

    this.renderTableRows();
  }

  // =========================================
  // DASHBOARD
  // =========================================

  dashboard() {
    const total = this.data.produk.length;

    const order = this.data.pesanan.length;

    const stock = this.data.stok.reduce(
      (s, x) => s + x.jumlah,
      0
    );

    const revenue = this.data.pesanan
      .filter(x => x.status === "Selesai")
      .reduce((s, x) => s + x.totalHarga, 0);

    return `
      <div class="welcome">
        <div>
          <h2>Selamat datang, ${this.user.nama} 👋</h2>
          <p>Berikut ringkasan aktivitas pertanian hari ini.</p>
        </div>

        <button class="btn btn-primary"
          onclick="document.querySelector('[data-page=produk]').click()">
          ＋ Kelola Produk
        </button>
      </div>

      <div class="stats-grid">
        ${this.stat("▤", "Total Produk", total, "Produk terdaftar")}
        ${this.stat("🛒", "Total Pesanan", order, "Pesanan tercatat")}
        ${this.stat("▥", "Total Stok", stock.toLocaleString("id-ID") + " kg", "Akumulasi persediaan")}
        ${this.stat("↗", "Pendapatan", this.money(revenue), "Dari pesanan selesai")}
      </div>

      <div class="dashboard-grid">

        <div class="panel">
          <div class="panel-head">
            <h3>Aktivitas Panen</h3>
            <span>Ringkasan mingguan</span>
          </div>

          <div class="chart">
            ${[48, 72, 55, 90, 66, 82, 60].map((v, i) => `
              <div class="bar-group">
                <div class="bar" style="height:${v}%"></div>
                <div class="bar-label">
                  ${["Sen", "Sel", "Rab", "Kam", "Jum", "Sab", "Min"][i]}
                </div>
              </div>
            `).join("")}
          </div>
        </div>

        <div class="panel">
          <div class="panel-head">
            <h3>Aktivitas Terbaru</h3>
            <span>Hari ini</span>
          </div>

          <div class="activity">
            <div class="activity-item">
              <div class="activity-dot"></div>
              <div>
                <b>Pesanan #1001 sedang diproses</b>
                <small>Pesanan baru masuk ke sistem</small>
              </div>
            </div>

            <div class="activity-item">
              <div class="activity-dot"></div>
              <div>
                <b>Pembayaran #701 terverifikasi</b>
                <small>Metode pembayaran transfer</small>
              </div>
            </div>

            <div class="activity-item">
              <div class="activity-dot"></div>
              <div>
                <b>Stok gudang diperbarui</b>
                <small>Data persediaan berhasil dicatat</small>
              </div>
            </div>
          </div>
        </div>

      </div>

      <div class="panel">
        <div class="panel-head">
          <h3>Produk Terbaru</h3>
          <span>Data produk AgriFlow</span>
        </div>

        ${this.productPreview()}
      </div>
    `;
  }

  stat(icon, label, value, foot) {
    return `
      <div class="stat-card">
        <div class="stat-top">
          <span>${label}</span>
          <div class="stat-icon">${icon}</div>
        </div>

        <div class="stat-value">${value}</div>

        <div class="stat-foot">
          <span class="positive">●</span> ${foot}
        </div>
      </div>
    `;
  }

  productPreview() {
    return `
      <div class="table-wrap">
        <table class="data-table">
          <thead>
            <tr>
              <th>PRODUK</th>
              <th>KATEGORI</th>
              <th>HARGA</th>
              <th>KUALITAS</th>
            </tr>
          </thead>

          <tbody>
            ${this.data.produk.slice(0, 4).map(p => `
              <tr>
                <td>
                  <div class="product-cell">
                    <div class="product-thumb">🌱</div>
                    ${p.namaProduk}
                  </div>
                </td>
                <td>${p.kategori}</td>
                <td>${this.money(p.harga)}</td>
                <td>
                  <span class="status">${p.kualitas}</span>
                </td>
              </tr>
            `).join("")}
          </tbody>
        </table>
      </div>
    `;
  }

  // =========================================
  // TABEL DATA
  // =========================================

  tablePage(key, title, headers, fields, formFields) {
    this.currentTable = {
      key,
      headers,
      fields,
      formFields
    };

    return `
      <div class="welcome">
        <div>
          <h2>${title}</h2>
          <p>Kelola dan pantau data ${title.toLowerCase()} dalam satu tempat.</p>
        </div>

        <button class="btn btn-primary" id="addButton">
          ＋ Tambah Data
        </button>
      </div>

      <div class="panel">
        <div class="page-toolbar">
          <div class="search-box">
            ⌕
            <input id="tableSearch" placeholder="Cari data...">
          </div>

          <span class="date-chip">
            ${this.data[key].length} data tersimpan
          </span>
        </div>

        <div class="table-wrap">
          <table class="data-table">
            <thead>
              <tr>
                ${headers.map(h => `<th>${h.toUpperCase()}</th>`).join("")}
                <th>AKSI</th>
              </tr>
            </thead>

            <tbody id="tableRows"></tbody>
          </table>
        </div>
      </div>
    `;
  }

  
renderTableRows() {
    const body = document.querySelector("#tableRows");

    if (!body || !this.currentTable) return;

    const { key, fields } = this.currentTable;

    // Filter data berdasarkan pencarian
    const rows = this.data[key].filter(item =>
        fields.some(field =>
            String(item[field] ?? "")
                .toLowerCase()
                .includes(this.search)
        )
    );

    // Tampilkan data ke tabel
    body.innerHTML = rows.length
        ? rows.map(item => `
            <tr>
                ${fields.map(field => {
                    const value = item[field];

                    // Format nominal Rupiah
                    if (
                        ["harga", "totalHarga", "jumlahBayar"].includes(field)
                    ) {
                        return `<td>${this.money(value)}</td>`;
                    }

                    // Format status
                    if (field === "status") {
                        return `
                            <td>
                                <span class="status ${
                                    ["Menunggu", "Menipis", "Diproses"].includes(value)
                                        ? "pending"
                                        : value === "Dibatalkan"
                                            ? "cancel"
                                            : ""
                                }">
                                    ${value ?? "-"}
                                </span>
                            </td>
                        `;
                    }

                    // Kolom lainnya (ID, tanggal, nama, dll.)
                    return `<td>${value ?? "-"}</td>`;

                }).join("")}

                <td>
                    ${
                        key === "produk"
                            ? `
                                <button
                                    class="btn btn-light"
                                    data-edit="${item.id}">
                                    Edit
                                </button>
                            `
                            : ""
                    }

                    <button
                        class="btn btn-light"
                        data-delete="${item[fields[0]]}">
                        Hapus
                    </button>
                </td>
            </tr>
        `).join("")
        : `
            <tr>
                <td colspan="${fields.length + 1}" class="empty-state">
                    Data tidak ditemukan.
                </td>
            </tr>
        `;

    // Event tombol Edit Produk
    body.querySelectorAll("[data-edit]").forEach(btn => {
        btn.addEventListener("click", () => {
            this.openEditProduk(btn.dataset.edit);
        });
    });

    // Event tombol Hapus
    body.querySelectorAll("[data-delete]").forEach(btn => {
        btn.addEventListener("click", () => {
            this.deleteItem(
                key,
                fields[0],
                btn.dataset.delete
            );
        });
    });
}


  // =========================================
  // FORM TAMBAH DATA
  // =========================================

  openForm() {
    const { key, formFields } = this.currentTable;

    this.formKey = key;
    this.editingId = null;

    const labels = {
      namaProduk: "Nama Produk",
      kategori: "Kategori",
      harga: "Harga",
      kualitas: "Kualitas",
      satuan: "Satuan",
      tanggalPanen: "Tanggal Panen",
      jumlahPanen: "Jumlah Panen (kg)",
      jumlah: "Jumlah Stok",
      status: "Status",
      tanggalUpdate: "Tanggal Update",
      tanggalPesanan: "Tanggal Pesanan",
      totalHarga: "Total Harga",
      alamatTujuan: "Alamat Tujuan",
      tanggalKirim: "Tanggal Kirim",
      tanggalPembayaran: "Tanggal Pembayaran",
      jumlahBayar: "Jumlah Bayar",
      metode: "Metode Pembayaran",
      nama: "Nama Pengguna",
      email: "Email",
      role: "Role"
    };

    document.querySelector("#modalTitle").textContent =
      "Tambah " + this.pageName();

    document.querySelector("#formFields").innerHTML =
      formFields.map(field => `
        <div class="field">
          <label>${labels[field] || field}</label>

          <input
            name="${field}"
            required
            ${
              field.toLowerCase().includes("tanggal")
                ? "type=date"
                : field.toLowerCase().includes("jumlah") ||
                  field.toLowerCase().includes("harga")
                  ? "type=number min=0"
                  : field === "email"
                    ? "type=email"
                    : ""
            }
            placeholder="Masukkan ${labels[field] || field}"
          >
        </div>
      `).join("");

    document.querySelector("#modalBackdrop").classList.remove("hidden");
  }

  openEditProduk(id) {
    const produk = this.data.produk.find(
        p => String(p.id) === String(id)
    );

    if (!produk) {
        alert("Produk tidak ditemukan.");
        return;
    }

    this.formKey = "produk";
    this.editingId = produk.id;

    document.querySelector("#modalTitle").textContent = "Edit Produk";

    const fields = {
        namaProduk: produk.namaProduk,
        kategori: produk.kategori,
        harga: produk.harga,
        kualitas: produk.kualitas,
        satuan: produk.satuan
    };

    const labels = {
        namaProduk: "Nama Produk",
        kategori: "Kategori",
        harga: "Harga",
        kualitas: "Kualitas",
        satuan: "Satuan"
    };

    document.querySelector("#formFields").innerHTML =
        Object.entries(fields).map(([key, value]) => `
            <div class="field">
                <label>${labels[key]}</label>
                <input
                    name="${key}"
                    value="${String(value).replace(/"/g, "&quot;")}"
                    ${key === "harga" ? 'type="number" min="0"' : ""}
                    required
                >
            </div>
        `).join("");

    document.querySelector("#modalBackdrop").classList.remove("hidden");
}

  // =========================================
  // SIMPAN DATA
  // =========================================

  
async saveForm(e) {
    e.preventDefault();

    const values = Object.fromEntries(
        new FormData(e.target).entries()
    );

    const key = this.formKey;
    const id = Date.now();

    // Produk menggunakan Backend Java
    if (key === "produk") {
        const dataProduk = {
            namaProduk: values.namaProduk,
            kategori: values.kategori,
            harga: Number(values.harga),
            kualitas: values.kualitas,
            satuan: values.satuan
        };

        try {
            if (this.editingId !== undefined && this.editingId !== null) {
                // UPDATE PRODUK
                await this.editProdukAPI(
                    this.editingId,
                    dataProduk
                );

                alert("Produk berhasil diperbarui!");
            } else {
                // TAMBAH PRODUK
                await this.tambahProdukAPI(dataProduk);

                alert("Produk berhasil ditambahkan!");
            }

            this.editingId = null;

        } catch (error) {
            alert("Gagal menyimpan produk: " + error.message);
            return;
        }

    } else {
        // Data selain produk masih menggunakan data demo
        const constructors = {
            panen: () => new Panen(
                id,
                values.tanggalPanen,
                values.jumlahPanen,
                values.kualitas
            ),

            stok: () => new Stok(
                id,
                values.jumlah,
                values.status,
                values.tanggalUpdate
            ),

            pesanan: () => new Pesanan(
                id,
                values.tanggalPesanan,
                values.totalHarga,
                values.status || "Menunggu"
            ),

            distribusi: () => new Distribusi(
                id,
                values.alamatTujuan,
                values.tanggalKirim,
                values.status || "Diproses"
            ),

            pembayaran: () => new Pembayaran(
                id,
                values.tanggalPembayaran,
                values.jumlahBayar,
                values.metode,
                values.status || "Menunggu"
            ),

            pengguna: () => ({
                id,
                nama: values.nama,
                email: values.email,
                role: values.role
            })
        };

        this.data[key].push(constructors[key]());
    }

    this.closeModal();
    this.render();
}


  // =========================================
  // HAPUS DATA
  // =========================================

  async deleteItem(key, idField, id) {
    if (!confirm("Yakin ingin menghapus data ini?")) {
      return;
    }

    if (key === "produk") {
      try {
        await this.hapusProdukAPI(id);

      } catch (error) {
        alert("Gagal menghapus produk: " + error.message);
        return;
      }

    } else {
      this.data[key] = this.data[key].filter(
        item => String(item[idField]) !== String(id)
      );
    }

    this.render();
  }

  // =========================================
  // TUTUP MODAL
  // =========================================

  closeModal() {
    document.querySelector("#modalBackdrop").classList.add("hidden");
    document.querySelector("#dataForm").reset();
  }

  // =========================================
  // LAPORAN
  // =========================================

  reports() {
    const revenue = this.data.pesanan.reduce(
      (s, p) => s + p.totalHarga,
      0
    );

    return `
      <div class="welcome">
        <div>
          <h2>Laporan AgriFlow</h2>
          <p>Ringkasan data operasional sistem pertanian.</p>
        </div>
      </div>

      <div class="stats-grid">
        ${this.stat("▤", "Produk", this.data.produk.length, "Jenis produk")}

        ${this.stat(
          "♧",
          "Panen",
          this.data.panen.reduce((s, p) => s + p.jumlahPanen, 0) + " kg",
          "Total hasil panen"
        )}

        ${this.stat(
          "🛒",
          "Pesanan",
          this.data.pesanan.length,
          "Transaksi tercatat"
        )}

        ${this.stat(
          "↗",
          "Nilai Pesanan",
          this.money(revenue),
          "Akumulasi pesanan"
        )}
      </div>

      <div class="panel">
        <div class="panel-head">
          <h3>Ringkasan Sistem</h3>
          <span>Data saat ini</span>
        </div>

        <p style="color:#78867d;font-size:12px;line-height:1.8">
          AgriFlow mengelola ${this.data.produk.length} produk,
          ${this.data.pengguna.length} pengguna,
          ${this.data.pesanan.length} pesanan,
          dan ${this.data.distribusi.length} aktivitas distribusi.
          Data selain produk masih merupakan data demo.
        </p>
      </div>
    `;
  }

  // =========================================
  // FORMAT RUPIAH
  // =========================================

  money(value) {
    return new Intl.NumberFormat("id-ID", {
      style: "currency",
      currency: "IDR",
      maximumFractionDigits: 0
    }).format(Number(value) || 0);
  }
}

new AgriFlowApp();
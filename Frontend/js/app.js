import { Admin } from "./models/Admin.js";
import { Petani } from "./models/Petani.js";
import { Distributor } from "./models/Distributor.js";
import { Konsumen } from "./models/Konsumen.js";
import { Produk } from "./models/Produk.js";
import {
  Panen,
  Gudang,
  Stok,
  Pesanan,
  Distribusi,
  Pembayaran
} from "./models/Transaksi.js";

const IS_LOCAL =
  window.location.hostname === "localhost" ||
  window.location.hostname === "127.0.0.1";

const API_URL = IS_LOCAL
  ? "http://127.0.0.1:8090/api"
  : "https://URL-BACKEND-RENDER-KAMU.onrender.com/api";

class AgriFlowApp {

  constructor() {
    this.user = null;
    this.token = sessionStorage.getItem("agriflow_token");
    this.cart = [];
    this.orders = [];
    this.aiMessages = [];
    this.aiLoading = false;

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
      new Petani(2, "Budi Santoso", "budi@mail.com", "", "0812"),
      new Distributor(3, "Mitra Tani", "mitra@mail.com", "", "0813"),
      new Konsumen(4, "Siti Aminah", "siti@mail.com", "", "0814")
    ]
    };

    this.page = "dashboard";
    this.search = "";
    this.loadCartState();
    this.content = document.querySelector("#content");

    this.init();
  }

  // =========================================
  // INISIALISASI APLIKASI
  // =========================================

  async init() {
  this.bindEvents();

  if (this.token) {
    try {
      const response = await fetch(`${API_URL}/auth/me`, {
        headers: {
          Authorization: `Bearer ${this.token}`
        }
      });

      if (!response.ok) {
        throw new Error("Sesi login sudah tidak berlaku.");
      }

      const result = await response.json();

      this.user = this.buatObjekUser(result.user);
      this.loadCartState();

      this.updateProfilSidebar();

      await this.loadProduk();

      this.render();
      return;

    } catch (error) {
      console.warn("Sesi tidak valid:", error);

      sessionStorage.removeItem("agriflow_token");
      this.token = null;
      this.user = null;
    }
  }

  this.tampilkanLogin();
}

  // =========================================
  // KONEKSI BACKEND
  // =========================================

  async loadProduk() {
    const response = await fetch(`${API_URL}/produk`, {
      headers: this.token
        ? { "Authorization": `Bearer ${this.token}` }
        : {}
    });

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
        p.satuan,
        p.fotoPath || ""
      )
    );
  }

  

async tambahProdukAPI(dataProduk) {
    const response = await fetch(`${API_URL}/produk`, {
        method: "POST",
        headers: {
            "Authorization": `Bearer ${this.token}`
        },
        body: dataProduk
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
      headers: { "Authorization": `Bearer ${this.token}` },
      body: dataProduk
    });
    const result = await response.json();
    if (!response.ok) throw new Error(result.error || "Gagal mengubah produk.");
    await this.loadProduk();
    return result;
  }

  async hapusProdukAPI(id) {
    const response = await fetch(`${API_URL}/produk/${id}`, {
      method: "DELETE",
      headers: { "Authorization": `Bearer ${this.token}` }
    });
    const result = await response.json();
    if (!response.ok) throw new Error(result.error || "Gagal menghapus produk.");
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
  if (confirm("Yakin ingin keluar dari AgriFlow?")) {
    this.logoutAPI();
  }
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
      keranjang: "Keranjang Belanja",
      pengguna: "Pengguna",
      laporan: "Laporan",
      ai: "Asisten AI AgriFlow"
    }[this.page];
  }

  // =========================================
  // RENDER HALAMAN
  // =========================================

  render() {
    this.applyRoleNavigation();
    document.querySelector("#breadcrumb").textContent =
      this.pageName();

    document.querySelector("#pageHeading").textContent =
      this.page === "dashboard"
        ? "Dashboard Overview"
        : this.pageName();

    const views = {
      dashboard: () => this.dashboard(),

      produk: () => this.produkPage(),
      keranjang: () => this.keranjangPage(),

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

      pesanan: () => String(this.user?.role || "").toLowerCase() === "konsumen"
        ? this.pesananKonsumenPage()
        : this.tablePage(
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

      laporan: () => this.reports(),
      ai: () => this.aiPage()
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

    const productSearch = document.querySelector("#produkSearch");
    if (productSearch) {
      productSearch.addEventListener("input", () => this.renderProdukCards());
    }
    const categoryFilter = document.querySelector("#kategoriFilter");
    if (categoryFilter) {
      categoryFilter.addEventListener("change", () => this.renderProdukCards());
    }
    document.querySelectorAll("[data-page-back]").forEach(btn => btn.addEventListener("click", () => this.navigate(btn.dataset.pageBack)));
    const checkoutForm = document.querySelector("#checkoutForm");
    if (checkoutForm) checkoutForm.addEventListener("submit", e => this.prosesCheckout(e));
    document.querySelectorAll("[data-cart-add]").forEach(btn => btn.addEventListener("click", () => this.tambahKeKeranjang(btn.dataset.cartAdd)));
    document.querySelectorAll("[data-cart-remove]").forEach(btn => btn.addEventListener("click", () => this.hapusDariKeranjang(btn.dataset.cartRemove)));
    document.querySelectorAll("[data-cart-minus]").forEach(btn => btn.addEventListener("click", () => this.ubahJumlahKeranjang(btn.dataset.cartMinus, -1)));
    document.querySelectorAll("[data-cart-plus]").forEach(btn => btn.addEventListener("click", () => this.ubahJumlahKeranjang(btn.dataset.cartPlus, 1)));
    const checkoutButton = document.querySelector("#goCheckout");
    if (checkoutButton) checkoutButton.addEventListener("click", () => this.tampilkanCheckout());

    const aiForm = document.querySelector("#aiForm");
    if (aiForm) aiForm.addEventListener("submit", e => this.tanyaAI(e));

    document.querySelectorAll("[data-ai-suggestion]").forEach(button => {
      button.addEventListener("click", () => {
        const prompt = document.querySelector("#aiPrompt");
        if (prompt) {
          prompt.value = button.dataset.aiSuggestion;
          prompt.focus();
        }
      });
    });

    const clearAiChat = document.querySelector("#clearAiChat");
    if (clearAiChat) clearAiChat.addEventListener("click", () => {
      this.aiMessages = [];
      this.render();
    });

    this.renderProdukCards();
    this.renderTableRows();
  }

  // =========================================
  // KATALOG PRODUK / MARKETPLACE
  // =========================================

  produkPage() {
    const role = String(this.user?.role || "").toLowerCase();
    const isPetani = role === "petani";
    this.currentTable = {
      key: "produk",
      headers: [],
      fields: ["namaProduk", "kategori", "harga", "kualitas", "satuan"],
      formFields: ["namaProduk", "kategori", "harga", "kualitas", "satuan"]
    };
    const categories = [...new Set(this.data.produk.map(p => p.kategori).filter(Boolean))];
    return `
      <section class="market-hero">
        <div>
          <span class="market-eyebrow">AGRIFLOW MARKETPLACE</span>
          <h2>Hasil tani segar, langsung dari petani.</h2>
          <p>Temukan produk pertanian pilihan dari mitra petani AgriFlow.</p>
        </div>
        <div class="market-hero-art" aria-hidden="true">🌾🥬🍅</div>
      </section>
      <div class="market-heading">
        <div><h2>Jelajahi Produk</h2><p>Pilihan hasil pertanian untuk kebutuhanmu.</p></div>
        ${isPetani ? '<button class="btn btn-primary" id="addButton">＋ Jual Produk</button>' : ''}
      </div>
      <div class="market-toolbar">
        <label class="market-search">⌕ <input id="produkSearch" placeholder="Cari sayur, buah, beras..." autocomplete="off"></label>
        <select id="kategoriFilter" aria-label="Filter kategori">
          <option value="">Semua Kategori</option>
          ${categories.map(c => `<option value="${this.escapeHTML(c)}">${this.escapeHTML(c)}</option>`).join("")}
        </select>
        <span class="market-count">${this.data.produk.length} produk</span>
      </div>
      <div id="produkCards" class="product-grid"></div>
    `;
  }

  renderProdukCards() {
    const container = document.querySelector("#produkCards");
    if (!container) return;
    const query = (document.querySelector("#produkSearch")?.value || "").trim().toLowerCase();
    const category = document.querySelector("#kategoriFilter")?.value || "";
    const role = String(this.user?.role || "").toLowerCase();
    const isPetani = role === "petani";
    const isKonsumen = role === "konsumen";
    const products = this.data.produk.filter(p => {
      const matchesQuery = [p.namaProduk, p.kategori, p.kualitas].some(v => String(v || "").toLowerCase().includes(query));
      return matchesQuery && (!category || p.kategori === category);
    });
    container.innerHTML = products.length ? products.map(p => {
      const photo = p.fotoPath ? `${API_URL.replace(/\/api$/, "")}${p.fotoPath}` : "";
      const image = photo
        ? `<img src="${this.escapeHTML(photo)}" alt="${this.escapeHTML(p.namaProduk)}" loading="lazy" onerror="this.parentElement.innerHTML='<span>🌱</span>'">`
        : `<span>🌱</span>`;
      return `
        <article class="market-product-card">
          <div class="market-product-image">${image}<span class="product-category">${this.escapeHTML(p.kategori || "Pertanian")}</span></div>
          <div class="market-product-info">
            <h3>${this.escapeHTML(p.namaProduk)}</h3>
            <div class="market-price">${this.money(p.harga)}</div>
            <div class="market-product-meta"><span>${this.escapeHTML(p.kualitas || "Kualitas pilihan")}</span><span> / ${this.escapeHTML(p.satuan || "kg")}</span></div>
            <div class="market-card-bottom"><span class="market-location">🌱 Mitra AgriFlow</span>
              ${isPetani ? `<div class="market-actions"><button class="btn btn-light" data-edit="${p.id}">Edit</button><button class="btn btn-light" data-delete="${p.id}">Hapus</button></div>` : isKonsumen ? `<button class="btn btn-primary" data-cart-add="${p.id}">＋ Keranjang</button>` : `<span class="market-stock">Tersedia</span>`}
            </div>
          </div>
        </article>`;
    }).join("") : `<div class="market-empty"><div>🥬</div><h3>Produk belum ditemukan</h3><p>Coba kata kunci atau kategori lainnya.</p></div>`;
    container.querySelectorAll("[data-edit]").forEach(btn => btn.addEventListener("click", () => this.openEditProduk(btn.dataset.edit)));
    container.querySelectorAll("[data-delete]").forEach(btn => btn.addEventListener("click", () => this.deleteItem("produk", "id", btn.dataset.delete)));
    container.querySelectorAll("[data-cart-add]").forEach(btn => btn.addEventListener("click", () => this.tambahKeKeranjang(btn.dataset.cartAdd)));
    const count = document.querySelector(".market-count");
    if (count) count.textContent = `${products.length} produk`;
  }

  // =========================================
  // KERANJANG DAN CHECKOUT KONSUMEN
  // =========================================

  get cartStorageKey() {
    return `agriflow_cart_${this.user?.id || "guest"}`;
  }

  loadCartState() {
    try {
      this.cart = JSON.parse(localStorage.getItem(this.cartStorageKey) || "[]");
      this.orders = JSON.parse(localStorage.getItem(`agriflow_orders_${this.user?.id || "guest"}`) || "[]");
    } catch {
      this.cart = [];
      this.orders = [];
    }
  }

  saveCartState() {
    localStorage.setItem(this.cartStorageKey, JSON.stringify(this.cart));
    localStorage.setItem(`agriflow_orders_${this.user?.id || "guest"}`, JSON.stringify(this.orders));
  }

  tambahKeKeranjang(id) {
    if (String(this.user?.role || "").toLowerCase() !== "konsumen") return;
    const produk = this.data.produk.find(p => String(p.id) === String(id));
    if (!produk) return alert("Produk tidak ditemukan.");
    const item = this.cart.find(x => String(x.produkId) === String(id));
    if (item) item.jumlah += 1;
    else this.cart.push({ produkId: produk.id, namaProduk: produk.namaProduk, harga: Number(produk.harga), satuan: produk.satuan || "kg", fotoPath: produk.fotoPath || "", jumlah: 1 });
    this.saveCartState();
    alert(`${produk.namaProduk} ditambahkan ke keranjang.`);
    this.render();
  }

  hapusDariKeranjang(id) {
    this.cart = this.cart.filter(x => String(x.produkId) !== String(id));
    this.saveCartState();
    this.render();
  }

  ubahJumlahKeranjang(id, delta) {
    const item = this.cart.find(x => String(x.produkId) === String(id));
    if (!item) return;
    item.jumlah += delta;
    if (item.jumlah <= 0) this.hapusDariKeranjang(id);
    else { this.saveCartState(); this.render(); }
  }

  hitungTotalKeranjang() {
    return this.cart.reduce((total, item) => total + Number(item.harga) * Number(item.jumlah), 0);
  }

  keranjangPage() {
    const total = this.hitungTotalKeranjang();
    return `<section class="cart-page"><div class="market-heading"><div><h2>Keranjang Belanja</h2><p>Periksa produk sebelum melanjutkan checkout.</p></div><button class="btn btn-light" data-page-back="produk">← Lanjut Belanja</button></div>
      ${this.cart.length ? `<div class="cart-list">${this.cart.map(item => `<article class="cart-item"><div class="cart-item-name"><b>${this.escapeHTML(item.namaProduk)}</b><small>${this.money(item.harga)} / ${this.escapeHTML(item.satuan)}</small></div><div class="cart-qty"><button data-cart-minus="${item.produkId}" aria-label="Kurangi">−</button><b>${item.jumlah}</b><button data-cart-plus="${item.produkId}" aria-label="Tambah">＋</button></div><strong>${this.money(item.harga * item.jumlah)}</strong><button class="btn btn-light" data-cart-remove="${item.produkId}">Hapus</button></article>`).join("")}</div><div class="cart-summary"><span>Total belanja</span><strong>${this.money(total)}</strong><button class="btn btn-primary" id="goCheckout">Lanjut ke Checkout</button></div>` : `<div class="market-empty"><div>🛒</div><h3>Keranjang masih kosong</h3><p>Yuk, pilih hasil tani segar dari katalog produk.</p></div>`}</section>`;
  }

  tampilkanCheckout() {
    if (!this.cart.length) return alert("Keranjang masih kosong.");
    const total = this.hitungTotalKeranjang();
    this.content.innerHTML = `<section class="checkout-page"><button class="btn btn-light" id="backToCart">← Kembali ke Keranjang</button><h2>Checkout</h2><p>Lengkapi informasi pengiriman dan pembayaran.</p><form id="checkoutForm" class="checkout-form"><label>Nama Penerima<input name="penerima" required maxlength="100" value="${this.escapeHTML(this.user?.nama || "")}"></label><label>Nomor Telepon<input name="telepon" type="tel" required pattern="[0-9+() -]{8,20}" placeholder="08xxxxxxxxxx"></label><label>Alamat Pengiriman<textarea name="alamat" required rows="3" placeholder="Nama jalan, nomor rumah, kecamatan, kota"></textarea></label><label>Metode Pembayaran<select name="metode" required><option value="">Pilih metode</option><option value="COD">Bayar di Tempat (COD)</option><option value="Transfer Bank">Transfer Bank</option><option value="QRIS">QRIS</option></select></label><div class="checkout-total"><span>Total pembayaran</span><strong>${this.money(total)}</strong></div><button class="btn btn-primary" type="submit">Buat Pesanan</button></form></section>`;
    document.querySelector("#backToCart").addEventListener("click", () => this.navigate("keranjang"));
    document.querySelector("#checkoutForm").addEventListener("submit", e => this.prosesCheckout(e));
  }

  prosesCheckout(e) {
    e.preventDefault();
    if (!this.cart.length) return alert("Keranjang masih kosong.");
    const form = new FormData(e.currentTarget);
    const order = { idPesanan: `AGR-${Date.now()}`, tanggalPesanan: new Date().toISOString(), items: this.cart.map(x => ({...x})), totalHarga: this.hitungTotalKeranjang(), penerima: form.get("penerima").trim(), telepon: form.get("telepon").trim(), alamat: form.get("alamat").trim(), metode: form.get("metode"), status: "Menunggu Pembayaran" };
    if (!order.penerima || !order.telepon || !order.alamat || !order.metode) return alert("Lengkapi seluruh informasi checkout.");
    this.orders.unshift(order);
    this.cart = [];
    this.saveCartState();
    this.page = "pesanan";
    alert(`Pesanan ${order.idPesanan} berhasil dibuat!`);
    this.render();
  }

  pesananKonsumenPage() {
    return `<section class="orders-page"><div class="market-heading"><div><h2>Pesanan Saya</h2><p>Pantau pesanan yang sudah kamu buat.</p></div><button class="btn btn-primary" data-page-back="produk">Belanja Produk</button></div>${this.orders.length ? this.orders.map(order => `<article class="order-card"><div class="order-head"><b>${this.escapeHTML(order.idPesanan)}</b><span>${this.escapeHTML(order.status)}</span></div><p>${new Date(order.tanggalPesanan).toLocaleString("id-ID")}</p><div>${order.items.map(item => `<div class="order-line"><span>${this.escapeHTML(item.namaProduk)} × ${item.jumlah}</span><b>${this.money(item.harga * item.jumlah)}</b></div>`).join("")}</div><div class="order-line"><span>${this.escapeHTML(order.metode)} · ${this.escapeHTML(order.alamat)}</span><strong>${this.money(order.totalHarga)}</strong></div></article>`).join("") : `<div class="market-empty"><div>📦</div><h3>Belum ada pesanan</h3><p>Pesanan yang kamu checkout akan muncul di sini.</p></div>`}</section>`;
  }

  // =========================================
  // ASISTEN AI GEMINI
  // =========================================

  aiPage() {
    const messages = this.aiMessages.length
      ? this.aiMessages.map(message => `
          <div class="ai-message ${message.role === "user" ? "ai-user" : "ai-assistant"}">
            <div class="ai-message-label">${message.role === "user" ? "Kamu" : "✦ AgriFlow AI"}</div>
            <div class="ai-message-text">${this.escapeHTML(message.text).replace(/\n/g, "<br>")}</div>
          </div>
        `).join("")
      : `<div class="ai-welcome">
          <div class="ai-welcome-icon">✦</div>
          <h3>Halo! Saya Asisten AI AgriFlow.</h3>
          <p>Tanyakan hal seputar budidaya, hasil panen, kualitas produk, stok, harga, pemasaran, atau distribusi pertanian.</p>
          <div class="ai-suggestions">
            <button type="button" data-ai-suggestion="Bagaimana cara menjaga kualitas sayuran setelah panen?">Menjaga kualitas panen</button>
            <button type="button" data-ai-suggestion="Apa saja faktor yang perlu diperhatikan saat menentukan harga jual hasil tani?">Menentukan harga jual</button>
            <button type="button" data-ai-suggestion="Bagaimana cara mengelola stok hasil pertanian agar tidak cepat rusak?">Mengelola stok pertanian</button>
          </div>
        </div>`;

    return `
      <section class="ai-page">
        <div class="ai-hero">
          <div>
            <span class="ai-eyebrow">GEMINI POWERED ASSISTANT</span>
            <h2>Asisten AI AgriFlow</h2>
            <p>Teman diskusi untuk membantu aktivitas dan pengelolaan pertanian.</p>
          </div>
          <div class="ai-hero-mark">✦</div>
        </div>
        <div class="ai-chat-panel">
          <div class="ai-chat-header">
            <div><b>✦ AgriFlow AI</b><small>Terhubung melalui backend Gemini</small></div>
            <button type="button" class="btn btn-light" id="clearAiChat">Hapus percakapan</button>
          </div>
          <div class="ai-messages" id="aiMessages">
            ${messages}
            ${this.aiLoading ? `<div class="ai-message ai-assistant"><div class="ai-message-label">✦ AgriFlow AI</div><div class="ai-typing">Sedang menyiapkan jawaban...</div></div>` : ""}
          </div>
          <form class="ai-form" id="aiForm">
            <textarea id="aiPrompt" name="prompt" maxlength="4000" rows="2" required
              placeholder="Tulis pertanyaan pertanianmu di sini..."></textarea>
            <button class="btn btn-primary" type="submit" ${this.aiLoading ? "disabled" : ""}>${this.aiLoading ? "Memproses..." : "Kirim pertanyaan ➤"}</button>
          </form>
          <p class="ai-disclaimer">Jawaban AI dapat keliru dan perlu disesuaikan dengan kondisi lapangan. Jangan masukkan kata sandi atau data pribadi.</p>
        </div>
      </section>`;
  }

  async tanyaAI(event) {
    event.preventDefault();
    if (this.aiLoading) return;

    const input = document.querySelector("#aiPrompt");
    const prompt = input?.value.trim() || "";
    if (!prompt) return;

    this.aiMessages.push({ role: "user", text: prompt });
    this.aiLoading = true;
    this.render();

    try {
      const response = await fetch(`${API_URL}/ai/chat`, {
        method: "POST",
        headers: {
          "Content-Type": "application/json",
          "Authorization": `Bearer ${this.token}`
        },
        body: JSON.stringify({
          prompt: this.aiMessages
            .slice(-6)
            .map(message => `${message.role === "user" ? "Pengguna" : "Asisten"}: ${message.text}`)
            .join("\n\n")
            .slice(-4000)
        })
      });

      const result = await response.json();
      if (!response.ok) {
        throw new Error(result.error || "Asisten AI tidak dapat dihubungi.");
      }

      this.aiMessages.push({
        role: "assistant",
        text: result.reply || "Gemini tidak mengirimkan jawaban."
      });
    } catch (error) {
      this.aiMessages.push({
        role: "assistant",
        text: `Maaf, AI belum dapat menjawab. ${error.message}`
      });
    } finally {
      this.aiLoading = false;
      this.render();
      const messages = document.querySelector("#aiMessages");
      if (messages) messages.scrollTop = messages.scrollHeight;
    }
  }

  escapeHTML(value) {
    return String(value ?? "").replace(/[&<>"']/g, char => ({
      "&": "&amp;", "<": "&lt;", ">": "&gt;", '"': "&quot;", "'": "&#39;"
    }[char]));
  }

  applyRoleNavigation() {
    const role = String(this.user?.role || "").toLowerCase();
    const access = {
      admin: ["dashboard", "produk", "panen", "gudang", "pesanan", "distribusi", "pembayaran", "pengguna", "laporan", "ai"],
      petani: ["dashboard", "produk", "panen", "gudang", "pesanan", "laporan", "ai"],
      konsumen: ["dashboard", "produk", "keranjang", "pesanan", "pembayaran", "ai"],
      distributor: ["dashboard", "produk", "pesanan", "distribusi", "gudang", "ai"]
    };
    const allowed = access[role] || ["dashboard", "produk"];
    document.querySelectorAll(".nav-link").forEach(link => {
      link.hidden = !allowed.includes(link.dataset.page);
    });
    if (!allowed.includes(this.page)) this.page = "dashboard";
    document.querySelectorAll(".nav-link").forEach(link => {
      link.classList.toggle("active", link.dataset.page === this.page);
    });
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
  `).join("") +
  (key === "produk" ? `
    <div class="field">
      <label>Foto Produk</label>
      <input
        type="file"
        id="fotoProduk"
        name="fotoProduk"
        accept="image/jpeg,image/png,image/webp"
        required
      >
      <small>Format JPG, PNG, atau WEBP. Maksimal 5 MB.</small>
      <img
        id="previewFotoProduk"
        alt="Preview foto produk"
        style="display:none;width:150px;height:120px;
        object-fit:cover;border-radius:10px;margin-top:10px"
      >
    </div>
  ` : "");

if (key === "produk") {
  const inputFoto = document.querySelector("#fotoProduk");
  const preview = document.querySelector("#previewFotoProduk");

  inputFoto.addEventListener("change", () => {
    const file = inputFoto.files[0];

    if (!file) {
      preview.style.display = "none";
      preview.removeAttribute("src");
      return;
    }

    const allowedTypes = [
      "image/jpeg",
      "image/png",
      "image/webp"
    ];

    if (!allowedTypes.includes(file.type) || file.size > 5 * 1024 * 1024) {
      alert("Pilih foto JPG, PNG, atau WEBP dengan ukuran maksimal 5 MB.");
      inputFoto.value = "";
      preview.style.display = "none";
      return;
    }

    
    preview.src = URL.createObjectURL(file);
    preview.style.display = "block";
  });
}
// Tampilkan modal tambah data
document.querySelector("#modalBackdrop").classList.remove("hidden");
  }

  openEditProduk(id) {
    const produk = this.data.produk.find(p => String(p.id) === String(id));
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
      namaProduk: "Nama Produk", kategori: "Kategori", harga: "Harga",
      kualitas: "Kualitas", satuan: "Satuan"
    };
    document.querySelector("#formFields").innerHTML = Object.entries(fields).map(([key, value]) => `
      <div class="field">
        <label>${labels[key]}</label>
        <input name="${key}" value="${this.escapeHTML(value)}"
          ${key === "harga" ? 'type="number" min="0" step="1"' : ""} required>
      </div>
    `).join("") + `
      <div class="field full">
        <label>Ganti Foto Produk (opsional)</label>
        <input type="file" id="fotoProduk" name="fotoProduk" accept="image/jpeg,image/png,image/webp">
        <small>Biarkan kosong jika ingin mempertahankan foto lama. Maksimal 5 MB.</small>
        ${produk.fotoPath ? `<img class="edit-photo-preview" src="${this.escapeHTML(API_URL.replace(/\/api$/, "") + produk.fotoPath)}" alt="Foto produk saat ini">` : ""}
      </div>`;

    const inputFoto = document.querySelector("#fotoProduk");
    inputFoto.addEventListener("change", () => {
      const file = inputFoto.files[0];
      if (!file) return;
      if (!["image/jpeg", "image/png", "image/webp"].includes(file.type) || file.size > 5 * 1024 * 1024) {
        alert("Pilih foto JPG, PNG, atau WEBP maksimal 5 MB.");
        inputFoto.value = "";
      }
    });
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
    const formData = new FormData(e.target);

    // Pastikan harga berbentuk angka
    formData.set("harga", Number(values.harga));

    try {
        if (this.editingId !== undefined && this.editingId !== null) {
            // UPDATE PRODUK
            await this.editProdukAPI(
                this.editingId,
                formData
            );

            alert("Produk berhasil diperbarui!");
        } else {
            // TAMBAH PRODUK
            const foto = formData.get("fotoProduk");

            if (!foto || foto.size === 0) {
                alert("Silakan pilih foto produk terlebih dahulu!");
                return;
            }

            await this.tambahProdukAPI(formData);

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

  
tampilkanLogin() {
  const appShell = document.querySelector(".app-shell");
  const modalBackdrop = document.querySelector("#modalBackdrop");

  appShell.classList.add("hidden");
  modalBackdrop.classList.add("hidden");

  // Hapus halaman login lama jika masih ada
  document.querySelector("#authScreen")?.remove();

  // Buat halaman login di luar app-shell
  appShell.insertAdjacentHTML("beforebegin", `
    <div id="authScreen" style="
      min-height:100vh;
      display:flex;
      align-items:center;
      justify-content:center;
      padding:24px;
      background:#f3f7f4;
    ">
      <div style="
        width:100%;
        max-width:420px;
        padding:35px;
        background:white;
        border-radius:18px;
        box-shadow:0 10px 35px rgba(0,0,0,.08);
      ">
        <h1 style="color:#247a50;margin-bottom:8px">
          AgriFlow
        </h1>

        <p style="color:#78867d;margin-bottom:25px">
          Sistem Manajemen Pertanian Terintegrasi
        </p>

        <h2 style="margin-bottom:20px">Login</h2>

        <form id="loginForm">
          <label>Email</label>
          <input
            type="email"
            name="email"
            required
            placeholder="Masukkan email"
            style="width:100%;padding:12px;margin:8px 0 18px;
            border:1px solid #ddd;border-radius:8px"
          >

          <label>Password</label>
          <input
            type="password"
            name="password"
            required
            placeholder="Masukkan password"
            style="width:100%;padding:12px;margin:8px 0 20px;
            border:1px solid #ddd;border-radius:8px"
          >

          <button type="submit" style="
            width:100%;
            padding:13px;
            background:#247a50;
            color:white;
            border:0;
            border-radius:8px;
            cursor:pointer;
            font-weight:bold;
          ">
            Masuk ke AgriFlow
          </button>

          <p id="loginError" style="
          color:#d33;
          margin-top:15px;
          font-size:13px;
        "></p>

        <p style="text-align:center;margin-top:20px">
          Belum punya akun?
          <a href="#" id="showRegister" style="color:#247a50">
            Daftar sekarang
          </a>
        </p>
        </form>
      </div>
    </div>
  `);

  const loginForm = document.querySelector("#loginForm");

// Event tombol daftar dipasang saat halaman login ditampilkan
document.querySelector("#showRegister").addEventListener("click", (e) => {
  e.preventDefault();
  this.tampilkanRegistrasi();
});

// Event submit login
loginForm.addEventListener("submit", async (e) => {
  e.preventDefault();

  const button = loginForm.querySelector("button");
    const errorElement = document.querySelector("#loginError");
    const form = new FormData(loginForm);

    button.disabled = true;
    button.textContent = "Memproses...";
    errorElement.textContent = "";

    try {
      await this.loginAPI(
        form.get("email"),
        form.get("password")
      );

      document.querySelector("#authScreen")?.remove();
      appShell.classList.remove("hidden");

      this.updateProfilSidebar();
      this.render();

    } catch (error) {
      errorElement.textContent = error.message;
      button.disabled = false;
      button.textContent = "Masuk ke AgriFlow";
    }
  });
}


  // =========================================
// AUTENTIKASI
// =========================================


tampilkanRegistrasi() {
  const authScreen = document.querySelector("#authScreen");

  authScreen.innerHTML = `
    <div style="
      width:100%;
      max-width:460px;
      padding:32px;
      background:white;
      border-radius:18px;
      box-shadow:0 10px 35px rgba(0,0,0,.08);
    ">
      <h1 style="color:#247a50">AgriFlow</h1>
      <h2>Registrasi Akun</h2>
      <p style="color:#78867d;margin-bottom:20px">
        Buat akun baru untuk menggunakan AgriFlow.
      </p>

      <form id="registerForm">
        <label>Nama Lengkap</label>
        <input name="nama" required maxlength="100"
          placeholder="Nama lengkap"
          style="width:100%;padding:11px;margin:8px 0 15px">

        <label>Email</label>
        <input type="email" name="email" required
          placeholder="Email aktif"
          style="width:100%;padding:11px;margin:8px 0 15px">

        <label>Password</label>
        <input type="password" name="password" required
          minlength="8" placeholder="Minimal 8 karakter"
          style="width:100%;padding:11px;margin:8px 0 15px">

        <label>Daftar Sebagai</label>
        <select name="role" id="registerRole" required
          style="width:100%;padding:11px;margin:8px 0 15px">
          <option value="PETANI">Petani</option>
          <option value="KONSUMEN">Konsumen</option>
        </select>

        <div id="petaniFields">
          <label>Alamat</label>
          <textarea name="alamat" required
            placeholder="Alamat tempat tinggal atau lahan"
            style="width:100%;padding:11px;margin:8px 0 15px"></textarea>

          <label>Nomor Kontak</label>
          <input name="kontak" required
            placeholder="Nomor telepon"
            style="width:100%;padding:11px;margin:8px 0 15px">
        </div>

        <p id="registerError" style="color:#d33"></p>

        <button type="submit" style="
          width:100%;padding:13px;background:#247a50;
          color:white;border:0;border-radius:8px;
          cursor:pointer;font-weight:bold">
          Daftar
        </button>
      </form>

      <p style="text-align:center;margin-top:20px">
        Sudah punya akun?
        <a href="#" id="showLogin" style="color:#247a50">
          Login
        </a>
      </p>
    </div>
  `;

  const form = document.querySelector("#registerForm");
  const role = document.querySelector("#registerRole");
  const petaniFields = document.querySelector("#petaniFields");

  const updateRoleFields = () => {
    const isPetani = role.value === "PETANI";
    petaniFields.style.display = isPetani ? "block" : "none";
    petaniFields.querySelectorAll("input, textarea").forEach(input => {
      input.required = isPetani;
      if (!isPetani) input.value = "";
    });
  };
  role.addEventListener("change", updateRoleFields);
  updateRoleFields();

  document.querySelector("#showLogin").addEventListener("click", e => {
    e.preventDefault();
    this.tampilkanLogin();
  });

  form.addEventListener("submit", async e => {
    e.preventDefault();

    const button = form.querySelector("button");
    const error = document.querySelector("#registerError");
    const data = new FormData(form);

    button.disabled = true;
    button.textContent = "Mendaftarkan...";
    error.textContent = "";

    try {
      await this.registerAPI({
        nama: data.get("nama").trim(),
        email: data.get("email").trim(),
        password: data.get("password"),
        role: data.get("role"),
        alamat: data.get("alamat") || "",
        kontak: data.get("kontak") || ""
      });

      document.querySelector("#authScreen")?.remove();
      document.querySelector(".app-shell").classList.remove("hidden");

      this.updateProfilSidebar();
      this.render();

    } catch (err) {
      error.textContent = err.message;
      button.disabled = false;
      button.textContent = "Daftar";
    }
  });
}


buatObjekUser(data) {
  const id = Number(data.id);
  const nama = data.nama;
  const email = data.email;
  const password = "";
  const telepon = "";

  switch (data.role.toUpperCase()) {
    case "ADMIN":
      return new Admin(id, nama, email, password, telepon);

    case "PETANI":
      return new Petani(id, nama, email, password, telepon);

    case "DISTRIBUTOR":
      return new Distributor(id, nama, email, password, telepon);

    case "KONSUMEN":
    case "PEMBELI":
      return new Konsumen(id, nama, email, password, telepon);

    default:
      throw new Error("Role pengguna tidak dikenali.");
  }
}

async loginAPI(email, password) {
  const response = await fetch(`${API_URL}/auth/login`, {
    method: "POST",
    headers: {
      "Content-Type": "application/json"
    },
    body: JSON.stringify({ email, password })
  });

  const result = await response.json();

  if (!response.ok) {
    throw new Error(result.error || "Login gagal.");
  }

  this.token = result.token;
  sessionStorage.setItem("agriflow_token", result.token);

  this.user = this.buatObjekUser(result.user);
  this.loadCartState();
  this.updateProfilSidebar();

  await this.loadProduk();

  this.page = "dashboard";
  this.render();
}

async registerAPI(data) {
  const response = await fetch(`${API_URL}/auth/register`, {
    method: "POST",
    headers: {
      "Content-Type": "application/json"
    },
    body: JSON.stringify(data)
  });

  const result = await response.json();

  if (!response.ok) {
    throw new Error(result.error || "Registrasi gagal.");
  }

  this.token = result.token;
  sessionStorage.setItem("agriflow_token", result.token);

  this.user = this.buatObjekUser(result.user);
  this.loadCartState();
  this.updateProfilSidebar();

  await this.loadProduk();

  this.page = "dashboard";
  this.render();
}

updateProfilSidebar() {
  if (!this.user) return;

  document.querySelector("#sidebarUser").textContent =
    this.user.nama;

  document.querySelector("#sidebarRole").textContent =
    this.user.role;
}

async logoutAPI() {
  try {
    if (this.token) {
      await fetch(`${API_URL}/auth/logout`, {
        method: "POST",
        headers: {
          Authorization: `Bearer ${this.token}`
        }
      });
    }
  } finally {
    sessionStorage.removeItem("agriflow_token");
    this.token = null;
    this.user = null;

    window.location.reload();
  }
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
export class Produk {
  constructor(id, namaProduk, kategori, harga, kualitas, satuan = "kg", fotoPath = "") {
    this.id = id;
    this.namaProduk = namaProduk;
    this.kategori = kategori;
    this.harga = Number(harga);
    this.kualitas = kualitas;
    this.satuan = satuan;
    this.fotoPath = fotoPath || "";
  }

  tambahProduk() { return this; }
  ubahProduk(data) { Object.assign(this, data); this.harga = Number(this.harga); }
  hapusProduk() { return this.id; }
}

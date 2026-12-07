import { User } from "./User.js";

export class Konsumen extends User {
  constructor(...args) {
    super(...args, "Konsumen");
    this.alamat = "";
  }
  lihatProduk() { return "Melihat produk"; }
  buatPesanan() { return "Membuat pesanan"; }
}

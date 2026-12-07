import { User } from "./User.js";

export class Petani extends User {
  constructor(...args) {
    super(...args, "Petani");
    this.alamatLahan = "";
    this.namaKelompokTani = "";
  }
  catatPanen() { return "Panen dicatat"; }
  kelolaProduk() { return "Produk dikelola"; }
}

import { User } from "./User.js";

export class Distributor extends User {
  constructor(...args) {
    super(...args, "Distributor");
    this.namaPerusahaan = "";
    this.alamat = "";
  }
  lihatPesanan() { return "Melihat pesanan"; }
  kelolaDistribusi() { return "Mengelola distribusi"; }
}

import { User } from "./User.js";

export class Admin extends User {
  constructor(...args) {
    super(...args, "Admin");
    this.hakAkses = "all";
  }
  kelolaPengguna() { return "Mengelola pengguna"; }
  lihatLaporan() { return "Melihat laporan"; }
}

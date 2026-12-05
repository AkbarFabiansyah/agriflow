export class User {
  #password;
  constructor(id, nama, email, password, nomorTelepon, role="User") {
    this.id=id; this.nama=nama; this.email=email; this.#password=password;
    this.nomorTelepon=nomorTelepon; this.role=role;
  }
  login(email,password){ return this.email===email && this.#password===password; }
  logout(){ return true; }
  updateProfil(data){ Object.assign(this,data); }
}
export class Admin extends User {
  constructor(...args){super(...args,"Admin");this.hakAkses="all";}
  kelolaPengguna(){return "Mengelola pengguna";}
  lihatLaporan(){return "Melihat laporan";}
}
export class Petani extends User {
  constructor(...args){super(...args,"Petani");this.alamatLahan="";this.namaKelompokTani="";}
  catatPanen(){return "Panen dicatat";}
  kelolaProduk(){return "Produk dikelola";}
}
export class Distributor extends User {
  constructor(...args){super(...args,"Distributor");this.namaPerusahaan="";this.alamat="";}
  lihatPesanan(){return "Melihat pesanan";}
  kelolaDistribusi(){return "Mengelola distribusi";}
}
export class Konsumen extends User {
  constructor(...args){super(...args,"Konsumen");this.alamat="";}
  lihatProduk(){return "Melihat produk";}
  buatPesanan(){return "Membuat pesanan";}
}
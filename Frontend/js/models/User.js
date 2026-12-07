export class User {
  #password;

  constructor(id, nama, email, password, nomorTelepon, role = "User") {
    this.id = id;
    this.nama = nama;
    this.email = email;
    this.#password = password;
    this.nomorTelepon = nomorTelepon;
    this.role = role;
  }

  login(email, password) {
    return this.email === email && this.#password === password;
  }

  logout() { return true; }
  updateProfil(data) { Object.assign(this, data); }
}

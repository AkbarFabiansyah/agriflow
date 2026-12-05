export class Produk {
  constructor(id,namaProduk,kategori,harga,kualitas,satuan="kg"){
    this.id=id;this.namaProduk=namaProduk;this.kategori=kategori;this.harga=Number(harga);
    this.kualitas=kualitas;this.satuan=satuan;
  }
  tambahProduk(){return this;}
  ubahProduk(data){Object.assign(this,data);this.harga=Number(this.harga);}
  hapusProduk(){return this.id;}
}
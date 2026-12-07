export class Panen {
  constructor(idPanen,tanggalPanen,jumlahPanen,kualitas){Object.assign(this,{idPanen,tanggalPanen,jumlahPanen:Number(jumlahPanen),kualitas});}
}
export class Gudang {
  constructor(idGudang,namaGudang,lokasi){Object.assign(this,{idGudang,namaGudang,lokasi});this.stok=[];}
  tambahGudang(){return this;}
  lihatStok(){return this.stok;}
}
export class Stok {
  constructor(idStok,jumlah,status,tanggalUpdate){Object.assign(this,{idStok,jumlah:Number(jumlah),status,tanggalUpdate});}
  tambahStok(jumlah){this.jumlah+=Number(jumlah);}
  kurangStok(jumlah){if(Number(jumlah)>this.jumlah)throw new Error("Stok tidak mencukupi");this.jumlah-=Number(jumlah);}
  cekKetersediaan(){return this.jumlah>0;}
}
export class Pesanan {
  constructor(idPesanan,tanggalPesanan,totalHarga,status="Menunggu"){Object.assign(this,{idPesanan,tanggalPesanan,totalHarga:Number(totalHarga),status});}
  hitungTotal(){return this.totalHarga;}
  ubahStatus(status){this.status=status;}
  batalkanPesanan(){this.status="Dibatalkan";}
}
export class Distribusi {
  constructor(idDistribusi,alamatTujuan,tanggalKirim,status="Diproses"){Object.assign(this,{idDistribusi,alamatTujuan,tanggalKirim,status});}
  updateStatus(status){this.status=status;}
  selesaikanDistribusi(){this.status="Selesai";}
}
export class Pembayaran {
  constructor(idPembayaran,tanggalPembayaran,jumlahBayar,metode,status="Menunggu"){Object.assign(this,{idPembayaran,tanggalPembayaran,jumlahBayar:Number(jumlahBayar),metode,status});}
  verifikasiPembayaran(){this.status="Terverifikasi";}
}

package com.example.gradle;

public class Transaksi {

    int id;
    String jenis, deskripsi, tanggal, kategori;
    long jumlah;

    public Transaksi(int id, String jenis, String deskripsi, long jumlah, String tanggal, String kategori) {
        this.id = id;
        this.jenis = jenis;
        this.deskripsi = deskripsi;
        this.jumlah = jumlah;
        this.tanggal = tanggal;
        this.kategori = kategori != null ? kategori : "Lainnya";
    }

    public int getId() { return id; }
    public String getJenis() { return jenis; }
    public String getDeskripsi() { return deskripsi; }
    public long getJumlah() { return jumlah; }
    public String getTanggal() { return tanggal; }
    public String getKategori() { return kategori; }
}
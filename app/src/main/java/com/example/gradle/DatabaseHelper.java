package com.example.gradle;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class DatabaseHelper extends SQLiteOpenHelper {

    public static final String DB_NAME = "keuangan.db";
    public static final int DB_VERSION = 3;
    public static final String TABLE_NAME = "transaksi";
    public static final String COL_ID = "id";
    public static final String COL_KETERANGAN = "keterangan";
    public static final String COL_JUMLAH = "jumlah";
    public static final String COL_JENIS = "jenis";
    public static final String COL_TANGGAL = "tanggal";
    public static final String COL_KATEGORI = "kategori";

    public DatabaseHelper(Context context) {
        super(context, DB_NAME, null, DB_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        String query = "CREATE TABLE " + TABLE_NAME + " (" +
                COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COL_KETERANGAN + " TEXT, " +
                COL_JUMLAH + " INTEGER, " +
                COL_JENIS + " TEXT, " +
                COL_TANGGAL + " TEXT, " +
                COL_KATEGORI + " TEXT" +
                ")";
        db.execSQL(query);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        if (oldVersion < 3) {
            try {
                db.execSQL("ALTER TABLE " + TABLE_NAME + " ADD COLUMN " + COL_KATEGORI + " TEXT DEFAULT 'Lainnya'");
            } catch (Exception e) {
                db.execSQL("DROP TABLE IF EXISTS " + TABLE_NAME);
                onCreate(db);
            }
        }
    }

    // INSERT
    public boolean insertData(String keterangan, long jumlah, String jenis, String tanggal, String kategori) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_KETERANGAN, keterangan);
        values.put(COL_JUMLAH, jumlah);
        values.put(COL_JENIS, jenis);
        values.put(COL_TANGGAL, tanggal);
        values.put(COL_KATEGORI, kategori);
        long result = db.insert(TABLE_NAME, null, values);
        return result != -1;
    }

    // UPDATE
    public boolean updateData(int id, String keterangan, long jumlah, String jenis, String tanggal, String kategori) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_KETERANGAN, keterangan);
        values.put(COL_JUMLAH, jumlah);
        values.put(COL_JENIS, jenis);
        values.put(COL_TANGGAL, tanggal);
        values.put(COL_KATEGORI, kategori);
        int result = db.update(TABLE_NAME, values, COL_ID + "=?", new String[]{String.valueOf(id)});
        return result > 0;
    }

    // DELETE
    public boolean deleteData(int id) {
        SQLiteDatabase db = this.getWritableDatabase();
        int result = db.delete(TABLE_NAME, COL_ID + "=?", new String[]{String.valueOf(id)});
        return result > 0;
    }

    // GET ALL
    public Cursor getAllData() {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.rawQuery("SELECT * FROM " + TABLE_NAME + " ORDER BY id DESC", null);
    }

    // GET BY PERIODE
    public Cursor getDataByPeriode(String dari, String sampai) {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.rawQuery(
                "SELECT * FROM " + TABLE_NAME +
                        " WHERE tanggal BETWEEN ? AND ? ORDER BY tanggal DESC",
                new String[]{dari, sampai}
        );
    }

    // GET BY BULAN (format: MM-YYYY)
    public Cursor getDataByBulan(String bulanTahun) {
        SQLiteDatabase db = this.getReadableDatabase();
        String[] parts = bulanTahun.split("-");
        String pattern = "%" + parts[0] + "-" + parts[1];
        return db.rawQuery(
                "SELECT * FROM " + TABLE_NAME +
                        " WHERE tanggal LIKE ? ORDER BY tanggal DESC",
                new String[]{pattern}
        );
    }

    // GET BY MINGGU (7 hari terakhir)
    public Cursor getDataMingguIni(String tanggalMulai, String tanggalAkhir) {
        return getDataByPeriode(tanggalMulai, tanggalAkhir);
    }

    // TOTAL PEMASUKAN
    public long getTotalPemasukan() {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(
                "SELECT SUM(jumlah) FROM " + TABLE_NAME + " WHERE jenis='Pemasukan'", null);
        long total = 0;
        if (cursor.moveToFirst()) total = cursor.getLong(0);
        cursor.close();
        return total;
    }

    // TOTAL PENGELUARAN
    public long getTotalPengeluaran() {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(
                "SELECT SUM(jumlah) FROM " + TABLE_NAME + " WHERE jenis='Pengeluaran'", null);
        long total = 0;
        if (cursor.moveToFirst()) total = cursor.getLong(0);
        cursor.close();
        return total;
    }

    // TOTAL PEMASUKAN PERIODE
    public long getTotalPemasukanPeriode(String dari, String sampai) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(
                "SELECT SUM(jumlah) FROM " + TABLE_NAME +
                        " WHERE jenis='Pemasukan' AND tanggal BETWEEN ? AND ?",
                new String[]{dari, sampai});
        long total = 0;
        if (cursor.moveToFirst()) total = cursor.getLong(0);
        cursor.close();
        return total;
    }

    // TOTAL PENGELUARAN PERIODE
    public long getTotalPengeluaranPeriode(String dari, String sampai) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(
                "SELECT SUM(jumlah) FROM " + TABLE_NAME +
                        " WHERE jenis='Pengeluaran' AND tanggal BETWEEN ? AND ?",
                new String[]{dari, sampai});
        long total = 0;
        if (cursor.moveToFirst()) total = cursor.getLong(0);
        cursor.close();
        return total;
    }

    // PER KATEGORI PENGELUARAN
    public Cursor getPengeluaranPerKategori() {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.rawQuery(
                "SELECT kategori, SUM(jumlah) as total FROM " + TABLE_NAME +
                        " WHERE jenis='Pengeluaran' GROUP BY kategori ORDER BY total DESC", null);
    }

    // TOTAL TRANSAKSI
    public int getTotalTransaksi() {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT COUNT(*) FROM " + TABLE_NAME, null);
        int count = 0;
        if (cursor.moveToFirst()) count = cursor.getInt(0);
        cursor.close();
        return count;
    }

    public long getSaldo() {
        return getTotalPemasukan() - getTotalPengeluaran();
    }
}
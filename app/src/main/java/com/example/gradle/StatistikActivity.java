package com.example.gradle;

import android.database.Cursor;
import android.graphics.*;
import android.os.Bundle;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import java.text.NumberFormat;
import java.util.*;

public class StatistikActivity extends AppCompatActivity {

    TextView txtTotalTransaksi, txtRataPerBulan, txtTerbesar, txtTerkecil;
    GrafikBatangView grafikBatang;
    GrafikLingkaranView grafikLingkaran;
    DatabaseHelper db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_statistik);

        db = new DatabaseHelper(this);

        txtTotalTransaksi = findViewById(R.id.txtTotalTransaksi);
        txtRataPerBulan   = findViewById(R.id.txtRataPerBulan);
        txtTerbesar       = findViewById(R.id.txtTerbesar);
        txtTerkecil       = findViewById(R.id.txtTerkecil);
        grafikBatang      = findViewById(R.id.grafikBatang);
        grafikLingkaran   = findViewById(R.id.grafikLingkaran);

        loadStatistik();

        findViewById(R.id.btnBack).setOnClickListener(v -> finish());
    }

    private void loadStatistik() {
        NumberFormat nf = NumberFormat.getNumberInstance(new Locale("id", "ID"));

        int totalTrx = db.getTotalTransaksi();
        txtTotalTransaksi.setText(String.valueOf(totalTrx));

        // Rata-rata pengeluaran per bulan (estimasi sederhana)
        long totalPengeluaran = db.getTotalPengeluaran();
        long rata = totalTrx > 0 ? totalPengeluaran / Math.max(1, totalTrx / 10) : 0;
        txtRataPerBulan.setText("Rp " + nf.format(rata));

        // Terbesar & terkecil
        Cursor cursor = db.getAllData();
        long terbesar = 0, terkecil = Long.MAX_VALUE;
        if (cursor.moveToFirst()) {
            do {
                long j = cursor.getLong(2);
                if (j > terbesar) terbesar = j;
                if (j < terkecil) terkecil = j;
            } while (cursor.moveToNext());
        }
        cursor.close();
        if (terkecil == Long.MAX_VALUE) terkecil = 0;
        txtTerbesar.setText("Rp " + nf.format(terbesar));
        txtTerkecil.setText("Rp " + nf.format(terkecil));

        // Data grafik batang: pemasukan vs pengeluaran 6 bulan terakhir
        loadGrafikBatang();

        // Data grafik lingkaran: pengeluaran per kategori
        loadGrafikLingkaran();
    }

    private void loadGrafikBatang() {
        Calendar cal = Calendar.getInstance();
        List<String> labels = new ArrayList<>();
        List<Long> dataPemasukan = new ArrayList<>();
        List<Long> dataPengeluaran = new ArrayList<>();

        String[] namaBulan = {"Jan","Feb","Mar","Apr","Mei","Jun","Jul","Agu","Sep","Okt","Nov","Des"};

        for (int i = 5; i >= 0; i--) {
            Calendar c = Calendar.getInstance();
            c.add(Calendar.MONTH, -i);
            int bulan  = c.get(Calendar.MONTH) + 1;
            int tahun  = c.get(Calendar.YEAR);
            String pattern = String.format(Locale.getDefault(), "%%%02d-%04d", bulan, tahun);

            android.database.sqlite.SQLiteDatabase sqlDb = db.getReadableDatabase();
            Cursor cp = sqlDb.rawQuery(
                    "SELECT SUM(jumlah) FROM transaksi WHERE jenis='Pemasukan' AND tanggal LIKE ?",
                    new String[]{pattern});
            long p = 0;
            if (cp.moveToFirst()) p = cp.getLong(0);
            cp.close();

            Cursor ce = sqlDb.rawQuery(
                    "SELECT SUM(jumlah) FROM transaksi WHERE jenis='Pengeluaran' AND tanggal LIKE ?",
                    new String[]{pattern});
            long e = 0;
            if (ce.moveToFirst()) e = ce.getLong(0);
            ce.close();

            labels.add(namaBulan[bulan - 1]);
            dataPemasukan.add(p);
            dataPengeluaran.add(e);
        }

        grafikBatang.setData(labels, dataPemasukan, dataPengeluaran);
    }

    private void loadGrafikLingkaran() {
        Cursor cursor = db.getPengeluaranPerKategori();
        LinkedHashMap<String, Long> data = new LinkedHashMap<>();
        if (cursor.moveToFirst()) {
            do {
                String kat = cursor.getString(0);
                long total = cursor.getLong(1);
                data.put(kat, total);
            } while (cursor.moveToNext());
        }
        cursor.close();
        grafikLingkaran.setData(data);
    }
}
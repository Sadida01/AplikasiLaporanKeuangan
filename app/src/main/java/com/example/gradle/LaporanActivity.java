package com.example.gradle;

import android.content.Intent;
import android.database.Cursor;
import android.os.Bundle;
import android.view.View;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.Locale;
import android.database.sqlite.SQLiteDatabase;

public class LaporanActivity extends AppCompatActivity
        implements TransaksiAdapter.OnDataChangedListener {

    RecyclerView recyclerView;
    TextView txtSaldo, txtPemasukan, txtPengeluaran, txtEmpty;
    CardView btnStatistik;
    ImageButton btnBack;
    RadioGroup rgPeriode;

    DatabaseHelper db;
    ArrayList<Transaksi> list;
    TransaksiAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_laporan);

        recyclerView    = findViewById(R.id.recyclerView);
        txtSaldo        = findViewById(R.id.txtSaldo);
        txtPemasukan    = findViewById(R.id.txtPemasukan);
        txtPengeluaran  = findViewById(R.id.txtPengeluaran);
        txtEmpty        = findViewById(R.id.txtEmpty);
        btnStatistik    = findViewById(R.id.btnStatistik);
        btnBack         = findViewById(R.id.btnBack);
        rgPeriode       = findViewById(R.id.rgPeriode);

        db = new DatabaseHelper(this);
        list = new ArrayList<>();

        adapter = new TransaksiAdapter(this, list, this);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setAdapter(adapter);

        loadData(null, null);

        rgPeriode.setOnCheckedChangeListener((group, checkedId) -> {
            java.util.Calendar cal = java.util.Calendar.getInstance();
            java.text.SimpleDateFormat sdf = new java.text.SimpleDateFormat("dd-MM-yyyy", Locale.getDefault());
            String akhir = sdf.format(cal.getTime());

            if (checkedId == R.id.rbHarian) {
                loadData(akhir, akhir);
            } else if (checkedId == R.id.rbMingguan) {
                cal.add(java.util.Calendar.DAY_OF_YEAR, -7);
                loadData(sdf.format(cal.getTime()), akhir);
            } else if (checkedId == R.id.rbBulanan) {
                cal.set(java.util.Calendar.DAY_OF_MONTH, 1);
                loadData(sdf.format(cal.getTime()), akhir);
            } else {
                loadData(null, null);
            }
        });

        btnStatistik.setOnClickListener(v ->
                startActivity(new Intent(this, StatistikActivity.class)));

        btnBack.setOnClickListener(v -> finish());
    }

    @Override
    protected void onActivityResult(int req, int res, Intent data) {
        super.onActivityResult(req, res, data);
        if (req == 100 && res == RESULT_OK) {
            onDataChanged();
        }
    }

    @Override
    public void onDataChanged() {
        int checkedId = rgPeriode.getCheckedRadioButtonId();
        // retrigger same filter
        rgPeriode.clearCheck();
        rgPeriode.check(checkedId == -1 ? R.id.rbSemua : checkedId);
        if (checkedId == -1) loadData(null, null);
    }

    private void loadData(String dari, String sampai) {
        list.clear();
        Cursor cursor;

        if (dari == null) {
            cursor = db.getAllData();
        } else if (dari.equals(sampai)) {
            // harian — gunakan LIKE karena format dd-MM-yyyy
            SQLiteDatabase sqLiteDatabase = db.getReadableDatabase();
            cursor = sqLiteDatabase.rawQuery(
                    "SELECT * FROM transaksi WHERE tanggal = ? ORDER BY id DESC",
                    new String[]{dari});
        } else {
            cursor = db.getDataByPeriode(dari, sampai);
        }

        long pemasukan = 0, pengeluaran = 0;

        if (cursor.moveToFirst()) {
            do {
                int id         = cursor.getInt(0);
                String ket     = cursor.getString(1);
                long jumlah    = cursor.getLong(2);
                String jenis   = cursor.getString(3);
                String tgl     = cursor.getString(4);
                String kat     = cursor.getColumnCount() > 5 ? cursor.getString(5) : "Lainnya";

                list.add(new Transaksi(id, jenis, ket, jumlah, tgl, kat));

                if (jenis.equals("Pemasukan")) pemasukan += jumlah;
                else pengeluaran += jumlah;

            } while (cursor.moveToNext());
        }
        cursor.close();

        long saldo = pemasukan - pengeluaran;
        NumberFormat nf = NumberFormat.getNumberInstance(new Locale("id", "ID"));
        txtPemasukan.setText("Rp " + nf.format(pemasukan));
        txtPengeluaran.setText("Rp " + nf.format(pengeluaran));
        txtSaldo.setText("Rp " + nf.format(saldo));
        txtSaldo.setTextColor(saldo >= 0 ? 0xFFFFFFFF : 0xFFEF4444);

        txtEmpty.setVisibility(list.isEmpty() ? View.VISIBLE : View.GONE);
        recyclerView.setVisibility(list.isEmpty() ? View.GONE : View.VISIBLE);

        adapter.notifyDataSetChanged();
    }
}
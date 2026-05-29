package com.example.gradle;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

public class InputActivity extends AppCompatActivity {

    EditText edtJumlah, edtDeskripsi, edtTanggal;
    Spinner spJenis, spKategori;
    CardView btnSimpan;
    DatabaseHelper db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_input);

        edtJumlah    = findViewById(R.id.edtJumlah);
        edtDeskripsi = findViewById(R.id.edtDeskripsi);
        edtTanggal   = findViewById(R.id.edtTanggal);
        spJenis      = findViewById(R.id.spJenis);
        spKategori   = findViewById(R.id.spKategori);
        btnSimpan    = findViewById(R.id.btnSimpan);
        db           = new DatabaseHelper(this);

        String[] jenis = {"Pemasukan", "Pengeluaran"};
        spJenis.setAdapter(new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_dropdown_item, jenis));

        String[] kategori = {
                "Gaji", "Bisnis", "Investasi", "Bonus", "Lainnya",
                "Makan & Minum", "Transportasi", "Belanja", "Kesehatan",
                "Hiburan", "Pendidikan", "Tagihan", "Tabungan"
        };
        spKategori.setAdapter(new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_dropdown_item, kategori));

        // Default tanggal hari ini
        String today = new SimpleDateFormat("dd-MM-yyyy", Locale.getDefault()).format(new Date());
        edtTanggal.setText(today);

        edtTanggal.setOnClickListener(v -> {
            Calendar cal = Calendar.getInstance();
            new DatePickerDialog(this, (view, year, month, day) -> {
                edtTanggal.setText(String.format(Locale.getDefault(), "%02d-%02d-%04d", day, month + 1, year));
            }, cal.get(Calendar.YEAR), cal.get(Calendar.MONTH), cal.get(Calendar.DAY_OF_MONTH)).show();
        });

        btnSimpan.setOnClickListener(v -> {
            String deskripsi = edtDeskripsi.getText().toString();
            String jumlahStr = edtJumlah.getText().toString();
            String tgl       = edtTanggal.getText().toString();
            String j         = spJenis.getSelectedItem().toString();
            String kat       = spKategori.getSelectedItem().toString();

            if (deskripsi.isEmpty() || jumlahStr.isEmpty()) {
                Toast.makeText(this, "Isi semua data!", Toast.LENGTH_SHORT).show();
                return;
            }

            long jumlah = Long.parseLong(jumlahStr);
            boolean sukses = db.insertData(deskripsi, jumlah, j, tgl, kat);

            if (sukses) {
                Toast.makeText(this, "Tersimpan!", Toast.LENGTH_SHORT).show();
                edtDeskripsi.setText("");
                edtJumlah.setText("");
                edtTanggal.setText(today);
                spJenis.setSelection(0);
                spKategori.setSelection(0);
            } else {
                Toast.makeText(this, "Gagal menyimpan!", Toast.LENGTH_SHORT).show();
            }
        });

        findViewById(R.id.btnBack).setOnClickListener(v -> finish());
    }
}
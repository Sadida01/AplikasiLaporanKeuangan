package com.example.gradle;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import java.util.Calendar;
import java.util.Locale;

public class EditTransaksiActivity extends AppCompatActivity {

    EditText edtDeskripsi, edtJumlah, edtTanggal;
    Spinner spJenis, spKategori;
    CardView btnSimpan;
    DatabaseHelper db;
    int transaksiId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_edit_transaksi);

        edtDeskripsi = findViewById(R.id.edtDeskripsi);
        edtJumlah    = findViewById(R.id.edtJumlah);
        edtTanggal   = findViewById(R.id.edtTanggal);
        spJenis      = findViewById(R.id.spJenis);
        spKategori   = findViewById(R.id.spKategori);
        btnSimpan    = findViewById(R.id.btnSimpan);
        db           = new DatabaseHelper(this);

        // Adapter jenis
        String[] jenis = {"Pemasukan", "Pengeluaran"};
        spJenis.setAdapter(new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_dropdown_item, jenis));

        // Adapter kategori
        String[] kategori = {
                "Gaji", "Bisnis", "Investasi", "Bonus", "Lainnya",
                "Makan & Minum", "Transportasi", "Belanja", "Kesehatan",
                "Hiburan", "Pendidikan", "Tagihan", "Tabungan"
        };
        spKategori.setAdapter(new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_dropdown_item, kategori));

        // Isi data dari intent
        transaksiId = getIntent().getIntExtra("id", -1);
        edtDeskripsi.setText(getIntent().getStringExtra("deskripsi"));
        edtJumlah.setText(String.valueOf(getIntent().getLongExtra("jumlah", 0)));
        edtTanggal.setText(getIntent().getStringExtra("tanggal"));

        String currentJenis = getIntent().getStringExtra("jenis");
        for (int i = 0; i < jenis.length; i++) {
            if (jenis[i].equals(currentJenis)) { spJenis.setSelection(i); break; }
        }

        String currentKategori = getIntent().getStringExtra("kategori");
        for (int i = 0; i < kategori.length; i++) {
            if (kategori[i].equals(currentKategori)) { spKategori.setSelection(i); break; }
        }

        // Date picker
        edtTanggal.setOnClickListener(v -> {
            Calendar cal = Calendar.getInstance();
            new DatePickerDialog(this, (view, year, month, day) -> {
                edtTanggal.setText(String.format(Locale.getDefault(), "%02d-%02d-%04d", day, month + 1, year));
            }, cal.get(Calendar.YEAR), cal.get(Calendar.MONTH), cal.get(Calendar.DAY_OF_MONTH)).show();
        });

        // Tombol Simpan
        btnSimpan.setOnClickListener(v -> {
            String desk = edtDeskripsi.getText().toString();
            String jmlStr = edtJumlah.getText().toString();
            String tgl = edtTanggal.getText().toString();
            String j = spJenis.getSelectedItem().toString();
            String kat = spKategori.getSelectedItem().toString();

            if (desk.isEmpty() || jmlStr.isEmpty() || tgl.isEmpty()) {
                Toast.makeText(this, "Isi semua data!", Toast.LENGTH_SHORT).show();
                return;
            }

            long jumlah = Long.parseLong(jmlStr);
            boolean sukses = db.updateData(transaksiId, desk, jumlah, j, tgl, kat);

            if (sukses) {
                Toast.makeText(this, "Berhasil diperbarui!", Toast.LENGTH_SHORT).show();
                setResult(RESULT_OK);
                finish();
            } else {
                Toast.makeText(this, "Gagal memperbarui!", Toast.LENGTH_SHORT).show();
            }
        });

        // Tombol back
        findViewById(R.id.btnBack).setOnClickListener(v -> finish());
    }
}
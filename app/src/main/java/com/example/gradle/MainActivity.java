package com.example.gradle;

import android.content.Intent;
import android.os.Bundle;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import java.text.NumberFormat;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class MainActivity extends AppCompatActivity {

    CardView btnInput, btnLaporan, btnStatistik;
    TextView txtSaldoHome, txtGreeting, txtDate;
    DatabaseHelper db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        btnInput     = findViewById(R.id.btnInput);
        btnLaporan   = findViewById(R.id.btnLaporan);
        btnStatistik = findViewById(R.id.btnStatistik);
        txtSaldoHome = findViewById(R.id.txtSaldoHome);
        txtGreeting  = findViewById(R.id.txtGreeting);
        txtDate      = findViewById(R.id.txtDate);
        db           = new DatabaseHelper(this);

        btnInput.setOnClickListener(v -> startActivity(new Intent(this, InputActivity.class)));
        btnLaporan.setOnClickListener(v -> startActivity(new Intent(this, LaporanActivity.class)));
        btnStatistik.setOnClickListener(v -> startActivity(new Intent(this, StatistikActivity.class)));
    }

    @Override
    protected void onResume() {
        super.onResume();
        updateSaldo();
    }

    private void updateSaldo() {
        NumberFormat nf = NumberFormat.getNumberInstance(new Locale("id", "ID"));
        long saldo = db.getSaldo();
        txtSaldoHome.setText("Rp " + nf.format(saldo));
        txtSaldoHome.setTextColor(saldo >= 0 ? 0xFFFFFFFF : 0xFFEF4444);

        // Greeting by time
        int jam = java.util.Calendar.getInstance().get(java.util.Calendar.HOUR_OF_DAY);
        String greeting = jam < 11 ? "Selamat Pagi ☀️" : jam < 15 ? "Selamat Siang 🌤️" : jam < 19 ? "Selamat Sore 🌅" : "Selamat Malam 🌙";
        txtGreeting.setText(greeting);

        String tanggal = new SimpleDateFormat("EEEE, dd MMMM yyyy", new Locale("id", "ID")).format(new Date());
        txtDate.setText(tanggal);
    }
}
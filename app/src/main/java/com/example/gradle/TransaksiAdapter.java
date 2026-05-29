package com.example.gradle;

import android.app.AlertDialog;
import android.content.Context;
import android.content.Intent;
import android.view.*;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.recyclerview.widget.RecyclerView;

import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.Locale;

public class TransaksiAdapter extends RecyclerView.Adapter<TransaksiAdapter.ViewHolder> {

    ArrayList<Transaksi> list;
    Context context;
    DatabaseHelper db;
    OnDataChangedListener listener;

    public interface OnDataChangedListener {
        void onDataChanged();
    }

    public TransaksiAdapter(Context context, ArrayList<Transaksi> list, OnDataChangedListener listener) {
        this.context = context;
        this.list = list;
        this.db = new DatabaseHelper(context);
        this.listener = listener;
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView txtDeskripsi, txtJumlah, txtTanggal, txtKategori, txtJenis;
        ImageButton btnEdit, btnHapus;
        View indicatorBar;

        public ViewHolder(View view) {
            super(view);
            txtDeskripsi = view.findViewById(R.id.txtDeskripsi);
            txtJumlah = view.findViewById(R.id.txtJumlah);
            txtTanggal = view.findViewById(R.id.txtTanggal);
            txtKategori = view.findViewById(R.id.txtKategori);
            txtJenis = view.findViewById(R.id.txtJenis);
            btnEdit = view.findViewById(R.id.btnEdit);
            btnHapus = view.findViewById(R.id.btnHapus);
            indicatorBar = view.findViewById(R.id.indicatorBar);
        }
    }

    @Override
    public ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_transaksi, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(ViewHolder holder, int position) {
        Transaksi t = list.get(position);

        NumberFormat nf = NumberFormat.getNumberInstance(new Locale("id", "ID"));
        String jumlahFormatted = "Rp " + nf.format(t.getJumlah());

        holder.txtDeskripsi.setText(t.getDeskripsi());
        holder.txtTanggal.setText(t.getTanggal());
        holder.txtKategori.setText(t.getKategori());

        if (t.getJenis().equals("Pengeluaran")) {
            holder.txtJumlah.setText("- " + jumlahFormatted);
            holder.txtJumlah.setTextColor(0xFFEF4444);
            holder.txtJenis.setText("Pengeluaran");
            holder.txtJenis.setTextColor(0xFFEF4444);
            holder.indicatorBar.setBackgroundColor(0xFFEF4444);
        } else {
            holder.txtJumlah.setText("+ " + jumlahFormatted);
            holder.txtJumlah.setTextColor(0xFF10B981);
            holder.txtJenis.setText("Pemasukan");
            holder.txtJenis.setTextColor(0xFF10B981);
            holder.indicatorBar.setBackgroundColor(0xFF10B981);
        }

        holder.btnEdit.setOnClickListener(v -> {
            Intent intent = new Intent(context, EditTransaksiActivity.class);
            intent.putExtra("id", t.getId());
            intent.putExtra("deskripsi", t.getDeskripsi());
            intent.putExtra("jumlah", t.getJumlah());
            intent.putExtra("jenis", t.getJenis());
            intent.putExtra("tanggal", t.getTanggal());
            intent.putExtra("kategori", t.getKategori());
            ((android.app.Activity) context).startActivityForResult(intent, 100);
        });

        holder.btnHapus.setOnClickListener(v -> {
            new AlertDialog.Builder(context)
                    .setTitle("Hapus Transaksi")
                    .setMessage("Yakin ingin menghapus transaksi \"" + t.getDeskripsi() + "\"?")
                    .setPositiveButton("Hapus", (dialog, which) -> {
                        if (db.deleteData(t.getId())) {
                            list.remove(position);
                            notifyItemRemoved(position);
                            notifyItemRangeChanged(position, list.size());
                            Toast.makeText(context, "Transaksi dihapus", Toast.LENGTH_SHORT).show();
                            if (listener != null) listener.onDataChanged();
                        }
                    })
                    .setNegativeButton("Batal", null)
                    .show();
        });
    }

    @Override
    public int getItemCount() {
        return list.size();
    }
}
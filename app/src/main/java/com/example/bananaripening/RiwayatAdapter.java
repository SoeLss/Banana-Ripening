package com.example.bananaripening;

import android.content.Context;
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.bumptech.glide.Glide;
import java.util.ArrayList;

public class RiwayatAdapter extends RecyclerView.Adapter<RiwayatAdapter.ViewHolder> {

    private Context context;
    private ArrayList<Riwayat> listRiwayat;

    public RiwayatAdapter(Context context, ArrayList<Riwayat> listRiwayat) {
        this.context = context;
        this.listRiwayat = listRiwayat;
    }

    public void filterList(ArrayList<Riwayat> filteredList) {
        listRiwayat = filteredList;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_riwayat, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Riwayat riwayat = listRiwayat.get(position);

        // Merapikan format waktu (menghilangkan huruf 'T' dari format ISO)
        String timeDisplay = riwayat.waktu != null ? riwayat.waktu.replace("T", " ") : "";
        holder.tvWaktu.setText(timeDisplay);

        // Menampilkan Status
        if (riwayat.status != null) {
            holder.tvStatus.setText(riwayat.status.toUpperCase());
            if (riwayat.status.equalsIgnoreCase("MATANG")) {
                holder.tvStatus.setBackgroundColor(Color.parseColor("#FFC107")); // Kuning
            } else if (riwayat.status.toLowerCase().contains("setengah")) {
                holder.tvStatus.setBackgroundColor(Color.parseColor("#8BC34A")); // Hijau Muda
            } else if (riwayat.status.equalsIgnoreCase("MENTAH")) {
                holder.tvStatus.setBackgroundColor(Color.parseColor("#4CAF50")); // Hijau
            } else {
                holder.tvStatus.setBackgroundColor(Color.parseColor("#A1887F")); // Cokelat
            }
        }

        // Logika Menampilkan Kamera (Sisir 1 / Sisir 2)
        if (riwayat.camera != null) {
            holder.tvKamera.setVisibility(View.VISIBLE);
            if (riwayat.camera.equalsIgnoreCase("cam1")) {
                holder.tvKamera.setText("SISIR 1");
                holder.tvKamera.setBackgroundColor(Color.parseColor("#2196F3")); // Biru
            } else if (riwayat.camera.equalsIgnoreCase("cam2")) {
                holder.tvKamera.setText("SISIR 2");
                holder.tvKamera.setBackgroundColor(Color.parseColor("#9C27B0")); // Ungu
            } else {
                holder.tvKamera.setText(riwayat.camera.toUpperCase());
            }
        } else {
            holder.tvKamera.setVisibility(View.GONE);
        }

        // Menampilkan Gambar
        if (riwayat.gambar != null && !riwayat.gambar.isEmpty()) {
            Glide.with(context).load(riwayat.gambar).into(holder.ivGambar);
        }
    }

    @Override
    public int getItemCount() {
        return listRiwayat.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvWaktu, tvStatus, tvKamera;
        ImageView ivGambar;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvWaktu = itemView.findViewById(R.id.tv_waktu);
            tvStatus = itemView.findViewById(R.id.tv_status);
            tvKamera = itemView.findViewById(R.id.tv_kamera); // Inisialisasi ID baru
            ivGambar = itemView.findViewById(R.id.iv_riwayat_pisang);
        }
    }
}
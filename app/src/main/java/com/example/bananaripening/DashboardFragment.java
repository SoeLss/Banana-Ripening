package com.example.bananaripening;

import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.content.Context;
import android.graphics.Color;
import android.os.Build;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.app.NotificationCompat;
import androidx.fragment.app.Fragment;

import com.bumptech.glide.Glide;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

public class DashboardFragment extends Fragment {

    // Deklarasi Komponen UI
    private TextView tvStatusKoneksi, tvStatusSistem;
    private ImageView ivPisang1, ivPisang2;
    private TextView tvStatusPisang1, tvStatusPisang2;
    private TextView tvConfPisang1, tvConfPisang2;
    private TextView tvSuhu, tvKelembapan;

    // Deklarasi Firebase
    private DatabaseReference databaseReference;

    // Variabel Notifikasi
    private String lastStatus1 = "";
    private String lastStatus2 = "";
    private static final String CHANNEL_ID = "PisangAlert";

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.activity_dashboard_fragment, container, false);

        // Inisialisasi ID
        tvStatusKoneksi = view.findViewById(R.id.tv_status_koneksi);
        tvStatusSistem = view.findViewById(R.id.tv_status_sistem);

        ivPisang1 = view.findViewById(R.id.iv_pisang_1);
        ivPisang2 = view.findViewById(R.id.iv_pisang_2);

        tvStatusPisang1 = view.findViewById(R.id.tv_status_pisang_1);
        tvStatusPisang2 = view.findViewById(R.id.tv_status_pisang_2);

        tvConfPisang1 = view.findViewById(R.id.tv_conf_pisang_1);
        tvConfPisang2 = view.findViewById(R.id.tv_conf_pisang_2);

        tvSuhu = view.findViewById(R.id.tv_suhu);
        tvKelembapan = view.findViewById(R.id.tv_kelembapan);

        // Buat saluran notifikasi (Wajib untuk Android 8+)
        createNotificationChannel();

        // Arahkan ke root node "banana_ripening"
        databaseReference = FirebaseDatabase.getInstance("https://pisang-76a28-default-rtdb.asia-southeast1.firebasedatabase.app/").getReference("banana_ripening");

        // Mulai ambil data
        fetchDataFromFirebase();

        return view;
    }

    private void fetchDataFromFirebase() {
        databaseReference.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                if (snapshot.exists()) {
                    // 1. Update Status Alat & Sistem
                    DataSnapshot statusAlat = snapshot.child("status_alat");
                    if (statusAlat.exists()) {
                        Boolean isOnline = statusAlat.child("is_online").getValue(Boolean.class);
                        Boolean isRunning = statusAlat.child("is_running").getValue(Boolean.class);

                        updateStatusUI(isOnline, isRunning);
                    }

                    // 2. Update Monitoring Realtime (Sensor & AI)
                    DataSnapshot monitoring = snapshot.child("monitoring_realtime");
                    if (monitoring.exists()) {
                        // Sensor
                        Double suhu = monitoring.child("suhu").getValue(Double.class);
                        Double kelembapan = monitoring.child("kelembapan").getValue(Double.class);

                        if (suhu != null) tvSuhu.setText(suhu + "°C");
                        if (kelembapan != null) tvKelembapan.setText(kelembapan + "%");

                        // ==== DATA SISIR 1 ====
                        String status1 = monitoring.child("status_pisang_1").getValue(String.class);
                        if (status1 != null && !status1.isEmpty()) {
                            tvStatusPisang1.setText("Sisir 1: " + status1);
                            tvStatusPisang1.setVisibility(View.VISIBLE);

                            // Logika Notifikasi Sisir 1
                            if (status1.equalsIgnoreCase("MATANG") && !lastStatus1.equalsIgnoreCase("MATANG")) {
                                tampilkanNotifikasi("Sisir 1 MATANG!", "Pisang pada sisir 1 telah mencapai status matang.");
                            }
                            lastStatus1 = status1; // Simpan memori status terakhir
                        } else {
                            tvStatusPisang1.setVisibility(View.GONE);
                        }

                        Double conf1 = monitoring.child("confidence_pisang_1").getValue(Double.class);
                        if (conf1 != null) {
                            tvConfPisang1.setText(String.format("Akurasi: %.2f%%", conf1 * 100));
                            tvConfPisang1.setVisibility(View.VISIBLE);
                        } else {
                            tvConfPisang1.setVisibility(View.GONE);
                        }

                        // Update Gambar 1
                        String imageUrl1 = monitoring.child("image_url_1").getValue(String.class);
                        if (imageUrl1 != null && !imageUrl1.isEmpty() && getActivity() != null) {
                            Glide.with(getActivity()).load(imageUrl1).into(ivPisang1);
                        }

                        // ==== DATA SISIR 2 ====
                        String status2 = monitoring.child("status_pisang_2").getValue(String.class);
                        if (status2 != null && !status2.isEmpty()) {
                            tvStatusPisang2.setText("Sisir 2: " + status2);
                            tvStatusPisang2.setVisibility(View.VISIBLE);

                            // Logika Notifikasi Sisir 2
                            if (status2.equalsIgnoreCase("MATANG") && !lastStatus2.equalsIgnoreCase("MATANG")) {
                                tampilkanNotifikasi("Sisir 2 MATANG!", "Pisang pada sisir 2 telah mencapai status matang.");
                            }
                            lastStatus2 = status2; // Simpan memori status terakhir
                        } else {
                            tvStatusPisang2.setVisibility(View.GONE);
                        }

                        Double conf2 = monitoring.child("confidence_pisang_2").getValue(Double.class);
                        if (conf2 != null) {
                            tvConfPisang2.setText(String.format("Akurasi: %.2f%%", conf2 * 100));
                            tvConfPisang2.setVisibility(View.VISIBLE);
                        } else {
                            tvConfPisang2.setVisibility(View.GONE);
                        }

                        // Update Gambar 2
                        String imageUrl2 = monitoring.child("image_url_2").getValue(String.class);
                        if (imageUrl2 != null && !imageUrl2.isEmpty() && getActivity() != null) {
                            Glide.with(getActivity()).load(imageUrl2).into(ivPisang2);
                        }
                    }
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(getContext(), "Gagal membaca database!", Toast.LENGTH_SHORT).show();
            }
        });
    }

    // Fungsi untuk mengatur tampilan warna status
    private void updateStatusUI(Boolean isOnline, Boolean isRunning) {
        if (isOnline != null && isOnline) {
            tvStatusKoneksi.setText("Online");
            tvStatusKoneksi.setBackgroundColor(Color.parseColor("#4CAF50")); // Hijau

            tvStatusSistem.setVisibility(View.VISIBLE);
            if (isRunning != null && isRunning) {
                tvStatusSistem.setText("RUNNING");
                tvStatusSistem.setBackgroundColor(Color.parseColor("#00BCD4")); // Cyan
            } else {
                tvStatusSistem.setText("STANDBY");
                tvStatusSistem.setBackgroundColor(Color.parseColor("#FFC107")); // Kuning
            }
        } else {
            tvStatusKoneksi.setText("Offline");
            tvStatusKoneksi.setBackgroundColor(Color.parseColor("#F44336")); // Merah
            tvStatusSistem.setVisibility(View.GONE);
        }
    }

    // ================== BLOK KODE NOTIFIKASI LOKAL ==================

    private void createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            CharSequence name = "Notifikasi Kematangan";
            String description = "Pemberitahuan saat pisang sudah matang";
            int importance = NotificationManager.IMPORTANCE_HIGH;
            NotificationChannel channel = new NotificationChannel(CHANNEL_ID, name, importance);
            channel.setDescription(description);

            if (getContext() != null) {
                NotificationManager notificationManager = getContext().getSystemService(NotificationManager.class);
                if (notificationManager != null) {
                    notificationManager.createNotificationChannel(channel);
                }
            }
        }
    }

    private void tampilkanNotifikasi(String judul, String pesan) {
        if (getContext() == null) return;

        NotificationCompat.Builder builder = new NotificationCompat.Builder(getContext(), CHANNEL_ID)
                .setSmallIcon(R.drawable.ic_dashboard) // Ikon notifikasi (pastikan file ada)
                .setContentTitle(judul)
                .setContentText(pesan)
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setAutoCancel(true);

        NotificationManager notificationManager = (NotificationManager) getContext().getSystemService(Context.NOTIFICATION_SERVICE);
        if (notificationManager != null) {
            // Menggunakan waktu saat ini sebagai ID unik agar notifikasi tidak saling menimpa
            notificationManager.notify((int) System.currentTimeMillis(), builder.build());
        }
    }
}
package com.example.bananaripening;

import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentTransaction;

import me.ibrahimsn.lib.OnItemSelectedListener;
import me.ibrahimsn.lib.SmoothBottomBar;

public class MainActivity extends AppCompatActivity {

    private SmoothBottomBar bottomBar;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Memaksa mode terang agar desain tidak rusak di mode malam
        AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO);
        setContentView(R.layout.activity_main);

        bottomBar = findViewById(R.id.bottomBar);

        // Membuka halaman Dashboard saat aplikasi pertama kali dijalankan
        replaceFragment(new DashboardFragment());

        // Listener saat menu navigasi bawah diklik
        bottomBar.setOnItemSelectedListener(new OnItemSelectedListener() {
            @Override
            public boolean onItemSelect(int i) {
                switch (i) {
                    case 0:
                        replaceFragment(new DashboardFragment());
                        break;
                    case 1:
                        replaceFragment(new RiwayatFragment());
                        break;
                    case 2:
                        replaceFragment(new PengaturanFragment());
                        break;
                }
                return true;
            }
        });
    }

    // Fungsi untuk mengganti isi FrameLayout dengan Fragment
    private void replaceFragment(Fragment fragment) {
        FragmentManager fragmentManager = getSupportFragmentManager();
        FragmentTransaction fragmentTransaction = fragmentManager.beginTransaction();
        fragmentTransaction.replace(R.id.frame_layout, fragment);
        fragmentTransaction.commit();
    }
}
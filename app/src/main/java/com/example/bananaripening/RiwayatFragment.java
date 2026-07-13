package com.example.bananaripening;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import java.util.ArrayList;
import java.util.Collections;

public class RiwayatFragment extends Fragment {

    private RecyclerView rvRiwayat;
    private RiwayatAdapter adapter;
    private ArrayList<Riwayat> listRiwayat;
    private EditText etSearch;
    private DatabaseReference dbRef;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.activity_riwayat_fragment, container, false);

        rvRiwayat = view.findViewById(R.id.rv_riwayat);
        etSearch = view.findViewById(R.id.et_search);

        rvRiwayat.setLayoutManager(new LinearLayoutManager(getContext()));
        listRiwayat = new ArrayList<>();
        adapter = new RiwayatAdapter(getContext(), listRiwayat);
        rvRiwayat.setAdapter(adapter);

        dbRef = FirebaseDatabase.getInstance("https://pisang-76a28-default-rtdb.asia-southeast1.firebasedatabase.app/").getReference("banana_ripening").child("riwayat");
        loadData();

        // Fitur Pencarian Real-time
        etSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                filter(s.toString());
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });

        return view;
    }

    private void loadData() {
        dbRef.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                listRiwayat.clear();
                for (DataSnapshot dataSnapshot : snapshot.getChildren()) {
                    Riwayat riwayat = dataSnapshot.getValue(Riwayat.class);
                    if (riwayat != null) {
                        listRiwayat.add(riwayat);
                    }
                }
                // Urutkan agar data terbaru tampil paling atas
                Collections.reverse(listRiwayat);
                adapter.notifyDataSetChanged();
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {}
        });
    }

    private void filter(String text) {
        ArrayList<Riwayat> filteredList = new ArrayList<>();
        String searchText = text.toLowerCase();

        for (Riwayat item : listRiwayat) {
            // Logika pencarian yang ditingkatkan (mencakup status, waktu, dan kamera/sisir)
            boolean matchWaktu = item.waktu != null && item.waktu.toLowerCase().contains(searchText);
            boolean matchStatus = item.status != null && item.status.toLowerCase().contains(searchText);
            boolean matchKamera = item.camera != null && (
                    item.camera.toLowerCase().contains(searchText) ||
                            (item.camera.equalsIgnoreCase("cam1") && searchText.contains("sisir 1")) ||
                            (item.camera.equalsIgnoreCase("cam2") && searchText.contains("sisir 2"))
            );

            if (matchWaktu || matchStatus || matchKamera) {
                filteredList.add(item);
            }
        }
        adapter.filterList(filteredList);
    }
}
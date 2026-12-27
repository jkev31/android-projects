package com.example.latihanrestapi;

import android.os.Bundle;
import android.util.Log;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ProdukActivity extends AppCompatActivity {
    TextView tvStatus;
    RecyclerView recyclerView;
    List<Produk> listProduk = new ArrayList<>();
    String token;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_produk);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        tvStatus = findViewById(R.id.tvStatus);
        recyclerView = findViewById(R.id.recyclerView);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        token = getIntent().getStringExtra("token"); // mengambil token dari LoginActivity
        if (token == null || token.isEmpty()) {
            tvStatus.setText("Token kosong. Silakan login ulang.");
            return;
        }
        produkread(token); // mengirim "Bearer " + token
    }

    private void produkread(String token) {
        // Membuat request untuk mengambil data produk
        Call<ProdukResponse> call = ApiClient.getApiService().produkread("Bearer " + token);

        call.enqueue(new Callback<ProdukResponse>() {
            @Override
            public void onResponse(Call<ProdukResponse> call, Response<ProdukResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    ProdukResponse body = response.body();
                    Log.d("PRODUK", "success = " + body.getSuccess());

                    listProduk.clear();
                    if (body.getData() != null) {
                        for (Datum d : body.getData()) { // mengubah tiap Datum (JSON) jadi Produk (tampilan)
                            listProduk.add(new Produk(d.getId(), d.getName(), d.getCategory(), d.getPrice(), d.getStock()));
                        }
                    }
                    tvStatus.setText("Jumlah produk: " + listProduk.size());
                    ProdukAdapter adapter = new ProdukAdapter(listProduk);
                    recyclerView.setAdapter(adapter);
                } else {
                    tvStatus.setText("Gagal memuat, kode: " + response.code());
                    Log.e("PRODUK", "Gagal, kode: " + response.code());
                }
            }

            @Override
            public void onFailure(Call<ProdukResponse> call, Throwable t) {
                Toast.makeText(
                        ProdukActivity.this,
                        "Kesalahan jaringan: " + t.getLocalizedMessage(),
                        Toast.LENGTH_SHORT
                ).show();
            }
        });
    }
}
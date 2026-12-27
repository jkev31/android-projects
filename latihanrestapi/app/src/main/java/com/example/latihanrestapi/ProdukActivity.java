package com.example.latihanrestapi;

import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.EditText;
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
    Button btnSave;
    EditText etName, etCategory, etPrice, etStock;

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


        etName = findViewById(R.id.etName);
        etCategory = findViewById(R.id.etCategory);
        etPrice = findViewById(R.id.etPrice);
        etStock = findViewById(R.id.etStock);
        btnSave = findViewById(R.id.btnSave);

        btnSave.setOnClickListener(v -> {
            String name = etName.getText().toString().trim();
            String category = etCategory.getText().toString().trim();
            String strPrice = etPrice.getText().toString().trim();
            String strStock = etStock.getText().toString().trim();

            if (name.isEmpty() || category.isEmpty() || strPrice.isEmpty() || strStock.isEmpty()) {
                Toast.makeText(this, "Semua field wajib diisi", Toast.LENGTH_SHORT).show();
                return;
            }

            int price, stock;
            try {
                price = Integer.parseInt(strPrice);
                stock = Integer.parseInt(strStock);
            } catch (NumberFormatException e) {
                Toast.makeText(this, "Harga dan stok harus angka valid", Toast.LENGTH_SHORT).show();
                return;
            }

            produkinsert(name, category, price, stock);
        });
    }

    @Override
    protected void onResume() { // jalan saat layar pertama dibuka dan saat kembali dari detail. Jadi list ikut terbaru setelah update atau delete
        super.onResume();
        if (token != null && !token.isEmpty()) {
            produkread(token);
        }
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
                    ProdukAdapter adapter = new ProdukAdapter(listProduk, token);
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

    private void produkinsert(String name, String category, int price, int stock) {
        btnSave.setEnabled(false); // mencegah klik ganda yang membuat data dobel
        ApiClient.getApiService()
                .produkinsert("Bearer " + token, name, category, price, stock)
                .enqueue(new Callback<ProdukSingleResponse>() {
                    @Override
                    public void onResponse(Call<ProdukSingleResponse> call, Response<ProdukSingleResponse> response) {
                        btnSave.setEnabled(true);
                        if (response.isSuccessful()) {
                            Toast.makeText(ProdukActivity.this, "Produk berhasil ditambahkan", Toast.LENGTH_SHORT).show();
                            etName.setText("");
                            etCategory.setText("");
                            etPrice.setText("");
                            etStock.setText("");
                            produkread(token); // setelah sukses: memuat ulang list beserta id dari database
                        } else {
                            Toast.makeText(ProdukActivity.this, "Gagal menambah, kode: " + response.code(), Toast.LENGTH_SHORT).show();
                        }
                    }

                    @Override
                    public void onFailure(Call<ProdukSingleResponse> call, Throwable t) {
                        btnSave.setEnabled(true);
                        Toast.makeText(ProdukActivity.this, "Kesalahan jaringan: " + t.getLocalizedMessage(), Toast.LENGTH_SHORT).show();
                    }
                });
    }
}
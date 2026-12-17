package com.example.latihan11;

import android.content.Intent;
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

import okhttp3.ResponseBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class MainActivity2 extends AppCompatActivity {

    RecyclerView recyclerView;
    List<Datum> itemList = new ArrayList<>();
    ItemAdapter adapter;

    Button btnSave;
    EditText etNamaProduk, etKategoriProduk, etHargaProduk, etStokProduk;
    String token;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main2);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;

        });
        Intent intent = getIntent();
        token = intent.getStringExtra("token");

        recyclerView = findViewById(R.id.recyclerView);
        adapter = new ItemAdapter(itemList, token);   // ditambah token
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setAdapter(adapter);
        produkread(token);



        etNamaProduk = findViewById(R.id.etNamaProduk);
        etKategoriProduk = findViewById(R.id.etKategoriProduk);
        etHargaProduk = findViewById(R.id.etHargaProduk);
        etStokProduk = findViewById(R.id.etStokProduk);
        btnSave = findViewById(R.id.btnSave);


        // [TARUH DI DALAM onCreate() pada MainActivity2.java, di luar produkread()]
        btnSave.setOnClickListener(v -> {
            // 1. Ambil input dari EditText
            String name = etNamaProduk.getText().toString().trim();
            String category = etKategoriProduk.getText().toString().trim();
            String strPrice = etHargaProduk.getText().toString().trim();
            String strStock = etStokProduk.getText().toString().trim();

            // 2. Validasi input kosong (sama seperti pola test01)

            if (strPrice.isEmpty() || strStock.isEmpty()) {
                Toast.makeText(MainActivity2.this, "Harga dan Stok harus diisi", Toast.LENGTH_SHORT).show();
                return;
            }

            // 3. Konversi String ke int dengan try-catch agar tidak crash
            int price, stock;
            try {
                price = Integer.parseInt(strPrice);
                stock = Integer.parseInt(strStock);
            } catch (NumberFormatException e) {
                Toast.makeText(MainActivity2.this, "Harga dan Stok harus berupa angka valid", Toast.LENGTH_SHORT).show();
                return;
            }

            // 4. Bungkus ke objek Datum (sesuaikan nama setter dengan Datum.java)
            produkinsert(token, name, category, price, stock);
        });



    }

    private void produkread(String token) {

        // Membuat request untuk mengambil data produk
        Call<ProdukResponse> call = ApiClient.getAuthService().produkread("Bearer " + token);

        call.enqueue(new Callback<ProdukResponse>() {
            @Override
            public void onResponse(Call<ProdukResponse> call, Response<ProdukResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    itemList.clear();
                    ProdukResponse body = response.body();
                    String dataProduk = new com.google.gson.Gson().toJson(body.getData());
                    Log.d("PRODUK", "success = " + body.getSuccess());
                    Log.d("PRODUK", new com.google.gson.Gson().toJson(body));

                    if (body.getData() != null) {
                        for (Datum d : body.getData()) {
                            itemList.add(d);
                            Log.d("PRODUK", d.getId() + " | " + d.getName() + " | "
                                    + d.getCategory() + " | " + d.getPrice() + " | " + d.getStock());
                        }
                        adapter.notifyDataSetChanged();
                    }
                } else {
                    String err = "Gagal memuat produk (Kode: " + response.code() + ")";
                    Log.e("PRODUK", "Gagal, kode: " + response.code());
                    Toast.makeText(
                            MainActivity2.this,
                            err,
                            Toast.LENGTH_SHORT
                    ).show();
                }
            }

            @Override
            public void onFailure(Call<ProdukResponse> call, Throwable t) {
                Toast.makeText(
                        MainActivity2.this,
                        "Kesalahan jaringan: " + t.getLocalizedMessage(),
                        Toast.LENGTH_SHORT
                ).show();
            }
        });

    }

    //insert produk ke database dari API
    private void produkinsert(String token, String name, String category, int price, int stock) {
        btnSave.setEnabled(false);
        ApiClient.getAuthService()
                .produkinsert("Bearer " + token, name, category, price, stock)
                .enqueue(new Callback<ResponseBody>() {
                    @Override
                    public void onResponse(Call<ResponseBody> call, Response<ResponseBody> response) {
                        btnSave.setEnabled(true);
                        if (response.isSuccessful()) {
                            Toast.makeText(MainActivity2.this, "Item berhasil ditambahkan", Toast.LENGTH_SHORT).show();
                            etNamaProduk.setText("");
                            etKategoriProduk.setText("");
                            etHargaProduk.setText("");
                            etStokProduk.setText("");
                            produkread(token); // muat ulang supaya id dari database ikut terambil
                        } else {
                            Toast.makeText(MainActivity2.this,
                                    "Gagal menambah (Kode: " + response.code() + ")",
                                    Toast.LENGTH_SHORT).show();
                        }
                    }

                    @Override
                    public void onFailure(Call<ResponseBody> call, Throwable t) {
                        btnSave.setEnabled(true);
                        Toast.makeText(MainActivity2.this,
                                "Kesalahan jaringan: " + t.getLocalizedMessage(),
                                Toast.LENGTH_SHORT).show();
                    }
                });
    }


}
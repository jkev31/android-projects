package com.example.latihan11;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class MainActivity2 extends AppCompatActivity {
    TextView textView3;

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

        textView3 = findViewById(R.id.textView3);
        textView3.setText("Selamat Datang");
        Intent intent = getIntent();
        String token = intent.getStringExtra("token");
        produkread(token);



    }

    private void produkread(String token) {

        // Membuat request untuk mengambil data produk
        Call<ProdukResponse> call = ApiClient.getAuthService().produkread("Bearer " + token);

        call.enqueue(new Callback<ProdukResponse>() {
            @Override
            public void onResponse(Call<ProdukResponse> call, Response<ProdukResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    ProdukResponse body = response.body();
                    String dataProduk = new com.google.gson.Gson().toJson(body.getData());
                    Log.d("PRODUK", "success = " + body.getSuccess());
                    Log.d("PRODUK", new com.google.gson.Gson().toJson(body));
                    textView3.setText(dataProduk);
                    Toast.makeText(
                            MainActivity2.this,
                            "Data produk: " + dataProduk,
                            Toast.LENGTH_LONG
                    ).show();

                    if (body.getData() != null) {
                        for (Datum d : body.getData()) {
                            Log.d("PRODUK", d.getId() + " | " + d.getName() + " | "
                                    + d.getCategory() + " | " + d.getPrice() + " | " + d.getStock());
                        }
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


}
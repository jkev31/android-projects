package com.example.latihanrestapi;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.util.Objects;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class DetailProdukActivity extends AppCompatActivity {
    TextView tvDetailInfo;
    EditText etName, etCategory, etPrice, etStock;
    String token;
    int id;
    Button btnPut, btnPatch, btnDelete;
    Datum produkAwal; // data asli dari show, pembanding untuk PATCH

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_detail_produk);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        tvDetailInfo = findViewById(R.id.tvDetailInfo);
        etName = findViewById(R.id.etName);
        etCategory = findViewById(R.id.etCategory);
        etPrice = findViewById(R.id.etPrice);
        etStock = findViewById(R.id.etStock);

        btnPut = findViewById(R.id.btnPut);
        btnPatch = findViewById(R.id.btnPatch);
        btnDelete = findViewById(R.id.btnDelete);
        setTombolAktif(false); // aktif setelah data berhasil dimuat

        btnPut.setOnClickListener(v -> {
            if (inputValid()) produkput();
        });
        btnPatch.setOnClickListener(v -> {
            if (inputValid()) produkpatch();
        });
        btnDelete.setOnClickListener(v -> konfirmasiHapus());

        token = getIntent().getStringExtra("token");
        id = getIntent().getIntExtra("id", -1); // nilai -1 dipakai kalau id tidak terkirim

        if (token == null || id == -1) {
            tvDetailInfo.setText("Data tidak lengkap");
            return;
        }
        produkshow();
    }

    private void produkshow() {
        ApiClient.getApiService()
                .produkshow("Bearer " + token, id)
                .enqueue(new Callback<ProdukSingleResponse>() {
                    @Override
                    public void onResponse(Call<ProdukSingleResponse> call, Response<ProdukSingleResponse> response) {
                        if (response.isSuccessful() && response.body() != null
                                && response.body().getData() != null) {
                            Datum d = response.body().getData();
                            tvDetailInfo.setText("Detail Produk ID: " + d.getId());
                            etName.setText(d.getName());
                            etCategory.setText(d.getCategory());
                            etPrice.setText(String.valueOf(d.getPrice()));
                            etStock.setText(String.valueOf(d.getStock()));
                            produkAwal = d;
                            setTombolAktif(true);
                        } else {
                            tvDetailInfo.setText("Gagal memuat, kode: " + response.code());
                        }
                    }

                    @Override
                    public void onFailure(Call<ProdukSingleResponse> call, Throwable t) {
                        Toast.makeText(DetailProdukActivity.this, "Kesalahan jaringan: " + t.getLocalizedMessage(), Toast.LENGTH_SHORT).show();
                    }
                });
    }

    private void setTombolAktif(boolean aktif) {
        btnPut.setEnabled(aktif);
        btnPatch.setEnabled(aktif);
        btnDelete.setEnabled(aktif);
    }

    private String teks(EditText input) {
        return input.getText().toString().trim();
    }

    private boolean inputValid() {
        if (teks(etName).isEmpty() || teks(etCategory).isEmpty()
                || teks(etPrice).isEmpty() || teks(etStock).isEmpty()) {
            Toast.makeText(this, "Semua field wajib diisi", Toast.LENGTH_SHORT).show();
            return false;
        }
        try {
            Integer.parseInt(teks(etPrice));
            Integer.parseInt(teks(etStock));
        } catch (NumberFormatException e) {
            Toast.makeText(this, "Harga dan stok harus angka valid", Toast.LENGTH_SHORT).show();
            return false;
        }
        return true;
    }

    private void produkput() {
        setTombolAktif(false);
        ApiClient.getApiService()
                .produkupdate("Bearer " + token, id, teks(etName), teks(etCategory),
                        Integer.parseInt(teks(etPrice)), Integer.parseInt(teks(etStock)))
                .enqueue(hasilAksi("Produk diupdate (PUT)"));
    }

    private void produkpatch() {
        String name = teks(etName);
        String category = teks(etCategory);
        Integer price = Integer.parseInt(teks(etPrice));
        Integer stock = Integer.parseInt(teks(etStock));

        // null = tidak berubah, jadi tidak dikirim
        if (name.equals(produkAwal.getName())) name = null;
        if (category.equals(produkAwal.getCategory())) category = null;
        if (Objects.equals(price, produkAwal.getPrice())) price = null;
        if (Objects.equals(stock, produkAwal.getStock())) stock = null;

        if (name == null && category == null && price == null && stock == null) {
            Toast.makeText(this, "Tidak ada data yang diubah", Toast.LENGTH_SHORT).show();
            return;
        }

        setTombolAktif(false);
        ApiClient.getApiService()
                .produkpatch("Bearer " + token, id, name, category, price, stock)
                .enqueue(hasilAksi("Produk diupdate (PATCH)"));
    }

    private void konfirmasiHapus() {
        new AlertDialog.Builder(this)
                .setTitle("Konfirmasi Hapus")
                .setMessage("Yakin ingin menghapus produk ini?")
                .setPositiveButton("Ya", (dialog, which) -> produkdelete())
                .setNegativeButton("Batal", null)
                .show();
    }

    private void produkdelete() {
        setTombolAktif(false);
        ApiClient.getApiService()
                .produkdelete("Bearer " + token, id)
                .enqueue(hasilAksi("Produk dihapus"));
    }

    private Callback<ProdukSingleResponse> hasilAksi(String pesanSukses) {
        return new Callback<ProdukSingleResponse>() {
            @Override
            public void onResponse(Call<ProdukSingleResponse> call, Response<ProdukSingleResponse> response) {
                if (response.isSuccessful()) {
                    Toast.makeText(DetailProdukActivity.this, pesanSukses, Toast.LENGTH_SHORT).show();
                    finish();
                } else {
                    setTombolAktif(true);
                    Toast.makeText(DetailProdukActivity.this, "Gagal, kode: " + response.code(), Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<ProdukSingleResponse> call, Throwable t) {
                setTombolAktif(true);
                Toast.makeText(DetailProdukActivity.this, "Kesalahan jaringan: " + t.getLocalizedMessage(), Toast.LENGTH_SHORT).show();
            }
        };
    }

}
package com.example.latihanrestapi;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class LoginActivity extends AppCompatActivity {

    // deklarasi xml
    private EditText etEmail, etPassword;
    private Button btnLogin;

    @Override
    protected void onCreate(Bundle savedInstanceState) { // memasang layout
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_login);

        // menghubungkan view ke activity lewat findViewById
        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);
        btnLogin = findViewById(R.id.btnLogin);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        btnLogin.setOnClickListener(v -> {
            String email = etEmail.getText().toString().trim();
            String password = etPassword.getText().toString().trim();
            if (email.isEmpty() || password.isEmpty()) {
                Toast.makeText(this, "Email dan password wajib diisi", Toast.LENGTH_SHORT).show();
                return;
            }

            performLogin(email, password); // memanggil performLogin dengan parameter email & password
        });
    }

    private void performLogin(String email, String password) {
        btnLogin.setEnabled(false);

        // Membuat objek LoginRequest request = new LoginRequest(email, password);
        Call<LoginResponse> call = ApiClient.getApiService().login1(email, password);

        call.enqueue(new Callback<LoginResponse>() { // enqueue: request jalan di background
            @Override
            public void onResponse(Call<LoginResponse> call, Response<LoginResponse> response) { // server menjawab.
                // Kalau success bernilai true, token dikirim ke ProdukActivity lewat putExtra
                btnLogin.setEnabled(true); // button login tetap aktif
                LoginResponse body = response.body();

                if (response.isSuccessful() && body != null
                        && Boolean.TRUE.equals(body.getSuccess())) {

                    String token = body.getToken();
                    Log.d("PRODUK", "Token dari login: " + token);

                    Intent intent = new Intent(LoginActivity.this, ProdukActivity.class);
                    intent.putExtra("token", token);   // baris ini wajib ada
                    startActivity(intent);

                } else {
                    Toast.makeText(LoginActivity.this, "Login gagal", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<LoginResponse> call, Throwable t) {
                btnLogin.setEnabled(true);
                Toast.makeText(
                        LoginActivity.this,
                        "Kesalahan jaringan: " + t.getLocalizedMessage(),
                        Toast.LENGTH_SHORT
                ).show();
            }
        });
    }

    private void saveAuthToken(String token) {
        SharedPreferences prefs = getSharedPreferences("auth_prefs", MODE_PRIVATE);
        prefs.edit().putString("auth_token", token).apply();
    }
}
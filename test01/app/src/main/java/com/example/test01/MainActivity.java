package com.example.test01;

import android.os.Bundle;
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

public class MainActivity extends AppCompatActivity {

    ApiServices apiServices = ApiClient.getApiServices();

    Button btnSave;
    EditText etNama, etAlamat, etTelp, etUmur, etPendidikan;
    TextView tvConnection;

    RecyclerView recyclerView;

    List<Item> itemList = new ArrayList<>();
    ItemAdapter adapter;

    private WebSocketManager ws;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        tvConnection = findViewById(R.id.tvConnection);
        etNama = findViewById(R.id.etNama);
        etAlamat = findViewById(R.id.etAlamat);
        etTelp = findViewById(R.id.etTelp);
        etUmur = findViewById(R.id.etUmur);
        etPendidikan = findViewById(R.id.etPendidikan);
        btnSave = findViewById(R.id.btnSave);
        recyclerView = findViewById(R.id.recyclerView);

        adapter = new ItemAdapter(itemList, apiServices, this::loadData);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setAdapter(adapter);

        loadData();
        cekIzinNotifikasi();

        // Satu-satunya WebSocketManager (host = IP ApiClient, key = REVERB_APP_KEY)
        ws = new WebSocketManager(
                "192.168.101.7",
                "kxh6mte4og1v5gxbcjq9",
                new WebSocketManager.Listener() {
                    @Override
                    public void onStatus(String status) {
                        runOnUiThread(() -> tvConnection.setText(status));
                    }

                    @Override
                    public void onSubscribed() {
                        // Sinkron awal saat subscribe berhasil, tanpa notifikasi
                        runOnUiThread(() -> loadData());
                    }

                    @Override
                    public void onDataChanged(String action) {
                        runOnUiThread(() -> {
                            loadData();
                            String msg;
                            if (action.equals("created")) {
                                msg = "Data karyawan ditambah";
                            } else if (action.equals("deleted")) {
                                msg = "Data karyawan dihapus";
                            } else {
                                msg = "Data karyawan diubah";
                            }
                            showTopNotification("Data Karyawan Diperbarui", msg);
                        });
                    }
                }
        );

        btnSave.setOnClickListener(v -> {
            String nama = etNama.getText().toString().trim();
            String alamat = etAlamat.getText().toString().trim();
            String telp = etTelp.getText().toString().trim();
            String strUmur = etUmur.getText().toString().trim();
            String pendidikan = etPendidikan.getText().toString().trim();

            if (nama.isEmpty() || telp.isEmpty()) {
                Toast.makeText(MainActivity.this, "Nama dan telp harus diisi", Toast.LENGTH_SHORT).show();
                return;
            }

            if (strUmur.isEmpty()) {
                Toast.makeText(MainActivity.this, "Umur harus diisi", Toast.LENGTH_SHORT).show();
                return;
            }

            int umur;
            try {
                umur = Integer.parseInt(strUmur);
            } catch (NumberFormatException e) {
                Toast.makeText(MainActivity.this, "Umur tidak valid", Toast.LENGTH_SHORT).show();
                return;
            }
            if (umur <= 0) {
                Toast.makeText(MainActivity.this, "Umur tidak boleh 0", Toast.LENGTH_SHORT).show();
                return;
            }

            if (pendidikan.isEmpty()) {
                pendidikan = "SMA/SMK";
            }

            apiServices.createKaryawan(nama, alamat, telp, umur, pendidikan).enqueue(new Callback<Item>() {
                @Override
                public void onResponse(Call<Item> call, Response<Item> response) {
                    if (response.isSuccessful()) {
                        Toast.makeText(MainActivity.this, "Item berhasil ditambahkan", Toast.LENGTH_SHORT).show();
                        etNama.setText("");
                        etAlamat.setText("");
                        etTelp.setText("");
                        etUmur.setText("");
                        etPendidikan.setText("");
                        loadData();
                    } else {
                        Toast.makeText(MainActivity.this, "Gagal: " + response.code(), Toast.LENGTH_SHORT).show();
                    }
                }

                @Override
                public void onFailure(Call<Item> call, Throwable t) {
                    Toast.makeText(MainActivity.this, "Error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
                }
            });
        });
    }

    @Override
    protected void onStart() {
        super.onStart();
        if (ws != null) ws.connect();
    }

    @Override
    protected void onDestroy() {
        if (ws != null) ws.disconnect();
        super.onDestroy();
    }

    private void loadData() {
        apiServices.getAllKaryawan().enqueue(new Callback<KaryawanResponse>() {
            @Override
            public void onResponse(Call<KaryawanResponse> call, Response<KaryawanResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    List<Item> dataDariApi = response.body().getData();
                    if (dataDariApi != null) {
                        itemList.clear();
                        itemList.addAll(dataDariApi);
                        adapter.notifyDataSetChanged();
                    }
                } else {
                    Toast.makeText(MainActivity.this, "Gagal ambil data: " + response.code(), Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<KaryawanResponse> call, Throwable t) {
                Toast.makeText(MainActivity.this, "Error API: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void cekIzinNotifikasi() {
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.TIRAMISU) {
            if (androidx.core.content.ContextCompat.checkSelfPermission(
                    this, android.Manifest.permission.POST_NOTIFICATIONS)
                    != android.content.pm.PackageManager.PERMISSION_GRANTED) {
                androidx.core.app.ActivityCompat.requestPermissions(
                        this,
                        new String[]{android.Manifest.permission.POST_NOTIFICATIONS},
                        101
                );
            }
        }
    }

    private void showTopNotification(String title, String message) {
        String channelId = "channel_karyawan_realtime";
        android.app.NotificationManager manager =
                (android.app.NotificationManager) getSystemService(NOTIFICATION_SERVICE);

        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {
            android.app.NotificationChannel channel = new android.app.NotificationChannel(
                    channelId,
                    "Update Karyawan Realtime",
                    android.app.NotificationManager.IMPORTANCE_HIGH
            );
            channel.setDescription("Notifikasi perubahan data karyawan secara realtime");
            channel.enableVibration(true);
            if (manager != null) {
                manager.createNotificationChannel(channel);
            }
        }

        androidx.core.app.NotificationCompat.Builder builder =
                new androidx.core.app.NotificationCompat.Builder(this, channelId)
                        .setSmallIcon(R.mipmap.ic_launcher)
                        .setContentTitle(title)
                        .setContentText(message)
                        .setPriority(androidx.core.app.NotificationCompat.PRIORITY_HIGH)
                        .setDefaults(androidx.core.app.NotificationCompat.DEFAULT_ALL)
                        .setAutoCancel(true);

        if (manager != null) {
            manager.notify((int) System.currentTimeMillis(), builder.build());
        }
    }
}
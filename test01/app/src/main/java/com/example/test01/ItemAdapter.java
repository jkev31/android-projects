package com.example.test01;

import android.app.AlertDialog;
import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ItemAdapter extends RecyclerView.Adapter<ItemAdapter.ItemViewHolder> {
    private List<Item> itemList;
    private ApiServices apiServices;
    private Runnable onRefreshNeeded;

    public ItemAdapter(List<Item> itemList, ApiServices apiServices, Runnable onRefreshNeeded) {
        this.itemList = itemList;
        this.apiServices = apiServices;
        this.onRefreshNeeded = onRefreshNeeded;
    }

    @NonNull
    @Override
    public ItemViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_row, parent, false);
        return new ItemViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull ItemViewHolder holder, int position) {
        Item item = itemList.get(position);
        holder.text1.setText("ID: " + item.getId() + " (v" + item.getVersion() + ")");
        holder.text2.setText(item.getNama());
        holder.text3.setText(item.getTelp());
        holder.text4.setText("Umur: " + item.getUmur());
        holder.text5.setText(item.getPendidikan());
        holder.text6.setText(item.getAlamat());

        // Klik untuk Edit
        holder.itemView.setOnClickListener(v -> {
            Context context = v.getContext();
            LayoutInflater inflater = LayoutInflater.from(context);
            View dialogView = inflater.inflate(R.layout.dialog_edit_item, null);

            EditText etEditNama = dialogView.findViewById(R.id.etEditNama);
            EditText etEditAlamat = dialogView.findViewById(R.id.etEditAlamat);
            EditText etEditTelp = dialogView.findViewById(R.id.etEditTelp);
            EditText etEditUmur = dialogView.findViewById(R.id.etEditUmur);
            EditText etEditPendidikan = dialogView.findViewById(R.id.etEditPendidikan);

            etEditNama.setText(item.getNama());
            etEditAlamat.setText(item.getAlamat());
            etEditTelp.setText(item.getTelp());
            etEditUmur.setText(String.valueOf(item.getUmur()));
            etEditPendidikan.setText(item.getPendidikan());

            // Simpan versi saat dialog dibuka (tidak ikut berubah jika ada event WebSocket)
            int editingVersion = item.getVersion();

            new AlertDialog.Builder(context)
                    .setTitle("Edit Item")
                    .setView(dialogView)
                    .setPositiveButton("Simpan", (dialog, which) -> {
                        String nama = etEditNama.getText().toString();
                        String alamat = etEditAlamat.getText().toString();
                        String strTelp = etEditTelp.getText().toString();
                        String strUmur = etEditUmur.getText().toString().trim();
                        if (nama.isEmpty() || strTelp.isEmpty() || strUmur.isEmpty()) {
                            Toast.makeText(context, "Nama, telp, dan umur wajib diisi", Toast.LENGTH_SHORT).show();
                            return;
                        }
                        int umur = Integer.parseInt(strUmur);
                        String pendidikan = etEditPendidikan.getText().toString();

                        apiServices.updateKaryawan(item.getId(), nama, alamat, strTelp, umur, pendidikan, editingVersion)
                                .enqueue(new Callback<Item>() {
                                    @Override
                                    public void onResponse(Call<Item> call, Response<Item> response) {
                                        // Cek konflik versi (HTTP 409) sebelum response.isSuccessful()
                                        if (response.code() == 409) {
                                            Toast.makeText(context,
                                                    "Data telah diubah. Pilih ulang biodata.",
                                                    Toast.LENGTH_LONG).show();
                                            if (onRefreshNeeded != null) {
                                                onRefreshNeeded.run();
                                            }
                                            return;
                                        }

                                        if (response.isSuccessful()) {
                                            item.setNama(nama);
                                            item.setAlamat(alamat);
                                            item.setTelp(strTelp);
                                            item.setUmur(umur);
                                            item.setPendidikan(pendidikan);
                                            item.setVersion(editingVersion + 1);
                                            notifyItemChanged(holder.getAdapterPosition());
                                            Toast.makeText(context, "Item diupdate", Toast.LENGTH_SHORT).show();
                                        } else {
                                            Toast.makeText(context, "Gagal update: " + response.code(), Toast.LENGTH_SHORT).show();
                                        }
                                    }

                                    @Override
                                    public void onFailure(Call<Item> call, Throwable t) {
                                        Toast.makeText(context, "Error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
                                    }
                                });
                    })
                    .setNegativeButton("Batal", null)
                    .show();
        });

        // Long klik untuk Delete
        holder.itemView.setOnLongClickListener(v -> {
            new AlertDialog.Builder(v.getContext())
                    .setTitle("Konfirmasi Hapus")
                    .setMessage("Yakin ingin menghapus item ini?")
                    .setPositiveButton("Ya", (dialog, which) -> {
                        apiServices.deleteKaryawan(item.getId()).enqueue(new Callback<Void>() {
                            @Override
                            public void onResponse(Call<Void> call, Response<Void> response) {
                                if (response.isSuccessful()) {
                                    int currentPosition = holder.getAdapterPosition();
                                    if (currentPosition != RecyclerView.NO_POSITION) {
                                        itemList.remove(currentPosition);
                                        notifyItemRemoved(currentPosition);
                                    }
                                    Toast.makeText(v.getContext(), "Item dihapus", Toast.LENGTH_SHORT).show();
                                } else {
                                    Toast.makeText(v.getContext(), "Gagal hapus: " + response.code(), Toast.LENGTH_SHORT).show();
                                }
                            }

                            @Override
                            public void onFailure(Call<Void> call, Throwable t) {
                                Toast.makeText(v.getContext(), "Error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
                            }
                        });
                    })
                    .setNegativeButton("Batal", null)
                    .show();
            return true;
        });
    }

    @Override
    public int getItemCount() {
        return itemList.size();
    }

    public static class ItemViewHolder extends RecyclerView.ViewHolder {
        TextView text1, text2, text3, text4, text5, text6;

        public ItemViewHolder(@NonNull View itemView) {
            super(itemView);
            text1 = itemView.findViewById(R.id.tvNama);
            text2 = itemView.findViewById(R.id.tvDetail1);
            text3 = itemView.findViewById(R.id.tvDetail2);
            text4 = itemView.findViewById(R.id.tvDetail3);
            text5 = itemView.findViewById(R.id.tvDetail4);
            text6 = itemView.findViewById(R.id.tvDetail5);
        }
    }
}
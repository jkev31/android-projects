package com.example.latihan11;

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

import okhttp3.ResponseBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ItemAdapter extends RecyclerView.Adapter<ItemAdapter.ItemViewHolder> {


    private List<Datum> itemList;
    private String token;



    public ItemAdapter(List<Datum> itemList, String token) {
        this.itemList = itemList;
        this.token = token;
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
        Datum item = itemList.get(position);


        holder.text1.setText("Nama: " + item.getName());
        holder.text2.setText("Harga: " + String.valueOf(item.getPrice()));
        holder.text3.setText("Stok: " + String.valueOf(item.getStock()));
        String kategori = item.getCategory() != null ? item.getCategory() : "-";
        holder.text4.setText("Kategori: " + kategori);


        //EDIT
        holder.itemView.setOnClickListener(v -> {
            Context context = v.getContext();
            LayoutInflater inflater = LayoutInflater.from(context);
            View dialogView = inflater.inflate(R.layout.dialog_edit_item, null);

            EditText etEditNama = dialogView.findViewById(R.id.etEditNama);
            EditText etEditKategori = dialogView.findViewById(R.id.etEditKategori);
            EditText etEditHarga = dialogView.findViewById(R.id.etEditHarga);
            EditText etEditStok = dialogView.findViewById(R.id.etEditStok);

            // Isi data lama ke dialog
            etEditNama.setText(item.getName());
            etEditKategori.setText(item.getCategory());
            etEditHarga.setText(String.valueOf(item.getPrice()));
            etEditStok.setText(String.valueOf(item.getStock()));

            new AlertDialog.Builder(context)
                    .setTitle("Edit Item")
                    .setView(dialogView)
                    .setPositiveButton("Simpan", (dialog, which) -> {
                        String strNama = etEditNama.getText().toString().trim();
                        String strKategori = etEditKategori.getText().toString().trim();
                        String strHarga = etEditHarga.getText().toString().trim();
                        String strStok = etEditStok.getText().toString().trim();


                        if (strHarga.isEmpty() || strStok.isEmpty()) {
                            Toast.makeText(context, "Harga dan Stok tidak boleh kosong", Toast.LENGTH_SHORT).show();
                            return;
                        }

                        int harga, stok;
                        try {
                            harga = Integer.parseInt(strHarga);
                            stok = Integer.parseInt(strStok);
                        } catch (NumberFormatException e) {
                            Toast.makeText(context, "Harga dan Stok harus angka valid", Toast.LENGTH_SHORT).show();
                            return;
                        }

                        // Panggil API untuk update item
                        ApiClient.getAuthService()
                                .produkupdate("Bearer " + token, item.getId(),
                                        strNama, strKategori, harga, stok)
                                .enqueue(new Callback<ResponseBody>() {
                                    @Override
                                    public void onResponse(Call<ResponseBody> call, Response<ResponseBody> response) {
                                        if (response.isSuccessful()) {
                                            item.setName(strNama);
                                            item.setCategory(strKategori);
                                            item.setPrice(harga);
                                            item.setStock(stok);
                                            int pos = holder.getAdapterPosition();
                                            if (pos != RecyclerView.NO_POSITION) {
                                                notifyItemChanged(pos);
                                            }
                                            Toast.makeText(context, "Item diupdate", Toast.LENGTH_SHORT).show();
                                        } else {
                                            Toast.makeText(context,
                                                    "Gagal update (Kode: " + response.code() + ")",
                                                    Toast.LENGTH_SHORT).show();
                                        }
                                    }

                                    @Override
                                    public void onFailure(Call<ResponseBody> call, Throwable t) {
                                        Toast.makeText(context,
                                                "Kesalahan jaringan: " + t.getLocalizedMessage(),
                                                Toast.LENGTH_SHORT).show();
                                    }
                                });



                        // Refresh tampilan baris yang diubah
                        notifyItemChanged(holder.getAdapterPosition());
                        Toast.makeText(context, "Item diupdate", Toast.LENGTH_SHORT).show();
                    })
                    .setNegativeButton("Batal", null)
                    .show();
        });

        //DELETE
        holder.itemView.setOnLongClickListener(v -> {
            Context context = v.getContext();
            new AlertDialog.Builder(v.getContext())
                    .setTitle("Konfirmasi Hapus")
                    .setMessage("Yakin ingin menghapus item ini?")
                    .setPositiveButton("Ya", (dialog, which) -> {

                        // Panggil API untuk menghapus item
                        ApiClient.getAuthService()
                                .produkdelete("Bearer " + token, item.getId())
                                .enqueue(new Callback<ResponseBody>() {
                                    @Override
                                    public void onResponse(Call<ResponseBody> call, Response<ResponseBody> response) {
                                        if (response.isSuccessful()) {
                                            int pos = holder.getAdapterPosition();
                                            if (pos != RecyclerView.NO_POSITION) {
                                                itemList.remove(pos);
                                                notifyItemRemoved(pos);
                                                notifyItemRangeChanged(pos, itemList.size());
                                            }
                                            Toast.makeText(context, "Item dihapus", Toast.LENGTH_SHORT).show();
                                        } else {
                                            Toast.makeText(context,
                                                    "Gagal hapus (Kode: " + response.code() + ")",
                                                    Toast.LENGTH_SHORT).show();
                                        }
                                    }

                                    @Override
                                    public void onFailure(Call<ResponseBody> call, Throwable t) {
                                        Toast.makeText(context,
                                                "Kesalahan jaringan: " + t.getLocalizedMessage(),
                                                Toast.LENGTH_SHORT).show();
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
        TextView text1, text2, text3, text4;

        public ItemViewHolder(@NonNull View itemView) {
            super(itemView);
            text1 = itemView.findViewById(R.id.tvNama);
            text2 = itemView.findViewById(R.id.tvDetail1);
            text3 = itemView.findViewById(R.id.tvDetail2);
            text4 = itemView.findViewById(R.id.tvDetail3);
        }
    }
}
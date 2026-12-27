package com.example.latihanrestapi;

import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class ProdukAdapter extends RecyclerView.Adapter<ProdukAdapter.ProdukViewHolder> {
    private List<Produk> listProduk;
    private String token;

    public ProdukAdapter(List<Produk> listProduk, String token) {
        this.listProduk = listProduk;
        this.token = token;
    }

    @NonNull
    @Override
    public ProdukViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) { // membuat tampilan baris dari item_row.xml
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_row, parent, false);
        return new ProdukViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ProdukViewHolder holder, int position) { // mengisi baris dengan data sesuai position
        Produk item = listProduk.get(position);

        holder.tvId.setText(item.getId() != null ? String.valueOf(item.getId()) : "-");
        holder.tvName.setText(item.getName() != null ? "Nama: " + item.getName() : "-");
        holder.tvCategory.setText(item.getCategory() != null ? "Kategori: " + item.getCategory() : "-");
        holder.tvPrice.setText(item.getPrice() != null ? "Rp " + item.getPrice() : "-");
        holder.tvStock.setText(item.getStock() != null ? "Stok: " + item.getStock() : "-");

        holder.itemView.setOnClickListener(v -> {
            Intent intent = new Intent(v.getContext(), DetailProdukActivity.class);
            intent.putExtra("token", token);
            intent.putExtra("id", item.getId());
            v.getContext().startActivity(intent);
        });
    }

    @Override
    public int getItemCount() { // jumlah baris
        return listProduk != null ? listProduk.size() : 0;
    }

    public static class ProdukViewHolder extends RecyclerView.ViewHolder { // menyimpan hasil findViewById supaya tidak dicari berulang
        TextView tvId, tvName, tvCategory, tvPrice, tvStock;

        public ProdukViewHolder(@NonNull View itemView) {
            super(itemView);
            tvId = itemView.findViewById(R.id.tvId);
            tvName = itemView.findViewById(R.id.tvName);
            tvCategory = itemView.findViewById(R.id.tvCategory);
            tvPrice = itemView.findViewById(R.id.tvPrice);
            tvStock = itemView.findViewById(R.id.tvStock);
        }
    }
}

package com.prm392_g1.sneakerhub.adapters;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.prm392_g1.sneakerhub.ProductDetailActivity;
import com.prm392_g1.sneakerhub.R;
import com.prm392_g1.sneakerhub.entities.Product;
import com.prm392_g1.sneakerhub.utils.CurrencyUtils;

import java.util.List;

public class ProductAdapter extends RecyclerView.Adapter<ProductAdapter.ProductViewHolder> {
    private List<Product> products;
    private Context context;

    public ProductAdapter(List<Product> products) {
        this.products = products;
    }

    public ProductAdapter(List<Product> products, Context context) {
        this.products = products;
        this.context = context;
    }

    public static class ProductViewHolder extends RecyclerView.ViewHolder {
        ImageView imgProduct;
        TextView tvName, tvPrice;

        public ProductViewHolder(View itemView) {
            super(itemView);
            imgProduct = itemView.findViewById(R.id.imgProduct);
            tvName = itemView.findViewById(R.id.tvName);
            tvPrice = itemView.findViewById(R.id.tvPrice);
        }
    }

    @NonNull
    @Override
    public ProductViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        // Get context from parent if not provided in constructor
        if (context == null) {
            context = parent.getContext();
        }
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_product, parent, false);
        return new ProductViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull ProductViewHolder holder, int position) {
        Product p = products.get(position);
        holder.tvName.setText(p.name);

        // Convert price to VND and format
        double priceInVND = p.price;
        holder.tvPrice.setText(CurrencyUtils.formatVND(priceInVND));

        // Load ảnh bằng Glide
        Glide.with(holder.itemView.getContext())
                .load(p.image)
                .placeholder(R.drawable.ic_products)
                .error(R.drawable.ic_products)
                .into(holder.imgProduct);

        holder.itemView.setOnClickListener(v -> {
            Context clickContext = context != null ? context : holder.itemView.getContext();
            Intent intent = new Intent(clickContext, ProductDetailActivity.class);
            intent.putExtra("productId", p.id);
            clickContext.startActivity(intent);
        });
    }

    @Override
    public int getItemCount() {
        return products.size();
    }
}
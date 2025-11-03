package com.prm392_g1.sneakerhub.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.prm392_g1.sneakerhub.R;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class SizeAdapter extends RecyclerView.Adapter<SizeAdapter.SizeViewHolder> {

    public interface OnSizeClickListener {
        void onSizeClick(String size);
    }

    private List<String> sizes;
    private String selectedSize = "";
    private OnSizeClickListener listener;
    private Set<String> availableSizes = new HashSet<>();
    private boolean allItemsEnabled = true;

    public SizeAdapter(List<String> sizes, OnSizeClickListener listener) {
        this.sizes = sizes;
        this.listener = listener;
        this.availableSizes.addAll(sizes); // Initially all sizes are available
    }

    public void setSelectedSize(String size) {
        this.selectedSize = size;
        notifyDataSetChanged();
    }

    public String getSelectedSize() {
        return selectedSize;
    }
    
    public void updateAvailableItems(Set<String> availableItems) {
        allItemsEnabled = false;
        this.availableSizes.clear();
        this.availableSizes.addAll(availableItems);
        notifyDataSetChanged();
    }
    
    public void enableAllItems() {
        allItemsEnabled = true;
        this.availableSizes.clear();
        this.availableSizes.addAll(sizes);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public SizeViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_size_selector, parent, false);
        return new SizeViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull SizeViewHolder holder, int position) {
        String size = sizes.get(position);
        holder.tvSize.setText(size);

        boolean isSelected = size.equals(selectedSize);
        boolean isAvailable = allItemsEnabled || availableSizes.contains(size);
        holder.itemView.setSelected(isSelected);

        if (isSelected) {
            holder.itemView.setBackgroundResource(R.drawable.size_selected_background);
            holder.tvSize.setTextColor(holder.itemView.getContext().getColor(R.color.white));
            holder.itemView.setAlpha(1.0f);
        } else if (!isAvailable) {
            // Disabled state
            holder.itemView.setBackgroundResource(R.drawable.size_disabled_background);
            holder.tvSize.setTextColor(holder.itemView.getContext().getColor(R.color.gray_400));
            holder.itemView.setAlpha(0.5f);
        } else {
            // Normal unselected state
            holder.itemView.setBackgroundResource(R.drawable.size_unselected_background);
            holder.tvSize.setTextColor(holder.itemView.getContext().getColor(R.color.text_primary));
            holder.itemView.setAlpha(1.0f);
        }

        holder.itemView.setOnClickListener(v -> {
            if (isAvailable && listener != null) {
                if (isSelected) {
                    // If already selected, tell listener to deselect
                    listener.onSizeClick(size); // The listener will handle deselection
                } else {
                    // If not selected, tell listener to select
                    listener.onSizeClick(size);
                }
            }
        });
    }

    @Override
    public int getItemCount() {
        return sizes.size();
    }

    static class SizeViewHolder extends RecyclerView.ViewHolder {
        TextView tvSize;

        SizeViewHolder(@NonNull View itemView) {
            super(itemView);
            tvSize = itemView.findViewById(R.id.tv_size);
        }
    }
}

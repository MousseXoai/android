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

public class ColorAdapter extends RecyclerView.Adapter<ColorAdapter.ColorViewHolder> {

    public interface OnColorClickListener {
        void onColorClick(String color);
    }

    private List<String> colors;
    private String selectedColor = "";
    private OnColorClickListener listener;
    private Set<String> availableColors = new HashSet<>();
    private boolean allItemsEnabled = true;

    public ColorAdapter(List<String> colors, OnColorClickListener listener) {
        this.colors = colors;
        this.listener = listener;
        this.availableColors.addAll(colors); // Initially all colors are available
    }

    public void setSelectedColor(String color) {
        this.selectedColor = color;
        notifyDataSetChanged();
    }

    public String getSelectedColor() {
        return selectedColor;
    }
    
    public void updateAvailableItems(Set<String> availableItems) {
        allItemsEnabled = false;
        this.availableColors.clear();
        this.availableColors.addAll(availableItems);
        notifyDataSetChanged();
    }
    
    public void enableAllItems() {
        allItemsEnabled = true;
        this.availableColors.clear();
        this.availableColors.addAll(colors);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ColorViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_color_selector, parent, false);
        return new ColorViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ColorViewHolder holder, int position) {
        String color = colors.get(position);
        holder.tvColor.setText(color);

        boolean isSelected = color.equals(selectedColor);
        boolean isAvailable = allItemsEnabled || availableColors.contains(color);
        holder.itemView.setSelected(isSelected);

        if (isSelected) {
            holder.itemView.setBackgroundResource(R.drawable.color_selected_background);
            holder.tvColor.setTextColor(holder.itemView.getContext().getColor(R.color.white));
            holder.itemView.setAlpha(1.0f);
        } else if (!isAvailable) {
            // Disabled state
            holder.itemView.setBackgroundResource(R.drawable.color_disabled_background);
            holder.tvColor.setTextColor(holder.itemView.getContext().getColor(R.color.gray_400));
            holder.itemView.setAlpha(0.5f);
        } else {
            // Normal unselected state
            holder.itemView.setBackgroundResource(R.drawable.color_unselected_background);
            holder.tvColor.setTextColor(holder.itemView.getContext().getColor(R.color.text_primary));
            holder.itemView.setAlpha(1.0f);
        }

        holder.itemView.setOnClickListener(v -> {
            if (isAvailable && listener != null) {
                if (isSelected) {
                    // If already selected, tell listener to deselect
                    listener.onColorClick(color); // The listener will handle deselection
                } else {
                    // If not selected, tell listener to select
                    listener.onColorClick(color);
                }
            }
        });
    }

    @Override
    public int getItemCount() {
        return colors.size();
    }

    static class ColorViewHolder extends RecyclerView.ViewHolder {
        TextView tvColor;

        ColorViewHolder(@NonNull View itemView) {
            super(itemView);
            tvColor = itemView.findViewById(R.id.tv_color);
        }
    }
}

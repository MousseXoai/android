package com.prm392_g1.sneakerhub.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.prm392_g1.sneakerhub.R;
import com.prm392_g1.sneakerhub.entities.OrderHistory;
import com.prm392_g1.sneakerhub.utils.CurrencyUtils;
import java.util.List;

public class OrderHistoryAdapter extends RecyclerView.Adapter<OrderHistoryAdapter.OrderHistoryViewHolder> {
    
    public interface OrderHistoryActionListener {
        String getStatusDisplayName(String status);
        String formatDate(long timestamp);
    }

    private List<OrderHistory> orderHistories;
    private OrderHistoryActionListener actionListener;

    // Simplified constructor - only need OrderHistory list
    public OrderHistoryAdapter(List<OrderHistory> orderHistories, OrderHistoryActionListener actionListener) {
        this.orderHistories = orderHistories;
        this.actionListener = actionListener;
    }
    
    @NonNull
    @Override
    public OrderHistoryViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_order_history, parent, false);
        return new OrderHistoryViewHolder(view);
    }
    
    @Override
    public void onBindViewHolder(@NonNull OrderHistoryViewHolder holder, int position) {
        OrderHistory orderHistory = orderHistories.get(position);
        
        // Use product information directly from OrderHistory
        holder.tvProductName.setText(orderHistory.product_name != null ? orderHistory.product_name : "Unknown Product");
        
        // Display unit price from OrderHistory
        double unitPriceInVND = orderHistory.unit_price;
        holder.tvProductPrice.setText("Unit: " + CurrencyUtils.formatVND(unitPriceInVND));
        
        // Display status with formatting
        if (actionListener != null) {
            holder.tvStatus.setText(actionListener.getStatusDisplayName(orderHistory.status));
            holder.tvCreatedDate.setText("Created: " + actionListener.formatDate(orderHistory.created_date));
            holder.tvUpdatedDate.setText("Updated: " + actionListener.formatDate(orderHistory.updated_date));
        } else {
            holder.tvStatus.setText(orderHistory.status);
            holder.tvCreatedDate.setText("Created: N/A");
            holder.tvUpdatedDate.setText("Updated: N/A");
        }

        // Display quantity
        holder.tvQuantity.setText("Qty: " + orderHistory.quantity);

        // Display size and color from OrderHistory
        StringBuilder variantInfo = new StringBuilder();
        if (orderHistory.size != null && !orderHistory.size.isEmpty()) {
            variantInfo.append("Size: ").append(orderHistory.size);
        }
        if (orderHistory.colour != null && !orderHistory.colour.isEmpty()) {
            if (variantInfo.length() > 0) variantInfo.append(" | ");
            variantInfo.append("Color: ").append(orderHistory.colour);
        }
        
        if (variantInfo.length() > 0) {
            holder.tvVariantInfo.setText(variantInfo.toString());
            holder.tvVariantInfo.setVisibility(View.VISIBLE);
        } else {
            holder.tvVariantInfo.setVisibility(View.GONE);
        }

        // Display total price from OrderHistory
        double totalPriceInVND = orderHistory.total_price;
        holder.tvTotalPrice.setText("Total: " + CurrencyUtils.formatVND(totalPriceInVND));

        // Set shipping details
        if (orderHistory.shipping_address != null && !orderHistory.shipping_address.isEmpty()) {
            holder.tvShippingAddress.setText("Address: " + orderHistory.shipping_address);
            holder.tvShippingAddress.setVisibility(View.VISIBLE);
        } else {
            holder.tvShippingAddress.setVisibility(View.GONE);
        }
        
        if (orderHistory.shipping_phone != null && !orderHistory.shipping_phone.isEmpty()) {
            holder.tvShippingPhone.setText("Phone: " + orderHistory.shipping_phone);
            holder.tvShippingPhone.setVisibility(View.VISIBLE);
        } else {
            holder.tvShippingPhone.setVisibility(View.GONE);
        }
        
        // Set status color
        switch (orderHistory.status) {
            case "COMPLETED":
                holder.tvStatus.setTextColor(0xFF4CAF50); // Green
                break;
            case "CANCELLED":
                holder.tvStatus.setTextColor(0xFFF44336); // Red
                break;
            case "PENDING":
                holder.tvStatus.setTextColor(0xFFFF9800); // Orange
                break;
            case "IN_PROGRESS":
                holder.tvStatus.setTextColor(0xFF2196F3); // Blue
                break;
            default:
                holder.tvStatus.setTextColor(0xFF666666); // Gray
                break;
        }
    }
    
    @Override
    public int getItemCount() {
        return orderHistories.size();
    }
    
    static class OrderHistoryViewHolder extends RecyclerView.ViewHolder {
        TextView tvProductName, tvStatus, tvProductPrice, tvQuantity, tvTotalPrice;
        TextView tvCreatedDate, tvUpdatedDate, tvShippingAddress, tvShippingPhone;
        TextView tvVariantInfo;
        
        public OrderHistoryViewHolder(@NonNull View itemView) {
            super(itemView);
            tvProductName = itemView.findViewById(R.id.tvProductName);
            tvStatus = itemView.findViewById(R.id.tvStatus);
            tvProductPrice = itemView.findViewById(R.id.tvProductPrice);
            tvQuantity = itemView.findViewById(R.id.tvQuantity);
            tvTotalPrice = itemView.findViewById(R.id.tvTotalPrice);
            tvCreatedDate = itemView.findViewById(R.id.tvCreatedDate);
            tvUpdatedDate = itemView.findViewById(R.id.tvUpdatedDate);
            tvShippingAddress = itemView.findViewById(R.id.tvShippingAddress);
            tvShippingPhone = itemView.findViewById(R.id.tvShippingPhone);
            tvVariantInfo = itemView.findViewById(R.id.tvVariantInfo);
        }
    }
}

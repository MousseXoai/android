package com.prm392_g1.sneakerhub.adapters;

import android.content.Intent;
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;
import com.prm392_g1.sneakerhub.OrderDetailActivity;
import com.prm392_g1.sneakerhub.R;
import com.prm392_g1.sneakerhub.entities.OrderHistory;
import com.prm392_g1.sneakerhub.enums.StatusEnum;
import com.prm392_g1.sneakerhub.utils.CurrencyUtils;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class OrderHistoryAdminAdapter extends RecyclerView.Adapter<OrderHistoryAdminAdapter.OrderHistoryViewHolder> {
    private List<OrderHistory> orderHistories = new ArrayList<>();
    private OnOrderHistoryClickListener listener;

    public interface OnOrderHistoryClickListener {
        void onOrderHistoryStatusUpdate(OrderHistory orderHistory);
        String formatDate(long timestamp);
        String getStatusDisplayName(String status);
    }

    public void setOnOrderHistoryClickListener(OnOrderHistoryClickListener listener) {
        this.listener = listener;
    }

    public void setOrderHistories(List<OrderHistory> orderHistories) {
        this.orderHistories = orderHistories;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public OrderHistoryViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_order_admin, parent, false);
        return new OrderHistoryViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull OrderHistoryViewHolder holder, int position) {
        OrderHistory orderHistory = orderHistories.get(position);
        holder.bind(orderHistory);
    }

    @Override
    public int getItemCount() {
        return orderHistories.size();
    }

    class OrderHistoryViewHolder extends RecyclerView.ViewHolder {
        private TextView textOrderId, textTotalPrice, textStatus, textDate, textCustomer, textProductName;
        private Button btnComplete;

        public OrderHistoryViewHolder(@NonNull View itemView) {
            super(itemView);
            textOrderId = itemView.findViewById(R.id.text_order_id);
            textTotalPrice = itemView.findViewById(R.id.text_total_price);
            textStatus = itemView.findViewById(R.id.text_order_status);
            textDate = itemView.findViewById(R.id.text_order_date);
            textCustomer = itemView.findViewById(R.id.text_customer_id);
            textProductName = itemView.findViewById(R.id.text_product_name);
            btnComplete = itemView.findViewById(R.id.btn_complete_order);
        }

        public void bind(OrderHistory orderHistory) {
            String orderId = orderHistory.id != null ? orderHistory.id : "N/A";
            if (orderId.length() > 8) {
                orderId = orderId.substring(0, 8) + "...";
            }
            textOrderId.setText("Order #" + orderId);

            textTotalPrice.setText(CurrencyUtils.formatVND(orderHistory.total_price));

            if (listener != null) {
                textStatus.setText(listener.getStatusDisplayName(orderHistory.status));
            } else {
                textStatus.setText(orderHistory.status);
            }

            setStatusColor(textStatus, orderHistory.status);

            textCustomer.setText("Customer: " + orderHistory.user_id);

            if (textProductName != null && orderHistory.product_name != null) {
                textProductName.setText(orderHistory.product_name);
                textProductName.setVisibility(View.VISIBLE);
            } else if (textProductName != null) {
                textProductName.setVisibility(View.GONE);
            }

            if (listener != null) {
                textDate.setText(listener.formatDate(orderHistory.created_date));
            } else {
                SimpleDateFormat dateFormat = new SimpleDateFormat("MMM dd, yyyy", Locale.getDefault());
                textDate.setText(dateFormat.format(new Date(orderHistory.created_date)));
            }

            itemView.setOnClickListener(v -> {
                Intent intent = new Intent(itemView.getContext(), OrderDetailActivity.class);
                intent.putExtra(OrderDetailActivity.EXTRA_ORDER_HISTORY_ID, orderHistory.id);
                itemView.getContext().startActivity(intent);
            });

            btnComplete.setVisibility(View.GONE);
            textStatus.setVisibility(View.VISIBLE);
        }
        
        private void setStatusColor(TextView textView, String status) {
            int backgroundColor;
            
            try {
                StatusEnum statusEnum = StatusEnum.valueOf(status);
                
                switch (statusEnum) {
                    case IS_IN_CART:
                        backgroundColor = Color.parseColor("#2196F3");
                        break;
                    case PENDING:
                        backgroundColor = Color.parseColor("#FF9800");
                        break;
                    case IN_PROGRESS:
                        backgroundColor = Color.parseColor("#9C27B0");
                        break;
                    case COMPLETED:
                        backgroundColor = Color.parseColor("#4CAF50");
                        break;
                    case CANCELLED:
                        backgroundColor = Color.parseColor("#F44336");
                        break;
                    default:
                        backgroundColor = Color.parseColor("#757575");
                        break;
                }
            } catch (IllegalArgumentException e) {
                backgroundColor = Color.parseColor("#757575");
            }
            
            textView.getBackground().setTint(backgroundColor);
        }
    }
}

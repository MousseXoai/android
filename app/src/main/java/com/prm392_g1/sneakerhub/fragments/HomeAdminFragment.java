package com.prm392_g1.sneakerhub.fragments;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.prm392_g1.sneakerhub.R;
import com.prm392_g1.sneakerhub.OrderDetailActivity;
import com.prm392_g1.sneakerhub.adapters.OrderHistoryAdapter;
import com.prm392_g1.sneakerhub.entities.OrderHistory;
import com.prm392_g1.sneakerhub.entities.Product;
import com.prm392_g1.sneakerhub.enums.StatusEnum;
import com.prm392_g1.sneakerhub.repositories.OrderHistoryRepository;
import com.prm392_g1.sneakerhub.repositories.ProductRepository;
import com.prm392_g1.sneakerhub.utils.CurrencyUtils;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class HomeAdminFragment extends Fragment implements OrderHistoryAdapter.OrderHistoryActionListener {

    private TextView textSalesAmount, textTotalOrders, textTotalProducts, textPendingOrders;
    private RecyclerView recyclerRecentOrders;
    private OrderHistoryAdapter orderHistoryAdapter;

    private OrderHistoryRepository orderHistoryRepository;
    private ProductRepository productRepository;

    private List<OrderHistory> allOrderHistories = new ArrayList<>();
    private List<Product> allProducts = new ArrayList<>();

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_home_admin, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        initializeViews(view);
        setupRepositories();
        setupRecyclerView();
        loadDashboardData();
    }

    private void initializeViews(View view) {
        textSalesAmount = view.findViewById(R.id.text_sales_amount);
        textTotalOrders = view.findViewById(R.id.text_total_orders);
        textTotalProducts = view.findViewById(R.id.text_total_products);
        textPendingOrders = view.findViewById(R.id.text_pending_orders);
        recyclerRecentOrders = view.findViewById(R.id.recycler_recent_orders);
    }

    private void setupRepositories() {
        orderHistoryRepository = new OrderHistoryRepository();
        productRepository = new ProductRepository();
    }

    private void setupRecyclerView() {
        orderHistoryAdapter = new OrderHistoryAdapter(new ArrayList<>(), this);
        recyclerRecentOrders.setLayoutManager(new LinearLayoutManager(getContext()));
        recyclerRecentOrders.setAdapter(orderHistoryAdapter);
    }

    private void loadDashboardData() {
        loadOrderHistories();
        loadProducts();
    }

    private void loadOrderHistories() {
        orderHistoryRepository.getAllOrderHistory(new OrderHistoryRepository.OrderHistoryListCallback() {
            @Override
            public void onSuccess(List<OrderHistory> orderHistories) {
                allOrderHistories = orderHistories;
                updateOrderStatistics();
                displayRecentOrders();
            }

            @Override
            public void onError(String error) {
                Toast.makeText(getContext(), "Error loading order histories: " + error, Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void loadProducts() {
        productRepository.getAllProducts(new ProductRepository.ProductListCallback() {
            @Override
            public void onSuccess(List<Product> products) {
                allProducts = products;
                updateProductStatistics();
            }

            @Override
            public void onError(String error) {
                Toast.makeText(getContext(), "Error loading products: " + error, Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void updateOrderStatistics() {
        double totalSales = 0;
        int pendingCount = 0;

        for (OrderHistory orderHistory : allOrderHistories) {
            // Only count sales from completed orders
            if (StatusEnum.COMPLETED.name().equalsIgnoreCase(orderHistory.status)) {
                totalSales += orderHistory.total_price;
            }

            if (StatusEnum.PENDING.name().equalsIgnoreCase(orderHistory.status)) {
                pendingCount++;
            }
        }

        textSalesAmount.setText(CurrencyUtils.formatVND(totalSales));
        textTotalOrders.setText(String.valueOf(allOrderHistories.size()));
        textPendingOrders.setText(String.valueOf(pendingCount));
    }

    private void updateProductStatistics() {
        textTotalProducts.setText(String.valueOf(allProducts.size()));
    }

    private void displayRecentOrders() {
        List<OrderHistory> recentOrders = new ArrayList<>();

        allOrderHistories.sort((o1, o2) -> Long.compare(o2.created_date, o1.created_date));

        for (OrderHistory orderHistory : allOrderHistories) {
            recentOrders.add(orderHistory);
        }

        orderHistoryAdapter = new OrderHistoryAdapter(recentOrders, this);
        recyclerRecentOrders.setAdapter(orderHistoryAdapter);
    }

    private void showAllOrdersDialog() {
        androidx.appcompat.app.AlertDialog.Builder builder = new androidx.appcompat.app.AlertDialog.Builder(getContext());
        builder.setTitle("All Orders (" + allOrderHistories.size() + ")");

        String[] orderInfo = new String[allOrderHistories.size()];
        for (int i = 0; i < allOrderHistories.size(); i++) {
            OrderHistory orderHistory = allOrderHistories.get(i);
            String orderCode = orderHistory.order_id != null ? orderHistory.order_id.substring(0, 8) : "N/A";
            double priceVND = orderHistory.total_price;
            orderInfo[i] = "Order #" + orderCode + " - " +
                          CurrencyUtils.formatVND(priceVND) +
                          " (" + orderHistory.status + ")";
        }

        builder.setItems(orderInfo, (dialog, which) -> {
            // Handle order selection
            OrderHistory selectedOrder = allOrderHistories.get(which);
            showOrderDetails(selectedOrder);
        });

        builder.setNegativeButton("Close", null);
        builder.show();
    }

    private void showOrderDetails(OrderHistory orderHistory) {
        Intent intent = new Intent(getContext(), OrderDetailActivity.class);
        intent.putExtra(OrderDetailActivity.EXTRA_ORDER_HISTORY_ID, orderHistory.id);
        startActivity(intent);
    }

    private void updateOrderHistoryStatus(OrderHistory orderHistory, String newStatus) {
        orderHistory.status = newStatus;
        orderHistory.updated_date = System.currentTimeMillis();

        orderHistoryRepository.saveOrderHistory(orderHistory, new OrderHistoryRepository.OrderHistoryCallback() {
            @Override
            public void onSuccess(OrderHistory updatedOrderHistory) {
                Toast.makeText(getContext(), "Order status updated to " + newStatus, Toast.LENGTH_SHORT).show();
                loadDashboardData();
            }

            @Override
            public void onError(String error) {
                Toast.makeText(getContext(), "Error updating order: " + error, Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void showStatusUpdateDialog(OrderHistory orderHistory) {
        String[] statuses = {
            StatusEnum.PENDING.name(),
            StatusEnum.IN_PROGRESS.name(),
            StatusEnum.COMPLETED.name(),
            StatusEnum.CANCELLED.name()
        };
        String[] statusLabels = {"Pending", "In Progress", "Completed", "Cancelled"};

        androidx.appcompat.app.AlertDialog.Builder builder = new androidx.appcompat.app.AlertDialog.Builder(getContext());
        builder.setTitle("Update Order Status");
        builder.setItems(statusLabels, (dialog, which) -> {
            String newStatus = statuses[which];
            updateOrderHistoryStatus(orderHistory, newStatus);
        });
        builder.show();
    }

    @Override
    public String formatDate(long timestamp) {
        SimpleDateFormat dateFormat = new SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault());
        return dateFormat.format(new Date(timestamp));
    }

    @Override
    public String getStatusDisplayName(String status) {
        if (StatusEnum.PENDING.name().equalsIgnoreCase(status)) {
            return "⏳ Pending";
        } else if (StatusEnum.IN_PROGRESS.name().equalsIgnoreCase(status)) {
            return "🔄 In Progress";
        } else if (StatusEnum.COMPLETED.name().equalsIgnoreCase(status)) {
            return "✅ Completed";
        } else if (StatusEnum.CANCELLED.name().equalsIgnoreCase(status)) {
            return "❌ Cancelled";
        } else {
            return status;
        }
    }
}

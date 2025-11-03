package com.prm392_g1.sneakerhub.fragments;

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
import com.prm392_g1.sneakerhub.adapters.OrderHistoryAdapter;
import com.prm392_g1.sneakerhub.entities.OrderHistory;
import com.prm392_g1.sneakerhub.entities.User;
import com.prm392_g1.sneakerhub.repositories.OrderHistoryRepository;
import com.prm392_g1.sneakerhub.repositories.UserRepository;
import com.prm392_g1.sneakerhub.security.AuthService;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class OrderHistoryFragment extends Fragment implements OrderHistoryAdapter.OrderHistoryActionListener {

    private RecyclerView recyclerView;
    private TextView tvEmptyHistory, tvTitle;
    private OrderHistoryAdapter orderHistoryAdapter;

    private OrderHistoryRepository orderHistoryRepository;
    private UserRepository userRepository;
    private AuthService authService;

    private List<OrderHistory> orderHistories;
    private User currentUser;
    private SimpleDateFormat dateFormat;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_order_history, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        dateFormat = new SimpleDateFormat("dd/MM/yyyy HH:mm:ss", Locale.getDefault());

        initializeViews(view);
        initializeRepositories();

        if (authService.isLoggedIn()) {
            loadCurrentUser();
        } else {
            showLoginRequired();
        }
    }

    private void initializeViews(View view) {
        recyclerView = view.findViewById(R.id.recyclerViewOrderHistory);
        tvEmptyHistory = view.findViewById(R.id.tvEmptyHistory);
        tvTitle = view.findViewById(R.id.tvTitle);

        orderHistories = new ArrayList<>();

        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        orderHistoryAdapter = new OrderHistoryAdapter(orderHistories, this);
        recyclerView.setAdapter(orderHistoryAdapter);
    }

    private void initializeRepositories() {
        orderHistoryRepository = new OrderHistoryRepository();
        userRepository = new UserRepository();
        authService = new AuthService(requireContext());
    }

    private void loadCurrentUser() {
        String phone = authService.getPhoneFromToken();
        if (phone != null) {
            userRepository.getChildByKey("phone_number", phone, User.class, new UserRepository.DataCallback<User>() {
                @Override
                public void onSuccess(User user) {
                    currentUser = user;
                    loadOrderHistory();
                }

                @Override
                public void onError(String error) {
                    Toast.makeText(getContext(), "Error loading user: " + error, Toast.LENGTH_SHORT).show();
                    showLoginRequired();
                }
            });
        } else {
            showLoginRequired();
        }
    }

    private void showLoginRequired() {
        tvEmptyHistory.setText("Please login to view your order history");
        tvEmptyHistory.setVisibility(View.VISIBLE);
        recyclerView.setVisibility(View.GONE);
        tvTitle.setText("📋 Order History");
    }

    private void loadOrderHistory() {
        if (currentUser == null) {
            showLoginRequired();
            return;
        }

        orderHistoryRepository.getOrderHistoriesByUserId(currentUser.id, new OrderHistoryRepository.OrderHistoryListCallback() {
            @Override
            public void onSuccess(List<OrderHistory> histories) {
                orderHistories.clear();
                orderHistories.addAll(histories);
                updateUI();
            }

            @Override
            public void onError(String error) {
                Toast.makeText(getContext(), "Error loading order history: " + error, Toast.LENGTH_SHORT).show();
                updateUI();
            }
        });
    }

    private void updateUI() {
        if (orderHistoryAdapter != null) {
            orderHistoryAdapter.notifyDataSetChanged();
        }

        if (orderHistories.isEmpty()) {
            showEmptyHistory();
        } else {
            showOrderHistoryContent();
        }
    }

    private void showEmptyHistory() {
        tvEmptyHistory.setText("No order history found");
        tvEmptyHistory.setVisibility(View.VISIBLE);
        recyclerView.setVisibility(View.GONE);
        tvTitle.setText("📋 Order History (0 orders)");
    }

    private void showOrderHistoryContent() {
        tvEmptyHistory.setVisibility(View.GONE);
        recyclerView.setVisibility(View.VISIBLE);
        tvTitle.setText("📋 Order History (" + orderHistories.size() + " orders)");
    }

    @Override
    public String formatDate(long timestamp) {
        if (timestamp == 0) return "N/A";
        return dateFormat.format(new Date(timestamp));
    }

    @Override
    public String getStatusDisplayName(String status) {
        switch (status) {
            case "PENDING":
                return "⏳ Pending";
            case "IN_PROGRESS":
                return "🔄 In Progress";
            case "COMPLETED":
                return "✅ Completed";
            case "CANCELLED":
                return "❌ Cancelled";
            default:
                return status;
        }
    }

    @Override
    public void onResume() {
        super.onResume();
        if (authService.isLoggedIn() && currentUser != null) {
            loadOrderHistory();
        }
    }
}

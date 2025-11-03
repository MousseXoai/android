package com.prm392_g1.sneakerhub.fragments;

import android.app.AlertDialog;
import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.tabs.TabLayout;
import com.prm392_g1.sneakerhub.R;
import com.prm392_g1.sneakerhub.AddEditProductActivity;
import com.prm392_g1.sneakerhub.OrderDetailActivity;
import com.prm392_g1.sneakerhub.adapters.ProductAdminAdapter;
import com.prm392_g1.sneakerhub.adapters.UserAdapter;
import com.prm392_g1.sneakerhub.adapters.OrderHistoryAdminAdapter;
import com.prm392_g1.sneakerhub.entities.Product;
import com.prm392_g1.sneakerhub.entities.OrderHistory;
import com.prm392_g1.sneakerhub.entities.User;
import com.prm392_g1.sneakerhub.entities.ProductVariant;
import com.prm392_g1.sneakerhub.enums.StatusEnum;
import com.prm392_g1.sneakerhub.repositories.ProductRepository;
import com.prm392_g1.sneakerhub.repositories.ProductVariantRepository;
import com.prm392_g1.sneakerhub.repositories.OrderHistoryRepository;
import com.prm392_g1.sneakerhub.repositories.UserRepository;
import com.prm392_g1.sneakerhub.utils.ProductUtils;
import com.prm392_g1.sneakerhub.utils.CurrencyUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import static android.app.Activity.RESULT_OK;

public class ManageFragment extends Fragment implements ProductAdminAdapter.OnProductClickListener, OrderHistoryAdminAdapter.OnOrderHistoryClickListener, UserAdapter.OnUserClickListener {

    private TabLayout tabLayout;
    private RecyclerView recyclerView;
    private FloatingActionButton fabAdd;

    // Search components
    private View searchCard;
    private EditText editSearch;
    private ImageView btnClearSearch;
    private TextView contentTitle;

    private ProductAdminAdapter productAdapter;
    private OrderHistoryAdminAdapter orderHistoryAdminAdapter;
    private UserAdapter userAdapter;

    private ProductRepository productRepository;
    private ProductVariantRepository productVariantRepository;
    private OrderHistoryRepository orderHistoryRepository;
    private UserRepository userRepository;

    private List<Product> allProducts = new ArrayList<>();
    private List<OrderHistory> allOrderHistories = new ArrayList<>();
    private List<User> allUsers = new ArrayList<>();

    private List<Product> filteredProducts = new ArrayList<>();
    private List<OrderHistory> filteredOrderHistories = new ArrayList<>();
    private List<User> filteredUsers = new ArrayList<>();

    private String currentTab = "Products";

    private final ActivityResultLauncher<Intent> addProductLauncher = registerForActivityResult(
        new ActivityResultContracts.StartActivityForResult(),
        result -> {
            if (result.getResultCode() == RESULT_OK) {
                loadProducts();
                Toast.makeText(getContext(), "Product added successfully", Toast.LENGTH_SHORT).show();
            }
        });

    private final ActivityResultLauncher<Intent> editProductLauncher = registerForActivityResult(
        new ActivityResultContracts.StartActivityForResult(),
        result -> {
            if (result.getResultCode() == RESULT_OK) {
                loadProducts();
                Toast.makeText(getContext(), "Product updated successfully", Toast.LENGTH_SHORT).show();
            }
        });

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_manage, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        initializeViews(view);
        setupRepositories();
        setupAdapters();
        setupTabLayout();
        setupFab();
        loadInitialData();
        setupSearchFunctionality(view);
    }

    private void initializeViews(View view) {
        tabLayout = view.findViewById(R.id.tab_layout);
        recyclerView = view.findViewById(R.id.recycler_products);
        fabAdd = view.findViewById(R.id.fab_add);
        searchCard = view.findViewById(R.id.search_card);
        editSearch = view.findViewById(R.id.edit_search);
        btnClearSearch = view.findViewById(R.id.btn_clear_search);
        contentTitle = view.findViewById(R.id.content_title);
    }

    private void setupRepositories() {
        productRepository = new ProductRepository();
        productVariantRepository = new ProductVariantRepository();
        orderHistoryRepository = new OrderHistoryRepository();
        userRepository = new UserRepository();
    }

    private void setupAdapters() {
        productAdapter = new ProductAdminAdapter();
        productAdapter.setOnProductClickListener(this);

        orderHistoryAdminAdapter = new OrderHistoryAdminAdapter();
        orderHistoryAdminAdapter.setOnOrderHistoryClickListener(this);

        userAdapter = new UserAdapter();
        userAdapter.setOnUserClickListener(this);

        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        recyclerView.setAdapter(productAdapter);
    }

    private void setupTabLayout() {
        tabLayout.removeAllTabs();
        tabLayout.addTab(tabLayout.newTab().setText("Products"));
        tabLayout.addTab(tabLayout.newTab().setText("Orders"));
        tabLayout.addTab(tabLayout.newTab().setText("Users"));

        tabLayout.addOnTabSelectedListener(new TabLayout.OnTabSelectedListener() {
            @Override
            public void onTabSelected(TabLayout.Tab tab) {
                currentTab = tab.getText().toString();
                switchTabContent();
            }

            @Override
            public void onTabUnselected(TabLayout.Tab tab) {}

            @Override
            public void onTabReselected(TabLayout.Tab tab) {}
        });
    }

    private void setupFab() {
        fabAdd.setOnClickListener(v -> {
            switch (currentTab) {
                case "Products":
                    Intent intent = new Intent(getContext(), AddEditProductActivity.class);
                    addProductLauncher.launch(intent);
                    break;
                case "Orders":
                    Toast.makeText(getContext(), "Orders are created by customers", Toast.LENGTH_SHORT).show();
                    break;
                case "Users":
                    Toast.makeText(getContext(), "Users register themselves", Toast.LENGTH_SHORT).show();
                    break;
            }
        });
    }

    private void loadInitialData() {
        loadProducts();
        loadOrderHistories();
        loadUsers();
    }

    private void loadProducts() {
        productRepository.getAllProducts(new ProductRepository.ProductListCallback() {
            @Override
            public void onSuccess(List<Product> products) {
                allProducts = products;
                if ("Products".equals(currentTab)) {
                    productAdapter.setProducts(products);
                }
            }

            @Override
            public void onError(String error) {
                Toast.makeText(getContext(), "Error loading products: " + error, Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void loadUsers() {
        userRepository.getAllUsers(new UserRepository.UserListCallback() {
            @Override
            public void onSuccess(List<User> users) {
                allUsers = users;
                if ("Users".equals(currentTab)) {
                    userAdapter.setUsers(users);
                }
            }

            @Override
            public void onError(String error) {
                Toast.makeText(getContext(), "Error loading users: " + error, Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void loadOrderHistories() {
        orderHistoryRepository.getAllOrderHistory(new OrderHistoryRepository.OrderHistoryListCallback() {
            @Override
            public void onSuccess(List<OrderHistory> orderHistories) {
                allOrderHistories = orderHistories;
                allOrderHistories.sort((o1, o2) -> Long.compare(o2.created_date, o1.created_date));
                if ("Orders".equals(currentTab)) {
                    orderHistoryAdminAdapter.setOrderHistories(orderHistories);
                }
            }

            @Override
            public void onError(String error) {
                Toast.makeText(getContext(), "Error loading order histories: " + error, Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void switchTabContent() {
        switch (currentTab) {
            case "Products":
                recyclerView.setAdapter(productAdapter);
                productAdapter.setProducts(allProducts);
                fabAdd.show();
                contentTitle.setText("Manage Products");
                break;
            case "Orders":
                recyclerView.setAdapter(orderHistoryAdminAdapter);
                orderHistoryAdminAdapter.setOrderHistories(allOrderHistories);
                fabAdd.hide();
                contentTitle.setText("Manage Orders");
                break;
            case "Users":
                recyclerView.setAdapter(userAdapter);
                userAdapter.setUsers(allUsers);
                fabAdd.hide();
                contentTitle.setText("Manage Users");
                break;
        }
        resetSearch();
    }

    private void setupSearchFunctionality(View view) {
        btnClearSearch.setOnClickListener(v -> editSearch.setText(""));

        editSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                filterContent(s.toString());
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });
    }

    private void resetSearch() {
        editSearch.setText("");
        filterContent("");
    }

    private void filterContent(String query) {
        query = query.toLowerCase(Locale.ROOT).trim();
        switch (currentTab) {
            case "Products":
                filteredProducts.clear();
                for (Product product : allProducts) {
                    if (product.name.toLowerCase(Locale.ROOT).contains(query) ||
                        product.description.toLowerCase(Locale.ROOT).contains(query)) {
                        filteredProducts.add(product);
                    }
                }
                productAdapter.setProducts(filteredProducts);
                break;
            case "Orders":
                filteredOrderHistories.clear();
                for (OrderHistory orderHistory : allOrderHistories) {
                    if (orderHistory.order_id != null && orderHistory.order_id.toLowerCase(Locale.ROOT).contains(query)) {
                        filteredOrderHistories.add(orderHistory);
                    }
                }
                orderHistoryAdminAdapter.setOrderHistories(filteredOrderHistories);
                break;
            case "Users":
                filteredUsers.clear();
                for (User user : allUsers) {
                    if (user.phone_number != null && user.phone_number.toLowerCase(Locale.ROOT).contains(query)) {
                        filteredUsers.add(user);
                    }
                }
                userAdapter.setUsers(filteredUsers);
                break;
        }
    }

    @Override
    public void onProductEdit(Product product) {
        showEditProductDialog(product);
    }

    @Override
    public void onProductDelete(Product product) {
        showDeleteProductConfirmation(product);
    }

    @Override
    public void onOrderHistoryStatusUpdate(OrderHistory orderHistory) {
        Intent intent = new Intent(getContext(), OrderDetailActivity.class);
        intent.putExtra(OrderDetailActivity.EXTRA_ORDER_HISTORY_ID, orderHistory.id);
        startActivity(intent);
    }

    @Override
    public String formatDate(long timestamp) {
        java.text.SimpleDateFormat dateFormat = new java.text.SimpleDateFormat("dd/MM/yyyy HH:mm", java.util.Locale.getDefault());
        return dateFormat.format(new java.util.Date(timestamp));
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
    public void onUserClick(User user) {
        showUserDetailsDialog(user);
    }

    @Override
    public void onUserBan(User user) {
        if (user.is_banned) {
            showUnbanUserConfirmation(user);
        } else {
            showBanUserConfirmation(user);
        }
    }

    @Override
    public void onUserUnban(User user) {
        showUnbanUserConfirmation(user);
    }


    private void showEditProductDialog(Product product) {
        Intent intent = new Intent(getContext(), AddEditProductActivity.class);
        intent.putExtra(AddEditProductActivity.EXTRA_PRODUCT_ID, product.id);
        editProductLauncher.launch(intent);
    }

    private void showDeleteProductConfirmation(Product product) {
        new AlertDialog.Builder(getContext())
            .setTitle("Delete Product")
            .setMessage("Are you sure you want to delete " + product.name + "?\n\nThis will also delete all its variants.")
            .setPositiveButton("Delete", (dialog, which) -> deleteProduct(product))
            .setNegativeButton("Cancel", null)
            .show();
    }

    private void deleteProduct(Product product) {
        productVariantRepository.deleteProductVariantsByProductId(product.id, new ProductVariantRepository.ProductVariantListCallback() {
            @Override
            public void onSuccess(List<ProductVariant> deletedVariants) {
                // Now delete the product
                productRepository.deleteProduct(product.id, new ProductRepository.ProductCallback() {
                    @Override
                    public void onSuccess(Product deletedProduct) {
                        Toast.makeText(getContext(), "Product and " + deletedVariants.size() + " variants deleted successfully", Toast.LENGTH_SHORT).show();
                        loadProducts(); // Refresh the list
                    }

                    @Override
                    public void onError(String error) {
                        Toast.makeText(getContext(), "Error deleting product: " + error, Toast.LENGTH_SHORT).show();
                    }
                });
            }

            @Override
            public void onError(String error) {
                Toast.makeText(getContext(), "Error deleting variants: " + error, Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void showUserDetailsDialog(User user) {
        String statusText = user.is_banned ? "Banned" : "Active";

        String details = "Name: " + (user.name != null ? user.name : "N/A") + "\n" +
                        "Email: " + (user.email != null ? user.email : "N/A") + "\n" +
                        "Phone: " + (user.phone_number != null ? user.phone_number : "N/A") + "\n" +
                        "Address: " + (user.address != null ? user.address : "N/A") + "\n" +
                        "Status: " + statusText + "\n" +
                        "User ID: " + user.id;

        new AlertDialog.Builder(getContext())
               .setTitle("User Information")
               .setMessage(details)
               .setPositiveButton("OK", null)
               .show();
    }

    private void showBanUserConfirmation(User user) {
        new AlertDialog.Builder(getContext())
               .setTitle("Ban User")
               .setMessage("Are you sure you want to ban user: " + (user.name != null ? user.name : user.email) + "?\n\n" +
                          "This will prevent them from accessing the app.")
               .setPositiveButton("Ban", (dialog, which) -> banUser(user))
               .setNegativeButton("Cancel", null)
               .show();
    }

    private void showUnbanUserConfirmation(User user) {
        new AlertDialog.Builder(getContext())
               .setTitle("Unban User")
               .setMessage("Are you sure you want to unban user: " + (user.name != null ? user.name : user.email) + "?\n\n" +
                          "This will allow them to access the app again.")
               .setPositiveButton("Unban", (dialog, which) -> unbanUser(user))
               .setNegativeButton("Cancel", null)
               .show();
    }

    private void banUser(User user) {
        userRepository.updateUserBanStatus(user.id, true, new UserRepository.UserCallback() {
            @Override
            public void onSuccess(User updatedUser) {
                Toast.makeText(getContext(), "User banned successfully", Toast.LENGTH_SHORT).show();
                loadUsers();
            }

            @Override
            public void onError(String error) {
                Toast.makeText(getContext(), "Error banning user: " + error, Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void unbanUser(User user) {
        userRepository.updateUserBanStatus(user.id, false, new UserRepository.UserCallback() {
            @Override
            public void onSuccess(User updatedUser) {
                Toast.makeText(getContext(), "User unbanned successfully", Toast.LENGTH_SHORT).show();
                loadUsers();
            }

            @Override
            public void onError(String error) {
                Toast.makeText(getContext(), "Error unbanning user: " + error, Toast.LENGTH_SHORT).show();
            }
        });
    }
}

package com.prm392_g1.sneakerhub.fragments;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.button.MaterialButton;
import com.prm392_g1.sneakerhub.R;
import com.prm392_g1.sneakerhub.adapters.ProductAdapter;
import com.prm392_g1.sneakerhub.entities.Product;
import com.prm392_g1.sneakerhub.repositories.ProductRepository;
import com.prm392_g1.sneakerhub.utils.CurrencyUtils;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

public class ProductListFragment extends Fragment {

    private RecyclerView rvProducts;
    private ProductAdapter adapter;
    private EditText editSearch;
    private ImageView btnClearSearch;
    private MaterialButton btnSortPrice;
    private TextView tvProductCount;
    private LinearLayout emptyState;
    private ProgressBar progressBar;

    private List<Product> allProducts = new ArrayList<>();
    private List<Product> filteredProducts = new ArrayList<>();
    private ProductRepository productRepo;

    private boolean isPriceAscending = true;
    private String currentSearchQuery = "";

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_product_list, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        initializeViews(view);
        setupRecyclerView();
        setupSearchFunctionality();
        setupSortFunctionality();
        loadProducts();
    }

    private void initializeViews(View view) {
        rvProducts = view.findViewById(R.id.rvProducts);
        editSearch = view.findViewById(R.id.edit_search);
        btnClearSearch = view.findViewById(R.id.btn_clear_search);
        btnSortPrice = view.findViewById(R.id.btn_sort_price);
        tvProductCount = view.findViewById(R.id.tv_product_count);
        emptyState = view.findViewById(R.id.empty_state);
        progressBar = view.findViewById(R.id.progress_bar);

        productRepo = new ProductRepository();
    }

    private void setupRecyclerView() {
        GridLayoutManager gridLayoutManager = new GridLayoutManager(getContext(), 2);
        rvProducts.setLayoutManager(gridLayoutManager);
        adapter = new ProductAdapter(filteredProducts, getContext());
        rvProducts.setAdapter(adapter);
    }

    private void setupSearchFunctionality() {
        editSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                currentSearchQuery = s.toString().trim();
                filterProducts();

                btnClearSearch.setVisibility(currentSearchQuery.isEmpty() ? View.GONE : View.VISIBLE);
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });

        btnClearSearch.setOnClickListener(v -> {
            editSearch.setText("");
            currentSearchQuery = "";
            filterProducts();
        });
    }

    private void setupSortFunctionality() {
        btnSortPrice.setOnClickListener(v -> {
            isPriceAscending = !isPriceAscending;
            sortProductsByPrice();
            updateSortButtonText();
        });
        updateSortButtonText();
    }

    private void updateSortButtonText() {
        if (isPriceAscending) {
            btnSortPrice.setText("Price ↑");
            btnSortPrice.setContentDescription("Sort price low to high");
        } else {
            btnSortPrice.setText("Price ↓");
            btnSortPrice.setContentDescription("Sort price high to low");
        }
    }

    private void filterProducts() {
        filteredProducts.clear();

        if (currentSearchQuery.isEmpty()) {
            filteredProducts.addAll(allProducts);
        } else {
            String query = currentSearchQuery.toLowerCase();
            for (Product product : allProducts) {
                if (product.name != null && product.name.toLowerCase().contains(query)) {
                    filteredProducts.add(product);
                }
            }
        }

        sortProductsByPrice();
        updateUI();
    }

    private void sortProductsByPrice() {
        Collections.sort(filteredProducts, new Comparator<Product>() {
            @Override
            public int compare(Product p1, Product p2) {
                if (isPriceAscending) {
                    return Double.compare(p1.price, p2.price);
                } else {
                    return Double.compare(p2.price, p1.price);
                }
            }
        });

        adapter.notifyDataSetChanged();
    }

    private void loadProducts() {
        showLoading(true);

        productRepo.getAllProducts(new ProductRepository.ProductListCallback() {
            @Override
            public void onSuccess(List<Product> products) {
                allProducts.clear();
                allProducts.addAll(products);
                filterProducts();
                showLoading(false);
            }

            @Override
            public void onError(String error) {
                Toast.makeText(getContext(), "Error: " + error, Toast.LENGTH_SHORT).show();
                showLoading(false);
                updateUI();
            }
        });
    }

    private void updateUI() {
        adapter.notifyDataSetChanged();
        updateProductCount();

        // Show/hide empty state
        if (filteredProducts.isEmpty()) {
            showEmptyState(true);
        } else {
            showEmptyState(false);
        }
    }

    private void updateProductCount() {
        int totalProducts = allProducts.size();
        int filteredCount = filteredProducts.size();

        if (!currentSearchQuery.isEmpty()) {
            tvProductCount.setText(String.format("Found %d of %d products", filteredCount, totalProducts));
        } else {
            tvProductCount.setText(String.format("Showing %d products", filteredCount));
        }
    }

    private void showLoading(boolean show) {
        progressBar.setVisibility(show ? View.VISIBLE : View.GONE);
        rvProducts.setVisibility(show ? View.GONE : View.VISIBLE);
    }

    private void showEmptyState(boolean show) {
        emptyState.setVisibility(show ? View.VISIBLE : View.GONE);
        rvProducts.setVisibility(show ? View.GONE : View.VISIBLE);
    }

    @Override
    public void onResume() {
        super.onResume();
        if (allProducts.isEmpty()) {
            loadProducts();
        }
    }
}

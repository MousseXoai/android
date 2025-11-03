package com.prm392_g1.sneakerhub.fragments;

import android.app.AlertDialog;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.card.MaterialCardView;
import com.prm392_g1.sneakerhub.R;
import com.prm392_g1.sneakerhub.adapters.CartAdapter;
import com.prm392_g1.sneakerhub.entities.Order;
import com.prm392_g1.sneakerhub.entities.OrderHistory;
import com.prm392_g1.sneakerhub.entities.Product;
import com.prm392_g1.sneakerhub.entities.ProductVariant;
import com.prm392_g1.sneakerhub.entities.User;
import com.prm392_g1.sneakerhub.enums.StatusEnum;
import com.prm392_g1.sneakerhub.repositories.OrderRepository;
import com.prm392_g1.sneakerhub.repositories.OrderHistoryRepository;
import com.prm392_g1.sneakerhub.repositories.ProductRepository;
import com.prm392_g1.sneakerhub.repositories.ProductVariantRepository;
import com.prm392_g1.sneakerhub.repositories.UserRepository;
import com.prm392_g1.sneakerhub.security.AuthService;
import com.prm392_g1.sneakerhub.utils.CurrencyUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class CartFragment extends Fragment implements CartAdapter.CartActionListener {

    private RecyclerView recyclerView;
    private TextView tvTotalPrice, tvShippingAddress, tvPhoneNumber;
    private Button btnCheckout;
    private LinearLayout emptyCartState;
    private MaterialCardView cartSummaryCard;
    private CartAdapter cartAdapter;

    private OrderRepository orderRepository;
    private OrderHistoryRepository orderHistoryRepository;
    private ProductRepository productRepository;
    private ProductVariantRepository productVariantRepository;
    private UserRepository userRepository;
    private AuthService authService;

    private List<Order> cartItems;
    private List<Product> products;
    private List<ProductVariant> productVariants;
    private User currentUser;
    private double totalPrice = 0.0;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_cart, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        initializeViews(view);
        initializeRepositories();

        // Check if user is logged in
        if (authService.isLoggedIn()) {
            loadCurrentUser();
        } else {
            showLoginRequired();
        }
    }

    private void initializeViews(View view) {
        recyclerView = view.findViewById(R.id.recyclerViewCart);
        tvTotalPrice = view.findViewById(R.id.tvTotalPrice);
        tvShippingAddress = view.findViewById(R.id.tvShippingAddress);
        tvPhoneNumber = view.findViewById(R.id.tvPhoneNumber);
        btnCheckout = view.findViewById(R.id.btnCheckout);
        emptyCartState = view.findViewById(R.id.empty_cart_state);
        cartSummaryCard = view.findViewById(R.id.cart_summary_card);

        cartItems = new ArrayList<>();
        products = new ArrayList<>();
        productVariants = new ArrayList<>();

        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        cartAdapter = new CartAdapter(cartItems, products, productVariants, this);
        recyclerView.setAdapter(cartAdapter);

        btnCheckout.setOnClickListener(v -> showCheckoutConfirmationDialog());
    }

    private void showCheckoutConfirmationDialog() {
        if (cartItems.isEmpty()) {
            Toast.makeText(getContext(), "Your cart is empty", Toast.LENGTH_SHORT).show();
            return;
        }

        // Create custom dialog layout
        View dialogView = LayoutInflater.from(getContext()).inflate(R.layout.dialog_checkout_confirmation, null);

        // Find views in dialog
        TextView dialogTitle = dialogView.findViewById(R.id.dialog_title);
        TextView dialogShippingAddress = dialogView.findViewById(R.id.dialog_shipping_address);
        TextView dialogPhoneNumber = dialogView.findViewById(R.id.dialog_phone_number);
        TextView dialogTotal = dialogView.findViewById(R.id.dialog_total);

        // Set dialog content
        dialogTitle.setText("Confirm Your Order");
        dialogShippingAddress.setText(currentUser != null ? (currentUser.address != null ? currentUser.address : "No address provided") : "N/A");
        dialogPhoneNumber.setText(currentUser != null ? (currentUser.phone_number != null ? currentUser.phone_number : "No phone provided") : "N/A");
        dialogTotal.setText(CurrencyUtils.formatVND(totalPrice));

        AlertDialog.Builder builder = new AlertDialog.Builder(getContext());
        builder.setView(dialogView)
                .setPositiveButton("Confirm Order", (dialog, which) -> {
                    // Gọi logic checkoutOrder() hiện có
                    checkoutOrder();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void initializeRepositories() {
        orderRepository = new OrderRepository();
        orderHistoryRepository = new OrderHistoryRepository();
        productRepository = new ProductRepository();
        productVariantRepository = new ProductVariantRepository();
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
                    loadCartItems();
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
        emptyCartState.setVisibility(View.VISIBLE);
        recyclerView.setVisibility(View.GONE);
        cartSummaryCard.setVisibility(View.GONE);

        TextView tvEmptyCart = emptyCartState.findViewById(R.id.tvEmptyCart);
        if (tvEmptyCart != null) {
            tvEmptyCart.setText("Please login to view your cart");
        }
    }

    private void loadCartItems() {
        if (currentUser == null) {
            showLoginRequired();
            return;
        }

        orderRepository.getOrdersByUserId(currentUser.id, new OrderRepository.OrderListCallback() {
            @Override
            public void onSuccess(List<Order> orders) {
                cartItems.clear();
                for (Order order : orders) {
                    if (StatusEnum.IS_IN_CART.name().equals(order.status)) {
                        cartItems.add(order);
                    }
                }

                if (cartItems.isEmpty()) {
                    showEmptyCart();
                } else {
                    loadProductDataForOrders();
                }
            }

            @Override
            public void onError(String error) {
                Toast.makeText(getContext(), "Error loading cart: " + error, Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void loadProductDataForOrders() {
        products.clear();
        productVariants.clear();
        final int[] loadedCount = {0};
        final int totalItems = cartItems.size();

        for (Order order : cartItems) {
            productRepository.getProductById(order.product_id, new ProductRepository.ProductCallback() {
                @Override
                public void onSuccess(Product product) {
                    products.add(product);
                    checkLoadingComplete(loadedCount, totalItems);
                }

                @Override
                public void onError(String error) {
                    checkLoadingComplete(loadedCount, totalItems);
                }
            });

            if (order.product_variant_id != null && !order.product_variant_id.isEmpty()) {
                productVariantRepository.getProductVariantById(order.product_variant_id, new ProductVariantRepository.ProductVariantCallback() {
                    @Override
                    public void onSuccess(ProductVariant variant) {
                        productVariants.add(variant);
                        checkLoadingComplete(loadedCount, totalItems);
                    }

                    @Override
                    public void onError(String error) {
                        checkLoadingComplete(loadedCount, totalItems);
                    }
                });
            } else {
                checkLoadingComplete(loadedCount, totalItems);
            }
        }
    }

    private void checkLoadingComplete(int[] loadedCount, int totalItems) {
        loadedCount[0]++;
        if (loadedCount[0] >= totalItems * 2) {
            updateUI();
        }
    }

    private void updateUI() {
        cartAdapter.notifyDataSetChanged();
        calculateTotalPrice();
        updateTotalPriceDisplay();

        if (cartItems.isEmpty()) {
            showEmptyCart();
        } else {
            showCartContent();
        }
    }

    private void calculateTotalPrice() {
        totalPrice = 0.0;
        for (Order order : cartItems) {
            totalPrice += order.total_price;
        }
    }

    private void updateTotalPriceDisplay() {
        double totalPriceInVND = totalPrice;
        tvTotalPrice.setText(CurrencyUtils.formatVND(totalPriceInVND));
        
        // Update shipping address and phone number
        if (currentUser != null) {
            String address = currentUser.address != null ? currentUser.address : "No address provided";
            String phone = currentUser.phone_number != null ? currentUser.phone_number : "No phone provided";
            tvShippingAddress.setText(address);
            tvPhoneNumber.setText(phone);
        } else {
            tvShippingAddress.setText("N/A");
            tvPhoneNumber.setText("N/A");
        }
    }

    private void showEmptyCart() {
        emptyCartState.setVisibility(View.VISIBLE);
        recyclerView.setVisibility(View.GONE);
        cartSummaryCard.setVisibility(View.GONE);
    }

    private void showCartContent() {
        emptyCartState.setVisibility(View.GONE);
        recyclerView.setVisibility(View.VISIBLE);
        cartSummaryCard.setVisibility(View.VISIBLE);
    }

    public void updateOrderQuantity(Order order, int newQuantity) {
        order.updateQuantityAndPrice(newQuantity, order.unit_price);

        orderRepository.saveOrder(order, new OrderRepository.OrderCallback() {
            @Override
            public void onSuccess(Order updatedOrder) {
                Toast.makeText(getContext(), "Quantity updated", Toast.LENGTH_SHORT).show();
                updateUI();
            }

            @Override
            public void onError(String error) {
                Toast.makeText(getContext(), "Error updating quantity: " + error, Toast.LENGTH_SHORT).show();
            }
        });
    }

    public void cancelOrder(Order order) {
        orderRepository.deleteOrder(order.id, new OrderRepository.OrderCallback() {
            @Override
            public void onSuccess(Order deletedOrder) {
                Toast.makeText(getContext(), "Item removed from cart", Toast.LENGTH_SHORT).show();
                loadCartItems();
            }

            @Override
            public void onError(String error) {
                Toast.makeText(getContext(), "Error removing item: " + error, Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void checkoutOrder() {
        if (cartItems.isEmpty()) {
            Toast.makeText(getContext(), "Cart is empty", Toast.LENGTH_SHORT).show();
            return;
        }

        final int[] processedCount = {0};
        final int totalItems = cartItems.size();

        for (Order order : cartItems) {
            Product product = getProductById(order.product_id);
            ProductVariant variant = getProductVariantById(order.product_variant_id);

            OrderHistory orderHistory = new OrderHistory(
                    order.id,
                    order.user_id,
                    order.product_id,
                    order.product_variant_id,
                    product != null ? product.name : "Unknown Product",
                    product != null ? product.image : "",
                    variant != null ? variant.size : "",
                    variant != null ? variant.colour : "",
                    order.quantity,
                    order.unit_price,
                    StatusEnum.PENDING.name(),
                    order.shipping_address,
                    order.shipping_phone,
                    order.note
            );
            orderHistory.id = UUID.randomUUID().toString();

            orderHistoryRepository.saveOrderHistory(orderHistory, new OrderHistoryRepository.OrderHistoryCallback() {
                @Override
                public void onSuccess(OrderHistory savedHistory) {
                    orderRepository.deleteOrder(order.id, new OrderRepository.OrderCallback() {
                        @Override
                        public void onSuccess(Order deletedOrder) {
                            processedCount[0]++;
                            if (processedCount[0] == totalItems) {
                                Toast.makeText(getContext(), "Checkout completed!", Toast.LENGTH_SHORT).show();
                                loadCartItems();
                            }
                        }

                        @Override
                        public void onError(String error) {
                            processedCount[0]++;
                            if (processedCount[0] == totalItems) {
                                Toast.makeText(getContext(), "Checkout completed with some errors", Toast.LENGTH_SHORT).show();
                                loadCartItems();
                            }
                        }
                    });
                }

                @Override
                public void onError(String error) {
                    processedCount[0]++;
                    if (processedCount[0] == totalItems) {
                        Toast.makeText(getContext(), "Checkout completed with some errors", Toast.LENGTH_SHORT).show();
                        loadCartItems();
                    }
                }
            });
        }
    }

    private Product getProductById(String productId) {
        for (Product product : products) {
            if (product.id.equals(productId)) {
                return product;
            }
        }
        return null;
    }

    private ProductVariant getProductVariantById(String variantId) {
        if (variantId == null) return null;
        for (ProductVariant variant : productVariants) {
            if (variant.id.equals(variantId)) {
                return variant;
            }
        }
        return null;
    }
}

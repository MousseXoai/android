package com.prm392_g1.sneakerhub;

import android.os.Bundle;
import android.view.MenuItem;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.activity.OnBackPressedCallback;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.google.android.material.button.MaterialButton;
import com.prm392_g1.sneakerhub.adapters.ColorAdapter;
import com.prm392_g1.sneakerhub.adapters.SizeAdapter;
import com.prm392_g1.sneakerhub.entities.Order;
import com.prm392_g1.sneakerhub.entities.Product;
import com.prm392_g1.sneakerhub.entities.ProductVariant;
import com.prm392_g1.sneakerhub.entities.User;
import com.prm392_g1.sneakerhub.enums.StatusEnum;
import com.prm392_g1.sneakerhub.repositories.OrderRepository;
import com.prm392_g1.sneakerhub.repositories.ProductRepository;
import com.prm392_g1.sneakerhub.repositories.ProductVariantRepository;
import com.prm392_g1.sneakerhub.repositories.UserRepository;
import com.prm392_g1.sneakerhub.security.AuthService;
import com.prm392_g1.sneakerhub.utils.CurrencyUtils;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

public class ProductDetailActivity extends AppCompatActivity implements
        SizeAdapter.OnSizeClickListener, ColorAdapter.OnColorClickListener {

    // UI Components
    private ImageView btnBack;
    private TextView toolbarTitle;
    private ImageView imgProduct, btnDecrease, btnIncrease;
    private TextView tvProductName, tvProductPrice, tvProductDescription;
    private TextView tvTotalPrice, tvQuantity, tvStockInfo;
    private RecyclerView rvSizes, rvColors;
    private MaterialButton btnAddToCart;

    // Adapters
    private SizeAdapter sizeAdapter;
    private ColorAdapter colorAdapter;

    // Repositories
    private ProductRepository productRepository;
    private ProductVariantRepository productVariantRepository;
    private OrderRepository orderRepository;
    private UserRepository userRepository;
    private AuthService authService;

    // Data
    private Product product;
    private List<ProductVariant> productVariants = new ArrayList<>();
    private ProductVariant selectedVariant;
    private User currentUser;

    // State
    private String selectedSize = "";
    private String selectedColor = "";
    private int quantity = 1;
    private double basePrice = 0.0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_product_detail);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.product_details_container), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        initializeViews();
        setupToolbar();
        setupRepositories();
        setupQuantityControls();
        setupBackHandler();

        // Get productId from Intent
        String productId = getIntent().getStringExtra("productId");
        if (productId != null) {
            loadProductData(productId);
        } else {
            Toast.makeText(this, "Product not found", Toast.LENGTH_SHORT).show();
            finish();
        }

        // Load current user if logged in
        if (authService.isLoggedIn()) {
            loadCurrentUser();
        }
    }

    private void initializeViews() {
        btnBack = findViewById(R.id.btn_back);
        toolbarTitle = findViewById(R.id.toolbar_title);
        imgProduct = findViewById(R.id.imgProduct);
        tvProductName = findViewById(R.id.tvProductName);
        tvProductPrice = findViewById(R.id.tvProductPrice);
        tvProductDescription = findViewById(R.id.tvProductDescription);
        tvTotalPrice = findViewById(R.id.tvTotalPrice);
        tvQuantity = findViewById(R.id.tv_quantity);
        tvStockInfo = findViewById(R.id.tvStockInfo);
        rvSizes = findViewById(R.id.rvSizes);
        rvColors = findViewById(R.id.rvColors);
        btnAddToCart = findViewById(R.id.btnAddToCart);
        btnDecrease = findViewById(R.id.btn_decrease);
        btnIncrease = findViewById(R.id.btn_increase);
    }

    private void setupToolbar() {
        btnBack.setOnClickListener(v -> finish());
        toolbarTitle.setText("Product Details");
    }

    private void setupBackHandler() {
        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                finish();
            }
        });
    }

    private void setupRepositories() {
        productRepository = new ProductRepository();
        productVariantRepository = new ProductVariantRepository();
        orderRepository = new OrderRepository();
        userRepository = new UserRepository();
        authService = new AuthService(this);
    }

    private void setupQuantityControls() {
        btnDecrease.setOnClickListener(v -> {
            if (quantity > 1) {
                quantity--;
                updateQuantityAndPrice();
            }
        });

        btnIncrease.setOnClickListener(v -> {
            if (selectedVariant != null && quantity < selectedVariant.stock_quantity) {
                quantity++;
                updateQuantityAndPrice();
            } else if (selectedVariant == null) {
                Toast.makeText(this, "Please select size and color first", Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(this, "Not enough stock available", Toast.LENGTH_SHORT).show();
            }
        });

        btnAddToCart.setOnClickListener(v -> addToCart());
    }

    private void loadCurrentUser() {
        String phone = authService.getPhoneFromToken();
        if (phone != null) {
            userRepository.getChildByKey("phone_number", phone, User.class, new UserRepository.DataCallback<User>() {
                @Override
                public void onSuccess(User user) {
                    currentUser = user;
                }

                @Override
                public void onError(String error) {
                    // User not logged in, will handle in addToCart
                }
            });
        }
    }

    private void loadProductData(String productId) {
        // Load product details
        productRepository.getProductById(productId, new ProductRepository.ProductCallback() {
            @Override
            public void onSuccess(Product p) {
                product = p;
                basePrice = p.price;
                updateProductUI();
                loadProductVariants(productId);
            }

            @Override
            public void onError(String error) {
                Toast.makeText(ProductDetailActivity.this, "Error loading product: " + error, Toast.LENGTH_SHORT).show();
                finish();
            }
        });
    }

    private void loadProductVariants(String productId) {
        productVariantRepository.getAvailableProductVariantsByProductId(productId, new ProductVariantRepository.ProductVariantListCallback() {
            @Override
            public void onSuccess(List<ProductVariant> variants) {
                productVariants.clear();
                productVariants.addAll(variants);
                setupVariantSelectors();
            }

            @Override
            public void onError(String error) {
                Toast.makeText(ProductDetailActivity.this, "Error loading variants: " + error, Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void updateProductUI() {
        if (product != null) {
            tvProductName.setText(product.name);

            double priceInVND = product.price;
            tvProductPrice.setText(CurrencyUtils.formatVND(priceInVND));

            tvProductDescription.setText(product.description != null ? product.description : "No description available");

            // Load product image
            Glide.with(this)
                    .load(product.image)
                    .placeholder(R.drawable.ic_products)
                    .error(R.drawable.ic_products)
                    .into(imgProduct);

            updateQuantityAndPrice();
        }
    }

    private void setupVariantSelectors() {
        if (productVariants.isEmpty()) {
            tvStockInfo.setText("No variants available for this product");
            btnAddToCart.setEnabled(false);
            return;
        }

        // Extract unique sizes and colors
        Set<String> sizesSet = new HashSet<>();
        Set<String> colorsSet = new HashSet<>();

        for (ProductVariant variant : productVariants) {
            if (variant.size != null && !variant.size.isEmpty()) {
                sizesSet.add(variant.size);
            }
            if (variant.colour != null && !variant.colour.isEmpty()) {
                colorsSet.add(variant.colour);
            }
        }

        // Setup size selector
        List<String> sizes = new ArrayList<>(sizesSet);
        sizeAdapter = new SizeAdapter(sizes, this);
        rvSizes.setLayoutManager(new LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false));
        rvSizes.setAdapter(sizeAdapter);

        // Setup color selector
        List<String> colors = new ArrayList<>(colorsSet);
        colorAdapter = new ColorAdapter(colors, this);
        rvColors.setLayoutManager(new LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false));
        rvColors.setAdapter(colorAdapter);

        updateStockInfo();
    }

    @Override
    public void onSizeClick(String size) {
        // If the size is already selected, deselect it
        if (size.equals(selectedSize)) {
            selectedSize = "";
            sizeAdapter.setSelectedSize("");
            // Re-enable all colors when deselecting a size
            colorAdapter.enableAllItems();
        } else {
            selectedSize = size;
            sizeAdapter.setSelectedSize(size);
            // Update available colors for this size
            updateAvailableColors(size);
        }
        
        findSelectedVariant();
        updateStockInfo();
        updateAddToCartButton();
    }

    @Override
    public void onColorClick(String color) {
        // If the color is already selected, deselect it
        if (color.equals(selectedColor)) {
            selectedColor = "";
            colorAdapter.setSelectedColor("");
            // Re-enable all sizes when deselecting a color
            sizeAdapter.enableAllItems();
        } else {
            selectedColor = color;
            colorAdapter.setSelectedColor(color);
            // Update available sizes for this color
            updateAvailableSizes(color);
        }
        
        findSelectedVariant();
        updateStockInfo();
        updateAddToCartButton();
    }
    
    private void updateAvailableColors(String selectedSize) {
        // If no size is selected, enable all colors
        if (selectedSize.isEmpty()) {
            colorAdapter.enableAllItems();
            return;
        }
        
        // Find all available colors for the selected size
        Set<String> availableColors = new HashSet<>();
        for (ProductVariant variant : productVariants) {
            if (selectedSize.equals(variant.size) && variant.is_available && variant.stock_quantity > 0) {
                availableColors.add(variant.colour);
            }
        }
        
        // Update the color adapter with available colors
        colorAdapter.updateAvailableItems(availableColors);
        
        // If currently selected color is not available for this size, reset it
        if (!selectedColor.isEmpty() && !availableColors.contains(selectedColor)) {
            selectedColor = "";
            colorAdapter.setSelectedColor("");
        }
    }
    
    private void updateAvailableSizes(String selectedColor) {
        // If no color is selected, enable all sizes
        if (selectedColor.isEmpty()) {
            sizeAdapter.enableAllItems();
            return;
        }
        
        // Find all available sizes for the selected color
        Set<String> availableSizes = new HashSet<>();
        for (ProductVariant variant : productVariants) {
            if (selectedColor.equals(variant.colour) && variant.is_available && variant.stock_quantity > 0) {
                availableSizes.add(variant.size);
            }
        }
        
        // Update the size adapter with available sizes
        sizeAdapter.updateAvailableItems(availableSizes);
        
        // If currently selected size is not available for this color, reset it
        if (!selectedSize.isEmpty() && !availableSizes.contains(selectedSize)) {
            selectedSize = "";
            sizeAdapter.setSelectedSize("");
        }
    }

    private void findSelectedVariant() {
        selectedVariant = null;

        if (!selectedSize.isEmpty() && !selectedColor.isEmpty()) {
            for (ProductVariant variant : productVariants) {
                if (selectedSize.equals(variant.size) && selectedColor.equals(variant.colour)) {
                    selectedVariant = variant;
                    break;
                }
            }
        }

        // Reset quantity if variant changed
        if (selectedVariant != null) {
            quantity = Math.min(quantity, selectedVariant.stock_quantity);
            if (quantity == 0) quantity = 1;
        }

        updateQuantityAndPrice();
    }

    private void updateStockInfo() {
        if (selectedVariant != null) {
            if (selectedVariant.stock_quantity > 0) {
                tvStockInfo.setText(String.format("✅ In stock: %d items available", selectedVariant.stock_quantity));
                tvStockInfo.setTextColor(getColor(R.color.success));
            } else {
                tvStockInfo.setText("❌ Out of stock");
                tvStockInfo.setTextColor(getColor(R.color.error));
            }
        } else if (!selectedSize.isEmpty() || !selectedColor.isEmpty()) {
            tvStockInfo.setText("⚠️ Please select both size and color");
            tvStockInfo.setTextColor(getColor(R.color.warning));
        } else {
            tvStockInfo.setText("Please select size and color to view stock");
            tvStockInfo.setTextColor(getColor(R.color.text_secondary));
        }
    }

    private void updateQuantityAndPrice() {
        tvQuantity.setText(String.valueOf(quantity));

        double totalPrice = basePrice;
        if (selectedVariant != null) {
            totalPrice += selectedVariant.price_adjustment;
        }
        totalPrice *= quantity;

        double totalPriceInVND = totalPrice;
        tvTotalPrice.setText(CurrencyUtils.formatVND(totalPriceInVND));
    }

    private void updateAddToCartButton() {
        boolean canAddToCart = selectedVariant != null &&
                              selectedVariant.stock_quantity > 0 &&
                              selectedVariant.is_available;

        btnAddToCart.setEnabled(canAddToCart);

        if (canAddToCart) {
            btnAddToCart.setBackgroundTintList(getColorStateList(R.color.primary));
            btnAddToCart.setText("🛒 Add to Cart");
        } else {
            btnAddToCart.setBackgroundTintList(getColorStateList(R.color.gray_400));
            if (selectedVariant == null) {
                btnAddToCart.setText("Select options first");
            } else if (selectedVariant.stock_quantity == 0) {
                btnAddToCart.setText("Out of stock");
            } else {
                btnAddToCart.setText("Unavailable");
            }
        }
    }

    private void addToCart() {
        if (!authService.isLoggedIn()) {
            Toast.makeText(this, "Please login to add items to cart", Toast.LENGTH_SHORT).show();
            return;
        }

        if (currentUser == null) {
            Toast.makeText(this, "User information not loaded", Toast.LENGTH_SHORT).show();
            return;
        }

        if (selectedVariant == null) {
            Toast.makeText(this, "Please select size and color", Toast.LENGTH_SHORT).show();
            return;
        }

        if (selectedVariant.stock_quantity < quantity) {
            Toast.makeText(this, "Not enough stock available", Toast.LENGTH_SHORT).show();
            return;
        }

        // First, check if the user already has this product+variant in their cart
        orderRepository.getOrdersByUserId(currentUser.id, new OrderRepository.OrderListCallback() {
            @Override
            public void onSuccess(List<Order> orders) {
                // Filter orders to find matching product+variant in cart
                Order existingOrder = null;
                for (Order order : orders) {
                    if (StatusEnum.IS_IN_CART.name().equals(order.status) && 
                        product.id.equals(order.product_id) && 
                        selectedVariant.id.equals(order.product_variant_id)) {
                        existingOrder = order;
                        break;
                    }
                }

                if (existingOrder != null) {
                    // Update existing order quantity
                    updateExistingOrder(existingOrder);
                } else {
                    // Create new order
                    createNewOrder();
                }
            }

            @Override
            public void onError(String error) {
                Toast.makeText(ProductDetailActivity.this, "Error checking cart: " + error, Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void updateExistingOrder(Order existingOrder) {
        // Calculate new quantity
        int newQuantity = existingOrder.quantity + quantity;
        
        // Check if we have enough stock for the new total quantity
        if (selectedVariant.stock_quantity < newQuantity) {
            Toast.makeText(this, "Not enough stock available. You already have " + 
                          existingOrder.quantity + " of this item in your cart.", Toast.LENGTH_SHORT).show();
            return;
        }
        
        // Update the order
        existingOrder.quantity = newQuantity;
        existingOrder.total_price = existingOrder.unit_price * newQuantity;
        existingOrder.updated_date = System.currentTimeMillis();
        
        // Save the updated order
        orderRepository.saveOrder(existingOrder, new OrderRepository.OrderCallback() {
            @Override
            public void onSuccess(Order savedOrder) {
                Toast.makeText(ProductDetailActivity.this, "Cart updated successfully!", Toast.LENGTH_SHORT).show();
                
                // Update stock quantity
                updateStockQuantity(quantity);
                
                // Reset selections
                quantity = 1;
                updateQuantityAndPrice();
            }
            
            @Override
            public void onError(String error) {
                Toast.makeText(ProductDetailActivity.this, "Failed to update cart: " + error, Toast.LENGTH_SHORT).show();
            }
        });
    }
    
    private void createNewOrder() {
        // Create new order
        Order order = new Order();
        order.id = UUID.randomUUID().toString();
        order.user_id = currentUser.id;
        order.product_id = product.id;
        order.product_variant_id = selectedVariant.id;
        order.quantity = quantity;
        order.unit_price = basePrice + selectedVariant.price_adjustment;
        order.total_price = order.unit_price * quantity;
        order.status = StatusEnum.IS_IN_CART.name();
        order.created_date = System.currentTimeMillis();
        order.updated_date = System.currentTimeMillis();
        order.shipping_address = currentUser.address != null ? currentUser.address : "Not provided";
        order.shipping_phone = currentUser.phone_number != null ? currentUser.phone_number : "Not provided";

        // Save order to cart
        orderRepository.saveOrder(order, new OrderRepository.OrderCallback() {
            @Override
            public void onSuccess(Order savedOrder) {
                Toast.makeText(ProductDetailActivity.this, "Added to cart successfully!", Toast.LENGTH_SHORT).show();

                // Update stock quantity
                updateStockQuantity(quantity);
                
                // Reset selections
                quantity = 1;
                updateQuantityAndPrice();
            }

            @Override
            public void onError(String error) {
                Toast.makeText(ProductDetailActivity.this, "Failed to add to cart: " + error, Toast.LENGTH_SHORT).show();
            }
        });
    }
    
    private void updateStockQuantity(int quantityToReduce) {
        // Optionally update stock quantity
        selectedVariant.stock_quantity -= quantityToReduce;
        productVariantRepository.saveProductVariant(selectedVariant, new ProductVariantRepository.ProductVariantCallback() {
            @Override
            public void onSuccess(ProductVariant variant) {
                updateStockInfo();
                updateAddToCartButton();
            }

            @Override
            public void onError(String error) {
                // Stock update failed, but order was added
            }
        });
    }
}

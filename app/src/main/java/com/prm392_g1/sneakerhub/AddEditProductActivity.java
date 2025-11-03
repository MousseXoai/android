package com.prm392_g1.sneakerhub;

import android.os.Bundle;
import android.text.TextUtils;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Toast;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.prm392_g1.sneakerhub.adapters.ProductVariantAdapter;
import com.prm392_g1.sneakerhub.entities.Product;
import com.prm392_g1.sneakerhub.entities.ProductVariant;
import com.prm392_g1.sneakerhub.fragments.AddVariantDialogFragment;
import com.prm392_g1.sneakerhub.fragments.EditVariantDialogFragment;
import com.prm392_g1.sneakerhub.repositories.ProductRepository;
import com.prm392_g1.sneakerhub.repositories.ProductVariantRepository;
import com.prm392_g1.sneakerhub.utils.ProductUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class AddEditProductActivity extends AppCompatActivity implements ProductVariantAdapter.OnVariantClickListener {

    private EditText editProductName, editProductDescription, editProductPrice, editProductImage;
    private ImageView imagePreview;
    private RecyclerView recyclerVariants;
    private FloatingActionButton fabAddVariant;
    private Button btnSave, btnCancel;
    private TextView toolbarTitle;
    private Toolbar toolbar;

    private ProductVariantAdapter variantAdapter;
    private List<ProductVariant> productVariants;
    private ProductRepository productRepository;
    private ProductVariantRepository productVariantRepository;

    private Product currentProduct;
    private boolean isEditMode = false;

    public static final String EXTRA_PRODUCT_ID = "product_id";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_add_edit_product);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.add_edit_product_container), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        initializeViews();
        setupRecyclerView();
        setupClickListeners();
        setupRepositories();

        String productId = getIntent().getStringExtra(EXTRA_PRODUCT_ID);
        if (productId != null) {
            isEditMode = true;
            loadProductForEdit(productId);
        } else {
            currentProduct = new Product();
            currentProduct.id = UUID.randomUUID().toString();
            productVariants = new ArrayList<>();
            variantAdapter.setVariants(productVariants);
        }

        setupToolbar();
    }

    private void initializeViews() {
        editProductName = findViewById(R.id.edit_product_name);
        editProductDescription = findViewById(R.id.edit_product_description);
        editProductPrice = findViewById(R.id.edit_product_price);
        editProductImage = findViewById(R.id.edit_product_image);
        imagePreview = findViewById(R.id.image_preview);
        recyclerVariants = findViewById(R.id.recycler_variants);
        fabAddVariant = findViewById(R.id.fab_add_variant);
        btnSave = findViewById(R.id.btn_save);
        btnCancel = findViewById(R.id.btn_cancel);
        toolbar = findViewById(R.id.toolbar);
        toolbarTitle = findViewById(R.id.toolbar_title);
    }

    private void setupToolbar() {
        setSupportActionBar(toolbar);
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        getSupportActionBar().setDisplayShowHomeEnabled(true);
        getSupportActionBar().setDisplayShowTitleEnabled(false);
        toolbarTitle.setText(isEditMode ? "Edit Product" : "Add New Product");
    }

    private void setupRecyclerView() {
        variantAdapter = new ProductVariantAdapter();
        variantAdapter.setOnVariantClickListener(this);
        recyclerVariants.setLayoutManager(new LinearLayoutManager(this));
        recyclerVariants.setAdapter(variantAdapter);
    }

    private void setupClickListeners() {
        fabAddVariant.setOnClickListener(v -> showAddVariantDialog());
        btnSave.setOnClickListener(v -> saveProduct());
        btnCancel.setOnClickListener(v -> finish());

        editProductImage.setOnFocusChangeListener((v, hasFocus) -> {
            if (!hasFocus) {
                loadImagePreview();
            }
        });
    }

    private void setupRepositories() {
        productRepository = new ProductRepository();
        productVariantRepository = new ProductVariantRepository();
    }

    private void loadProductForEdit(String productId) {
        productRepository.getProductById(productId, new ProductRepository.ProductCallback() {
            @Override
            public void onSuccess(Product product) {
                currentProduct = product;
                populateProductData(product);
                loadProductVariants(productId);
            }

            @Override
            public void onError(String error) {
                Toast.makeText(AddEditProductActivity.this, "Error loading product: " + error, Toast.LENGTH_SHORT).show();
                finish();
            }
        });
    }

    private void populateProductData(Product product) {
        editProductName.setText(product.name);
        editProductDescription.setText(product.description);
        editProductPrice.setText(String.valueOf(product.price));
        editProductImage.setText(product.image);
        loadImagePreview();
    }

    private void loadProductVariants(String productId) {
        productVariantRepository.getProductVariantsByProductId(productId, new ProductVariantRepository.ProductVariantListCallback() {
            @Override
            public void onSuccess(List<ProductVariant> variants) {
                productVariants = variants;
                variantAdapter.setVariants(productVariants);
            }

            @Override
            public void onError(String error) {
                Toast.makeText(AddEditProductActivity.this, "Error loading variants: " + error, Toast.LENGTH_SHORT).show();
                productVariants = new ArrayList<>();
                variantAdapter.setVariants(productVariants);
            }
        });
    }

    private void loadImagePreview() {
        String imageUrl = editProductImage.getText().toString().trim();
        if (!TextUtils.isEmpty(imageUrl)) {
            imagePreview.setVisibility(View.VISIBLE);

            Glide.with(this)
                    .load(imageUrl)
                    .placeholder(R.drawable.ic_placeholder_image)
                    .error(R.drawable.ic_error_image)
                    .centerCrop()
                    .into(imagePreview);
        } else {
            imagePreview.setVisibility(View.GONE);
        }
    }

    private void showAddVariantDialog() {
        AddVariantDialogFragment dialog = new AddVariantDialogFragment();
        dialog.setExistingVariants(productVariants);
        dialog.setOnVariantAddedListener(variant -> {
            variant.product_id = currentProduct.id;

            productVariants.add(variant);
            variantAdapter.notifyItemInserted(productVariants.size() - 1);

            Toast.makeText(AddEditProductActivity.this, "Variant added", Toast.LENGTH_SHORT).show();
        });
        dialog.show(getSupportFragmentManager(), "AddVariantDialog");
    }

    private boolean validateInput() {
        if (TextUtils.isEmpty(editProductName.getText().toString().trim())) {
            editProductName.setError("Product name is required");
            editProductName.requestFocus();
            return false;
        }

        if (TextUtils.isEmpty(editProductDescription.getText().toString().trim())) {
            editProductDescription.setError("Description is required");
            editProductDescription.requestFocus();
            return false;
        }

        String priceText = editProductPrice.getText().toString().trim();
        if (TextUtils.isEmpty(priceText)) {
            editProductPrice.setError("Price is required");
            editProductPrice.requestFocus();
            return false;
        }

        try {
            double price = Double.parseDouble(priceText);
            if (price <= 0) {
                editProductPrice.setError("Price must be greater than 0");
                editProductPrice.requestFocus();
                return false;
            }
        } catch (NumberFormatException e) {
            editProductPrice.setError("Invalid price format");
            editProductPrice.requestFocus();
            return false;
        }

        if (productVariants.isEmpty()) {
            Toast.makeText(this, "Please add at least one product variant (size/color/stock)", Toast.LENGTH_SHORT).show();
            return false;
        }

        for (ProductVariant variant : productVariants) {
            if (!ProductUtils.isValidVariant(variant)) {
                Toast.makeText(this, "Invalid variant: " + ProductUtils.getVariantDisplayName(variant), Toast.LENGTH_SHORT).show();
                return false;
            }
        }

        return true;
    }

    private void saveProduct() {
        if (!validateInput()) {
            return;
        }

        if (!isEditMode && currentProduct == null) {
            currentProduct = new Product();
            currentProduct.id = UUID.randomUUID().toString();
        }

        currentProduct.name = editProductName.getText().toString().trim();
        currentProduct.description = editProductDescription.getText().toString().trim();
        currentProduct.price = Double.parseDouble(editProductPrice.getText().toString().trim());
        currentProduct.image = editProductImage.getText().toString().trim();

        productRepository.saveProduct(currentProduct, new ProductRepository.ProductCallback() {
            @Override
            public void onSuccess(Product savedProduct) {
                currentProduct = savedProduct;

                for (ProductVariant variant : productVariants) {
                    variant.product_id = savedProduct.id;
                }

                saveAllVariants();
            }

            @Override
            public void onError(String error) {
                Toast.makeText(AddEditProductActivity.this, "Error saving product: " + error, Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void saveAllVariants() {
        if (productVariants.isEmpty()) {
            Toast.makeText(this,
                    isEditMode ? "Product updated successfully" : "Product added successfully",
                    Toast.LENGTH_SHORT).show();
            setResult(RESULT_OK);
            finish();
            return;
        }

        final int[] savedCount = {0};
        final int totalVariants = productVariants.size();

        for (ProductVariant variant : productVariants) {
            productVariantRepository.saveProductVariant(variant, new ProductVariantRepository.ProductVariantCallback() {
                @Override
                public void onSuccess(ProductVariant savedVariant) {
                    savedCount[0]++;
                    if (savedCount[0] == totalVariants) {
                        Toast.makeText(AddEditProductActivity.this,
                                isEditMode ? "Product updated successfully" : "Product added successfully",
                                Toast.LENGTH_SHORT).show();
                        setResult(RESULT_OK);
                        finish();
                    }
                }

                @Override
                public void onError(String error) {
                    savedCount[0]++;
                    if (savedCount[0] == totalVariants) {
                        Toast.makeText(AddEditProductActivity.this,
                                "Product saved, but some variants failed to save",
                                Toast.LENGTH_SHORT).show();
                        setResult(RESULT_OK);
                        finish();
                    }
                }
            });
        }
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            finish();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    @Override
    public void onVariantEdit(ProductVariant variant, int position) {
        EditVariantDialogFragment dialog = new EditVariantDialogFragment();
        dialog.setVariant(variant);
        dialog.setExistingVariants(productVariants);
        dialog.setOnVariantUpdatedListener(updatedVariant -> {
            productVariants.set(position, updatedVariant);
            variantAdapter.notifyItemChanged(position);
            Toast.makeText(AddEditProductActivity.this, "Variant updated", Toast.LENGTH_SHORT).show();
        });
        dialog.show(getSupportFragmentManager(), "EditVariantDialog");
    }

    @Override
    public void onVariantDelete(ProductVariant variant, int position) {
        new androidx.appcompat.app.AlertDialog.Builder(this)
                .setTitle("Delete Variant")
                .setMessage("Are you sure you want to delete this variant (" + ProductUtils.getVariantDisplayName(variant) + ")?")
                .setPositiveButton("Delete", (dialog, which) -> {
                    productVariants.remove(position);
                    variantAdapter.notifyItemRemoved(position);

                    if (variant.id != null && !variant.id.isEmpty()) {
                        productVariantRepository.deleteProductVariant(variant.id, new ProductVariantRepository.ProductVariantCallback() {
                            @Override
                            public void onSuccess(ProductVariant deletedVariant) {
                                Toast.makeText(AddEditProductActivity.this, "Variant deleted", Toast.LENGTH_SHORT).show();
                            }

                            @Override
                            public void onError(String error) {
                                Toast.makeText(AddEditProductActivity.this, "Error deleting variant: " + error, Toast.LENGTH_SHORT).show();
                            }
                        });
                    } else {
                        Toast.makeText(AddEditProductActivity.this, "Variant removed", Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }
}
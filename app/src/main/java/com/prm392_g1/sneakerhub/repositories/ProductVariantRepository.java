package com.prm392_g1.sneakerhub.repositories;

import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.Query;
import com.prm392_g1.sneakerhub.entities.ProductVariant;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public class ProductVariantRepository {
    private static final String DATABASE_URL = "https://sneaker-hub-70299-default-rtdb.asia-southeast1.firebasedatabase.app/";
    private static final String PRODUCT_VARIANTS_NODE = "product_variants";

    private DatabaseReference databaseReference;

    public ProductVariantRepository() {
        FirebaseDatabase database = FirebaseDatabase.getInstance(DATABASE_URL);
        databaseReference = database.getReference(PRODUCT_VARIANTS_NODE);
    }

    public interface ProductVariantCallback {
        void onSuccess(ProductVariant productVariant);
        void onError(String error);
    }

    public interface ProductVariantListCallback {
        void onSuccess(List<ProductVariant> productVariants);
        void onError(String error);
    }


    public void saveProductVariant(ProductVariant productVariant, ProductVariantCallback callback) {

        if (productVariant.id == null || productVariant.id.isEmpty()) {
            productVariant.id = UUID.randomUUID().toString();
        }


        productVariant.updated_date = System.currentTimeMillis();
        if (productVariant.created_date == 0) {
            productVariant.created_date = System.currentTimeMillis();
        }

        databaseReference.child(productVariant.id).setValue(productVariant)
                .addOnSuccessListener(aVoid -> callback.onSuccess(productVariant))
                .addOnFailureListener(e -> callback.onError(e.getMessage()));
    }

    public void getProductVariantById(String productVariantId, ProductVariantCallback callback) {
        databaseReference.child(productVariantId).addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot dataSnapshot) {
                ProductVariant productVariant = dataSnapshot.getValue(ProductVariant.class);
                if (productVariant != null) {
                    callback.onSuccess(productVariant);
                } else {
                    callback.onError("Product variant not found");
                }
            }

            @Override
            public void onCancelled(DatabaseError databaseError) {
                callback.onError(databaseError.getMessage());
            }
        });
    }

    public void getAllProductVariants(ProductVariantListCallback callback) {
        databaseReference.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot dataSnapshot) {
                List<ProductVariant> productVariants = new ArrayList<>();
                for (DataSnapshot snapshot : dataSnapshot.getChildren()) {
                    ProductVariant productVariant = snapshot.getValue(ProductVariant.class);
                    if (productVariant != null) {
                        productVariants.add(productVariant);
                    }
                }
                callback.onSuccess(productVariants);
            }

            @Override
            public void onCancelled(DatabaseError databaseError) {
                callback.onError(databaseError.getMessage());
            }
        });
    }

    public void getProductVariantsByProductId(String productId, ProductVariantListCallback callback) {
        databaseReference.orderByChild("product_id").equalTo(productId)
                .addListenerForSingleValueEvent(new ValueEventListener() {
                    @Override
                    public void onDataChange(DataSnapshot dataSnapshot) {
                        List<ProductVariant> productVariants = new ArrayList<>();
                        for (DataSnapshot snapshot : dataSnapshot.getChildren()) {
                            ProductVariant productVariant = snapshot.getValue(ProductVariant.class);
                            if (productVariant != null) {
                                productVariants.add(productVariant);
                            }
                        }
                        callback.onSuccess(productVariants);
                    }

                    @Override
                    public void onCancelled(DatabaseError databaseError) {
                        callback.onError(databaseError.getMessage());
                    }
                });
    }

    public void getProductVariantsBySize(String size, ProductVariantListCallback callback) {
        databaseReference.orderByChild("size").equalTo(size)
                .addListenerForSingleValueEvent(new ValueEventListener() {
                    @Override
                    public void onDataChange(DataSnapshot dataSnapshot) {
                        List<ProductVariant> productVariants = new ArrayList<>();
                        for (DataSnapshot snapshot : dataSnapshot.getChildren()) {
                            ProductVariant productVariant = snapshot.getValue(ProductVariant.class);
                            if (productVariant != null) {
                                productVariants.add(productVariant);
                            }
                        }
                        callback.onSuccess(productVariants);
                    }

                    @Override
                    public void onCancelled(DatabaseError databaseError) {
                        callback.onError(databaseError.getMessage());
                    }
                });

    }

    // Get product variants by colour
    public void getProductVariantsByColour(String colour, ProductVariantListCallback callback) {
        databaseReference.orderByChild("colour").equalTo(colour)
                .addListenerForSingleValueEvent(new ValueEventListener() {
                    @Override
                    public void onDataChange(DataSnapshot dataSnapshot) {
                        List<ProductVariant> productVariants = new ArrayList<>();
                        for (DataSnapshot snapshot : dataSnapshot.getChildren()) {
                            ProductVariant productVariant = snapshot.getValue(ProductVariant.class);
                            if (productVariant != null) {
                                productVariants.add(productVariant);
                            }
                        }
                        callback.onSuccess(productVariants);
                    }

                    @Override
                    public void onCancelled(DatabaseError databaseError) {
                        callback.onError(databaseError.getMessage());
                    }
                });
    }

    // Get available product variants (is_available = true)
    public void getAvailableProductVariants(ProductVariantListCallback callback) {
        databaseReference.orderByChild("is_available").equalTo(true)
                .addListenerForSingleValueEvent(new ValueEventListener() {
                    @Override
                    public void onDataChange(DataSnapshot dataSnapshot) {
                        List<ProductVariant> productVariants = new ArrayList<>();
                        for (DataSnapshot snapshot : dataSnapshot.getChildren()) {
                            ProductVariant productVariant = snapshot.getValue(ProductVariant.class);
                            if (productVariant != null) {
                                productVariants.add(productVariant);
                            }
                        }
                        callback.onSuccess(productVariants);
                    }

                    @Override
                    public void onCancelled(DatabaseError databaseError) {
                        callback.onError(databaseError.getMessage());
                    }
                });
    }

    // Get available product variants by product ID
    public void getAvailableProductVariantsByProductId(String productId, ProductVariantListCallback callback) {
        getProductVariantsByProductId(productId, new ProductVariantListCallback() {
            @Override
            public void onSuccess(List<ProductVariant> productVariants) {
                List<ProductVariant> availableVariants = new ArrayList<>();
                for (ProductVariant variant : productVariants) {
                    if (variant.is_available && variant.stock_quantity > 0) {
                        availableVariants.add(variant);
                    }
                }
                callback.onSuccess(availableVariants);
            }

            @Override
            public void onError(String error) {
                callback.onError(error);
            }
        });
    }

    // Update product variant stock
    public void updateProductVariantStock(String productVariantId, int newStock, ProductVariantCallback callback) {
        getProductVariantById(productVariantId, new ProductVariantCallback() {
            @Override
            public void onSuccess(ProductVariant productVariant) {
                productVariant.stock_quantity = newStock;
                productVariant.is_available = newStock > 0;
                productVariant.updated_date = System.currentTimeMillis();

                saveProductVariant(productVariant, callback);
            }

            @Override
            public void onError(String error) {
                callback.onError(error);
            }
        });
    }

    // Update product variant availability
    public void updateProductVariantAvailability(String productVariantId, boolean isAvailable, ProductVariantCallback callback) {
        getProductVariantById(productVariantId, new ProductVariantCallback() {
            @Override
            public void onSuccess(ProductVariant productVariant) {
                productVariant.is_available = isAvailable;
                productVariant.updated_date = System.currentTimeMillis();

                saveProductVariant(productVariant, callback);
            }

            @Override
            public void onError(String error) {
                callback.onError(error);
            }
        });
    }

    // Delete product variant
    public void deleteProductVariant(String productVariantId, ProductVariantCallback callback) {
        databaseReference.child(productVariantId).removeValue()
                .addOnSuccessListener(aVoid -> callback.onSuccess(null))
                .addOnFailureListener(e -> callback.onError(e.getMessage()));

    }

    // Delete all product variants by product ID
    public void deleteProductVariantsByProductId(String productId, ProductVariantListCallback callback) {
        getProductVariantsByProductId(productId, new ProductVariantListCallback() {
            @Override
            public void onSuccess(List<ProductVariant> productVariants) {
                if (productVariants.isEmpty()) {
                    callback.onSuccess(productVariants);
                    return;
                }

                Map<String, Object> deletions = new HashMap<>();
                for (ProductVariant variant : productVariants) {
                    deletions.put(variant.id, null);
                }

                databaseReference.updateChildren(deletions)
                        .addOnSuccessListener(aVoid -> callback.onSuccess(productVariants))
                        .addOnFailureListener(e -> callback.onError(e.getMessage()));

            }

            @Override
            public void onError(String error) {
                callback.onError(error);
            }
        });
    }

    // Search product variants by size and colour
    public void searchProductVariants(String productId, String size, String colour, ProductVariantListCallback callback) {
        getProductVariantsByProductId(productId, new ProductVariantListCallback() {
            @Override
            public void onSuccess(List<ProductVariant> productVariants) {
                List<ProductVariant> filteredVariants = new ArrayList<>();
                for (ProductVariant variant : productVariants) {
                    boolean sizeMatch = (size == null || size.isEmpty() || size.equals(variant.size));
                    boolean colourMatch = (colour == null || colour.isEmpty() || colour.equals(variant.colour));

                    if (sizeMatch && colourMatch) {
                        filteredVariants.add(variant);
                    }
                }
                callback.onSuccess(filteredVariants);
            }

            @Override
            public void onError(String error) {
                callback.onError(error);
            }
        });
    }

    // Reduce stock quantity (for orders)
    public void reduceStock(String productVariantId, int quantity, ProductVariantCallback callback) {
        getProductVariantById(productVariantId, new ProductVariantCallback() {
            @Override
            public void onSuccess(ProductVariant productVariant) {
                if (productVariant.stock_quantity >= quantity) {
                    productVariant.stock_quantity -= quantity;
                    productVariant.is_available = productVariant.stock_quantity > 0;
                    productVariant.updated_date = System.currentTimeMillis();

                    saveProductVariant(productVariant, callback);
                } else {
                    callback.onError("Insufficient stock. Available: " + productVariant.stock_quantity + ", Requested: " + quantity);
                }
            }

            @Override
            public void onError(String error) {
                callback.onError(error);
            }
        });
    }

    // Increase stock quantity (for returns/restocking)
    public void increaseStock(String productVariantId, int quantity, ProductVariantCallback callback) {
        getProductVariantById(productVariantId, new ProductVariantCallback() {
            @Override
            public void onSuccess(ProductVariant productVariant) {
                productVariant.stock_quantity += quantity;
                productVariant.is_available = productVariant.stock_quantity > 0;
                productVariant.updated_date = System.currentTimeMillis();

                saveProductVariant(productVariant, callback);
            }

            @Override
            public void onError(String error) {
                callback.onError(error);
            }
        });
    }
}


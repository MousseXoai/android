package com.prm392_g1.sneakerhub.repositories;

import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.Query;
import com.prm392_g1.sneakerhub.entities.Product;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public class ProductRepository {
    private static final String DATABASE_URL = "https://sneaker-hub-70299-default-rtdb.asia-southeast1.firebasedatabase.app/";
    private static final String PRODUCTS_NODE = "products";

    private DatabaseReference databaseReference;

    public ProductRepository() {
        FirebaseDatabase database = FirebaseDatabase.getInstance(DATABASE_URL);
        databaseReference = database.getReference(PRODUCTS_NODE);
    }

    public interface ProductCallback {
        void onSuccess(Product product);
        void onError(String error);
    }

    public interface ProductListCallback {
        void onSuccess(List<Product> products);
        void onError(String error);
    }

    public void saveProduct(Product product, ProductCallback callback) {

        if (product.id == null || product.id.isEmpty()) {
            product.id = UUID.randomUUID().toString();
        }

        product.updated_date = System.currentTimeMillis();
        if (product.created_date == 0) {
            product.created_date = System.currentTimeMillis();
        }

        databaseReference.child(product.id).setValue(product)
            .addOnSuccessListener(aVoid -> callback.onSuccess(product))
            .addOnFailureListener(e -> callback.onError(e.getMessage()));
    }

    public void getProductById(String productId, ProductCallback callback) {
        databaseReference.child(productId).addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot dataSnapshot) {
                Product product = dataSnapshot.getValue(Product.class);
                if (product != null) {
                    product.id = dataSnapshot.getKey(); // Ensure ID is set
                    callback.onSuccess(product);
                } else {
                    callback.onError("Product not found");
                }
            }

            @Override
            public void onCancelled(DatabaseError databaseError) {
                callback.onError(databaseError.getMessage());
            }
        });
    }

    public void getAllProducts(ProductListCallback callback) {
        databaseReference.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot dataSnapshot) {
                List<Product> products = new ArrayList<>();
                for (DataSnapshot snapshot : dataSnapshot.getChildren()) {
                    Product product = snapshot.getValue(Product.class);
                    if (product != null) {
                        product.id = snapshot.getKey(); // Ensure ID is set
                        products.add(product);
                    }
                }
                callback.onSuccess(products);
            }

            @Override
            public void onCancelled(DatabaseError databaseError) {
                callback.onError(databaseError.getMessage());
            }
        });
    }

    public void getAvailableProducts(ProductListCallback callback) {
        databaseReference.orderByChild("is_available").equalTo(true)
            .addListenerForSingleValueEvent(new ValueEventListener() {
                @Override
                public void onDataChange(DataSnapshot dataSnapshot) {
                    List<Product> products = new ArrayList<>();
                    for (DataSnapshot snapshot : dataSnapshot.getChildren()) {
                        Product product = snapshot.getValue(Product.class);
                        if (product != null) {
                            product.id = snapshot.getKey();
                            products.add(product);
                        }
                    }
                    callback.onSuccess(products);
                }

                @Override
                public void onCancelled(DatabaseError databaseError) {
                    callback.onError(databaseError.getMessage());
                }
            });
    }

    public void searchProductsByName(String name, ProductListCallback callback) {
        databaseReference.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot dataSnapshot) {
                List<Product> products = new ArrayList<>();
                String searchTerm = name.toLowerCase();

                for (DataSnapshot snapshot : dataSnapshot.getChildren()) {
                    Product product = snapshot.getValue(Product.class);
                    if (product != null && product.name != null &&
                        product.name.toLowerCase().contains(searchTerm)) {
                        product.id = snapshot.getKey();
                        products.add(product);
                    }
                }
                callback.onSuccess(products);
            }

            @Override
            public void onCancelled(DatabaseError databaseError) {
                callback.onError(databaseError.getMessage());
            }
        });
    }

    // Get products by price range
    public void getProductsByPriceRange(double minPrice, double maxPrice, ProductListCallback callback) {
        databaseReference.orderByChild("price").startAt(minPrice).endAt(maxPrice)
            .addListenerForSingleValueEvent(new ValueEventListener() {
                @Override
                public void onDataChange(DataSnapshot dataSnapshot) {
                    List<Product> products = new ArrayList<>();
                    for (DataSnapshot snapshot : dataSnapshot.getChildren()) {
                        Product product = snapshot.getValue(Product.class);
                        if (product != null) {
                            product.id = snapshot.getKey();
                            products.add(product);
                        }
                    }
                    callback.onSuccess(products);
                }

                @Override
                public void onCancelled(DatabaseError databaseError) {
                    callback.onError(databaseError.getMessage());
                }
            });
    }

    public void updateProductAvailability(String productId, boolean isAvailable, ProductCallback callback) {
        Map<String, Object> updates = new HashMap<>();
        updates.put("is_available", isAvailable);
        updates.put("updated_date", System.currentTimeMillis());

        databaseReference.child(productId).updateChildren(updates)
            .addOnSuccessListener(aVoid -> {
                getProductById(productId, callback);
            })
            .addOnFailureListener(e -> callback.onError(e.getMessage()));
    }

    public void updateProductPrice(String productId, double newPrice, ProductCallback callback) {
        Map<String, Object> updates = new HashMap<>();
        updates.put("price", newPrice);
        updates.put("updated_date", System.currentTimeMillis());

        databaseReference.child(productId).updateChildren(updates)
            .addOnSuccessListener(aVoid -> {
                getProductById(productId, callback);
            })
            .addOnFailureListener(e -> callback.onError(e.getMessage()));
    }

    public void deleteProduct(String productId, ProductCallback callback) {
        databaseReference.child(productId).removeValue()
            .addOnSuccessListener(aVoid -> callback.onSuccess(null))
            .addOnFailureListener(e -> callback.onError(e.getMessage()));
    }

    public void getProductsByIds(List<String> productIds, ProductListCallback callback) {
        if (productIds == null || productIds.isEmpty()) {
            callback.onSuccess(new ArrayList<>());
            return;
        }

        List<Product> products = new ArrayList<>();
        final int[] completedCount = {0};
        final int totalCount = productIds.size();

        for (String productId : productIds) {
            getProductById(productId, new ProductCallback() {
                @Override
                public void onSuccess(Product product) {
                    synchronized (products) {
                        if (product != null) {
                            products.add(product);
                        }
                        completedCount[0]++;
                        if (completedCount[0] == totalCount) {
                            callback.onSuccess(products);
                        }
                    }
                }

                @Override
                public void onError(String error) {
                    synchronized (products) {
                        completedCount[0]++;
                        if (completedCount[0] == totalCount) {
                            callback.onSuccess(products);
                        }
                    }
                }
            });
        }
    }

    public void getFeaturedProducts(int limit, ProductListCallback callback) {
        databaseReference.orderByChild("created_date").limitToLast(limit)
            .addListenerForSingleValueEvent(new ValueEventListener() {
                @Override
                public void onDataChange(DataSnapshot dataSnapshot) {
                    List<Product> products = new ArrayList<>();
                    for (DataSnapshot snapshot : dataSnapshot.getChildren()) {
                        Product product = snapshot.getValue(Product.class);
                        if (product != null && product.is_available) {
                            product.id = snapshot.getKey();
                            products.add(0, product); // Add to beginning for newest first
                        }
                    }
                    callback.onSuccess(products);
                }

                @Override
                public void onCancelled(DatabaseError databaseError) {
                    callback.onError(databaseError.getMessage());
                }
            });
    }

    public void batchUpdateProducts(Map<String, Object> updates, ProductListCallback callback) {
        databaseReference.updateChildren(updates)
            .addOnSuccessListener(aVoid -> {
                getAllProducts(callback);
            })
            .addOnFailureListener(e -> callback.onError(e.getMessage()));
    }

    public void checkProductExists(String productId, ProductCallback callback) {
        databaseReference.child(productId).addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot dataSnapshot) {
                if (dataSnapshot.exists()) {
                    Product product = dataSnapshot.getValue(Product.class);
                    if (product != null) {
                        product.id = dataSnapshot.getKey();
                        callback.onSuccess(product);
                    } else {
                        callback.onError("Product data is corrupted");
                    }
                } else {
                    callback.onError("Product does not exist");
                }
            }

            @Override
            public void onCancelled(DatabaseError databaseError) {
                callback.onError(databaseError.getMessage());
            }
        });
    }
}

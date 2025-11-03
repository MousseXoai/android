package com.prm392_g1.sneakerhub.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.prm392_g1.sneakerhub.R;
import com.prm392_g1.sneakerhub.entities.Order;
import com.prm392_g1.sneakerhub.entities.Product;
import com.prm392_g1.sneakerhub.entities.ProductVariant;
import com.prm392_g1.sneakerhub.utils.CurrencyUtils;
import java.util.List;

public class CartAdapter extends RecyclerView.Adapter<CartAdapter.CartViewHolder> {
    
    public interface CartActionListener {
        void updateOrderQuantity(Order order, int newQuantity);
        void cancelOrder(Order order);
    }

    private List<Order> cartItems;
    private List<Product> products;
    private List<ProductVariant> productVariants;
    private CartActionListener cartActionListener;

    public CartAdapter(List<Order> cartItems, List<Product> products, List<ProductVariant> productVariants, CartActionListener cartActionListener) {
        this.cartItems = cartItems;
        this.products = products;
        this.productVariants = productVariants;
        this.cartActionListener = cartActionListener;
    }
    
    @NonNull
    @Override
    public CartViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_cart, parent, false);
        return new CartViewHolder(view);
    }
    
    @Override
    public void onBindViewHolder(@NonNull CartViewHolder holder, int position) {
        Order order = cartItems.get(position);
        Product product = getProductById(order.product_id);
        ProductVariant variant = getProductVariantById(order.product_variant_id);

        if (product != null) {
            holder.tvProductName.setText(product.name);

            // Show variant information if available
            if (variant != null) {
                String variantInfo = "";
                if (variant.size != null && !variant.size.isEmpty()) {
                    variantInfo += "Size: " + variant.size;
                }
                if (variant.colour != null && !variant.colour.isEmpty()) {
                    if (!variantInfo.isEmpty()) variantInfo += " | ";
                    variantInfo += "Color: " + variant.colour;
                }

                if (!variantInfo.isEmpty()) {
                    holder.tvProductName.setText(product.name + "\n" + variantInfo);
                }
            }

            // Convert price to VND and format
            double priceInVND = product.price;
            holder.tvProductPrice.setText(CurrencyUtils.formatVND(priceInVND));
        } else {
            holder.tvProductName.setText("Product not found");
            double unitPriceInVND = order.unit_price;
            holder.tvProductPrice.setText(CurrencyUtils.formatVND(unitPriceInVND));
        }

        // Display quantity and total price using new Order structure
        holder.tvQuantity.setText(String.valueOf(order.quantity));
        double totalPriceInVND = order.total_price;
        holder.tvTotalPrice.setText(CurrencyUtils.formatVND(totalPriceInVND));

        // Quantity controls
        holder.btnDecrease.setOnClickListener(v -> {
            if (order.quantity > 1 && cartActionListener != null) {
                cartActionListener.updateOrderQuantity(order, order.quantity - 1);
            }
        });
        
        holder.btnIncrease.setOnClickListener(v -> {
            if (cartActionListener != null) {
                cartActionListener.updateOrderQuantity(order, order.quantity + 1);
            }
        });
        
        // Cancel order
        holder.btnCancel.setOnClickListener(v -> {
            if (cartActionListener != null) {
                cartActionListener.cancelOrder(order);
            }
        });
    }
    
    @Override
    public int getItemCount() {
        return cartItems.size();
    }
    
    private Product getProductById(String productId) {
        if (productId == null) return null;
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

    static class CartViewHolder extends RecyclerView.ViewHolder {
        TextView tvProductName, tvProductPrice, tvQuantity, tvTotalPrice;
        ImageButton btnDecrease, btnIncrease;
        Button btnCancel;
        
        public CartViewHolder(@NonNull View itemView) {
            super(itemView);
            tvProductName = itemView.findViewById(R.id.tvProductName);
            tvProductPrice = itemView.findViewById(R.id.tvProductPrice);
            tvQuantity = itemView.findViewById(R.id.tvQuantity);
            tvTotalPrice = itemView.findViewById(R.id.tvTotalPrice);
            btnDecrease = itemView.findViewById(R.id.btnDecrease);
            btnIncrease = itemView.findViewById(R.id.btnIncrease);
            btnCancel = itemView.findViewById(R.id.btnCancel);
        }
    }
}

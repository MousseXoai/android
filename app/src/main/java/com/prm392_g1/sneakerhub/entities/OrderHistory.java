package com.prm392_g1.sneakerhub.entities;

public class OrderHistory {
    public String id;
    public String order_id;
    public String user_id;
    public String product_id;
    public String product_variant_id;
    public String product_name;
    public String product_image;
    public String size;
    public String colour;
    public int quantity;
    public double unit_price;
    public double total_price;
    public String status;
    public String shipping_address;
    public String shipping_phone;
    public String note;
    public long created_date;
    public long updated_date;

    public OrderHistory() {}

    public OrderHistory(String orderId, String userId, String productId, String productVariantId,
                       String productName, String productImage, String size, String colour,
                       int quantity, double unitPrice, String status, String shippingAddress,
                       String shippingPhone, String note) {
        this.order_id = orderId;
        this.user_id = userId;
        this.product_id = productId;
        this.product_variant_id = productVariantId;
        this.product_name = productName;
        this.product_image = productImage;
        this.size = size;
        this.colour = colour;
        this.quantity = quantity;
        this.unit_price = unitPrice;
        this.total_price = quantity * unitPrice;
        this.status = status;
        this.shipping_address = shippingAddress;
        this.shipping_phone = shippingPhone;
        this.note = note;
        this.created_date = System.currentTimeMillis();
        this.updated_date = System.currentTimeMillis();
    }
}

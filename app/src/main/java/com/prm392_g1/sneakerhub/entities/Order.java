package com.prm392_g1.sneakerhub.entities;

public class Order {
    public String id;
    public String user_id;

    public String product_id;
    public String product_variant_id;
    public int quantity;
    public double unit_price;
    public double total_price;
    public String status;
    public String short_code;
    public String shipping_address;
    public String shipping_phone;
    public String note;
    public long created_date;
    public long updated_date;

    public Order() {}

    public Order(String userId, String shippingAddress, String shippingPhone, String note) {
        this.user_id = userId;
        this.quantity = 0;
        this.unit_price = 0.0;
        this.total_price = 0.0;
        this.status = "PENDING";
        this.shipping_address = shippingAddress;
        this.shipping_phone = shippingPhone;
        this.note = note;
        this.created_date = System.currentTimeMillis();
        this.updated_date = System.currentTimeMillis();
    }

    public Order(String userId, String productId, String productVariantId, int quantity, double unitPrice,
                 String shippingAddress, String shippingPhone, String note) {
        this.user_id = userId;
        this.product_id = productId;
        this.product_variant_id = productVariantId;
        this.quantity = quantity;
        this.unit_price = unitPrice;
        this.total_price = quantity * unitPrice;
        this.status = "PENDING";
        this.shipping_address = shippingAddress;
        this.shipping_phone = shippingPhone;
        this.note = note;
        this.created_date = System.currentTimeMillis();
        this.updated_date = System.currentTimeMillis();
    }

    public void updateQuantityAndPrice(int newQuantity, double newUnitPrice) {
        this.quantity = newQuantity;
        this.unit_price = newUnitPrice;
        this.total_price = newQuantity * newUnitPrice;
        this.updated_date = System.currentTimeMillis();
    }

    // Helper method to update status
    public void updateStatus(String newStatus) {
        this.status = newStatus;
        this.updated_date = System.currentTimeMillis();
    }
}

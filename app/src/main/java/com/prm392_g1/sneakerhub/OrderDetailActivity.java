package com.prm392_g1.sneakerhub;

import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.activity.OnBackPressedCallback;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.bumptech.glide.Glide;
import com.google.android.material.card.MaterialCardView;
import com.google.android.material.chip.Chip;
import com.prm392_g1.sneakerhub.entities.OrderHistory;
import com.prm392_g1.sneakerhub.enums.StatusEnum;
import com.prm392_g1.sneakerhub.repositories.OrderHistoryRepository;
import com.prm392_g1.sneakerhub.utils.CurrencyUtils;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class OrderDetailActivity extends AppCompatActivity {

    // Hằng số dùng để truyền ID đơn hàng giữa các activity
    public static final String EXTRA_ORDER_HISTORY_ID = "extra_order_history_id";

    private Toolbar toolbar;
    private TextView textOrderCode, textCustomerId, textOrderDate, textShippingAddress;
    private TextView textShippingPhone, textNote, textTotalPrice;
    private Chip chipStatus;
    private Button btnUpdateStatus, btnConfirmOrder, btnCancelOrder;
    private MaterialCardView cardOrderInfo, cardShippingInfo, cardProductInfo;

    private ImageView imageProduct;
    private TextView textProductName, textSize, textColor, textQuantity, textUnitPrice;

    private OrderHistoryRepository orderHistoryRepository;
    private OrderHistory currentOrderHistory;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);  // Bật chế độ hiển thị toàn màn hình
        setContentView(R.layout.activity_order_detail);

        // Điều chỉnh padding của layout để tránh bị chồng lên các thanh hệ thống (status bar, navigation bar)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.order_detail_container), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        initializeViews();  // Khởi tạo các thành phần giao diện (nút, text, v.v.)
        setupToolbar();  // Thiết lập toolbar với chức năng quay lại
        setupRepositories();  // Khởi tạo các repository (nguồn dữ liệu)
        setupClickListeners();  // Thiết lập các sự kiện click cho nút
        setupBackHandler();  // Xử lý sự kiện quay lại khi người dùng nhấn nút quay lại

        // Lấy ID đơn hàng từ activity trước đó và tải chi tiết đơn hàng
        String orderHistoryId = getIntent().getStringExtra(EXTRA_ORDER_HISTORY_ID);
        if (orderHistoryId != null) {
            loadOrderHistoryDetails(orderHistoryId);  // Tải chi tiết đơn hàng từ repository
        } else {
            Toast.makeText(this, "Invalid order history ID", Toast.LENGTH_SHORT).show();
            finish();  // Đóng activity nếu ID không hợp lệ
        }
    }

    // Khởi tạo các thành phần giao diện cho UI chi tiết đơn hàng
    private void initializeViews() {
        toolbar = findViewById(R.id.toolbar);
        textOrderCode = findViewById(R.id.text_order_code);
        textCustomerId = findViewById(R.id.text_customer_id);
        textOrderDate = findViewById(R.id.text_order_date);
        textShippingAddress = findViewById(R.id.text_shipping_address);
        textShippingPhone = findViewById(R.id.text_shipping_phone);
        textNote = findViewById(R.id.text_note);
        textTotalPrice = findViewById(R.id.text_total_price);
        chipStatus = findViewById(R.id.chip_status);
        btnUpdateStatus = findViewById(R.id.btn_update_status);
        btnConfirmOrder = findViewById(R.id.btn_confirm_order);
        btnCancelOrder = findViewById(R.id.btn_cancel_order);
        cardOrderInfo = findViewById(R.id.card_order_info);
        cardShippingInfo = findViewById(R.id.card_shipping_info);
        cardProductInfo = findViewById(R.id.card_product_info);

        // Các thành phần hiển thị thông tin sản phẩm
        imageProduct = findViewById(R.id.image_product);
        textProductName = findViewById(R.id.text_product_name);
        textSize = findViewById(R.id.text_size);
        textColor = findViewById(R.id.text_color);
        textQuantity = findViewById(R.id.text_quantity);
        textUnitPrice = findViewById(R.id.text_unit_price);
    }

    // Cấu hình toolbar với chức năng quay lại
    private void setupToolbar() {
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);  // Hiển thị nút quay lại
            getSupportActionBar().setDisplayShowHomeEnabled(true);
            getSupportActionBar().setDisplayShowTitleEnabled(false);
        }

        // Xử lý sự kiện quay lại khi nhấn nút quay lại trên toolbar
        toolbar.setNavigationOnClickListener(v -> finish());
    }

    // Khởi tạo các repository (nguồn dữ liệu) như repository đơn hàng
    private void setupRepositories() {
        orderHistoryRepository = new OrderHistoryRepository();  // Khởi tạo repository để lấy thông tin đơn hàng
    }

    // Thiết lập các sự kiện click cho các nút trong giao diện
    private void setupClickListeners() {
        // Khi nhấn nút "Cập nhật trạng thái", hiển thị hộp thoại cập nhật trạng thái
        btnUpdateStatus.setOnClickListener(v -> showStatusUpdateDialog());

        // Khi nhấn nút "Xác nhận đơn hàng", cập nhật trạng thái của đơn hàng
        btnConfirmOrder.setOnClickListener(v -> {
            if (currentOrderHistory != null) {
                if (StatusEnum.PENDING.name().equals(currentOrderHistory.status)) {
                    // Nếu trạng thái là PENDING, chuyển sang IN_PROGRESS
                    updateOrderHistoryStatus(StatusEnum.IN_PROGRESS.name());
                } else if (StatusEnum.IN_PROGRESS.name().equals(currentOrderHistory.status)) {
                    // Nếu trạng thái là IN_PROGRESS, chuyển sang COMPLETED
                    updateOrderHistoryStatus(StatusEnum.COMPLETED.name());
                }
            }
        });

        // Khi nhấn nút "Hủy đơn hàng", cập nhật trạng thái đơn hàng thành CANCELLED
        btnCancelOrder.setOnClickListener(v -> updateOrderHistoryStatus(StatusEnum.CANCELLED.name()));
    }

    // Xử lý sự kiện quay lại khi người dùng nhấn nút quay lại
    private void setupBackHandler() {
        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                finish();  // Đóng activity khi nhấn nút quay lại
            }
        });
    }

    // Tải chi tiết đơn hàng từ repository theo ID
    private void loadOrderHistoryDetails(String orderHistoryId) {
        orderHistoryRepository.getOrderHistoryById(orderHistoryId, new OrderHistoryRepository.OrderHistoryCallback() {
            @Override
            public void onSuccess(OrderHistory orderHistory) {
                currentOrderHistory = orderHistory;  // Lưu lại đơn hàng hiện tại
                displayOrderHistoryInfo(orderHistory);  // Hiển thị chi tiết đơn hàng
            }

            @Override
            public void onError(String error) {
                Toast.makeText(OrderDetailActivity.this, "Error loading order history: " + error, Toast.LENGTH_SHORT).show();
                finish();  // Đóng activity nếu có lỗi
            }
        });
    }

    // Hiển thị chi tiết đơn hàng lên giao diện người dùng
    private void displayOrderHistoryInfo(OrderHistory orderHistory) {
        // Định dạng ngày giờ đơn hàng được tạo
        SimpleDateFormat dateFormat = new SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault());
        String createdDate = dateFormat.format(new Date(orderHistory.created_date));

        // Điền thông tin đơn hàng vào các trường giao diện
        textOrderCode.setText(orderHistory.id != null ? orderHistory.id.substring(0, 8) : "N/A");
        textCustomerId.setText(orderHistory.user_id);
        textOrderDate.setText(createdDate);
        textShippingAddress.setText(orderHistory.shipping_address != null ? orderHistory.shipping_address : "N/A");
        textShippingPhone.setText(orderHistory.shipping_phone != null ? orderHistory.shipping_phone : "N/A");
        textNote.setText(orderHistory.note != null && !orderHistory.note.isEmpty() ? orderHistory.note : "No notes");

        // Hiển thị giá trị tổng cộng của đơn hàng
        double totalPriceVND = orderHistory.total_price;
        textTotalPrice.setText(CurrencyUtils.formatVND(totalPriceVND));

        // Hiển thị thông tin sản phẩm
        textProductName.setText(orderHistory.product_name != null ? orderHistory.product_name : "Product Name N/A");
        textSize.setText("Size: " + (orderHistory.size != null ? orderHistory.size : "N/A"));
        textColor.setText("Color: " + (orderHistory.colour != null ? orderHistory.colour : "N/A"));
        textQuantity.setText(String.valueOf(orderHistory.quantity));
        double unitPriceVND = orderHistory.unit_price;
        textUnitPrice.setText(CurrencyUtils.formatVND(unitPriceVND));

        // Tải hình ảnh sản phẩm nếu có
        if (orderHistory.product_image != null && !orderHistory.product_image.isEmpty()) {
            Glide.with(this)
                    .load(orderHistory.product_image)
                    .placeholder(R.drawable.ic_products)
                    .error(R.drawable.ic_products)
                    .into(imageProduct);
        } else {
            imageProduct.setImageResource(R.drawable.ic_products);
        }

        // Cập nhật chip trạng thái và các nút hành động dựa trên trạng thái đơn hàng
        updateStatusChip(orderHistory.status);
        updateActionButtons(orderHistory.status);
    }

    // Cập nhật màu sắc và văn bản của chip trạng thái đơn hàng
    private void updateStatusChip(String status) {
        chipStatus.setText(status);

        switch (status.toUpperCase()) {
            case "IS_IN_CART":
                chipStatus.setChipBackgroundColorResource(android.R.color.darker_gray);
                break;
            case "PENDING":
                chipStatus.setChipBackgroundColorResource(android.R.color.holo_orange_light);
                break;
            case "IN_PROGRESS":
                chipStatus.setChipBackgroundColorResource(android.R.color.holo_blue_light);
                break;
            case "COMPLETED":
                chipStatus.setChipBackgroundColorResource(android.R.color.holo_green_light);
                break;
            case "CANCELLED":
                chipStatus.setChipBackgroundColorResource(android.R.color.holo_red_light);
                break;
            default:
                chipStatus.setChipBackgroundColorResource(android.R.color.darker_gray);
        }
    }

    // Cập nhật các nút hành động (Xác nhận, Hủy bỏ, v.v.) dựa trên trạng thái đơn hàng
    private void updateActionButtons(String status) {
        switch (status.toUpperCase()) {
            case "PENDING":
                btnConfirmOrder.setVisibility(View.VISIBLE);
                btnConfirmOrder.setText("Confirm");
                btnCancelOrder.setVisibility(View.VISIBLE);
                btnUpdateStatus.setVisibility(View.GONE);
                break;
            case "IN_PROGRESS":
                btnConfirmOrder.setVisibility(View.VISIBLE);
                btnConfirmOrder.setText("Complete");
                btnCancelOrder.setVisibility(View.VISIBLE);
                btnUpdateStatus.setVisibility(View.GONE);
                break;
            case "COMPLETED":
            case "CANCELLED":
                btnConfirmOrder.setVisibility(View.GONE);
                btnCancelOrder.setVisibility(View.GONE);
                btnUpdateStatus.setVisibility(View.GONE);
                break;
            default:
                btnConfirmOrder.setVisibility(View.GONE);
                btnCancelOrder.setVisibility(View.GONE);
                btnUpdateStatus.setVisibility(View.GONE);
        }
    }

    // Hiển thị hộp thoại để người dùng cập nhật trạng thái đơn hàng
    private void showStatusUpdateDialog() {
        String[] statuses = {StatusEnum.PENDING.name(), StatusEnum.IN_PROGRESS.name(),
                StatusEnum.COMPLETED.name(), StatusEnum.CANCELLED.name()};
        String[] statusLabels = {"Pending", "In Progress", "Completed", "Cancelled"};

        androidx.appcompat.app.AlertDialog.Builder builder = new androidx.appcompat.app.AlertDialog.Builder(this);
        builder.setTitle("Update Order Status");
        builder.setItems(statusLabels, (dialog, which) -> {
            String newStatus = statuses[which];
            updateOrderHistoryStatus(newStatus);  // Cập nhật trạng thái khi người dùng chọn
        });
        builder.show();
    }

    // Cập nhật trạng thái đơn hàng và lưu lại trong hệ thống
    private void updateOrderHistoryStatus(String newStatus) {
        if (currentOrderHistory == null) return;

        currentOrderHistory.status = newStatus;
        currentOrderHistory.updated_date = System.currentTimeMillis();

        // Lưu trạng thái đơn hàng đã được cập nhật
        orderHistoryRepository.saveOrderHistory(currentOrderHistory, new OrderHistoryRepository.OrderHistoryCallback() {
            @Override
            public void onSuccess(OrderHistory updatedOrderHistory) {
                updateStatusChip(newStatus);  // Cập nhật màu sắc chip trạng thái
                updateActionButtons(newStatus);  // Cập nhật các nút hành động
                Toast.makeText(OrderDetailActivity.this, "Order status updated successfully", Toast.LENGTH_SHORT).show();
            }

            @Override
            public void onError(String error) {
                Toast.makeText(OrderDetailActivity.this, "Error updating status: " + error, Toast.LENGTH_SHORT).show();
            }
        });
    }

    // Xử lý quay lại (khi nhấn nút quay lại trên toolbar)
    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            finish();  // Đóng activity khi nhấn nút quay lại
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}

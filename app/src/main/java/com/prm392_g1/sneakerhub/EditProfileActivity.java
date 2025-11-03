package com.prm392_g1.sneakerhub;

import android.content.Intent;
import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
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

import com.prm392_g1.sneakerhub.entities.User;
import com.prm392_g1.sneakerhub.repositories.UserRepository;
import com.prm392_g1.sneakerhub.security.AuthService;

public class EditProfileActivity extends AppCompatActivity {

    private Toolbar toolbar;
    private EditText etName, etEmail, etAddress, etPhoneNumber;
    private Button btnSaveProfile;

    private UserRepository userRepository;
    private AuthService authService;
    private User currentUser;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);  // Bật chế độ hiển thị toàn màn hình
        setContentView(R.layout.activity_edit_profile);  // Gán layout cho Activity

        // Lắng nghe sự kiện thay đổi hệ thống (status bar, navigation bar)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.edit_profile_layout), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        initializeViews();  // Khởi tạo các thành phần giao diện
        setupToolbar();  // Cấu hình Toolbar
        setupServices();  // Khởi tạo các dịch vụ như AuthService và UserRepository
        setupClickListeners();  // Thiết lập sự kiện click cho các nút
        setupBackHandler();  // Thiết lập hành động khi nhấn nút quay lại
        loadCurrentUserData();  // Tải thông tin người dùng hiện tại
    }

    // Khởi tạo các thành phần giao diện người dùng
    private void initializeViews() {
        toolbar = findViewById(R.id.toolbar);
        TextView toolbarTitle = findViewById(R.id.toolbar_title);
        etName = findViewById(R.id.et_name);
        etEmail = findViewById(R.id.et_email);
        etAddress = findViewById(R.id.et_address);
        etPhoneNumber = findViewById(R.id.et_phone_number);
        btnSaveProfile = findViewById(R.id.btn_save_profile);
    }

    // Cấu hình Toolbar với nút quay lại
    private void setupToolbar() {
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);  // Hiển thị nút quay lại
            getSupportActionBar().setDisplayShowHomeEnabled(true);
            getSupportActionBar().setDisplayShowTitleEnabled(false);
        }

        // Khi nhấn nút quay lại, thoát activity
        toolbar.setNavigationOnClickListener(v -> finish());
    }

    // Khởi tạo các dịch vụ cần thiết
    private void setupServices() {
        authService = new AuthService(this);  // Dịch vụ xác thực người dùng
        userRepository = new UserRepository();  // Dịch vụ truy xuất và cập nhật thông tin người dùng
    }

    // Thiết lập sự kiện click cho nút lưu thông tin
    private void setupClickListeners() {
        btnSaveProfile.setOnClickListener(v -> saveProfile());  // Khi nhấn nút lưu, gọi phương thức saveProfile()
    }

    // Thiết lập hành động khi nhấn nút quay lại
    private void setupBackHandler() {
        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                finish();  // Đóng activity khi nhấn nút quay lại
            }
        });
    }

    // Tải thông tin người dùng hiện tại từ AuthService và UserRepository
    private void loadCurrentUserData() {
        String phone = authService.getPhoneFromToken();  // Lấy số điện thoại từ token
        if (phone != null && authService.isLoggedIn()) {  // Kiểm tra nếu người dùng đã đăng nhập
            userRepository.getChildByKey("phone_number", phone, User.class, new UserRepository.DataCallback<User>() {
                @Override
                public void onSuccess(User user) {
                    if (user != null) {
                        currentUser = user;  // Lưu thông tin người dùng
                        populateFields(user);  // Điền dữ liệu vào các trường trong giao diện
                    }
                }

                @Override
                public void onError(String error) {
                    Toast.makeText(EditProfileActivity.this, "Error loading profile: " + error, Toast.LENGTH_SHORT).show();  // Thông báo lỗi khi tải thông tin
                }
            });
        }
    }

    // Điền dữ liệu người dùng vào các trường trong giao diện
    private void populateFields(User user) {
        etName.setText(user.name != null ? user.name : "");  // Điền tên người dùng vào trường
        etEmail.setText(user.email != null ? user.email : "");  // Điền email người dùng vào trường
        etAddress.setText(user.address != null ? user.address : "");  // Điền địa chỉ người dùng vào trường
        etPhoneNumber.setText(user.phone_number != null ? user.phone_number : "");  // Điền số điện thoại người dùng vào trường
        etPhoneNumber.setEnabled(false);  // Không cho phép sửa số điện thoại
    }

    // Lưu thông tin người dùng sau khi đã kiểm tra và xác thực
    private void saveProfile() {
        if (currentUser == null) {  // Nếu chưa tải được thông tin người dùng
            Toast.makeText(this, "User data not loaded", Toast.LENGTH_SHORT).show();
            return;
        }

        String name = etName.getText().toString().trim();
        String email = etEmail.getText().toString().trim();
        String address = etAddress.getText().toString().trim();
        String phoneNumber = etPhoneNumber.getText().toString().trim();

        // Kiểm tra tên có trống không
        if (name.isEmpty()) {
            etName.setError("Name is required");
            etName.requestFocus();
            return;
        }

        // Kiểm tra email có trống không và có đúng định dạng không
        if (email.isEmpty()) {
            etEmail.setError("Email is required");
            etEmail.requestFocus();
            return;
        }

        if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            etEmail.setError("Please enter a valid email");
            etEmail.requestFocus();
            return;
        }

        // Kiểm tra địa chỉ có trống không
        if (address.isEmpty()) {
            etAddress.setError("Address is required");
            etAddress.requestFocus();
            return;
        }

        // Kiểm tra nếu số điện thoại có thay đổi thì cần xác thực
        if (!phoneNumber.equals(currentUser.phone_number)) {
            validatePhoneNumberAndSave(name, email, address, phoneNumber);  // Xác thực số điện thoại mới
        } else {
            updateUserProfile(name, email, address, phoneNumber);  // Cập nhật thông tin nếu số điện thoại không thay đổi
        }
    }

    // Xác thực số điện thoại trước khi lưu
    private void validatePhoneNumberAndSave(String name, String email, String address, String phoneNumber) {
        btnSaveProfile.setEnabled(false);  // Tắt nút lưu khi đang xử lý
        btnSaveProfile.setText("Validating...");  // Hiển thị "Validating..." trên nút lưu

        userRepository.checkPhoneNumberExists(phoneNumber, currentUser.id, new UserRepository.DataCallback<Boolean>() {
            @Override
            public void onSuccess(Boolean exists) {
                runOnUiThread(() -> {
                    if (exists) {
                        etPhoneNumber.setError("This phone number is already registered to another account");
                        etPhoneNumber.requestFocus();
                        btnSaveProfile.setEnabled(true);  // Bật lại nút lưu
                        btnSaveProfile.setText("Save Profile");  // Đặt lại tên nút lưu
                    } else {
                        updateUserProfile(name, email, address, phoneNumber);  // Cập nhật thông tin nếu số điện thoại chưa được đăng ký
                    }
                });
            }

            @Override
            public void onError(String error) {
                runOnUiThread(() -> {
                    Toast.makeText(EditProfileActivity.this, "Error validating phone number: " + error, Toast.LENGTH_SHORT).show();
                    btnSaveProfile.setEnabled(true);  // Bật lại nút lưu
                    btnSaveProfile.setText("Save Profile");  // Đặt lại tên nút lưu
                });
            }
        });
    }

    // Cập nhật thông tin người dùng vào hệ thống
    private void updateUserProfile(String name, String email, String address, String phoneNumber) {
        currentUser.name = name;
        currentUser.email = email;
        currentUser.address = address;
        currentUser.phone_number = phoneNumber;
        currentUser.updated_date = System.currentTimeMillis();  // Cập nhật thời gian chỉnh sửa

        btnSaveProfile.setEnabled(false);  // Tắt nút lưu khi đang xử lý
        btnSaveProfile.setText("Saving...");  // Hiển thị "Saving..." trên nút lưu

        userRepository.update(currentUser.id, currentUser, new UserRepository.DataCallback<Void>() {
            @Override
            public void onSuccess(Void aVoid) {
                runOnUiThread(() -> {
                    Toast.makeText(EditProfileActivity.this, "Profile updated successfully", Toast.LENGTH_SHORT).show();
                    setResult(RESULT_OK);  // Trả kết quả thành công về Activity trước đó
                    finish();  // Đóng activity
                });
            }

            @Override
            public void onError(String error) {
                runOnUiThread(() -> {
                    Toast.makeText(EditProfileActivity.this, "Error updating profile: " + error, Toast.LENGTH_SHORT).show();
                    btnSaveProfile.setEnabled(true);  // Bật lại nút lưu
                    btnSaveProfile.setText("Save Profile");  // Đặt lại tên nút lưu
                });
            }
        });
    }

    // Xử lý các sự kiện trên toolbar
    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            finish();  // Đóng activity khi nhấn nút quay lại trên toolbar
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}

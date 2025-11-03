package com.prm392_g1.sneakerhub;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.bumptech.glide.Glide;
import com.prm392_g1.sneakerhub.entities.User;
import com.prm392_g1.sneakerhub.repositories.UserRepository;
import com.prm392_g1.sneakerhub.repositories.UserRoleRepository;
import com.prm392_g1.sneakerhub.service.UserService;

public class RegisterActivity extends AppCompatActivity {
    // URL của logo để hiển thị trên màn hình đăng ký
    private static final String LOGIN_IMAGE_LOGO = "https://test-s3-aws-bucket-quannt.s3.ap-southeast-2.amazonaws.com//custom-nike-dunk-high-by-you-shoes.png";
    
    // Các thành phần giao diện
    private TextView tvGoToLogin; // TextView cho phép người dùng quay lại màn hình đăng nhập
    private Button btnRegister; // Nút đăng ký người dùng
    private EditText etPhone; // Trường nhập số điện thoại
    private EditText etPassword; // Trường nhập mật khẩu
    private EditText etConfirmPassword; // Trường nhập xác nhận mật khẩu
    private UserService userService; // Dịch vụ người dùng để xử lý đăng ký người dùng

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        // Sử dụng Edge to Edge để cho phép các thành phần hiển thị toàn màn hình mà không bị cản trở bởi các thanh trạng thái
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_register); // Thiết lập layout cho activity đăng ký

        // Lắng nghe và điều chỉnh các cửa sổ hệ thống (system bars) như thanh trạng thái và thanh điều hướng
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom); // Đảm bảo nội dung không bị che khuất bởi các thanh hệ thống
            return insets;
        });

        // Lấy đối tượng ImageView và tải logo từ URL bằng Glide
        ImageView imageView = findViewById(R.id.ivLogo);
        Glide.with(this)
                .load(LOGIN_IMAGE_LOGO) // Tải hình ảnh từ URL
                .into(imageView); // Đặt hình ảnh vào ImageView

        // Gán các trường nhập liệu cho số điện thoại, mật khẩu và xác nhận mật khẩu
        etPhone = findViewById(R.id.etPhone);
        etPassword = findViewById(R.id.etPassword);
        etConfirmPassword = findViewById(R.id.etConfirmPassword);

        // Lấy đối tượng TextView cho nút chuyển tới màn hình đăng nhập
        tvGoToLogin = findViewById(R.id.tvGoToLogin);
        // Lấy đối tượng Button cho nút đăng ký
        btnRegister = findViewById(R.id.btnRegister);

        // Thiết lập sự kiện khi người dùng nhấn vào TextView để chuyển sang màn hình đăng nhập
        tvGoToLogin.setOnClickListener(v -> startActivity(new Intent(this, LoginActivity.class))); 
        // Khi nhấn vào, sẽ mở LoginActivity

        // Khởi tạo UserService với các đối tượng repository
        userService = new UserService(new UserRepository(), new UserRoleRepository());
        
        // Thiết lập sự kiện khi người dùng nhấn nút đăng ký
        btnRegister.setOnClickListener(v -> {
            // Lấy thông tin nhập vào từ người dùng
            String phone = etPhone.getText().toString().trim(); // Lấy số điện thoại
            String password = etPassword.getText().toString(); // Lấy mật khẩu
            String confirmPassword = etConfirmPassword.getText().toString(); // Lấy xác nhận mật khẩu

            // Gọi phương thức đăng ký người dùng từ UserService
            userService.registerUser(phone, password, confirmPassword, new UserService.RegisterCallback() {
                // Xử lý khi đăng ký thành công
                @Override
                public void onSuccess() {
                    runOnUiThread(() -> {
                        // Hiển thị thông báo thành công và chuyển sang màn hình đăng nhập
                        Toast.makeText(RegisterActivity.this, "Registered successfully", Toast.LENGTH_SHORT).show();
                        startActivity(new Intent(RegisterActivity.this, LoginActivity.class)); // Mở màn hình đăng nhập
                        finish(); // Đóng activity đăng ký
                    });
                }

                // Xử lý khi có lỗi xảy ra
                @Override
                public void onError(String message) {
                    runOnUiThread(() -> Toast.makeText(RegisterActivity.this, message, Toast.LENGTH_SHORT).show()); // Hiển thị thông báo lỗi
                }
            });
        });
    }
}

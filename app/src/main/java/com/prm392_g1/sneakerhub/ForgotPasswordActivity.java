package com.prm392_g1.sneakerhub;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import java.util.HashMap;
import java.util.Map;
import java.util.Random;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.bumptech.glide.Glide;
import com.prm392_g1.sneakerhub.security.AuthService;
import com.prm392_g1.sneakerhub.service.CallService;

import at.favre.lib.crypto.bcrypt.BCrypt;

public class ForgotPasswordActivity extends AppCompatActivity {
    private static final String LOGIN_IMAGE_LOGO = "https://test-s3-aws-bucket-quannt.s3.ap-southeast-2.amazonaws.com//custom-nike-dunk-high-by-you-shoes.png";
    private TextView tvBackToLogin;
    private Button btnGetOtp;
    private Button btnConfirmReset;
    private EditText etPhone;
    private EditText etOtp;
    private EditText etNewPassword;
    private EditText etConfirmPassword;
    private Map<String, String> otpList = new HashMap<>();
    private String generatedOtp = "";
    private AuthService authService;
    private CallService callService;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_forgot_password);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        authService = new AuthService(this);
        callService = new CallService();

        ImageView imageView = findViewById(R.id.ivLogo);
        Glide.with(this)
                .load(LOGIN_IMAGE_LOGO)
                .into(imageView);

        tvBackToLogin = findViewById(R.id.tvBackToLogin);
        btnGetOtp = findViewById(R.id.btnGetOtp);
        btnConfirmReset = findViewById(R.id.btnConfirmReset);
        etPhone = findViewById(R.id.etPhone);
        etOtp = findViewById(R.id.etOtp);
        etNewPassword = findViewById(R.id.etNewPassword);
        etConfirmPassword = findViewById(R.id.etConfirmPassword);

        tvBackToLogin.setOnClickListener(v -> startActivity(new Intent(this, LoginActivity.class)));
        btnGetOtp.setOnClickListener(v -> {
            String phone = "84" + etPhone.getText().toString().trim().substring(1);
            if (phone.isEmpty()) {
                Toast.makeText(this, "Vui lòng nhập số điện thoại", Toast.LENGTH_SHORT).show();
                return;
            }

            generatedOtp = String.format("%06d", new Random().nextInt(999999));
            otpList.put(etPhone.getText().toString().trim(), generatedOtp);
            callService.makeCall(CallService.generateCallJwt(), phone, generatedOtp);
        });

        btnConfirmReset.setOnClickListener(v -> {
            String phone = etPhone.getText().toString().trim();
            String enteredOtp = etOtp.getText().toString().trim();
            String newPassword = etNewPassword.getText().toString();
            String confirmPassword = etConfirmPassword.getText().toString();

            String expectedOtp = otpList.get(phone);
            if (expectedOtp == null || !expectedOtp.equals(enteredOtp)) {
                Toast.makeText(this, "OTP không đúng", Toast.LENGTH_SHORT).show();
                return;
            }

            if (!newPassword.equals(confirmPassword)) {
                Toast.makeText(this, "Mật khẩu xác nhận không khớp", Toast.LENGTH_SHORT).show();
                return;
            }

            String hashedPassword = BCrypt.withDefaults().hashToString(12, newPassword.toCharArray());

            authService.updatePasswordByPhone(phone, hashedPassword, success -> {
                if (success) {
                    otpList.remove(phone);
                    Toast.makeText(this, "Reset Password Successfully", Toast.LENGTH_SHORT).show();
                    startActivity(new Intent(this, LoginActivity.class));
                    finish();
                } else {
                    Toast.makeText(this, "Phone not found", Toast.LENGTH_SHORT).show();
                }
            });
        });


    }
}
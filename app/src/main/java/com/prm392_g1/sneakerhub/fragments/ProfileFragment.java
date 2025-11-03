package com.prm392_g1.sneakerhub.fragments;

import android.app.AlertDialog;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.prm392_g1.sneakerhub.R;
import com.prm392_g1.sneakerhub.LoginActivity;
import com.prm392_g1.sneakerhub.EditProfileActivity;
import com.prm392_g1.sneakerhub.entities.User;
import com.prm392_g1.sneakerhub.repositories.UserRepository;
import com.prm392_g1.sneakerhub.security.AuthService;

import static android.app.Activity.RESULT_OK;
import static android.content.Context.MODE_PRIVATE;

public class ProfileFragment extends Fragment {

    private ImageView profileImage;
    private TextView textAdminName, textAdminEmail, textAdminRole;
    private Button btnEditProfile, btnChangePassword, btnLogout, btnLogin;
    private View profileContent, loginContent;

    private UserRepository userRepository;
    private AuthService authService;
    private SharedPreferences sharedPreferences;
    private User currentUser;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_profile, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        initializeViews(view);
        setupServices();
        setupClickListeners();
        checkLoginStatus();
    }

    private void initializeViews(View view) {
        profileImage = view.findViewById(R.id.profile_image);
        textAdminName = view.findViewById(R.id.text_admin_name);
        textAdminEmail = view.findViewById(R.id.text_admin_email);
        textAdminRole = view.findViewById(R.id.text_admin_role);
        btnEditProfile = view.findViewById(R.id.btn_edit_profile);
        btnChangePassword = view.findViewById(R.id.btn_change_password);
        btnLogout = view.findViewById(R.id.btn_logout);
        btnLogin = view.findViewById(R.id.btn_login);
        profileContent = view.findViewById(R.id.profile_content);
        loginContent = view.findViewById(R.id.login_content);
    }

    private void setupServices() {
        authService = new AuthService(requireContext());
        userRepository = new UserRepository();
        sharedPreferences = requireContext().getSharedPreferences("SneakerHubPrefs", MODE_PRIVATE);
    }

    private void setupClickListeners() {
        btnEditProfile.setOnClickListener(v -> showEditProfileDialog());
        btnChangePassword.setOnClickListener(v -> showChangePasswordDialog());
        btnLogout.setOnClickListener(v -> showLogoutConfirmation());
        btnLogin.setOnClickListener(v -> navigateToLogin());
    }

    private void checkLoginStatus() {
        if (authService.isLoggedIn()) {
            loadProfileData();
            showProfileContent();
        } else {
            showLoginContent();
        }
    }

    private void showProfileContent() {
        if (profileContent != null) profileContent.setVisibility(View.VISIBLE);
        if (loginContent != null) loginContent.setVisibility(View.GONE);
    }

    private void showLoginContent() {
        if (profileContent != null) profileContent.setVisibility(View.GONE);
        if (loginContent != null) loginContent.setVisibility(View.VISIBLE);

        textAdminName.setText("Guest User");
        textAdminEmail.setText("Please login to continue");
        textAdminRole.setText("Not logged in");
    }

    private void navigateToLogin() {
        Intent intent = new Intent(getContext(), LoginActivity.class);
        startActivity(intent);
    }

    private void loadProfileData() {
        String phone = authService.getPhoneFromToken();
        if (phone != null && authService.isLoggedIn()) {
            userRepository.getChildByKey("phone_number", phone, User.class, new UserRepository.DataCallback<User>() {
                @Override
                public void onSuccess(User user) {
                    if (user != null) {
                        currentUser = user;
                        textAdminName.setText(user.name != null ? user.name : "User");
                        textAdminEmail.setText(user.email != null ? user.email : "No email");

                        String role = authService.getRoleFromToken();
                        if (role != null) {
                            textAdminRole.setText(role);
                        } else {
                            textAdminRole.setText("Customer");
                        }
                    } else {
                        setDefaultUserInfo();
                    }
                }

                @Override
                public void onError(String error) {
                    setDefaultUserInfo();
                }
            });
        } else {
            showLoginContent();
        }
    }

    private void setDefaultUserInfo() {
        textAdminName.setText("User");
        textAdminEmail.setText("No email");
        textAdminRole.setText("Customer");
    }

    private void showEditProfileDialog() {
        Intent intent = new Intent(getContext(), EditProfileActivity.class);
        startActivityForResult(intent, 1001);
    }

    private void showChangePasswordDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(getContext());
        builder.setTitle("Change Password")
               .setMessage("Contact administrator to change your password.")
               .setPositiveButton("OK", null)
               .show();
    }

    private void showLogoutConfirmation() {
        AlertDialog.Builder builder = new AlertDialog.Builder(getContext());
        builder.setTitle("Logout")
               .setMessage("Are you sure you want to logout?")
               .setPositiveButton("Logout", (dialog, which) -> {
                   performLogout();
               })
               .setNegativeButton("Cancel", null)
               .show();
    }

    private void performLogout() {
        authService.logout();

        SharedPreferences.Editor editor = sharedPreferences.edit();
        editor.clear();
        editor.apply();

        Toast.makeText(getContext(), "Logged out successfully", Toast.LENGTH_SHORT).show();

        Intent intent = new Intent(getContext(), LoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);

        if (getActivity() != null) {
            getActivity().finish();
        }
    }

    @Override
    public void onResume() {
        super.onResume();
        checkLoginStatus();
    }

    @Override
    public void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == 1001 && resultCode == RESULT_OK) {
            loadProfileData();
        }
    }
}

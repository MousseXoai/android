package com.prm392_g1.sneakerhub;

import android.content.Intent;
import android.os.Bundle;
import android.view.MenuItem;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.fragment.app.Fragment;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.prm392_g1.sneakerhub.fragments.CartFragment;
import com.prm392_g1.sneakerhub.fragments.OrderHistoryFragment;
import com.prm392_g1.sneakerhub.fragments.ProductListFragment;
import com.prm392_g1.sneakerhub.fragments.ProfileFragment;
import com.prm392_g1.sneakerhub.security.AuthService;

public class MainActivity extends AppCompatActivity implements BottomNavigationView.OnItemSelectedListener {

    private BottomNavigationView bottomNavigationView;
    private AuthService authService;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main_user);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.user_container), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, 0);
            return insets;
        });

        initializeViews();

        checkUserRoleAndRedirect();

        setupBottomNavigation();

        if (savedInstanceState == null) {
            loadFragment(new ProductListFragment());
        }
    }

    private void initializeViews() {
        bottomNavigationView = findViewById(R.id.bottom_navigation);
        authService = new AuthService(this);
    }

    private void checkUserRoleAndRedirect() {
        if (authService.isLoggedIn()) {
            String phone = authService.getPhoneFromToken();
            if (phone != null) {
                if (isUserAdmin()) {
                    Intent intent = new Intent(this, AdminActivity.class);
                    startActivity(intent);
                    finish();
                    return;
                }
            }
        }
    }

    private boolean isUserAdmin() {
        return authService.isUserAdmin();
    }

    private void setupBottomNavigation() {
        bottomNavigationView.setOnItemSelectedListener(this);
    }

    @Override
    public boolean onNavigationItemSelected(@NonNull MenuItem item) {
        Fragment selectedFragment = null;

        int itemId = item.getItemId();

        if (itemId == R.id.nav_products) {
            selectedFragment = new ProductListFragment();
        } else if (itemId == R.id.nav_cart) {
            if (authService.isLoggedIn()) {
                selectedFragment = new CartFragment();
            } else {
                bottomNavigationView.setSelectedItemId(R.id.nav_profile);
                selectedFragment = new ProfileFragment();
            }
        } else if (itemId == R.id.nav_order_history) {
            if (authService.isLoggedIn()) {
                selectedFragment = new OrderHistoryFragment();
            } else {
                bottomNavigationView.setSelectedItemId(R.id.nav_profile);
                selectedFragment = new ProfileFragment();
            }
        } else if (itemId == R.id.nav_profile) {
            selectedFragment = new ProfileFragment();
        }

        return loadFragment(selectedFragment);
    }

    private boolean loadFragment(Fragment fragment) {
        if (fragment != null) {
            getSupportFragmentManager()
                    .beginTransaction()
                    .replace(R.id.fragment_container, fragment)
                    .commit();
            return true;
        }
        return false;
    }

    @Override
    protected void onResume() {
        super.onResume();
        updateNavigationVisibility();
    }

    private void updateNavigationVisibility() {
        bottomNavigationView.getMenu().findItem(R.id.nav_products).setVisible(true);
        bottomNavigationView.getMenu().findItem(R.id.nav_cart).setVisible(true);
        bottomNavigationView.getMenu().findItem(R.id.nav_order_history).setVisible(true);
        bottomNavigationView.getMenu().findItem(R.id.nav_profile).setVisible(true);
    }
}
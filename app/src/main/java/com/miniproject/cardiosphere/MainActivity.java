package com.miniproject.cardiosphere;

import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentTransaction;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.miniproject.cardiosphere.fragments.EatingHabitsFragment;
import com.miniproject.cardiosphere.fragments.HomeFragment;
import com.miniproject.cardiosphere.fragments.LoginFragment;
import com.miniproject.cardiosphere.fragments.ProfileFragment;
import com.miniproject.cardiosphere.fragments.QuestionnaireFragment;
import com.miniproject.cardiosphere.fragments.SignupFragment;
import com.miniproject.cardiosphere.utils.SessionManager;

public class MainActivity extends AppCompatActivity {
    private BottomNavigationView bottomNav;
    private SessionManager sessionManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        sessionManager = new SessionManager(this);
        bottomNav = findViewById(R.id.bottom_navigation);
        bottomNav.setVisibility(android.view.View.GONE);

        if (sessionManager.isLoggedIn()) {
            bottomNav.setVisibility(android.view.View.VISIBLE);
            loadFragment(new HomeFragment());
        } else {
            loadFragment(new LoginFragment());
        }

        bottomNav.setOnItemSelectedListener(item -> {
            Fragment selectedFragment = null;
            int itemId = item.getItemId();
            
            if (itemId == R.id.nav_home) {
                selectedFragment = new HomeFragment();
            } else if (itemId == R.id.nav_food) {
                selectedFragment = new EatingHabitsFragment();
            } else if (itemId == R.id.nav_profile) {
                selectedFragment = new ProfileFragment();
            }

            if (selectedFragment != null) {
                loadFragmentWithBackStack(selectedFragment);
            }
            return true;
        });
    }

    /**
     * Replace fragment without adding to back stack
     */
    public void loadFragment(Fragment fragment) {
        FragmentManager fm = getSupportFragmentManager();
        FragmentTransaction ft = fm.beginTransaction();
        ft.replace(R.id.fragment_container, fragment);
        ft.commit();
    }

    /**
     * Replace fragment and add to back stack (so back button navigates)
     */
    public void loadFragmentWithBackStack(Fragment fragment) {
        FragmentTransaction transaction = getSupportFragmentManager().beginTransaction();
        transaction.replace(R.id.fragment_container, fragment);
        transaction.addToBackStack(null);
        transaction.commit();
    }

    /**
     * Call this after successful login (or hook into your SessionManager)
     */
    public void onLoginSuccess() {
        bottomNav.setVisibility(android.view.View.VISIBLE);
        bottomNav.setSelectedItemId(R.id.nav_home);
        loadFragment(new HomeFragment());
    }

    /**
     * Convenience helpers used by fragments
     */
    public void showRegistration() {
        loadFragmentWithBackStack(new SignupFragment());
    }

    public void showLogin() {
        bottomNav.setVisibility(android.view.View.GONE);
        loadFragment(new LoginFragment());
    }

    public void showQuestionnaire() {
        loadFragmentWithBackStack(new QuestionnaireFragment());
    }
}

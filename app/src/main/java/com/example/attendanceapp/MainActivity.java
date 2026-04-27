package com.example.attendanceapp;

import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;

import com.google.android.material.bottomnavigation.BottomNavigationView;

public class MainActivity extends AppCompatActivity {

    BottomNavigationView bottomNav;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        bottomNav = findViewById(R.id.bottomnav);

        // Load HomeFragment only on first creation
        if (savedInstanceState == null) {
            loadFragment(new HomeFragment(), "HomeFragment");
            bottomNav.setSelectedItemId(R.id.home_nav);
        }

        bottomNav.setOnNavigationItemSelectedListener(item -> {
            Fragment selectedFragment = null;
            String tag = "";

            int id = item.getItemId();
            if (id == R.id.home_nav) {
                selectedFragment = new HomeFragment();
                tag = "HomeFragment";
            } else if (id == R.id.profile_nav) {
                selectedFragment = new ProfileFragment();
                tag = "ProfileFragment";
            }

            if (selectedFragment != null) {
                loadFragment(selectedFragment, tag);
                return true;
            }

            return false;
        });
    }

    private void loadFragment(Fragment fragment, String tag) {
        getSupportFragmentManager()
                .beginTransaction()
                .replace(R.id.frame_full, fragment, tag)
                .commit();
    }
}

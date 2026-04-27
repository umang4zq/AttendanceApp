package com.example.attendanceapp;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.ImageView;

import com.facebook.shimmer.ShimmerFrameLayout;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

public class SplashActivity extends Activity {

    private FirebaseAuth mAuth;
    private ShimmerFrameLayout shimmerLayout;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash);

        ImageView logo = findViewById(R.id.logoImage);
        Animation fadeIn = AnimationUtils.loadAnimation(this, R.anim.fade_in);
        logo.startAnimation(fadeIn);

        mAuth = FirebaseAuth.getInstance();
        shimmerLayout = findViewById(R.id.shimmerLayout);

        new Handler().postDelayed(() -> {
            FirebaseUser currentUser = mAuth.getCurrentUser();
            shimmerLayout.stopShimmer();
            if (currentUser != null) {
                // ✅ User is already logged in — go to MainActivity
                startActivity(new Intent(SplashActivity.this, MainActivity.class));
            } else {
                // ❌ No user logged in — go to Login/Register screen
                startActivity(new Intent(SplashActivity.this, RegisterActivity.class));
            }
            finish();
        }, 2500);

    }
}

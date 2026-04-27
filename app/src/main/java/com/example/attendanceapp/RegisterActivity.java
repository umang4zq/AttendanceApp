package com.example.attendanceapp;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.HashMap;
import java.util.Map;

public class RegisterActivity extends AppCompatActivity {

    private EditText etUsername, etEmail, etPassword;
    private Button btnRegister;
    private TextView btnGoToLogin;
    private FirebaseAuth mAuth;
    private FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        etUsername = findViewById(R.id.etUsername);
        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);
        btnRegister = findViewById(R.id.btnRegister);
        btnGoToLogin = findViewById(R.id.btnGoToLogin);

        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        btnGoToLogin.setOnClickListener(v -> {
            startActivity(new Intent(this, LoginActivity.class));
            finish();
        });

        btnRegister.setOnClickListener(v -> {
            String username = etUsername.getText().toString().trim();
            String email = etEmail.getText().toString().trim();
            String password = etPassword.getText().toString().trim();

            if (TextUtils.isEmpty(username) || TextUtils.isEmpty(email) || password.length() < 6) {
                Toast.makeText(this, "All fields required (password ≥ 6 chars)", Toast.LENGTH_SHORT).show();
                return;
            }

            btnRegister.setEnabled(false);

            // Check if username is taken
            db.collection("usernames")
                    .document(username)
                    .get()
                    .addOnSuccessListener(doc -> {
                        if (doc.exists()) {
                            Toast.makeText(this, "Username already taken", Toast.LENGTH_SHORT).show();
                            btnRegister.setEnabled(true);
                        } else {
                            // Create Firebase Auth user
                            mAuth.createUserWithEmailAndPassword(email, password)
                                    .addOnSuccessListener(authRes -> {
                                        String uid = authRes.getUser().getUid();

                                        // Store username mapping separately to check uniqueness
                                        db.collection("usernames")
                                                .document(username)
                                                .set(new HashMap<>());

                                        // Save full user data under users/{uid}
                                        Map<String, Object> userData = new HashMap<>();
                                        userData.put("uid", uid);
                                        userData.put("email", email);
                                        userData.put("username", username);

                                        db.collection("users")
                                                .document(uid)
                                                .set(userData)
                                                .addOnSuccessListener(unused -> {
                                                    Toast.makeText(this, "Registered successfully", Toast.LENGTH_SHORT).show();
                                                    startActivity(new Intent(this, LoginActivity.class));
                                                    finish();
                                                })
                                                .addOnFailureListener(e -> {
                                                    Toast.makeText(this, "Failed to save user: " + e.getMessage(), Toast.LENGTH_LONG).show();
                                                    btnRegister.setEnabled(true);
                                                });
                                    })
                                    .addOnFailureListener(e -> {
                                        Toast.makeText(this, "Registration failed: " + e.getMessage(), Toast.LENGTH_LONG).show();
                                        btnRegister.setEnabled(true);
                                    });
                        }
                    })
                    .addOnFailureListener(e -> {
                        Toast.makeText(this, "Error checking username: " + e.getMessage(), Toast.LENGTH_LONG).show();
                        btnRegister.setEnabled(true);
                    });
        });
    }
}

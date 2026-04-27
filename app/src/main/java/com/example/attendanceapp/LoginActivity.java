package com.example.attendanceapp;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

public class LoginActivity extends AppCompatActivity {

    private EditText etUsername, etPassword;
    private Button btnLogin;
    private FirebaseAuth mAuth;
    private FirebaseFirestore db;
    private TextView btnGoToRegister;

    @SuppressLint("WrongViewCast")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        etUsername     = findViewById(R.id.editUsername);
        etPassword     = findViewById(R.id.editPassword);
        btnLogin       = findViewById(R.id.btnLogin);
        btnGoToRegister= findViewById(R.id.btnGoToRegister);

        mAuth = FirebaseAuth.getInstance();
        db    = FirebaseFirestore.getInstance();

        btnGoToRegister.setOnClickListener(v -> {
            startActivity(new Intent(this, RegisterActivity.class));
            finish();
        });

        btnLogin.setOnClickListener(v -> {
            String username = etUsername.getText().toString().trim();
            String password = etPassword.getText().toString().trim();

            if (TextUtils.isEmpty(username) || TextUtils.isEmpty(password)) {
                Toast.makeText(this, "Enter username and password", Toast.LENGTH_SHORT).show();
                return;
            }

            btnLogin.setEnabled(false);

            // Fetch the user doc by username as ID
            db.collection("users")
                    .whereEqualTo("username", username)
                    .get()
                    .addOnSuccessListener(querySnapshot -> {
                        if (querySnapshot.isEmpty()) {
                            Toast.makeText(this, "Username not found", Toast.LENGTH_SHORT).show();
                            btnLogin.setEnabled(true);
                            return;
                        }

                        DocumentSnapshot doc = querySnapshot.getDocuments().get(0); // First matched user
                        String email = doc.getString("email");

                        if (email == null || email.isEmpty()) {
                            Toast.makeText(this, "No email linked to this user", Toast.LENGTH_SHORT).show();
                            btnLogin.setEnabled(true);
                            return;
                        }

                        mAuth.signInWithEmailAndPassword(email, password)
                                .addOnSuccessListener(authRes -> {
                                    Toast.makeText(this, "Login successful", Toast.LENGTH_SHORT).show();
                                    startActivity(new Intent(this, MainActivity.class));
                                    finish();
                                })
                                .addOnFailureListener(e -> {
                                    Toast.makeText(this, "Login failed: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                                    btnLogin.setEnabled(true);
                                });
                    })
                    .addOnFailureListener(e -> {
                        Toast.makeText(this, "Error fetching user: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                        btnLogin.setEnabled(true);
                    });
        });
    }
}

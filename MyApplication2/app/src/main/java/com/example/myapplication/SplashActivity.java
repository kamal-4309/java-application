package com.example.myapplication;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;

public class SplashActivity extends AppCompatActivity {

    private FirebaseAuth mAuth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Set the content view to the splash screen layout
        setContentView(R.layout.activity_splash);

        mAuth = FirebaseAuth.getInstance();

        // Force user to login again when app is restarted
        mAuth.signOut();

        new Handler().postDelayed(() -> {
            // Redirect to LoginActivity
            startActivity(new Intent(SplashActivity.this, LoginActivity.class));
            finish(); // Close the SplashActivity
        }, 2000); // 2 seconds delay
    }
}

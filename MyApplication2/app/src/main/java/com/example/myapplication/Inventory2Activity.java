package com.example.myapplication;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import androidx.appcompat.app.AppCompatActivity;

public class Inventory2Activity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_inventory2);

        // Initialize buttons for each option
        Button studentButton = findViewById(R.id.studentButton);
        Button parentsButton = findViewById(R.id.parentsButton);
        Button teacherButton = findViewById(R.id.teacherButton);

        // Set click listeners to navigate to respective pages
        studentButton.setOnClickListener(v -> {
            // Navigate to Student Activity
            Intent intent = new Intent(Inventory2Activity.this, Student2Activity.class);
            startActivity(intent);
        });

        parentsButton.setOnClickListener(v -> {
            // Navigate to Parents Activity
            Intent intent = new Intent(Inventory2Activity.this, Parents2Activity.class);
            startActivity(intent);
        });

        teacherButton.setOnClickListener(v -> {
            // Navigate to Teacher Activity
            Intent intent = new Intent(Inventory2Activity.this, Teacher2Activity.class);
            startActivity(intent);
        });
    }
}

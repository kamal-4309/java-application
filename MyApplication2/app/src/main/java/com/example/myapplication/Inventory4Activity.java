package com.example.myapplication;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import androidx.appcompat.app.AppCompatActivity;

public class Inventory4Activity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_inventory4); // Pointing to the layout file for Inventory4Activity

        // Initialize buttons
        Button studentButton = findViewById(R.id.studentButton);
        Button parentsButton = findViewById(R.id.parentsButton);
        Button teacherButton = findViewById(R.id.teacherButton);

        // Set up click listeners for each button
        studentButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Navigate to Student4Activity
                Intent intent = new Intent(Inventory4Activity.this, Student4Activity.class);
                startActivity(intent);
            }
        });

        parentsButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Navigate to Parents4Activity
                Intent intent = new Intent(Inventory4Activity.this, Parents4Activity.class);
                startActivity(intent);
            }
        });

        teacherButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Navigate to Teacher4Activity
                Intent intent = new Intent(Inventory4Activity.this, Teacher4Activity.class);
                startActivity(intent);
            }
        });
    }
}

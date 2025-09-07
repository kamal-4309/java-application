package com.example.myapplication;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import androidx.appcompat.app.AppCompatActivity;

public class Inventory1Activity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_inventory1); // Layout file for Inventory1Activity

        Button studentButton = findViewById(R.id.studentButton);
        Button parentsButton = findViewById(R.id.parentsButton);
        Button teacherButton = findViewById(R.id.teacherButton);

        studentButton.setOnClickListener(v -> navigateToActivity("Student1Activity"));
        parentsButton.setOnClickListener(v -> navigateToActivity("Parents1Activity"));
        teacherButton.setOnClickListener(v -> navigateToActivity("Teacher1Activity"));
    }

    private void navigateToActivity(String activityName) {
        try {
            Class<?> activityClass = Class.forName("com.example.myapplication." + activityName);
            Intent intent = new Intent(Inventory1Activity.this, activityClass);
            intent.putExtra("inventory_number", 1); // Pass inventory number
            startActivity(intent);
        } catch (ClassNotFoundException e) {
            e.printStackTrace();
        }
    }
}

package com.example.myapplication;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import androidx.appcompat.app.AppCompatActivity;

public class Inventory3Activity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_inventory3);

        Button studentButton = findViewById(R.id.studentButton);
        Button parentsButton = findViewById(R.id.parentsButton);
        Button teacherButton = findViewById(R.id.teacherButton);

        studentButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Navigate to Student3Activity
                Intent intent = new Intent(Inventory3Activity.this, Student3Activity.class);
                startActivity(intent);
            }
        });

        parentsButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Navigate to Parents3Activity
                Intent intent = new Intent(Inventory3Activity.this, Parents3Activity.class);
                startActivity(intent);
            }
        });

        teacherButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Navigate to Teacher3Activity
                Intent intent = new Intent(Inventory3Activity.this, Teacher3Activity.class);
                startActivity(intent);
            }
        });
    }
}

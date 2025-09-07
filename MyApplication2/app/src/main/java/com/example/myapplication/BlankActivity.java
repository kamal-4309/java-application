package com.example.myapplication;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;

import androidx.appcompat.app.AppCompatActivity;

public class BlankActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_blank);

        Button inventory1Button = findViewById(R.id.inventory1Button);
        Button inventory2Button = findViewById(R.id.inventory2Button);
        Button inventory3Button = findViewById(R.id.inventory3Button);
        Button inventory4Button = findViewById(R.id.inventory4Button);

        inventory1Button.setOnClickListener(v -> {
            Intent intent = new Intent(BlankActivity.this, Inventory1Activity.class);
            startActivity(intent);
        });

        inventory2Button.setOnClickListener(v -> {
            Intent intent = new Intent(BlankActivity.this, Inventory2Activity.class);
            startActivity(intent);
        });

        inventory3Button.setOnClickListener(v -> {
            Intent intent = new Intent(BlankActivity.this, Inventory3Activity.class);
            startActivity(intent);
        });

        inventory4Button.setOnClickListener(v -> {
            Intent intent = new Intent(BlankActivity.this, Inventory4Activity.class);
            startActivity(intent);
        });
    }
}

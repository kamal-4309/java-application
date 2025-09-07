package com.example.myapplication;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Switch;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import java.util.HashMap;
import java.util.Map;

public class MainActivity extends AppCompatActivity {

    private EditText schoolNameEditText, nameEditText, ageEditText, genderEditText, birthOrderEditText;
    private Switch medicationSwitch;
    private Button submitButton, logoutButton;

    private DatabaseReference databaseReference;
    private FirebaseAuth firebaseAuth;
    private FirebaseUser currentUser;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Initialize Firebase
        firebaseAuth = FirebaseAuth.getInstance();
        currentUser = firebaseAuth.getCurrentUser();
        databaseReference = FirebaseDatabase.getInstance().getReference("students");

        // Check if user is logged in
        if (currentUser == null) {
            Intent loginIntent = new Intent(MainActivity.this, LoginActivity.class);
            startActivity(loginIntent);
            finish();
            return;
        }

        // Initialize views
        schoolNameEditText = findViewById(R.id.schoolNameEditText);
        nameEditText = findViewById(R.id.nameEditText);
        ageEditText = findViewById(R.id.ageEditText);
        genderEditText = findViewById(R.id.genderEditText);
        birthOrderEditText = findViewById(R.id.birthOrderEditText);
        medicationSwitch = findViewById(R.id.medicationSwitch);
        submitButton = findViewById(R.id.submitButton);
        logoutButton = findViewById(R.id.logoutButton);

        // Submit button click
        submitButton.setOnClickListener(v -> {
            String schoolName = schoolNameEditText.getText().toString().trim();
            String name = nameEditText.getText().toString().trim();
            String age = ageEditText.getText().toString().trim();
            String gender = genderEditText.getText().toString().trim();
            String birthOrder = birthOrderEditText.getText().toString().trim();
            boolean isOnMedication = medicationSwitch.isChecked();

            if (TextUtils.isEmpty(name) || TextUtils.isEmpty(age) || TextUtils.isEmpty(gender)) {
                Toast.makeText(MainActivity.this, "Please fill all fields", Toast.LENGTH_SHORT).show();
                return;
            }

            // Store student details under "students/{userId}"
            String userId = currentUser.getUid();
            Map<String, Object> studentData = new HashMap<>();
            studentData.put("schoolName", schoolName);
            studentData.put("name", name);
            studentData.put("age", age);
            studentData.put("gender", gender);
            studentData.put("birthOrder", birthOrder);
            studentData.put("medication", isOnMedication);

            databaseReference.child(userId).setValue(studentData)
                    .addOnSuccessListener(aVoid -> {
                        Toast.makeText(MainActivity.this, "Data saved successfully!", Toast.LENGTH_SHORT).show();
                        // Navigate to BlankActivity
                        Intent intent = new Intent(MainActivity.this, BlankActivity.class);
                        startActivity(intent);
                    })
                    .addOnFailureListener(e ->
                            Toast.makeText(MainActivity.this, "Failed to save data: " + e.getMessage(), Toast.LENGTH_SHORT).show()
                    );
        });

        // Logout button click
        logoutButton.setOnClickListener(v -> {
            firebaseAuth.signOut();
            Intent intent = new Intent(MainActivity.this, LoginActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();
        });
    }
}

package com.example.myapplication;

import android.os.Bundle;
import android.widget.Button;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import java.util.HashMap;
import java.util.Map;

public class Teacher2Activity extends AppCompatActivity {

    private RadioGroup[] radioGroups = new RadioGroup[30];
    private Button submitButton;
    private TextView totalScoreTextView;
    private DatabaseReference databaseReference;
    private FirebaseAuth auth;
    private FirebaseUser currentUser;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_teacher2);

        // Initialize Firebase
        auth = FirebaseAuth.getInstance();
        currentUser = auth.getCurrentUser();
        databaseReference = FirebaseDatabase.getInstance().getReference("students");

        // Check if user is authenticated
        if (currentUser == null) {
            Toast.makeText(this, "User not authenticated!", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        // Initialize UI elements
        for (int i = 0; i < 30; i++) {
            String radioGroupId = "radioGroup" + (i + 1);
            int resID = getResources().getIdentifier(radioGroupId, "id", getPackageName());
            radioGroups[i] = findViewById(resID);
        }

        submitButton = findViewById(R.id.submitButton);
        totalScoreTextView = findViewById(R.id.totalScore);
        submitButton.setEnabled(false);

        // Enable submit button only when all questions are answered
        for (RadioGroup radioGroup : radioGroups) {
            radioGroup.setOnCheckedChangeListener((group, checkedId) -> checkAllQuestionsAnswered());
        }

        // Handle submit button click
        submitButton.setOnClickListener(v -> {
            if (!areAllQuestionsAnswered()) {
                Toast.makeText(this, "Please answer all questions before submitting.", Toast.LENGTH_LONG).show();
                return;
            }

            int totalScore = 0;
            Map<String, Integer> answers = new HashMap<>();

            // Collect answers and calculate total score
            for (int i = 0; i < radioGroups.length; i++) {
                int value = getSelectedValue(radioGroups[i]);
                answers.put("Question_" + (i + 1), value);
                totalScore += value;
            }

            // Get challenge level message
            String challengeLevel = getChallengeLevel(totalScore);
            totalScoreTextView.setText(challengeLevel);

            // Store results in Firebase
            storeResultsInFirebase(totalScore, challengeLevel, answers);
        });
    }

    // Method to get selected value from each RadioGroup
    private int getSelectedValue(RadioGroup radioGroup) {
        int selectedId = radioGroup.getCheckedRadioButtonId();
        if (selectedId == -1) return 0; // Default value if no option selected

        RadioButton selectedRadioButton = findViewById(selectedId);
        String selectedText = selectedRadioButton.getText().toString();

        switch (selectedText) {
            case "NEVER(ஒருபோதும் இல்லை)":
                return 0;
            case "SOMETIMES(சில நேரங்களில்)":
                return 1;
            case "OFTEN(அடிக்கடி)":
                return 2;
            case "ALWAYS(எப்போதும்)":
                return 3;
            default:
                return 0;
        }
    }

    // Method to determine challenge level
    private String getChallengeLevel(int totalScore) {
        if (totalScore <= 40) return "Low level of ADHD";
        else if (totalScore <= 80) return "Moderate ADHD symptoms";
        else return "Severe ADHD symptoms";
    }

    // Enable or disable submit button based on whether all questions are answered
    private void checkAllQuestionsAnswered() {
        for (RadioGroup radioGroup : radioGroups) {
            if (radioGroup.getCheckedRadioButtonId() == -1) {
                submitButton.setEnabled(false);
                return;
            }
        }
        submitButton.setEnabled(true);
    }

    // Check if all radio groups are answered
    private boolean areAllQuestionsAnswered() {
        for (RadioGroup radioGroup : radioGroups) {
            if (radioGroup.getCheckedRadioButtonId() == -1) return false;
        }
        return true;
    }

    // Store the results in Firebase under students/{userId}/Teacher2Results
    private void storeResultsInFirebase(int totalScore, String challengeLevel, Map<String, Integer> answers) {
        if (currentUser != null) {
            String userId = currentUser.getUid();

            Map<String, Object> resultData = new HashMap<>();
            resultData.put("totalScore", totalScore);
            resultData.put("challengeLevel", challengeLevel);
            resultData.put("answers", answers);

            // Store inside students/{userId}/Teacher2Results
            databaseReference.child(userId).child("Teacher2Results").setValue(resultData)
                    .addOnSuccessListener(aVoid -> Toast.makeText(this, "Results saved successfully!", Toast.LENGTH_SHORT).show())
                    .addOnFailureListener(e -> Toast.makeText(this, "Failed to save results: " + e.getMessage(), Toast.LENGTH_SHORT).show());
        }
    }
}

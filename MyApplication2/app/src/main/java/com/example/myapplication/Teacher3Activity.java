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

public class Teacher3Activity extends AppCompatActivity {

    private RadioGroup[] radioGroups = new RadioGroup[36]; // Array to hold 36 radio groups
    private Button submitButton;
    private TextView resultTextView;
    private DatabaseReference databaseReference;
    private FirebaseAuth auth;
    private FirebaseUser currentUser;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_teacher3);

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

        // Initialize radio groups dynamically from the XML layout
        for (int i = 0; i < 36; i++) {
            String radioGroupId = "radioGroup" + (i + 1);
            int resID = getResources().getIdentifier(radioGroupId, "id", getPackageName());
            radioGroups[i] = findViewById(resID);
        }

        submitButton = findViewById(R.id.submitButton);
        resultTextView = findViewById(R.id.resultTextView);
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

            // Loop through each radio group and calculate total score
            for (int i = 0; i < radioGroups.length; i++) {
                int value = getSelectedValue(radioGroups[i], i);
                answers.put("Question_" + (i + 1), value);
                totalScore += value;
            }

            // Get result message
            String resultMessage = getResultMessage(totalScore);
            resultTextView.setText(resultMessage);

            // Store results in Firebase
            storeResultsInFirebase(totalScore, resultMessage, answers);
        });
    }

    // Method to map selected value from each question
    private int getSelectedValue(RadioGroup radioGroup, int questionIndex) {
        int selectedId = radioGroup.getCheckedRadioButtonId();
        if (selectedId == -1) return 0; // No option selected

        RadioButton selectedRadioButton = findViewById(selectedId);
        String selectedText = selectedRadioButton.getText().toString().trim();

        int[] optionValues = (questionIndex % 2 == 0) ? new int[]{0, 1, 2, 3} : new int[]{3, 2, 1, 0};

        switch (selectedText) {
            case "NEVER(ஒருபோதும் இல்லை)": return optionValues[0];
            case "SOMETIMES(சில நேரங்களில்)": return optionValues[1];
            case "OFTEN(அடிக்கடி)": return optionValues[2];
            case "ALWAYS(எப்போதும்)": return optionValues[3];
            default: return 0;
        }
    }

    // Method to determine result message
    private String getResultMessage(int totalScore) {
        if (totalScore >= 0 && totalScore <= 50) return "Doesn't meet the criteria of CD";
        else return "Meets the criteria of CD";
    }

    // Method to check if all questions are answered and enable submit button
    private void checkAllQuestionsAnswered() {
        for (RadioGroup radioGroup : radioGroups) {
            if (radioGroup.getCheckedRadioButtonId() == -1) {
                submitButton.setEnabled(false);
                return;
            }
        }
        submitButton.setEnabled(true);
    }

    // Final validation before submission
    private boolean areAllQuestionsAnswered() {
        for (RadioGroup radioGroup : radioGroups) {
            if (radioGroup.getCheckedRadioButtonId() == -1) return false;
        }
        return true;
    }

    // Store data to Firebase under students/{userId}/Teacher3Results
    private void storeResultsInFirebase(int totalScore, String resultMessage, Map<String, Integer> answers) {
        if (currentUser != null) {
            String userId = currentUser.getUid();

            Map<String, Object> resultData = new HashMap<>();
            resultData.put("totalScore", totalScore);
            resultData.put("challengeLevel", resultMessage);
            resultData.put("answers", answers);

            // Store inside "students/{userId}/Teacher3Results"
            databaseReference.child(userId).child("Teacher3Results").setValue(resultData)
                    .addOnSuccessListener(aVoid -> Toast.makeText(this, "Results saved successfully!", Toast.LENGTH_SHORT).show())
                    .addOnFailureListener(e -> Toast.makeText(this, "Failed to save results: " + e.getMessage(), Toast.LENGTH_SHORT).show());
        }
    }
}

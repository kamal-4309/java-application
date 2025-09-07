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

public class Parents1Activity extends AppCompatActivity {

    private RadioGroup[] radioGroups = new RadioGroup[30];
    private Button submitButton;
    private TextView totalScoreTextView;
    private DatabaseReference databaseReference;
    private FirebaseAuth auth;
    private FirebaseUser currentUser;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_parents1);

        // Initialize Firebase Authentication and Database
        auth = FirebaseAuth.getInstance();
        currentUser = auth.getCurrentUser();
        databaseReference = FirebaseDatabase.getInstance().getReference("students"); // Store under "students/{userId}"

        // Ensure user is logged in before proceeding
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

        submitButton.setOnClickListener(v -> {
            if (!areAllQuestionsAnswered()) {
                Toast.makeText(this, "Please answer all questions before submitting.", Toast.LENGTH_LONG).show();
                return;
            }

            int totalScore = 0;
            Map<String, Integer> answers = new HashMap<>();

            for (int i = 0; i < radioGroups.length; i++) {
                int value = getSelectedValue(radioGroups[i]);
                answers.put("Question_" + (i + 1), value);
                totalScore += value;
            }

            String message = getChallengeLevel(totalScore);
            totalScoreTextView.setText(message);

            storeResultsInFirebase(totalScore, message, answers);
        });
    }

    // Get numeric value from selected option
    private int getSelectedValue(RadioGroup radioGroup) {
        int selectedId = radioGroup.getCheckedRadioButtonId();
        if (selectedId == -1) return 0;

        RadioButton selectedRadioButton = findViewById(selectedId);
        String selectedText = selectedRadioButton.getText().toString();

        switch (selectedText) {
            case "NEVER(ஒருபோதும் இல்லை)": return 0;
            case "RARELY(அரிதாக)": return 1;
            case "SOMETIMES(சில நேரங்களில்)": return 2;
            case "OFTEN(அடிக்கடி)": return 3;
            case "ALWAYS(எப்போதும்)": return 4;
            default: return 0;
        }
    }

    // Determine challenge level based on total score
    private String getChallengeLevel(int totalScore) {
        if (totalScore <= 40) return "Low level learning challenges";
        else if (totalScore <= 80) return "Mild level learning challenges";
        else return "High level of learning disability";
    }

    // Check if all questions are answered
    private void checkAllQuestionsAnswered() {
        submitButton.setEnabled(areAllQuestionsAnswered());
    }

    private boolean areAllQuestionsAnswered() {
        for (RadioGroup radioGroup : radioGroups) {
            if (radioGroup.getCheckedRadioButtonId() == -1) return false;
        }
        return true;
    }

    // Store the results inside "students/{userId}/Parents1Results"
    private void storeResultsInFirebase(int totalScore, String challengeLevel, Map<String, Integer> answers) {
        if (currentUser != null) {
            String userId = currentUser.getUid();

            Map<String, Object> resultData = new HashMap<>();
            resultData.put("totalScore", totalScore);
            resultData.put("challengeLevel", challengeLevel);
            resultData.put("answers", answers);

            databaseReference.child(userId).child("Parents1Results").setValue(resultData)
                    .addOnSuccessListener(aVoid -> Toast.makeText(this, "Results saved!", Toast.LENGTH_SHORT).show())
                    .addOnFailureListener(e -> Toast.makeText(this, "Failed to save results!", Toast.LENGTH_SHORT).show());
        }
    }
}

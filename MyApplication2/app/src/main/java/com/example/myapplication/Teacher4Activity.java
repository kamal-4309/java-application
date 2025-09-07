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

public class Teacher4Activity extends AppCompatActivity {

    private RadioGroup[] radioGroups = new RadioGroup[30]; // Array to hold 30 radio groups
    private Button submitButton;
    private TextView resultTextView;
    private DatabaseReference databaseReference;
    private FirebaseAuth auth;
    private FirebaseUser currentUser;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_teacher4); // Make sure your layout matches this file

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

        // Initialize all radio groups dynamically
        for (int i = 0; i < 30; i++) {
            String radioGroupId = "radioGroup" + (i + 1);
            int resID = getResources().getIdentifier(radioGroupId, "id", getPackageName());
            radioGroups[i] = findViewById(resID);
        }

        submitButton = findViewById(R.id.submitButton);
        resultTextView = findViewById(R.id.totalScore); // TextView to display results

        // Set the listener for the submit button
        submitButton.setOnClickListener(v -> {
            if (!areAllQuestionsAnswered()) {
                Toast.makeText(Teacher4Activity.this, "Please answer all questions!", Toast.LENGTH_SHORT).show();
                return;
            }

            int totalScore = 0;
            Map<String, Integer> answers = new HashMap<>();

            // Loop through each radio group and calculate the total score
            for (int i = 0; i < radioGroups.length; i++) {
                int value = getSelectedValue(radioGroups[i]);
                answers.put("Question_" + (i + 1), value);
                totalScore += value;
            }

            // Get the result message based on total score
            String resultMessage = getResultMessage(totalScore);
            resultTextView.setText(resultMessage);

            // Save the result in Firebase
            storeResultsInFirebase(totalScore, resultMessage, answers);
        });
    }

    // Method to get the selected value from a radio group
    private int getSelectedValue(RadioGroup radioGroup) {
        int selectedId = radioGroup.getCheckedRadioButtonId();
        if (selectedId == -1) {
            return 0; // Return 0 if no option selected
        }

        RadioButton selectedRadioButton = findViewById(selectedId);
        String selectedText = selectedRadioButton.getText().toString().trim();

        // Assign score based on selected option
        switch (selectedText) {
            case "Strongly disagree (சிறிதும் ஒப்புக்கொள்ளவில்லை)": return 1;
            case "Disagree (ஒப்புக்கொள்ளவில்லை)": return 2;
            case "Neutral (நடுநிலை)": return 3;
            case "Agree (ஒப்புக்கொள்கிறேன்)": return 4;
            case "Strongly Agree (முற்றிலும் ஒப்புக்கொள்கிறேன்)": return 5;
            default: return 0;
        }
    }

    // Method to determine the challenge level based on total score
    private String getResultMessage(int totalScore) {
        if (totalScore >= 0 && totalScore <= 50) return "Low level of ODD";
        else if (totalScore <= 100) return "Mild ODD symptoms";
        else if (totalScore <= 150) return "High ODD symptoms";
        else return "Invalid score"; // Safety check
    }

    // Check if all questions are answered
    private boolean areAllQuestionsAnswered() {
        for (RadioGroup radioGroup : radioGroups) {
            if (radioGroup.getCheckedRadioButtonId() == -1) return false;
        }
        return true;
    }

    // Store results in Firebase under students/{userId}/Teacher4Results
    private void storeResultsInFirebase(int totalScore, String resultMessage, Map<String, Integer> answers) {
        if (currentUser != null) {
            String userId = currentUser.getUid(); // User ID

            Map<String, Object> resultData = new HashMap<>();
            resultData.put("totalScore", totalScore);
            resultData.put("challengeLevel", resultMessage);
            resultData.put("answers", answers);

            // Store inside "students/{userId}/Teacher4Results"
            databaseReference.child(userId).child("Teacher4Results").setValue(resultData)
                    .addOnSuccessListener(aVoid -> Toast.makeText(this, "Results saved successfully!", Toast.LENGTH_SHORT).show())
                    .addOnFailureListener(e -> Toast.makeText(this, "Failed to save results!", Toast.LENGTH_SHORT).show());
        }
    }
}

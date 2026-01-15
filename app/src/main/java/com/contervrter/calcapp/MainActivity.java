package com.contervrter.calcapp;

import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import androidx.appcompat.widget.AppCompatButton;

import android.view.View;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import android.content.Intent;
import android.content.ClipboardManager;
import android.content.ClipData;
import android.content.Context;
import java.util.*;

public class MainActivity extends AppCompatActivity {

    private EditText editTextTasks, editTextUrgency;
    private AppCompatButton btnCalculate, btnCopy, btnShare, btnReset;
    private CardView resultCard;
    private TextView textResult;
    private String resultText = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        editTextTasks = findViewById(R.id.editTextTasks);
        editTextUrgency = findViewById(R.id.editTextUrgency);
        btnCalculate = findViewById(R.id.btnCalculate);
        btnCopy = findViewById(R.id.btnCopy);
        btnShare = findViewById(R.id.btnShare);
        btnReset = findViewById(R.id.btnReset);
        resultCard = findViewById(R.id.resultCard);
        textResult = findViewById(R.id.textResult);

        resultCard.setVisibility(View.VISIBLE);
        textResult.setText("Result will appear here.");
        btnCopy.setVisibility(View.GONE);
        btnShare.setVisibility(View.GONE);

        btnCalculate.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                calculateFocusRank();
            }
        });

        btnCopy.setOnClickListener(v -> copyResult());
        btnShare.setOnClickListener(v -> shareResult());
        btnReset.setOnClickListener(v -> resetFields());
    }

    private void calculateFocusRank() {
        String tasksStr = editTextTasks.getText().toString().trim();
        String urgencyStr = editTextUrgency.getText().toString().trim();

        if (tasksStr.isEmpty() || urgencyStr.isEmpty()) {
            Toast.makeText(this, "Enter both tasks and their urgencies.", Toast.LENGTH_SHORT).show();
            return;
        }

        String[] tasks = tasksStr.split(",");
        String[] urgencies = urgencyStr.split(",");

        if (tasks.length != urgencies.length) {
            resultText = "Number of tasks and urgencies must match.";
            textResult.setText(resultText);
            btnCopy.setVisibility(View.GONE);
            btnShare.setVisibility(View.GONE);
            return;
        }

        class TaskPriority {
            String task;
            int urgency;
            TaskPriority(String task, int urgency) {
                this.task = task.trim();
                this.urgency = urgency;
            }
        }

        List<TaskPriority> taskPriorities = new ArrayList<>();
        for (int i = 0; i < tasks.length; i++) {
            int urgencyValue;
            try {
                urgencyValue = Integer.parseInt(urgencies[i].trim());
            } catch (NumberFormatException e) {
                resultText = "Urgency must be numbers: 1 (highest), higher is less urgent.";
                textResult.setText(resultText);
                btnCopy.setVisibility(View.GONE);
                btnShare.setVisibility(View.GONE);
                return;
            }
            taskPriorities.add(new TaskPriority(tasks[i], urgencyValue));
        }

        // Sort by urgency, ascending (1 is highest)
        Collections.sort(taskPriorities, Comparator.comparingInt(a -> a.urgency));

        StringBuilder sb = new StringBuilder();
        sb.append("Priority order:\n");
        for (int i = 0; i < taskPriorities.size(); i++) {
            sb.append((i + 1)).append(". ")
                    .append(taskPriorities.get(i).task)
                    .append(" (Urgency: ").append(taskPriorities.get(i).urgency).append(")\n");
        }

        resultText = sb.toString().trim();
        textResult.setText(resultText);
        btnCopy.setVisibility(View.VISIBLE);
        btnShare.setVisibility(View.VISIBLE);
    }

    private void copyResult() {
        if (resultText.isEmpty()) return;
        ClipboardManager clipboard = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
        ClipData clip = ClipData.newPlainText("FocusRank Result", resultText);
        clipboard.setPrimaryClip(clip);
        Toast.makeText(this, "Copied!", Toast.LENGTH_SHORT).show();
    }

    private void shareResult() {
        if (resultText.isEmpty()) return;
        Intent shareIntent = new Intent(Intent.ACTION_SEND);
        shareIntent.setType("text/plain");
        shareIntent.putExtra(Intent.EXTRA_TEXT, resultText);
        startActivity(Intent.createChooser(shareIntent, "Share Result"));
    }

    private void resetFields() {
        editTextTasks.setText("");
        editTextUrgency.setText("");
        resultText = "";
        textResult.setText("Result will appear here.");
        btnCopy.setVisibility(View.GONE);
        btnShare.setVisibility(View.GONE);
    }
}
package com.feature.dsniper;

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

public class MainActivity extends AppCompatActivity {

    private EditText editTextTotalMinutes, editTextSessionLength;
    private AppCompatButton btnCalculate, btnCopy, btnShare, btnReset;
    private CardView resultCard;
    private TextView textResult;
    private String resultText = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        editTextTotalMinutes = findViewById(R.id.editTextTotalMinutes);
        editTextSessionLength = findViewById(R.id.editTextSessionLength);
        btnCalculate = findViewById(R.id.btnCalculate);
        btnCopy = findViewById(R.id.btnCopy);
        btnShare = findViewById(R.id.btnShare);
        btnReset = findViewById(R.id.btnReset);
        resultCard = findViewById(R.id.resultCard);
        textResult = findViewById(R.id.textResult);

        resultCard.setVisibility(View.VISIBLE);
        textResult.setText("Sessions per day will appear here.");
        btnCopy.setVisibility(View.GONE);
        btnShare.setVisibility(View.GONE);

        btnCalculate.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                calculateSessions();
            }
        });

        btnCopy.setOnClickListener(v -> copyResult());
        btnShare.setOnClickListener(v -> shareResult());
        btnReset.setOnClickListener(v -> resetFields());
    }

    private void calculateSessions() {
        String totalMinutesStr = editTextTotalMinutes.getText().toString().trim();
        String sessionLengthStr = editTextSessionLength.getText().toString().trim();

        if (totalMinutesStr.isEmpty() || sessionLengthStr.isEmpty()) {
            Toast.makeText(this, "Enter both total minutes and session length.", Toast.LENGTH_SHORT).show();
            return;
        }

        try {
            int totalMinutes = Integer.parseInt(totalMinutesStr);
            int sessionLength = Integer.parseInt(sessionLengthStr);

            if (totalMinutes <= 0 || sessionLength <= 0) {
                resultText = "Both values must be positive numbers.";
            } else {
                int sessions = totalMinutes / sessionLength;
                int remainder = totalMinutes % sessionLength;
                resultText = "You can fit " + sessions + " full session(s) of " + sessionLength +
                        " minutes each per day.";
                if (remainder > 0) {
                    resultText += " You’ll have " + remainder + " leftover minute(s).";
                }
            }
            textResult.setText(resultText);
            btnCopy.setVisibility(View.VISIBLE);
            btnShare.setVisibility(View.VISIBLE);
        } catch (NumberFormatException e) {
            Toast.makeText(this, "Input valid numbers only.", Toast.LENGTH_SHORT).show();
        }
    }

    private void copyResult() {
        if (resultText.isEmpty()) return;
        ClipboardManager clipboard = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
        ClipData clip = ClipData.newPlainText("PracticeSessions Result", resultText);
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
        editTextTotalMinutes.setText("");
        editTextSessionLength.setText("");
        resultText = "";
        textResult.setText("Sessions per day will appear here.");
        btnCopy.setVisibility(View.GONE);
        btnShare.setVisibility(View.GONE);
    }
}
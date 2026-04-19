package com.example.myapplication; // ⚠ Change this to YOUR package name!

import androidx.appcompat.app.AppCompatActivity;
import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;     // ← NEW: needed to show the popup message
import android.content.SharedPreferences; // ← NEW: needed to remember when user last opened app


public class MainActivity extends AppCompatActivity {

    // ── CALCULATOR VARIABLES ─────────────────────────────
    TextView tvExpression;
    TextView tvResult;
    double firstNumber          = 0;
    double secondNumber         = 0;
    String operator             = "";
    boolean justPressedOperator = false;
    // ── TOAST TIMING VARIABLE ────────────────────────────
    // How many milliseconds counts as "a long time away"
    // 60000 ms = 1 minute. Change this number to whatever you want.
    // Examples:
    //   30000  = 30 seconds
    //   300000 = 5 minutes
    //   3600000 = 1 hour
    static final long AWAY_TIME_MS = 60000; // 1 minute
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        Toast.makeText(this, "Welcome to Mini Calculator", Toast.LENGTH_LONG).show();

        // Connect TextViews from XML
        tvExpression = findViewById(R.id.tvExpression);
        tvResult     = findViewById(R.id.tvResult);
        SharedPreferences prefs = getSharedPreferences("CalcPrefs", MODE_PRIVATE);


        boolean isFirstTime = prefs.getBoolean("isFirstTime", true);

        if (isFirstTime) {
            // User has never opened the app before!
            // Show welcome toast
            Toast.makeText(this, "Welcome to Calculator! 🎉", Toast.LENGTH_LONG).show();
            prefs.edit().putBoolean("isFirstTime", false).apply();
        }

        // ── NUMBER BUTTONS ───────────────────────────────
        findViewById(R.id.btn0).setOnClickListener(v -> appendNumber("0"));
        findViewById(R.id.btn1).setOnClickListener(v -> appendNumber("1"));
        findViewById(R.id.btn2).setOnClickListener(v -> appendNumber("2"));
        findViewById(R.id.btn3).setOnClickListener(v -> appendNumber("3"));
        findViewById(R.id.btn4).setOnClickListener(v -> appendNumber("4"));
        findViewById(R.id.btn5).setOnClickListener(v -> appendNumber("5"));
        findViewById(R.id.btn6).setOnClickListener(v -> appendNumber("6"));
        findViewById(R.id.btn7).setOnClickListener(v -> appendNumber("7"));
        findViewById(R.id.btn8).setOnClickListener(v -> appendNumber("8"));
        findViewById(R.id.btn9).setOnClickListener(v -> appendNumber("9"));

        // ── DECIMAL BUTTON ───────────────────────────────
        findViewById(R.id.btnDot).setOnClickListener(v -> {
            String current = tvResult.getText().toString();
            if (!current.contains(".")) {
                tvResult.setText(current + ".");
            }
        });

        // ── OPERATOR BUTTONS ─────────────────────────────
        findViewById(R.id.btnAdd).setOnClickListener(v      -> setOperator("+"));
        findViewById(R.id.btnSubtract).setOnClickListener(v -> setOperator("-"));
        findViewById(R.id.btnMultiply).setOnClickListener(v -> setOperator("*"));
        findViewById(R.id.btnDivide).setOnClickListener(v   -> setOperator("/"));

        // ── EQUALS BUTTON ────────────────────────────────
        findViewById(R.id.btnEquals).setOnClickListener(v -> calculateResult());

        // ── AC BUTTON ────────────────────────────────────
        findViewById(R.id.btnClear).setOnClickListener(v -> {
            tvResult.setText("0");
            tvExpression.setText("");
            firstNumber  = 0;
            secondNumber = 0;
            operator     = "";
            justPressedOperator = false;
        });

        // ── BACKSPACE BUTTON ─────────────────────────────
        findViewById(R.id.btnBackspace).setOnClickListener(v -> {
            String current = tvResult.getText().toString();
            if (current.length() > 1) {
                tvResult.setText(current.substring(0, current.length() - 1));
            } else {
                tvResult.setText("0");
            }
        });
        findViewById(R.id.btnPercent).setOnClickListener(v -> {
            double value = Double.parseDouble(tvResult.getText().toString());
            value = value / 100;
            tvResult.setText(formatNumber(value));
        });
    }
    @Override
    protected void onStop() {
        super.onStop();
        SharedPreferences prefs = getSharedPreferences("CalcPrefs", MODE_PRIVATE);
        prefs.edit().putLong("lastLeftTime", System.currentTimeMillis()).apply();
    }

    @Override
    protected void onResume() {
        super.onResume();
        SharedPreferences prefs = getSharedPreferences("CalcPrefs", MODE_PRIVATE);
        long lastLeftTime = prefs.getLong("lastLeftTime", 0);
        if (lastLeftTime > 0) {
            long timeAwayMs = System.currentTimeMillis() - lastLeftTime;
            if (timeAwayMs >= AWAY_TIME_MS) {
                Toast.makeText(this, "Welcome back! 👋", Toast.LENGTH_SHORT).show();
            }
        }
    }
    void appendNumber(String digit) {
        String current = tvResult.getText().toString();

        if (justPressedOperator) {
            current = "";
            justPressedOperator = false;
        }

        if (current.equals("0") && !digit.equals(".")) {
            current = "";
        }

        tvResult.setText(current + digit);
    }
    void setOperator(String op) {
        firstNumber = Double.parseDouble(tvResult.getText().toString());
        operator    = op;
        justPressedOperator = true;
        tvExpression.setText(formatNumber(firstNumber) + " " + op);
    }
    void calculateResult() {
        if (operator.isEmpty()) return;

        secondNumber = Double.parseDouble(tvResult.getText().toString());
        double result = 0;

        switch (operator) {
            case "+": result = firstNumber + secondNumber; break;
            case "-": result = firstNumber - secondNumber; break;
            case "*": result = firstNumber * secondNumber; break;
            case "/":
                if (secondNumber == 0) {
                    tvResult.setText("Error");
                    tvExpression.setText("");
                    operator = "";
                    return;
                }
                result = firstNumber / secondNumber;
                break;
        }

        tvExpression.setText(
                formatNumber(firstNumber) + " " + operator + " " + formatNumber(secondNumber) + " ="
        );
        tvResult.setText(formatNumber(result));

        operator    = "";
        firstNumber = result;
        justPressedOperator = true;
    }
    String formatNumber(double value) {
        if (value == (long) value) {
            return String.valueOf((long) value);
        } else {
            return String.valueOf(value);
        }
    }
}
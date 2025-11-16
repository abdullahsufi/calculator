package com.example.calculator;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;

public class MainActivity extends AppCompatActivity {

    TextView inputText, outputText;
    String input = "";
    double memory = 0.0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);

        inputText  = findViewById(R.id.input_text);
        outputText = findViewById(R.id.output_text);

        setListener(R.id.button_zero, "0");
        setListener(R.id.button_one, "1");
        setListener(R.id.button_two, "2");
        setListener(R.id.button_three, "3");
        setListener(R.id.button_four, "4");
        setListener(R.id.button_five, "5");
        setListener(R.id.button_six, "6");
        setListener(R.id.button_seven, "7");
        setListener(R.id.button_eight, "8");
        setListener(R.id.button_nine, "9");

        setListener(R.id.button_plus, "+");
        setListener(R.id.button_minus, "-");
        setListener(R.id.button_star, "*");
        setListener(R.id.button_divide, "/");
        setListener(R.id.button_percentage, "%");

        setListener(R.id.button_open_bracket, "(");
        setListener(R.id.button_close_bracket, ")");

        setListener(R.id.button_sin, "sin(");
        setListener(R.id.button_cos, "cos(");
        setListener(R.id.button_tan, "tan(");
        setListener(R.id.button_log_10, "log(");
        setListener(R.id.button_ln, "ln(");
        setListener(R.id.button_x_squareroot, "sqrt(");
        setListener(R.id.button_x_square, "^2");
        setListener(R.id.button_x_y, "^");

        setListener(R.id.button_dot, ".");

        findViewById(R.id.button_equal).setOnClickListener(v -> calculate());

        findViewById(R.id.button_AC).setOnClickListener(v -> {
            input = "";
            inputText.setText("");
            outputText.setText("");
        });

        findViewById(R.id.button_clear).setOnClickListener(v -> {
            if (input.length() > 0) {
                input = input.substring(0, input.length() - 1);
                inputText.setText(input);
            }
        });

        findViewById(R.id.button_mc).setOnClickListener(v -> memory = 0);

        findViewById(R.id.button_m_plus).setOnClickListener(v -> {
            double val = safeEval(input);
            memory += val;
        });

        findViewById(R.id.button_m_minus).setOnClickListener(v -> {
            double val = safeEval(input);
            memory -= val;
        });

        findViewById(R.id.button_mr).setOnClickListener(v -> {
            input += memory;
            inputText.setText(input);
        });
    }

    private void setListener(int id, String value) {
        Button b = findViewById(id);
        b.setOnClickListener(v -> {
            input += value;
            inputText.setText(input);
        });
    }

    private void calculate() {
        double result = safeEval(input);
        outputText.setText(String.valueOf(result));
    }

    private double safeEval(String exp) {
        try {
            return evaluate(exp);
        } catch (Exception e) {
            return 0;
        }
    }

    private int pos, ch;
    private String expression;

    private double evaluate(String str) {
        expression = str;
        pos = -1;
        nextChar();
        return parseExpression();
    }

    private void nextChar() {
        ch = (++pos < expression.length()) ? expression.charAt(pos) : -1;
    }

    private boolean eat(int charToEat) {
        while (ch == ' ') nextChar();
        if (ch == charToEat) {
            nextChar();
            return true;
        }
        return false;
    }

    private double parseExpression() {
        double x = parseTerm();
        for (;;) {
            if      (eat('+')) x += parseTerm();
            else if (eat('-')) x -= parseTerm();
            else return x;
        }
    }

    private double parseTerm() {
        double x = parseFactor();
        for (;;) {
            if      (eat('*')) x *= parseFactor();
            else if (eat('/')) x /= parseFactor();
            else if (eat('%')) x %= parseFactor();
            else return x;
        }
    }

    private double parseFactor() {
        if (eat('+')) return parseFactor();
        if (eat('-')) return -parseFactor();

        double x;
        int start = this.pos;

        if (eat('(')) {
            x = parseExpression();
            eat(')');
        }
        else if ((ch >= '0' && ch <= '9') || ch == '.') {
            while ((ch >= '0' && ch <= '9') || ch == '.') nextChar();
            x = Double.parseDouble(expression.substring(start, this.pos));
        }
        else if (ch >= 'a' && ch <= 'z') {
            while (ch >= 'a' && ch <= 'z') nextChar();
            String func = expression.substring(start, this.pos);
            x = parseFactor();
            x = applyFunction(func, x);
        }
        else {
            return 0;
        }

        if (eat('^')) x = Math.pow(x, parseFactor());

        return x;
    }

    private double applyFunction(String func, double x) {
        switch (func) {
            case "sin": return Math.sin(Math.toRadians(x));
            case "cos": return Math.cos(Math.toRadians(x));
            case "tan": return Math.tan(Math.toRadians(x));
            case "log": return Math.log10(x);
            case "ln":  return Math.log(x);
            case "sqrt": return Math.sqrt(x);
        }
        return x;
    }
}

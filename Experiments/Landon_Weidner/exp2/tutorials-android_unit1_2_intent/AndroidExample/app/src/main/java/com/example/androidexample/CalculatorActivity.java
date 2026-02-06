package com.example.androidexample;

import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;

public class CalculatorActivity extends AppCompatActivity {

    private TextView numberTxt; // define number textview variable
    private Button one_btn; // define 1 button variable
    private Button two_btn; // define 2 button variable
    private Button three_btn; // define 3 button variable
    private Button four_btn; // define 4 button variable
    private Button five_btn; // define 5 button variable
    private Button six_btn; // define 6 button variable
    private Button seven_btn; // define 7 button variable
    private Button eight_btn; // define 8 button variable
    private Button nine_btn; // define 9 button variable
    private Button zero_btn; // define 0 button variable
    private Button plus_btn; // define + button variable
    private Button minus_btn; // define - button variable
    private Button equals_btn; // define = button variable
    private Button backBtn;     // define back button variable

    private int result = 0;    // result variable
    private int numOne = -1;
    private int numTwo = -1;
    private int operator;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_calculator);

        /* initialize UI elements */
        numberTxt = findViewById(R.id.number);
        one_btn = findViewById(R.id.button_num1);
        two_btn = findViewById(R.id.button_num2);
        three_btn = findViewById(R.id.button_num3);
        four_btn = findViewById(R.id.button_num4);
        five_btn = findViewById(R.id.button_num5);
        six_btn = findViewById(R.id.button_num6);
        seven_btn = findViewById(R.id.button_num7);
        eight_btn = findViewById(R.id.button_num8);
        nine_btn = findViewById(R.id.button_num9);
        zero_btn = findViewById(R.id.button_num0);
        plus_btn = findViewById(R.id.button_num_plus);
        minus_btn = findViewById(R.id.button_num_minus);
        equals_btn = findViewById(R.id.button_num_equals);
        backBtn = findViewById(R.id.calculator_back_btn);

        one_btn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                numberTxt.setText(String.valueOf(1));
                if(numOne == -1){
                    numOne = 1;
                }
                else{
                    numTwo = 1;
                }
            }
        });

        two_btn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                numberTxt.setText(String.valueOf(2));
                if(numOne == -1){
                    numOne = 2;
                }
                else{
                    numTwo = 2;
                }
            }
        });

        three_btn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                numberTxt.setText(String.valueOf(3));
                if(numOne == -1){
                    numOne = 3;
                }
                else{
                    numTwo = 3;
                }
            }
        });

        four_btn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                numberTxt.setText(String.valueOf(4));
                if(numOne == -1){
                    numOne = 4;
                }
                else{
                    numTwo = 4;
                }
            }
        });

        five_btn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                numberTxt.setText(String.valueOf(5));
                if(numOne == -1){
                    numOne = 5;
                }
                else{
                    numTwo = 5;
                }
            }
        });

        six_btn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                numberTxt.setText(String.valueOf(6));
                if(numOne == -1){
                    numOne = 6;
                }
                else{
                    numTwo = 6;
                }
            }
        });

        seven_btn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                numberTxt.setText(String.valueOf(7));
                if(numOne == -1){
                    numOne = 7;
                }
                else{
                    numTwo = 7;
                }
            }
        });

        eight_btn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                numberTxt.setText(String.valueOf(8));
                if(numOne == -1){
                    numOne = 8;
                }
                else{
                    numTwo = 8;
                }
            }
        });

        nine_btn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                numberTxt.setText(String.valueOf(9));
                if(numOne == -1){
                    numOne = 9;
                }
                else{
                    numTwo = 9;
                }
            }
        });

        zero_btn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                numberTxt.setText(String.valueOf(0));
                if(numOne == -1){
                    numOne = 0;
                }
                else{
                    numTwo = 0;
                }
            }
        });

        plus_btn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                numberTxt.setText("+");
                if(numOne != -1 && numTwo == -1){
                    operator = 0;
                }
                else{
                    numberTxt.setText("One Digit Only!");
                    numOne = -1;
                    numTwo = -1;
                }
            }
        });

        minus_btn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                numberTxt.setText("-");
                if(numOne != -1 && numTwo == -1){
                    operator = 1;
                }
                else{
                    numberTxt.setText("One Digit Only!");
                    numOne = -1;
                    numTwo = -1;
                }
            }
        });

        equals_btn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if(numOne != -1 && numTwo != -1){
                    if(operator == 0){
                        result = numOne + numTwo;
                    }
                    else{
                        result = numOne - numTwo;
                    }
                }
                else{
                    numberTxt.setText("One Digit Only!");
                }
                numOne = -1;
                numTwo = -1;
                numberTxt.setText(String.valueOf(result));
            }
        });

        /* when back btn is pressed, switch back to MainActivity */
        backBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(CalculatorActivity.this, MainActivity.class);
                intent.putExtra("NUM", String.valueOf(result));  // key-value to pass to the MainActivity
                startActivity(intent);
            }
        });

    }
}
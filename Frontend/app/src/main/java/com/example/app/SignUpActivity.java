package com.example.app;

import android.content.Intent;
import android.os.Bundle;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import android.view.View;
import android.widget.AdapterView;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.CalendarView;
import android.widget.Toast;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.example.app.network.APIHandler;
import android.util.Log;
import org.json.JSONObject;

import java.util.Calendar;

public class SignUpActivity extends AppCompatActivity {

    private EditText usernameEditText;
    private EditText passwordEditText;
    private EditText confirmPassswordEditText;
    private EditText firstnameEditText;
    private EditText lastnameEditText;
    private EditText emailEditText;
    private Spinner yearSelect;
    private Spinner majorSelect;
    private CalendarView calendarSelect;
    private Button signupButton;
    private int year = 2026;
    private Calendar calendar;
    private String major;
    private int selectedDay;
    private int selectedMonth;
    private int selectedYear;
    public static int index = 0;




    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_signup);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.signup), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        usernameEditText = findViewById(R.id.signup_username_edt);
        passwordEditText = findViewById(R.id.signup_password_edt);
        confirmPassswordEditText = findViewById(R.id.signup_confirm_password_edt);
        firstnameEditText = findViewById(R.id.signup_firstname_edt);
        lastnameEditText = findViewById(R.id.signup_lastname_edt);
        emailEditText = findViewById(R.id.signup_email_edt);
        yearSelect = findViewById(R.id.yearSelection);
        majorSelect = findViewById(R.id.signup_majorSelection);
        calendarSelect = findViewById(R.id.calendarView);
        signupButton = findViewById(R.id.editButton);
        calendar = Calendar.getInstance();
        calendar.set(Calendar.YEAR, 2026);
        calendar.set(Calendar.MONTH, 0);
        calendar.set(Calendar.DAY_OF_MONTH, 1);
        calendarSelect.setDate(calendar.getTimeInMillis());
        selectedYear = calendar.get(Calendar.YEAR);

        yearSelect.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> adapterView, View view, int i, long l) {
                year = Integer.parseInt(adapterView.getItemAtPosition(i).toString());
                Calendar calendar = Calendar.getInstance();
                calendar.set(Calendar.YEAR, year);
                calendar.set(Calendar.MONTH, 0);
                calendar.set(Calendar.DAY_OF_MONTH, 1);
                calendarSelect.setDate(calendar.getTimeInMillis());
            }
            @Override
            public void onNothingSelected(AdapterView<?> adapterView) {}
        });

        majorSelect.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> adapterView, View view, int i, long l) {
                major = adapterView.getItemAtPosition(i).toString();
            }
            @Override
            public void onNothingSelected(AdapterView<?> adapterView) {}
        });

        calendarSelect.setOnDateChangeListener(new CalendarView.OnDateChangeListener() {
            @Override
            public void onSelectedDayChange(CalendarView view, int year, int month, int dayOfMonth) {
                int realMonth = month + 1;
                selectedDay = dayOfMonth;
                selectedMonth = realMonth;
                selectedYear = year;
            }
        });

        signupButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Calendar checkDate = Calendar.getInstance();
                int currentYear = checkDate.get(Calendar.YEAR);
                if(!(confirmPassswordEditText.getText().toString().equals(passwordEditText.getText().toString()))){
                    Toast.makeText(getApplicationContext(), "Passwords Don't Match", Toast.LENGTH_LONG).show();
                }
                else if(firstnameEditText.getText().toString().trim().isEmpty() || lastnameEditText.getText().toString().trim().isEmpty() || passwordEditText.getText().toString().trim().isEmpty() || usernameEditText.getText().toString().trim().isEmpty() || emailEditText.getText().toString().trim().isEmpty() || major.trim().isEmpty()){
                    Toast.makeText(getApplicationContext(), "One Or More Fields Empty", Toast.LENGTH_LONG).show();
                }
                else if(currentYear - selectedYear < 16){
                    Toast.makeText(getApplicationContext(), "Age Doesn't Meet App Requirements", Toast.LENGTH_LONG).show();
                }
                else {
                    JSONObject newUser = null;
                    try {
                        newUser = new JSONObject();
                        newUser.put("id", index);
                        newUser.put("firstName", firstnameEditText.getText().toString());
                        newUser.put("lastName", lastnameEditText.getText().toString());
                        newUser.put("username", usernameEditText.getText().toString());
                        newUser.put("email", emailEditText.getText().toString());
                        newUser.put("password", passwordEditText.getText().toString());
                        newUser.put("major", major);
                        index++;
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                    APIHandler api = new APIHandler(getApplicationContext());
                    api.create(newUser,
                            new Response.Listener<JSONObject>() {
                                @Override
                                public void onResponse(JSONObject response) {
                                    Toast.makeText(getApplicationContext(), "Signing Up", Toast.LENGTH_LONG).show();
                                    /* when signup button is pressed, use intent to switch to Main Activity */
                                    Intent intent = new Intent(SignUpActivity.this, MainActivity.class);
                                    startActivity(intent);
                                }
                            },
                            new Response.ErrorListener() {
                                @Override
                                public void onErrorResponse(VolleyError error) {
                                    Log.e("MockoonTest", "Error: " + error.toString());
                                }
                            }
                    );
                }

            }
        });
    }
}
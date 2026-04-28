package com.example.app;

import android.app.DatePickerDialog;
import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;

import androidx.appcompat.app.AppCompatActivity;

import android.view.View;
import android.widget.AdapterView;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.Spinner;
import android.widget.Toast;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.example.app.network.APIHandler;
import android.util.Log;
import org.json.JSONObject;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

public class SignUpActivity extends AppCompatActivity {

    private EditText usernameEditText;
    private EditText passwordEditText;
    private EditText confirmPassswordEditText;
    private EditText firstnameEditText;
    private EditText lastnameEditText;
    private EditText emailEditText;
    private EditText dobEditText;
    private Spinner majorSelect;
    private Button signupButton;
    private String major;

    private static final SimpleDateFormat DOB_FORMAT = new SimpleDateFormat("MM/dd/yyyy", Locale.US);
    static { DOB_FORMAT.setLenient(false); }

    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_signup);

        Button backBtn = findViewById(R.id.signupBackBtn);
        backBtn.setOnClickListener(v -> finish());

        usernameEditText = findViewById(R.id.signup_username_edt);
        passwordEditText = findViewById(R.id.signup_password_edt);
        confirmPassswordEditText = findViewById(R.id.signup_confirm_password_edt);
        firstnameEditText = findViewById(R.id.signup_firstname_edt);
        lastnameEditText = findViewById(R.id.signup_lastname_edt);
        emailEditText = findViewById(R.id.signup_email_edt);
        dobEditText = findViewById(R.id.signup_dob_edt);
        ImageButton dobPicker = findViewById(R.id.signup_dob_picker);
        majorSelect = findViewById(R.id.signup_majorSelection);
        signupButton = findViewById(R.id.editButton);

        majorSelect.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> adapterView, View view, int i, long l) {
                major = adapterView.getItemAtPosition(i).toString();
            }
            @Override
            public void onNothingSelected(AdapterView<?> adapterView) {}
        });

        dobPicker.setOnClickListener(v -> showDatePicker());

        dobEditText.addTextChangedListener(new TextWatcher() {
            private boolean editing = false;

            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {}

            @Override
            public void afterTextChanged(Editable s) {
                if (editing) return;
                editing = true;

                String digits = s.toString().replaceAll("[^0-9]", "");
                if (digits.length() > 8) digits = digits.substring(0, 8);

                StringBuilder formatted = new StringBuilder();
                for (int i = 0; i < digits.length(); i++) {
                    if (i == 2 || i == 4) formatted.append('/');
                    formatted.append(digits.charAt(i));
                }

                if (!formatted.toString().equals(s.toString())) {
                    s.replace(0, s.length(), formatted.toString());
                    dobEditText.setSelection(formatted.length());
                }

                editing = false;
            }
        });

        signupButton.setOnClickListener(v -> {
            if (!confirmPassswordEditText.getText().toString().equals(passwordEditText.getText().toString())) {
                Toast.makeText(getApplicationContext(), "Passwords Don't Match", Toast.LENGTH_LONG).show();
                return;
            }
            if (firstnameEditText.getText().toString().trim().isEmpty()
                    || lastnameEditText.getText().toString().trim().isEmpty()
                    || passwordEditText.getText().toString().trim().isEmpty()
                    || usernameEditText.getText().toString().trim().isEmpty()
                    || emailEditText.getText().toString().trim().isEmpty()
                    || major == null || major.trim().isEmpty()) {
                Toast.makeText(getApplicationContext(), "One Or More Fields Empty", Toast.LENGTH_LONG).show();
                return;
            }
            Calendar dob = parseDob(dobEditText.getText().toString());
            if (dob == null) {
                Toast.makeText(getApplicationContext(), "Enter birth date as MM/DD/YYYY", Toast.LENGTH_LONG).show();
                return;
            }
            if (computeAge(dob) < 16) {
                Toast.makeText(getApplicationContext(), "Age Doesn't Meet App Requirements", Toast.LENGTH_LONG).show();
                return;
            }

            JSONObject newUser = null;
            try {
                newUser = new JSONObject();
                newUser.put("firstName", firstnameEditText.getText().toString());
                newUser.put("lastName", lastnameEditText.getText().toString());
                newUser.put("username", usernameEditText.getText().toString());
                newUser.put("email", emailEditText.getText().toString());
                newUser.put("password", passwordEditText.getText().toString());
                newUser.put("major", major);
            } catch (Exception e) {
                e.printStackTrace();
            }
            APIHandler api = new APIHandler(getApplicationContext());
            api.create(newUser,
                    new Response.Listener<JSONObject>() {
                        @Override
                        public void onResponse(JSONObject response) {
                            getSharedPreferences("auth", MODE_PRIVATE).edit()
                                    .putString("firstName", firstnameEditText.getText().toString())
                                    .putString("lastName", lastnameEditText.getText().toString())
                                    .putString("username", usernameEditText.getText().toString())
                                    .putString("email", emailEditText.getText().toString())
                                    .putString("major", major)
                                    .apply();
                            Toast.makeText(getApplicationContext(), "Signing Up", Toast.LENGTH_LONG).show();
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
        });
    }

    private void showDatePicker() {
        Calendar seed = parseDob(dobEditText.getText().toString());
        if (seed == null) {
            seed = Calendar.getInstance();
            seed.add(Calendar.YEAR, -18);
        }
        DatePickerDialog dialog = new DatePickerDialog(
                SignUpActivity.this,
                (view, y, m, d) -> dobEditText.setText(
                        String.format(Locale.US, "%02d/%02d/%04d", m + 1, d, y)),
                seed.get(Calendar.YEAR),
                seed.get(Calendar.MONTH),
                seed.get(Calendar.DAY_OF_MONTH)
        );
        dialog.getDatePicker().setMaxDate(System.currentTimeMillis());
        dialog.show();
    }

    private Calendar parseDob(String text) {
        if (text == null) return null;
        String trimmed = text.trim();
        if (trimmed.isEmpty()) return null;
        try {
            Date d = DOB_FORMAT.parse(trimmed);
            if (d == null) return null;
            Calendar c = Calendar.getInstance();
            c.setTime(d);
            return c;
        } catch (ParseException e) {
            return null;
        }
    }

    private int computeAge(Calendar dob) {
        Calendar today = Calendar.getInstance();
        int age = today.get(Calendar.YEAR) - dob.get(Calendar.YEAR);
        if (today.get(Calendar.DAY_OF_YEAR) < dob.get(Calendar.DAY_OF_YEAR)) age--;
        return age;
    }
}

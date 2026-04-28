package com.example.app;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Button;
import androidx.appcompat.app.AppCompatActivity;
import android.widget.Toast;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.example.app.network.APIHandler;
import android.util.Log;
import org.json.JSONObject;

public class EditActivity extends AppCompatActivity {

    private EditText usernameEditText;
    private EditText passwordEditText;
    private EditText confirmPassswordEditText;
    private EditText firstnameEditText;
    private EditText lastnameEditText;
    private EditText emailEditText;
    private Spinner majorSelect;
    private Button editButton;
    private String major;
    private int id;

    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_edit);

        Button backBtn = findViewById(R.id.editBackBtn);
        backBtn.setOnClickListener(v -> finish());

        usernameEditText = findViewById(R.id.edit_username_edt2);
        passwordEditText = findViewById(R.id.edit_password_edt2);
        confirmPassswordEditText = findViewById(R.id.edit_confirm_password_edt2);
        firstnameEditText = findViewById(R.id.edit_firstname_edt2);
        lastnameEditText = findViewById(R.id.edit_lastname_edt2);
        emailEditText = findViewById(R.id.edit_email_edt2);
        majorSelect = findViewById(R.id.edit_majorSelection2);
        editButton = findViewById(R.id.editButton);
        ArrayAdapter<String> adapter = (ArrayAdapter<String>) majorSelect.getAdapter();
        APIHandler api = new APIHandler(getApplicationContext());
        SharedPreferences prefs = getSharedPreferences("auth", MODE_PRIVATE);

        try{
            usernameEditText.setText(prefs.getString("username", ""));
            passwordEditText.setText(prefs.getString("password", ""));
            emailEditText.setText(prefs.getString("email", ""));
            firstnameEditText.setText(prefs.getString("firstName", ""));
            lastnameEditText.setText(prefs.getString("lastName", ""));
            String savedMajor = prefs.getString("major", "");
            int spinnerPosition = adapter == null ? -1 : adapter.getPosition(savedMajor);
            majorSelect.setSelection(spinnerPosition < 0 ? 0 : spinnerPosition);
            major = savedMajor.isEmpty() && adapter != null && adapter.getCount() > 0
                    ? adapter.getItem(0)
                    : savedMajor;
            id = prefs.getInt("userId", -1);
        } catch (Exception e){
            e.printStackTrace();
        }

        majorSelect.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> adapterView, View view, int i, long l) {
                major = adapterView.getItemAtPosition(i).toString();
            }
            @Override
            public void onNothingSelected(AdapterView<?> adapterView) {}
        });

        editButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if(!(confirmPassswordEditText.getText().toString().equals(passwordEditText.getText().toString()))){
                    Toast.makeText(getApplicationContext(), "Passwords Don't Match", Toast.LENGTH_LONG).show();
                }
                else if(firstnameEditText.getText().toString().trim().isEmpty() || lastnameEditText.getText().toString().trim().isEmpty() || passwordEditText.getText().toString().trim().isEmpty() || usernameEditText.getText().toString().trim().isEmpty() || emailEditText.getText().toString().trim().isEmpty() || major == null || major.trim().isEmpty()){
                    Toast.makeText(getApplicationContext(), "One Or More Fields Empty", Toast.LENGTH_LONG).show();
                }
                else {
                    JSONObject editUser = null;
                    try {
                        editUser = new JSONObject();
                        editUser.put("firstName", firstnameEditText.getText().toString());
                        editUser.put("lastName", lastnameEditText.getText().toString());
                        editUser.put("username", usernameEditText.getText().toString());
                        editUser.put("email", emailEditText.getText().toString());
                        editUser.put("password", passwordEditText.getText().toString());
                        editUser.put("major", major);
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                    APIHandler api = new APIHandler(getApplicationContext());
                    api.update(id, editUser,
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
                                    Toast.makeText(getApplicationContext(), "Editing", Toast.LENGTH_LONG).show();
                                    Intent intent = new Intent(EditActivity.this, MainActivity.class);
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
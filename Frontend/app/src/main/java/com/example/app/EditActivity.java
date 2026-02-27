package com.example.app;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Button;
import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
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
    private JSONObject currentAccount;
    private String major;

    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_edit);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.signup), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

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
        api.fetch(SignUpActivity.index - 1,
                new Response.Listener<JSONObject>() {
                    @Override
                    public void onResponse(JSONObject response) {
                        currentAccount = response;
                        try{
                            usernameEditText.setText(currentAccount.getString("username"));
                            passwordEditText.setText(currentAccount.getString("password"));
                            emailEditText.setText(currentAccount.getString("email"));
                            firstnameEditText.setText(currentAccount.getString("firstName"));
                            lastnameEditText.setText(currentAccount.getString("lastName"));
                            int spinnerPosition = adapter.getPosition(currentAccount.getString("major"));
                            majorSelect.setSelection(spinnerPosition);
                        } catch (Exception e){
                            e.printStackTrace();
                        }
                    }
                },
                new Response.ErrorListener() {
                    @Override
                    public void onErrorResponse(VolleyError error) {
                        Log.e("MockoonTest", "Error: " + error.toString());
                    }
                }
        );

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
                else if(firstnameEditText.getText().toString().trim().isEmpty() || lastnameEditText.getText().toString().trim().isEmpty() || passwordEditText.getText().toString().trim().isEmpty() || usernameEditText.getText().toString().trim().isEmpty() || emailEditText.getText().toString().trim().isEmpty() || major.trim().isEmpty()){
                    Toast.makeText(getApplicationContext(), "One Or More Fields Empty", Toast.LENGTH_LONG).show();
                }
                else {
                    JSONObject editUser = null;
                    try {
                        editUser = new JSONObject();
                        editUser.put("id", SignUpActivity.index - 1);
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
                    api.update(SignUpActivity.index - 1, editUser,
                            new Response.Listener<JSONObject>() {
                                @Override
                                public void onResponse(JSONObject response) {
                                    Toast.makeText(getApplicationContext(), "Editing", Toast.LENGTH_LONG).show();
                                    /* when signup button is pressed, use intent to switch to Main Activity */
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
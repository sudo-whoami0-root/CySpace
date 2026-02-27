package com.example.app;

import android.os.Bundle;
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
        APIHandler api = new APIHandler(getApplicationContext());
    }

}
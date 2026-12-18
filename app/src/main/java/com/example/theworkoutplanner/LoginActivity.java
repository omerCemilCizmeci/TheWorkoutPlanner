package com.example.theworkoutplanner;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

/**
 * Entry-point screen. Authenticates the user against the SQLite users table
 * using a username, password and a security-question answer (the additional
 * authentication factor required by the project rubric).
 */
public class LoginActivity extends AppCompatActivity {

    public static final String PREFS_NAME = "workout_prefs";
    public static final String PREF_LOGGED_IN_USER = "logged_in_user";

    private EditText etUsername, etPassword, etSecurityAnswer;
    private Button btnLogin;
    private TextView tvGoToRegister;
    private DatabaseHelper db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        db = new DatabaseHelper(this);

        etUsername = findViewById(R.id.etUsername);
        etPassword = findViewById(R.id.etPassword);
        etSecurityAnswer = findViewById(R.id.etSecurityAnswer);
        btnLogin = findViewById(R.id.btnLogin);
        tvGoToRegister = findViewById(R.id.tvGoToRegister);

        btnLogin.setOnClickListener(v -> attemptLogin());

        tvGoToRegister.setOnClickListener(v -> {
            Intent intent = new Intent(LoginActivity.this, RegisterActivity.class);
            startActivity(intent);
        });
    }

    private void attemptLogin() {
        String user = etUsername.getText().toString().trim();
        String pass = etPassword.getText().toString();
        String answer = etSecurityAnswer.getText().toString().trim();

        if (TextUtils.isEmpty(user) || TextUtils.isEmpty(pass) || TextUtils.isEmpty(answer)) {
            Toast.makeText(this, R.string.please_fill_all_fields, Toast.LENGTH_SHORT).show();
            return;
        }

        if (db.authenticate(user, pass, answer)) {
            // Persist the logged-in user so MainActivity can scope its data.
            getSharedPreferences(PREFS_NAME, MODE_PRIVATE)
                    .edit()
                    .putString(PREF_LOGGED_IN_USER, user)
                    .apply();

            Intent intent = new Intent(LoginActivity.this, MainActivity.class);
            startActivity(intent);
            finish();
        } else {
            Toast.makeText(this, R.string.invalid_credentials, Toast.LENGTH_SHORT).show();
        }
    }
}

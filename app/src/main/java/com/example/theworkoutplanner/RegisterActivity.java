package com.example.theworkoutplanner;

import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

/**
 * Lets a new user create an account. Stores the credentials and security
 * answer in the SQLite users table. Falls back to the login screen on success.
 */
public class RegisterActivity extends AppCompatActivity {

    private EditText etUsername, etPassword, etSecurityAnswer;
    private Button btnRegister;
    private TextView tvGoToLogin;
    private DatabaseHelper db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        db = new DatabaseHelper(this);

        etUsername = findViewById(R.id.etRegUsername);
        etPassword = findViewById(R.id.etRegPassword);
        etSecurityAnswer = findViewById(R.id.etRegSecurityAnswer);
        btnRegister = findViewById(R.id.btnRegister);
        tvGoToLogin = findViewById(R.id.tvGoToLogin);

        btnRegister.setOnClickListener(v -> attemptRegister());
        tvGoToLogin.setOnClickListener(v -> finish());
    }

    private void attemptRegister() {
        String user = etUsername.getText().toString().trim();
        String pass = etPassword.getText().toString();
        String answer = etSecurityAnswer.getText().toString().trim();

        if (TextUtils.isEmpty(user) || TextUtils.isEmpty(pass) || TextUtils.isEmpty(answer)) {
            Toast.makeText(this, R.string.please_fill_all_fields, Toast.LENGTH_SHORT).show();
            return;
        }

        long id = db.registerUser(user, pass, answer);
        if (id == -1) {
            Toast.makeText(this, R.string.username_taken, Toast.LENGTH_SHORT).show();
            return;
        }

        Toast.makeText(this, R.string.register_success, Toast.LENGTH_SHORT).show();
        finish();
    }
}

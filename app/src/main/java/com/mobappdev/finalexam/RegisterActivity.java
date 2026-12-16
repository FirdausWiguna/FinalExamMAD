package com.mobappdev.finalexam;

import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class RegisterActivity extends AppCompatActivity {
    EditText etNim, etName, etPassword, etConfirm;
    Button btnRegister;
    DatabaseHelper db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        db = new DatabaseHelper(this);
        etNim = findViewById(R.id.etNim);
        etName = findViewById(R.id.etName);
        etPassword = findViewById(R.id.etPassword);
        etConfirm = findViewById(R.id.etConfirm);
        btnRegister = findViewById(R.id.btnRegister);

        btnRegister.setOnClickListener(v -> {
            String nim = etNim.getText().toString().trim();
            String name = etName.getText().toString().trim();
            String pass = etPassword.getText().toString();
            String confirm = etConfirm.getText().toString();

            if (TextUtils.isEmpty(nim) || TextUtils.isEmpty(name) || TextUtils.isEmpty(pass)) {
                Toast.makeText(this, "All fields are required", Toast.LENGTH_SHORT).show();
                return;
            }
            if (pass.length() < 4) {
                Toast.makeText(this, "Password must be at least 4 characters", Toast.LENGTH_SHORT).show();
                return;
            }
            if (!pass.equals(confirm)) {
                Toast.makeText(this, "Passwords do not match", Toast.LENGTH_SHORT).show();
                return;
            }

            if (db.registerStudent(nim, name, pass)) {
                Toast.makeText(this, "Registration successful, please login", Toast.LENGTH_SHORT).show();
                finish();   // kembali ke halaman login
            } else {
                Toast.makeText(this, "Student ID already registered", Toast.LENGTH_SHORT).show();
            }
        });
    }
}

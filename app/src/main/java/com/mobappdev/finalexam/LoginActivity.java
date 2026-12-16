package com.mobappdev.finalexam;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class LoginActivity extends AppCompatActivity {
    EditText etNim, etPassword;
    Button btnLogin, btnGoRegister;
    DatabaseHelper db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        db = new DatabaseHelper(this);
        etNim = findViewById(R.id.etNim);
        etPassword = findViewById(R.id.etPassword);
        btnLogin = findViewById(R.id.btnLogin);
        btnGoRegister = findViewById(R.id.btnGoRegister);

        btnLogin.setOnClickListener(v -> {
            String nim = etNim.getText().toString().trim();
            String pass = etPassword.getText().toString();

            if (TextUtils.isEmpty(nim) || TextUtils.isEmpty(pass)) {
                Toast.makeText(this, "Student ID and password are required", Toast.LENGTH_SHORT).show();
                return;
            }

            int studentId = db.login(nim, pass);
            if (studentId == -1) {
                Toast.makeText(this, "Wrong Student ID or password", Toast.LENGTH_SHORT).show();
            } else {
                Intent i = new Intent(this, MenuActivity.class);
                i.putExtra("STUDENT_ID", studentId);   // kirim id student ke halaman berikutnya
                startActivity(i);
                finish();
            }
        });

        btnGoRegister.setOnClickListener(v ->
                startActivity(new Intent(this, RegisterActivity.class)));
    }
}

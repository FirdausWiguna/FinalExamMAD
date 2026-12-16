package com.mobappdev.finalexam;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

public class MenuActivity extends AppCompatActivity {
    int studentId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_menu);

        studentId = getIntent().getIntExtra("STUDENT_ID", -1);
        if (studentId == -1) {          // tidak ada sesi login
            finish();
            return;
        }

        DatabaseHelper db = new DatabaseHelper(this);
        TextView tvWelcome = findViewById(R.id.tvWelcome);
        tvWelcome.setText("Welcome, " + db.getStudentName(studentId));

        Button btnSelect = findViewById(R.id.btnSelectSubject);
        Button btnSummary = findViewById(R.id.btnSummary);
        Button btnLogout = findViewById(R.id.btnLogout);

        btnSelect.setOnClickListener(v -> {
            Intent i = new Intent(this, SubjectActivity.class);
            i.putExtra("STUDENT_ID", studentId);
            startActivity(i);
        });

        btnSummary.setOnClickListener(v -> {
            Intent i = new Intent(this, SummaryActivity.class);
            i.putExtra("STUDENT_ID", studentId);
            startActivity(i);
        });

        btnLogout.setOnClickListener(v -> {
            Intent i = new Intent(this, LoginActivity.class);
            i.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(i);
            finish();
        });
    }
}

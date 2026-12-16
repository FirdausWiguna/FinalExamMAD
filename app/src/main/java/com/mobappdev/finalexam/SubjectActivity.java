package com.mobappdev.finalexam;

import android.content.Intent;
import android.os.Bundle;
import android.util.SparseBooleanArray;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;
import java.util.List;

public class SubjectActivity extends AppCompatActivity {
    int studentId;
    DatabaseHelper db;
    ListView listSubjects;
    TextView tvTotal;
    Button btnSave;
    List<Subject> subjects;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_subject);

        studentId = getIntent().getIntExtra("STUDENT_ID", -1);
        db = new DatabaseHelper(this);

        listSubjects = findViewById(R.id.listSubjects);
        tvTotal = findViewById(R.id.tvTotal);
        btnSave = findViewById(R.id.btnSave);

        subjects = db.getAllSubjects();
        ArrayAdapter<Subject> adapter = new ArrayAdapter<>(
                this, android.R.layout.simple_list_item_multiple_choice, subjects);
        listSubjects.setAdapter(adapter);
        listSubjects.setChoiceMode(ListView.CHOICE_MODE_MULTIPLE);

        // Centang mata kuliah yang sudah pernah diambil
        List<Integer> enrolled = db.getEnrolledSubjectIds(studentId);
        for (int i = 0; i < subjects.size(); i++) {
            if (enrolled.contains(subjects.get(i).id)) listSubjects.setItemChecked(i, true);
        }
        updateTotal();

        // Cek batas SKS setiap kali item diklik
        listSubjects.setOnItemClickListener((parent, view, position, id) -> {
            if (listSubjects.isItemChecked(position) && getCheckedCredits() > DatabaseHelper.MAX_CREDITS) {
                listSubjects.setItemChecked(position, false);   // batalkan pilihan
                Toast.makeText(this,
                        "Total credits cannot be more than " + DatabaseHelper.MAX_CREDITS,
                        Toast.LENGTH_SHORT).show();
            }
            updateTotal();
        });

        btnSave.setOnClickListener(v -> {
            List<Integer> selectedIds = new ArrayList<>();
            SparseBooleanArray checked = listSubjects.getCheckedItemPositions();
            for (int i = 0; i < subjects.size(); i++) {
                if (checked.get(i)) selectedIds.add(subjects.get(i).id);
            }
            if (selectedIds.isEmpty()) {
                Toast.makeText(this, "Select at least one subject", Toast.LENGTH_SHORT).show();
                return;
            }
            if (getCheckedCredits() > DatabaseHelper.MAX_CREDITS) {
                Toast.makeText(this, "Credit limit exceeded", Toast.LENGTH_SHORT).show();
                return;
            }

            db.saveEnrollment(studentId, selectedIds);
            Toast.makeText(this, "Enrollment saved", Toast.LENGTH_SHORT).show();

            Intent i = new Intent(this, SummaryActivity.class);
            i.putExtra("STUDENT_ID", studentId);
            startActivity(i);
            finish();
        });
    }

    private int getCheckedCredits() {
        int total = 0;
        SparseBooleanArray checked = listSubjects.getCheckedItemPositions();
        for (int i = 0; i < subjects.size(); i++) {
            if (checked.get(i)) total += subjects.get(i).credits;
        }
        return total;
    }

    private void updateTotal() {
        tvTotal.setText("Total credits: " + getCheckedCredits() + " / " + DatabaseHelper.MAX_CREDITS);
    }
}

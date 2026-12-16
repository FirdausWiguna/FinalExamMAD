package com.mobappdev.finalexam;

import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ListView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import java.util.List;

public class SummaryActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_summary);

        int studentId = getIntent().getIntExtra("STUDENT_ID", -1);
        DatabaseHelper db = new DatabaseHelper(this);

        TextView tvName = findViewById(R.id.tvStudentName);
        TextView tvTotal = findViewById(R.id.tvTotalCredits);
        TextView tvEmpty = findViewById(R.id.tvEmpty);
        ListView list = findViewById(R.id.listSummary);
        Button btnBack = findViewById(R.id.btnBack);

        tvName.setText("Student: " + db.getStudentName(studentId));

        List<Subject> enrolled = db.getEnrolledSubjects(studentId);
        list.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, enrolled));
        tvEmpty.setVisibility(enrolled.isEmpty() ? TextView.VISIBLE : TextView.GONE);

        tvTotal.setText("Total credits: " + db.getTotalCredits(studentId)
                + " / " + DatabaseHelper.MAX_CREDITS);

        btnBack.setOnClickListener(v -> finish());
    }
}

package com.example.studentrevisiontracker;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import java.util.Calendar;

public class AddStudySessionActivity extends AppCompatActivity {
    EditText etDate, etDuration, etNotes;
    Button btnSaveSession;
    DatabaseHelper dbHelper;
    int subjectId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_study_session);

        dbHelper = new DatabaseHelper(this);
        subjectId = getIntent().getIntExtra("subject_id", -1);

        etDate = findViewById(R.id.etDate);
        etDuration = findViewById(R.id.etDuration);
        etNotes = findViewById(R.id.etNotes);
        btnSaveSession = findViewById(R.id.btnSaveSession);

        etDate.setOnClickListener(v -> showDatePicker());
        btnSaveSession.setOnClickListener(v -> saveSession());
    }

    private void showDatePicker() {
        Calendar c = Calendar.getInstance();
        new DatePickerDialog(this, (view, y, m, d) -> {
            etDate.setText(d + "/" + (m + 1) + "/" + y);
        }, c.get(Calendar.YEAR), c.get(Calendar.MONTH), c.get(Calendar.DAY_OF_MONTH)).show();
    }

    private void saveSession() {
        String date = etDate.getText().toString().trim();
        String durStr = etDuration.getText().toString().trim();
        String notes = etNotes.getText().toString().trim();

        if (date.isEmpty() || durStr.isEmpty()) {
            Toast.makeText(this, "Fill required fields", Toast.LENGTH_SHORT).show();
            return;
        }

        try {
            double duration = Double.parseDouble(durStr);
            if (dbHelper.addStudySession(subjectId, date, duration, notes)) {
                finish();
            }
        } catch (NumberFormatException e) {
            Toast.makeText(this, "Invalid duration", Toast.LENGTH_SHORT).show();
        }
    }
}
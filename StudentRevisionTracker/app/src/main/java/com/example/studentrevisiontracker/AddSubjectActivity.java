package com.example.studentrevisiontracker;

import android.content.ContentValues;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.view.MenuItem;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import androidx.appcompat.widget.Toolbar;
import androidx.appcompat.app.AppCompatActivity;

public class AddSubjectActivity extends AppCompatActivity {

    EditText etSubjectName, etTargetHours;
    Button btnSaveSubject;
    DatabaseHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_subject);

        // 🔹 Toolbar
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null){
            getSupportActionBar().setTitle("Add Subject");
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        etSubjectName = findViewById(R.id.etSubjectName);
        etTargetHours = findViewById(R.id.etTargetHours);
        btnSaveSubject = findViewById(R.id.btnSaveSubject);

        dbHelper = new DatabaseHelper(this);

        btnSaveSubject.setOnClickListener(view -> {
            String subjectName = etSubjectName.getText().toString().trim();
            String targetHoursStr = etTargetHours.getText().toString().trim();

            if(subjectName.isEmpty() || targetHoursStr.isEmpty()){
                Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show();
                return;
            }

            try {
                int targetHours = Integer.parseInt(targetHoursStr);

                boolean success = dbHelper.addSubject(subjectName, targetHours);

                if(success){
                    Toast.makeText(this, "Subject saved successfully", Toast.LENGTH_SHORT).show();
                    finish();
                } else {
                    Toast.makeText(this, "Failed to save subject", Toast.LENGTH_SHORT).show();
                }
            } catch (NumberFormatException e) {
                Toast.makeText(this, "Please enter a valid number for hours", Toast.LENGTH_SHORT).show();
            }
        });
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if(item.getItemId() == android.R.id.home){
            finish();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}

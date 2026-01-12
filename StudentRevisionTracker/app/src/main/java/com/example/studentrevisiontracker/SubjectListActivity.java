package com.example.studentrevisiontracker;

import android.content.Intent;
import android.database.Cursor;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.ArrayList;

public class SubjectListActivity extends AppCompatActivity {

    RecyclerView recyclerView;
    FloatingActionButton btnAddSubject;
    DatabaseHelper dbHelper;
    ArrayList<Subject> subjectList;
    SubjectAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_subject_list);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayShowTitleEnabled(false);
        }

        TextView toolbarTitle = findViewById(R.id.toolbarTitle);
        toolbarTitle.setText("Student Revision Tracker");

        recyclerView = findViewById(R.id.recyclerSubject);
        btnAddSubject = findViewById(R.id.btnAddSubject);

        dbHelper = new DatabaseHelper(this);
        subjectList = new ArrayList<>();

        adapter = new SubjectAdapter(subjectList, dbHelper);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setAdapter(adapter);

        loadSubjects();

        btnAddSubject.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                startActivity(new Intent(SubjectListActivity.this, AddSubjectActivity.class));
            }
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadSubjects();
    }

    private void loadSubjects() {
        Cursor cursor = dbHelper.getAllSubjects();
        subjectList.clear();

        if (cursor != null && cursor.getCount() > 0) {
            while (cursor.moveToNext()) {
                int id = cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseHelper.SUBJECT_ID));
                String name = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.SUBJECT_NAME));
                int target = cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseHelper.SUBJECT_TARGET));
                String status = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.SUBJECT_STATUS));

                subjectList.add(new Subject(id, name, target, status));
            }
            cursor.close();
        }

        adapter.notifyDataSetChanged();
    }
}
